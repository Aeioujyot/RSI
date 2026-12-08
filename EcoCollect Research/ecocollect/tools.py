import csv
import shutil
import time
import urllib.error
import urllib.request
from pathlib import Path

import cv2
import numpy as np

from camera import ChuteCamera, build_af_tuning, middle, sharpness, to_cm
from classify import CloudClassifier, make_classifier
from config import RECYCLABLE, TRASH
from motor import HomeSensor, MotorController, find_gpio_chip
from presence import PresenceDetector
from screens import KioskDisplay
from service import SERVICE_NAME, other_instances, service_file
from storage import Totals


def mode_test_motor(cfg):
    seconds = cfg.motor_direction_seconds
    motor = MotorController(cfg)
    try:
        print("[test] motor should be stopped")
        time.sleep(3)
        for name, out, back in [("recycling", "right", "left"), ("landfill", "left", "right")]:
            print(f"[test] {name}: tipping {out} for {seconds}s")
            motor.run_for(seconds, out)
            time.sleep(cfg.dwell_seconds)
            print(f"[test] returning {back}")
            motor.run_for(seconds, back)
            print("[test] should be level")
            time.sleep(2)
    finally:
        motor.close()
    return 0


def mode_test_home(cfg):
    if not cfg.home_sensor_gpio:
        print("need the sensor's GPIO number, like --home-pin 17 --test-home")
        return 1
    motor = MotorController(cfg)
    home = HomeSensor(cfg, motor.handle, motor._lgpio)
    if not home.available:
        motor.close()
        return 1

    print("move the magnet past the sensor, ctrl+c to stop")
    print("(ignore the LED on the module, it only shows power)")
    changes = 0
    last = home.at_home()
    print("level" if last else "not level")
    try:
        while True:
            current = home.at_home()
            if current != last:
                changes += 1
                print("level" if current else "not level")
                last = current
            time.sleep(0.002)
    except KeyboardInterrupt:
        pass
    finally:
        motor.close()

    print(f"{changes} changes")
    if changes == 0:
        print("never changed. flip the magnet over (only one side works), move it closer,")
        print("check the pin number, or try --home-active-high")
    return 0


def mode_snapshot(cfg, path="autocollect_snapshot.jpg"):
    cam = ChuteCamera(cfg)
    try:
        cam.capture_bgr()
        time.sleep(0.3)
        frame = cam.capture_bgr()
        data = cam.picam2.capture_metadata()
    finally:
        cam.close()
    cv2.imwrite(path, frame, [cv2.IMWRITE_JPEG_QUALITY, 95])

    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
    brightness = gray.mean()
    contrast = gray.std()
    sharp = sharpness(frame)
    print(f"saved {path}")
    print(f"  brightness {brightness:.0f}/255, contrast {contrast:.0f}, sharpness {sharp:.0f}")
    print(f"  exposure {data.get('ExposureTime')}us, lens {data.get('LensPosition')}")

    if brightness < 25:
        print("  too dark, is there a light in the chute?")
    if brightness > 235:
        print("  way too bright")
    if contrast < 20:
        print("  almost blank, is the film still on the lens?")
    elif sharp < 20:
        print("  out of focus, put an item in and run --autofocus")
    elif sharp < 100:
        print("  kind of soft, fix focus before collecting data")
    if data.get("LensPosition") is None:
        print("  the lens can't be controlled, run --fix-autofocus")
    elif ChuteCamera.saved_focus() is None:
        print("  focus was never measured, run --focus-sweep")
    return 0


def mode_focus_sweep(cfg):
    cam = ChuteCamera(cfg)
    try:
        cam.focus_sweep()
    finally:
        cam.close()
    return 0


def mode_focus_cm(cfg, cm):
    if cm <= 0:
        print("distance has to be more than 0")
        return 1
    dioptres = 100 / cm
    cam = ChuteCamera(cfg)
    try:
        before = sharpness(cam.capture_bgr())
        cam.set_focus(dioptres)
        time.sleep(0.6)
        frame = cam.capture_bgr()
        after = sharpness(frame)
    finally:
        cam.close()
    cv2.imwrite("focus_check.jpg", frame)
    print(f"sharpness was {before:.0f}, now {after:.0f} (picture in focus_check.jpg)")
    if after >= before:
        ChuteCamera.save_focus(dioptres, after)
    else:
        print("that's worse so I didn't save it, try --focus-sweep")
    return 0


