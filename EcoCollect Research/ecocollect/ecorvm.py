import argparse
import sys

import theme
from classify import CloudClassifier, VisionClassifier, first_line
from config import CFG, SETTINGS_DIR
from kiosk import mode_run, mode_supervise
from phonetest import mode_phone_test
from service import mode_install_service, warn_about_other_instances
from tools import (mode_autofocus, mode_doctor, mode_fix_autofocus, mode_focus_check, mode_focus_cm,
                   mode_focus_sweep, mode_make_screens, mode_preflight, mode_probe_model, mode_review,
                   mode_snapshot, mode_test_cloud, mode_test_home, mode_test_motor, mode_tune_presence,
                   mode_ui_demo, mode_ui_preview)


def parse_args():
    p = argparse.ArgumentParser(description="EcoCollect reverse vending machine")

    p.add_argument("--gpio-chip", type=int, default=CFG.gpio_chip, help="-1 finds it automatically")
    p.add_argument("--in1-gpio", type=int, default=CFG.motor_gpio)
    p.add_argument("--motor-in2", type=int, default=CFG.motor_in2_gpio, help="0 if not wired")
    p.add_argument("--ena-gpio", type=int, default=CFG.motor_ena_gpio, help="0 if the jumper is on")
    p.add_argument("--ena-active-low", action="store_true")
    p.add_argument("--active-low", action="store_true")
    p.add_argument("--brake-settle", type=float, default=CFG.brake_settle_seconds,
                   help="pause before reversing, the driver needs at least 0.1")
    p.add_argument("--sort-seconds", type=float, default=CFG.motor_direction_seconds,
                   help="how long the motor runs to tip the tray")
    p.add_argument("--dwell", type=float, default=CFG.dwell_seconds, help="how long it stays tipped")
    p.add_argument("--no-return", action="store_true")
    p.add_argument("--return-seconds", type=float, default=CFG.return_seconds, help="0 = same as the tip")
    p.add_argument("--home-every", type=int, default=CFG.home_every,
                   help="push into the level stop every N sorts")
    p.add_argument("--home-extra", type=float, default=CFG.home_extra)
    p.add_argument("--home-pin", type=int, default=CFG.home_sensor_gpio, help="GPIO of the level sensor")
    p.add_argument("--home-active-high", action="store_true")
    p.add_argument("--home-timeout", type=float, default=CFG.home_timeout)

    p.add_argument("--zoom", type=float, default=CFG.zoom)
    p.add_argument("--lens", type=float, help="focus in dioptres (100 / cm)")
    p.add_argument("--no-lock-exposure", action="store_true")
    p.add_argument("--detail-burst", type=int, default=CFG.detail_burst)

    p.add_argument("--display-size", default=f"{CFG.display_width}x{CFG.display_height}")
    p.add_argument("--windowed", action="store_true")
    p.add_argument("--headless", action="store_true")
    p.add_argument("--theme", choices=list(theme.THEMES), default=CFG.theme)
    p.add_argument("--brand", default=CFG.brand)
    p.add_argument("--screens", default=CFG.screens_dir, help="folder with your own idle slides")
    p.add_argument("--idle-seconds", type=float, default=CFG.idle_seconds)
    p.add_argument("--transition", type=float, default=CFG.transition_seconds)
    p.add_argument("--prompt-timeout", type=float, default=CFG.prompt_timeout)
    p.add_argument("--confirm-seconds", type=float, default=CFG.confirm_seconds)
    p.add_argument("--hud", action="store_true", help="show debug numbers on screen")
    p.add_argument("--pin", default=CFG.staff_pin)
    p.add_argument("--pin-timeout", type=float, default=CFG.pin_timeout)
    p.add_argument("--no-kiosk", action="store_true", help="let q and esc quit")
    p.add_argument("--once", action="store_true", help="don't restart after a crash")

    p.add_argument("--scan-button", action="store_true")
    p.add_argument("--presence", type=float, default=CFG.presence_threshold,
                   help="percent of the picture that has to change")
    p.add_argument("--hold-frames", type=int, default=CFG.significant_hold_frames)
    p.add_argument("--any-change", action="store_true")
    p.add_argument("--any-floor", type=float, default=CFG.any_change_floor)
    p.add_argument("--auto-presence", action="store_true")
    p.add_argument("--sensitive", action="store_true")

    p.add_argument("--no-age", action="store_true")
    p.add_argument("--no-guess", action="store_true")
    p.add_argument("--no-feedback", action="store_true")
    p.add_argument("--age-seconds", type=float, default=CFG.age_seconds)
    p.add_argument("--guess-seconds", type=float, default=CFG.guess_seconds)
    p.add_argument("--feedback-seconds", type=float, default=CFG.feedback_seconds)

    p.add_argument("--no-auto", action="store_true", help="ask the person instead of classifying")
    p.add_argument("--backend", choices=["vision", "roboflow"], default=CFG.backend)
    p.add_argument("--vision-model", choices=list(VisionClassifier.MODELS), default=CFG.vision_model)
    p.add_argument("--vision-px", type=int, default=CFG.vision_image_px)
    p.add_argument("--roboflow-model", default=CFG.roboflow_model)
    p.add_argument("--roboflow-key-file", default=CFG.roboflow_key_file)
    p.add_argument("--fallbacks", help="more roboflow models, comma separated")
    p.add_argument("--conf", type=float, default=CFG.cloud_min_confidence)
    p.add_argument("--recycle-conf", type=float, default=CFG.recycle_min_confidence)
    p.add_argument("--unsure", choices=["landfill", "ask"], default=CFG.unsure_policy)
    p.add_argument("--cloud-timeout", type=float, default=CFG.cloud_timeout)
    p.add_argument("--no-agreement", action="store_true")
    p.add_argument("--no-ensemble", action="store_true")
    p.add_argument("--no-crop", action="store_true")

    p.add_argument("--no-dataset", action="store_true")
    p.add_argument("--dataset-dir", default=CFG.dataset_dir)
    p.add_argument("--dataset-max", type=int, default=CFG.dataset_max_images)
    p.add_argument("--no-monitor", action="store_true")
    p.add_argument("--monitor-port", type=int, default=CFG.monitor_port)

    p.add_argument("--self-test", action="store_true")
    p.add_argument("--preflight", action="store_true", help="check that everything is set up")
    p.add_argument("--doctor", action="store_true")
    p.add_argument("--install-service", action="store_true", help="start on boot")
    p.add_argument("--review", action="store_true", help="stats from the sort log")
    p.add_argument("--test-motor", action="store_true")
    p.add_argument("--test-home", action="store_true")
    p.add_argument("--test-cloud", action="store_true")
    p.add_argument("--phone-test", action="store_true", help="try the classifier from a phone")
    p.add_argument("--probe-model", action="store_true")
    p.add_argument("--tune-presence", action="store_true")
    p.add_argument("--snapshot", action="store_true")
    p.add_argument("--autofocus", action="store_true")
    p.add_argument("--focus-sweep", action="store_true")
    p.add_argument("--focus-check", action="store_true")
    p.add_argument("--focus-cm", type=float)
    p.add_argument("--fix-autofocus", action="store_true")
    p.add_argument("--ui-demo", action="store_true")
    p.add_argument("--ui-preview", action="store_true")
    p.add_argument("--make-screens", action="store_true")
    return p.parse_args()


