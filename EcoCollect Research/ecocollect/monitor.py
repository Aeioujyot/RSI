import http.server
import json
import subprocess
import sys
import threading
from pathlib import Path

import cv2

from config import HERE


def local_addresses():
    try:
        out = subprocess.run(["hostname", "-I"], capture_output=True, text=True, timeout=3).stdout
    except Exception:
        out = ""
    found = []
    for a in out.split():
        if ":" not in a:
            found.append(a)
    if len(found) == 0:
        found.append("<pi-address>")
    return found


class PageHandler(http.server.BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def reply(self, code, kind, body):
        if isinstance(body, str):
            body = body.encode()
        self.send_response(code)
        self.send_header("Content-Type", kind)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def reply_json(self, code, data):
        self.reply(code, "application/json", json.dumps(data))


class Monitor:
    def __init__(self, cfg, get_state):
        self.cfg = cfg
        self.get_state = get_state
        self.server = None
        self.jpg = None

    def publish_frame(self, bgr):
        ok, buf = cv2.imencode(".jpg", bgr, [cv2.IMWRITE_JPEG_QUALITY, 70])
        if ok:
            self.jpg = buf.tobytes()

    def start(self):
        if not self.cfg.monitor:
            return
        monitor = self
        page = (HERE / "monitor.html").read_text().replace("BRAND", self.cfg.brand)

        class Handler(PageHandler):
            def do_GET(self):
                path = self.path.split("?")[0]
                try:
                    if path == "/":
                        self.reply(200, "text/html; charset=utf-8", page)
                    elif path == "/frame.jpg":
                        if monitor.jpg is None:
                            self.reply(503, "text/plain", "no frame yet")
                        else:
                            self.reply(200, "image/jpeg", monitor.jpg)
                    elif path == "/api/status":
                        self.reply_json(200, monitor.get_state())
                    elif path == "/events.csv":
                        log = Path(monitor.cfg.log_csv)
                        text = "timestamp,label,category\n"
                        if log.is_file():
                            text = log.read_text()
                        self.reply(200, "text/csv", text)
                    else:
                        self.reply(404, "text/plain", "not found")
                except (BrokenPipeError, ConnectionResetError):
                    pass

        port = self.cfg.monitor_port
        try:
            self.server = http.server.ThreadingHTTPServer(("0.0.0.0", port), Handler)
        except OSError as e:
            print(f"[monitor] couldn't use port {port}: {e}", file=sys.stderr)
            return
        threading.Thread(target=self.server.serve_forever, daemon=True).start()
        for a in local_addresses():
            print(f"[monitor] http://{a}:{port}")

    def close(self):
        if self.server is not None:
            self.server.shutdown()
            self.server.server_close()