def mode_fix_autofocus():
    if build_af_tuning() is None:
        return 1
    print("[fix] it'll get used next run, check it with --snapshot")
    return 0


def mode_autofocus(cfg):
    cam = ChuteCamera(cfg)
    try:
        controls = cam.controls
        try:
            cam.picam2.set_controls({
                "AfMode": controls.AfModeEnum.Auto,
                "AfRange": controls.AfRangeEnum.Full,
            })
        except Exception:
            cam.picam2.set_controls({"AfMode": controls.AfModeEnum.Auto})
        time.sleep(0.3)

        try:
            worked = cam.picam2.autofocus_cycle()
        except Exception:
            cam.picam2.set_controls({"AfTrigger": controls.AfTriggerEnum.Start})
            time.sleep(3)
            worked = True

        pos = cam.picam2.capture_metadata().get("LensPosition")
        if pos is None:
            print("[af] lens didn't report a position, run --fix-autofocus first")
            return 1
        frame = cam.capture_bgr()
        score = sharpness(middle(frame))
        print(f"[af] landed on {pos:.2f} ({to_cm(pos)}), sharpness {score:.0f}")
        if not worked:
            print("[af] it didn't lock on, probably not enough contrast")
        cam.save_focus(pos, score)
        cv2.imwrite("autocollect_autofocus.jpg", frame)
        print("[af] look at autocollect_autofocus.jpg to make sure it's sharp")
    finally:
        cam.close()
    return 0


def mode_focus_check(cfg):
    good = []
    bad = []
    cam = ChuteCamera(cfg)
    try:
        for want in [0, 0.5, 1, 2, 3, 4, 6, 8, 10, 12, 14]:
            got = cam.move_lens(want)
            if got is not None and abs(got - want) <= 0.5:
                good.append(want)
                print(f"  {want:5.1f} ok ({to_cm(want)})")
            else:
                bad.append(want)
                print(f"  {want:5.1f} no, lens said {got}")
    finally:
        cam.close()

    if len(good) == 0:
        print("the lens ignored everything, manual focus isn't working")
        return 1
    print(f"works from {min(good)} to {max(good)}")
    if len(bad) > 0 and 0 < max(good) < 10:
        print(f"can't focus closer than {to_cm(max(good))}")
    return 0


def measure_presence(cam, presence, seconds, label, show=True):
    readings = []
    end = time.time() + seconds
    last_print = 0
    while time.time() < end:
        diff = presence.update(cam.capture_bgr())[2]
        readings.append(diff)
        if show and time.time() - last_print >= 1:
            print(f"  {label} {diff:6.2f}%")
            last_print = time.time()
        time.sleep(0.05)
    return readings