def apply_args(args):
    CFG.gpio_chip = args.gpio_chip
    CFG.motor_gpio = args.in1_gpio
    CFG.motor_in2_gpio = args.motor_in2
    CFG.motor_ena_gpio = args.ena_gpio
    CFG.motor_ena_active_low = args.ena_active_low
    CFG.motor_active_low = args.active_low
    CFG.brake_settle_seconds = args.brake_settle
    CFG.motor_direction_seconds = args.sort_seconds
    CFG.motor_max_on_seconds = max(args.sort_seconds + 0.5, args.sort_seconds * 2)
    CFG.dwell_seconds = args.dwell
    CFG.return_home = not args.no_return
    CFG.return_seconds = args.return_seconds
    CFG.home_every = args.home_every
    CFG.home_extra = args.home_extra
    CFG.home_sensor_gpio = args.home_pin
    CFG.home_active_low = not args.home_active_high
    CFG.home_timeout = args.home_timeout

    CFG.zoom = args.zoom
    if args.lens is not None:
        CFG.lens_position = args.lens
        CFG.lens_position_explicit = True
    CFG.lock_exposure = not args.no_lock_exposure
    CFG.detail_burst = args.detail_burst

    try:
        w, h = args.display_size.lower().split("x")
        CFG.display_width = int(w)
        CFG.display_height = int(h)
    except ValueError:
        print(f"bad --display-size {args.display_size}, should look like 1024x600")
    CFG.windowed = args.windowed
    CFG.theme = args.theme
    theme.apply_theme(args.theme)
    CFG.brand = args.brand
    CFG.screens_dir = args.screens
    CFG.idle_seconds = args.idle_seconds
    CFG.transition_seconds = args.transition
    CFG.prompt_timeout = args.prompt_timeout
    CFG.confirm_seconds = args.confirm_seconds
    CFG.hud = args.hud
    CFG.staff_pin = args.pin
    CFG.pin_timeout = args.pin_timeout
    CFG.kiosk = not args.no_kiosk

    CFG.scan_button = args.scan_button
    CFG.presence_threshold = args.presence
    CFG.significant_hold_frames = args.hold_frames
    CFG.trigger_on_any_change = args.any_change
    CFG.any_change_floor = args.any_floor
    CFG.auto_presence = args.auto_presence
    CFG.adaptive_pixel_cutoff = args.sensitive or args.any_change

    CFG.ask_age = not args.no_age
    CFG.ask_guess = not args.no_guess
    CFG.feedback_enabled = not args.no_feedback
    CFG.age_seconds = args.age_seconds
    CFG.guess_seconds = args.guess_seconds
    CFG.feedback_seconds = args.feedback_seconds

    CFG.auto_sort = not args.no_auto
    CFG.backend = args.backend
    CFG.vision_model = args.vision_model
    CFG.vision_image_px = args.vision_px
    CFG.roboflow_key_file = args.roboflow_key_file
    CFG.cloud_min_confidence = args.conf
    CFG.recycle_min_confidence = args.recycle_conf
    CFG.unsure_policy = args.unsure
    CFG.cloud_timeout = args.cloud_timeout
    CFG.require_agreement = not args.no_agreement
    CFG.ensemble = not args.no_ensemble
    CFG.crop_to_item = not args.no_crop

    CFG.save_dataset = not args.no_dataset
    CFG.dataset_dir = args.dataset_dir
    CFG.dataset_max_images = args.dataset_max
    CFG.monitor = not args.no_monitor
    CFG.monitor_port = args.monitor_port

    CFG.roboflow_model = args.roboflow_model
    if args.roboflow_model != CloudClassifier.saved_model():
        CloudClassifier.save_model(args.roboflow_model)

    fallback_file = SETTINGS_DIR / "fallbacks.txt"
    if args.fallbacks is None:
        CFG.roboflow_fallbacks = first_line(fallback_file)
    else:
        CFG.roboflow_fallbacks = args.fallbacks
        try:
            SETTINGS_DIR.mkdir(parents=True, exist_ok=True)
            fallback_file.write_text(args.fallbacks + "\n")
        except OSError as e:
            print(f"couldn't save the fallbacks: {e}")


