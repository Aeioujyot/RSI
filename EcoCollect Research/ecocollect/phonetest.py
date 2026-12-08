import http.server
import sys
import threading
import time

import cv2
import numpy as np

from classify import make_classifier
from config import HERE, RECYCLABLE
from monitor import PageHandler, local_addresses
from storage import DatasetRecorder

MAX_UPLOAD = 12 * 1024 * 1024


def mode_phone_test(cfg):
    cloud = make_classifier(cfg)
    if not cloud.check():
        return 1
    dataset = DatasetRecorder(cfg)
    page = (HERE / "phone.html").read_text()
    tally = {"total": 0, "recycling": 0, "landfill": 0, "unsure": 0}
    history = []
    lock = threading.Lock()

    def look_at(frame):
        start = time.monotonic()
        answer = cloud.classify(frame)
        result = {
            "ok": False,
            "label": "unsure",
            "confidence": 0.0,
            "reason": cloud.last_error or "didn't recognize it",
            "would_go": "landfill",
            "seconds": round(time.monotonic() - start, 2),
        }
        if cfg.unsure_policy == "ask":
            result["would_go"] = "ask the student"

        where = "unsure"
        if answer is not None:
            stream, label, conf = answer
            result["label"] = label
            result["confidence"] = round(conf, 3)
            result["reason"] = "not confident enough"
            if conf >= cfg.cloud_min_confidence:
                where = "landfill"
                if stream == RECYCLABLE:
                    where = "recycling"
                result["ok"] = True
                result["reason"] = ""
                result["would_go"] = where

        with lock:
            if result["ok"]:
                dataset.save(frame, where)
            tally["total"] += 1
            tally[where] += 1
            history.append({"label": result["label"], "confidence": result["confidence"],
                            "went": result["would_go"]})
            result["tally"] = dict(tally)
        print(f"[phone] {result['label']} {result['confidence'] * 100:.0f}% -> {result['would_go']}")
        return result

    class Handler(PageHandler):
        def do_GET(self):
            path = self.path.split("?")[0]
            if path == "/":
                self.reply(200, "text/html; charset=utf-8", page)
            elif path == "/api/history":
                self.reply_json(200, {"tally": tally, "history": history[-20:]})
            else:
                self.reply(404, "text/plain", "not found")

        def do_POST(self):
            if self.path != "/classify":
                self.reply(404, "text/plain", "not found")
                return
            length = self.headers.get("Content-Length", "0")
            if not length.isdigit() or int(length) == 0 or int(length) > MAX_UPLOAD:
                self.reply_json(400, {"error": "bad upload size"})
                return
            raw = np.frombuffer(self.rfile.read(int(length)), dtype=np.uint8)
            frame = cv2.imdecode(raw, cv2.IMREAD_COLOR)
            if frame is None:
                self.reply_json(400, {"error": "couldn't read that image"})
                return
            self.reply_json(200, look_at(frame))

    try:
        server = http.server.ThreadingHTTPServer(("0.0.0.0", cfg.monitor_port), Handler)
    except OSError as e:
        print(f"[phone] couldn't use port {cfg.monitor_port}: {e}", file=sys.stderr)
        return 1
    for a in local_addresses():
        print(f"[phone] open http://{a}:{cfg.monitor_port} on your phone (same wifi), ctrl+c to stop")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    server.server_close()
    dataset.close()
    print(f"[phone] {tally}")
    return 0