def presence_verdict(empty, item, threshold):
    if len(empty) == 0 or len(item) == 0:
        return "no-data", None, "didn't get any readings"

    highest_empty = max(empty)
    lowest_item = min(item)
    usual_item = sorted(item)[len(item) // 2]

    if usual_item <= highest_empty:
        return "indistinguishable", None, "the item looks the same as an empty chute"
    if lowest_item <= highest_empty:
        halfway = (highest_empty + usual_item) / 2
        return "marginal", round(halfway, 2), "the readings overlap so it'll miss sometimes"

    note = "clean separation"
    if threshold > lowest_item:
        note = "the current threshold is too high, which is why nothing was detected"
    elif threshold < highest_empty:
        note = "the current threshold is too low, so it triggers constantly"
    return "ok", round((highest_empty + lowest_item) / 2, 2), note


def mode_tune_presence(cfg):
    cam = ChuteCamera(cfg)
    presence = PresenceDetector(cfg)
    try:
        print("take everything out of the chute (5 seconds)")
        time.sleep(5)
        empty = measure_presence(cam, presence, 8, "empty")
        print("now put an item in and leave it there (6 seconds)")
        time.sleep(6)
        item = measure_presence(cam, presence, 8, "item")
    except KeyboardInterrupt:
        return 0
    finally:
        cam.close()

    result, suggested, note = presence_verdict(empty, item, cfg.presence_threshold)
    print(f"empty {min(empty):.2f} to {max(empty):.2f}, item {min(item):.2f} to {max(item):.2f}")
    print(note)
    if suggested is not None:
        print(f"try --presence {suggested}")
    if result != "ok":
        print("more light in the chute helps the most, then --zoom 2")
    return 0


def to_float(text):
    try:
        return float(text)
    except (TypeError, ValueError):
        return 0.0


def summarise_decisions(rows, cfg):
    by_bin = {}
    labels = {}
    below = 0
    close = 0
    conf_sum = 0.0
    for row in rows:
        category = row.get("category", "")
        by_bin[category] = by_bin.get(category, 0) + 1

        conf = to_float(row.get("confidence"))
        conf_sum += conf
        if conf < CloudClassifier.bar_for(RECYCLABLE, cfg):
            below += 1
        second = to_float(row.get("runner_up_confidence"))
        if second > 0 and conf - second < 0.15:
            close += 1

        label = row.get("label", "").strip().lower()
        if label not in labels:
            labels[label] = []
        labels[label].append(conf)

    top = []
    for label in labels:
        confs = labels[label]
        top.append((label, len(confs), sum(confs) / len(confs)))
    top.sort(key=lambda t: t[1], reverse=True)

    return {
        "total": len(rows),
        "by_bin": by_bin,
        "top_labels": top[:12],
        "below_recycle_bar": below,
        "close_calls": close,
        "mean_confidence": conf_sum / max(1, len(rows)),
    }


def mode_review(cfg):
    if not Path(cfg.log_csv).exists():
        print(f"nothing logged yet in {cfg.log_csv}")
        return 1
    with open(cfg.log_csv, newline="") as f:
        rows = list(csv.DictReader(f))
    if len(rows) == 0:
        print("the log is empty")
        return 1

    s = summarise_decisions(rows, cfg)
    total = s["total"]
    print(f"{total} sorts")
    for name in s["by_bin"]:
        count = s["by_bin"][name]
        print(f"  {name:12} {count:5}  {100 * count / total:.1f}%")
    print(f"average confidence {s['mean_confidence']:.2f}")
    print(f"under the recycling cutoff: {s['below_recycle_bar']}")
    print(f"close calls: {s['close_calls']}")
    print("what it thought it saw:")
    for name, count, conf in s["top_labels"]:
        print(f"  {name[:34]:34} {count:4}  {conf:.2f}")

    recycled = s["by_bin"].get(RECYCLABLE, 0)
    trash = s["by_bin"].get(TRASH, 0)
    if trash > 0 and recycled / trash < 0.2:
        print("almost everything went to landfill, maybe try --recycle-conf 0.55")
    return 0


def mode_test_cloud(cfg):
    cloud = make_classifier(cfg)
    if not cloud.check():
        return 1
    cam = ChuteCamera(cfg)
    try:
        print("keep the chute empty (3 seconds)")
        time.sleep(3)
        cam.capture_bgr()
        background = cam.capture_bgr()
        print("put the item in (5 seconds)")
        time.sleep(5)
        cam.capture_bgr()
        frame = cam.capture_bgr()
    finally:
        cam.close()

    cropped = cloud.crop_to_subject(frame, background)
    if cropped.shape == frame.shape:
        print("couldn't find the item to crop it, sending the whole frame")
    cv2.imwrite("autocollect_cloud_test.jpg", frame)
    cv2.imwrite("autocollect_cloud_crop.jpg", cropped)

    if cfg.backend == "roboflow":
        try:
            print(cloud.raw_predictions(cropped).get("predictions"))
        except Exception as e:
            print(f"couldn't get the raw predictions: {e}")

    answer = cloud.classify(frame, background=background)
    if answer is None:
        print(f"no answer ({cloud.last_error or 'it did not recognize anything'})")
        return 1
    stream, label, conf = answer
    needed = CloudClassifier.bar_for(stream, cfg)
    print(f"{label}, {stream}, {conf * 100:.0f}% (needs {needed * 100:.0f}%)")
    if conf < needed:
        print("not sure enough, it wouldn't act on that")
    return 0


def mode_probe_model(cfg):
    cloud = CloudClassifier(cfg)
    if not cloud.enabled:
        return 1
    projects = [cfg.roboflow_model.split("/")[0], "garbage-classification-3", "waste-recognition-z53ij",
                "garbage-classification-vdovx", "taco_tn_uav_2"]
    body = cloud.to_base64(np.full((64, 64, 3), 200, dtype=np.uint8), 640, 70)

    working = []
    tried = []
    for project in projects:
        if project == "" or project in tried:
            continue
        tried.append(project)
        for version in range(1, 7):
            cloud.model_id = f"{project}/{version}"
            try:
                cloud._post(body)
            except Exception:
                continue
            print(f"  {cloud.model_id} works")
            working.append(cloud.model_id)
            break

    if len(working) == 0:
        print("nothing answered, check the key and the wifi")
        return 1
    print(f"use: --roboflow-model {working[0]}")
    if len(working) > 1:
        print(f"     --fallbacks {','.join(working[1:])}")
    return 0


def mode_preflight(cfg):
    problems = []

    def check(ok, name, fix=""):
        if ok:
            print(f"  ok    {name}")
        else:
            print(f"  BAD   {name}")
            if fix:
                print(f"        {fix}")
            problems.append(name)

    packages = {
        "cv2": "python3-opencv",
        "numpy": "python3-numpy",
        "PIL": "python3-pil",
        "picamera2": "python3-picamera2",
        "lgpio": "python3-lgpio",
    }
    missing = []
    for name in packages:
        try:
            __import__(name)
        except ImportError:
            missing.append(name)
        check(name not in missing, name, f"sudo apt install -y {packages[name]}")

    if "picamera2" not in missing:
        from picamera2 import Picamera2

        check(len(Picamera2.global_camera_info()) > 0, "camera found",
              "check dtoverlay=imx519,cam0 in /boot/firmware/config.txt and the ribbon cable")
    check(ChuteCamera.saved_focus() is not None, "focus measured", "run --focus-sweep with an item in")

    if "lgpio" not in missing:
        import lgpio

        try:
            h = lgpio.gpiochip_open(find_gpio_chip())
            for pin in [cfg.motor_gpio, cfg.motor_in2_gpio, cfg.motor_ena_gpio]:
                if pin:
                    lgpio.gpio_claim_output(h, pin, 0)
                    lgpio.gpio_free(h, pin)
            lgpio.gpiochip_close(h)
            check(True, "motor pins")
        except Exception as e:
            check(False, f"motor pins ({e})", "is another copy running?")

    site = "https://api.anthropic.com"
    if cfg.backend == "roboflow":
        site = "https://detect.roboflow.com"
    try:
        urllib.request.urlopen(site, timeout=6)
        online = True
    except urllib.error.HTTPError:
        online = True
    except Exception:
        online = False
    check(online, f"can reach {site}", "everything goes to landfill without internet")
    if cfg.auto_sort:
        cloud = make_classifier(cfg)
        check(cloud.enabled, "api key")
        if cloud.enabled:
            check(cloud.check(), "classifier answers")

    free = shutil.disk_usage(Path.cwd()).free / 1024 ** 3
    check(free > 1, f"{free:.1f} GB free")
    check(service_file() is not None, "starts on boot", "run --install-service")

    if len(problems) > 0:
        print(f"{len(problems)} things to fix")
        return 1
    print("all good")
    return 0


def mode_doctor(cfg):
    others = other_instances()
    print(f"other copies running: {len(others)}")
    for pid, cmd in others:
        print(f"  {pid}: {cmd}")
    if len(others) > 0:
        print(f"  sudo systemctl stop {SERVICE_NAME}")

    unit = service_file()
    if unit is None:
        print("boot service: not installed")
    else:
        for line in unit.read_text().splitlines():
            if line.startswith("ExecStart="):
                print(f"boot service runs: {line[10:]}")

    print("files:")
    for name in [cfg.feedback_dir, cfg.dataset_dir, cfg.log_csv, cfg.totals_path, ChuteCamera.FOCUS_FILE]:
        path = Path(name).resolve()
        print(f"  {path} {'' if path.exists() else '(not there yet)'}")

    try:
        cam = ChuteCamera(cfg)
    except Exception as e:
        print(f"camera failed: {e}")
        return 1
    try:
        print(f"sharpness: {sharpness(cam.capture_bgr()):.0f}")
        exposure = cam.picam2.capture_metadata().get("ExposureTime", 0)
        if exposure > 20000:
            print(f"exposure is {exposure / 1000:.0f}ms, the chute needs more light")
        detector = PresenceDetector(cfg)
        readings = []
        for i in range(60):
            readings.append(detector.update(cam.capture_bgr())[2])
        readings.sort()
        usual = readings[30]
        threshold = detector.calibrated_threshold()
        print(f"empty chute changes {usual:.2f}%, threshold is {threshold:.2f}%")
        if usual >= threshold:
            print("that's over the threshold so items won't stand out")
    finally:
        cam.close()
    return 0


def demo_frame():
    frame = np.zeros((480, 640, 3), dtype=np.uint8)
    frame[:] = (58, 52, 46)
    cv2.rectangle(frame, (250, 95), (395, 400), (168, 186, 198), -1)
    cv2.rectangle(frame, (285, 48), (360, 98), (150, 172, 184), -1)
    return frame


def mode_ui_preview(cfg):
    out = Path("autocollect_screens")
    out.mkdir(exist_ok=True)
    d = KioskDisplay(cfg, headless=True)
    demo = demo_frame()
    stats = {"items": 1284, "recycled": 906}

    verdict = d.verdict(demo, RECYCLABLE, "plastic bottle", 0.93)
    d.paint_feedback(verdict, d.build_feedback_buttons(), 4, 6)
    admin = d.admin(d.build_admin_buttons(), stats, 37, 7320, "", d.build_exit_button())
    d.paint_power_button(admin, d.build_power_button())

    screens = {
        "splash": d.splash("Starting the camera", 0.4),
        "idle": d.idle(),
        "age": d.prompt_screen("How old are you?", d.build_age_buttons(), 4, 6,
                               "This is anonymous. Wait a few seconds to skip it."),
        "guess": d.prompt_screen("Where do you think it goes?", d.build_guess_buttons(), 4, 6,
                                 "Take a guess before the machine answers."),
        "scanning": d.scanning(demo, 0.5),
        "verdict": verdict,
        "choose": d.choose(demo, d.build_buttons(), 20),
        "sorting_recycling": d.sorting("right", RECYCLABLE, 0.55),
        "sorting_landfill": d.sorting("left", TRASH, 0.55),
        "confirm": d.confirm("recycling"),
        "pin": d.pin_pad(d.build_keypad(), "22", 7),
        "admin": admin,
        "fault": d.fault("Out of order", "camera: no frames"),
    }
    for name in screens:
        cv2.imwrite(str(out / f"{name}.png"), screens[name])
    print(f"wrote {len(screens)} screens to {out}/")
    return 0


def mode_make_screens(cfg):
    out = Path("autocollect_slides")
    out.mkdir(exist_ok=True)
    d = KioskDisplay(cfg, headless=True)
    totals = Totals(cfg.totals_path)
    d.stats = {"items": totals.items, "recycled": totals.recycled}
    for i in range(len(d.deck)):
        cv2.imwrite(str(out / f"slide{i + 1}.png"), d.deck.render(i))
    print(f"wrote {len(d.deck)} slides to {out}/, put edited ones in {cfg.screens_dir}/ to use them")
    return 0


def mode_ui_demo(cfg):
    cfg.kiosk = False
    d = KioskDisplay(cfg)
    demo = demo_frame()
    buttons = d.build_buttons()

    def play(seconds, draw):
        start = time.monotonic()
        t = 0
        while t < seconds:
            keep_going = d.show(draw(t / seconds))[0]
            if not keep_going:
                raise KeyboardInterrupt
            time.sleep(0.02)
            t = time.monotonic() - start

    print("q to stop")
    try:
        play(cfg.splash_seconds, lambda p: d.splash("Starting the camera", p))
        while True:
            for choice, category, out, back in [("recycling", RECYCLABLE, "right", "left"),
                                                ("landfill", TRASH, "left", "right")]:
                play(cfg.idle_seconds * 1.2, lambda p: d.idle())
                play(3, lambda p: d.choose(demo, buttons, 3 - 3 * p))
                play(0.75, lambda p: d.sorting(out, category, p))
                play(cfg.dwell_seconds, lambda p: d.sorting(out, category, 1))
                play(0.75, lambda p: d.sorting(back, category, p))
                d.stats["items"] += 1
                if category == RECYCLABLE:
                    d.stats["recycled"] += 1
                play(cfg.confirm_seconds, lambda p: d.confirm(choice))
    except KeyboardInterrupt:
        pass
    finally:
        d.close()
    return 0