def main():
    args = parse_args()
    apply_args(args)

    if args.self_test:
        from selftest import mode_self_test
        return mode_self_test()
    if args.fix_autofocus:
        return mode_fix_autofocus()
    if args.install_service:
        return mode_install_service(CFG)
    if args.review:
        return mode_review(CFG)
    if args.doctor:
        return mode_doctor(CFG)
    if args.probe_model:
        return mode_probe_model(CFG)
    if args.phone_test:
        return mode_phone_test(CFG)
    if args.make_screens:
        return mode_make_screens(CFG)
    if args.ui_demo:
        return mode_ui_demo(CFG)
    if args.ui_preview:
        return mode_ui_preview(CFG)

    warn_about_other_instances()
    if args.preflight:
        return mode_preflight(CFG)
    if args.test_motor:
        return mode_test_motor(CFG)
    if args.test_home:
        return mode_test_home(CFG)
    if args.test_cloud:
        return mode_test_cloud(CFG)
    if args.tune_presence:
        return mode_tune_presence(CFG)
    if args.snapshot:
        return mode_snapshot(CFG)
    if args.autofocus:
        return mode_autofocus(CFG)
    if args.focus_check:
        return mode_focus_check(CFG)
    if args.focus_sweep:
        return mode_focus_sweep(CFG)
    if args.focus_cm is not None:
        return mode_focus_cm(CFG, args.focus_cm)
    if args.once:
        return mode_run(CFG, args.headless)
    return mode_supervise(CFG, args.headless)


if __name__ == "__main__":
    sys.exit(main())
