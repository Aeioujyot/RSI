from pathlib import Path

RECYCLABLE = "RECYCLABLE"
TRASH = "TRASH"

HERE = Path(__file__).resolve().parent
SETTINGS_DIR = Path.home() / ".config" / "autocollect"


class Config:
    frame_width = 640
    frame_height = 480
    detail_width = 2028
    detail_height = 1520
    detail_burst = 3
    vision_image_px = 1024
    buffer_count = 3
    zoom = 1.0
    lens_position = 5.0
    lens_position_explicit = False
    lock_exposure = True
    ae_warmup_s = 2.0

    gpio_chip = -1
    motor_gpio = 23
    motor_in2_gpio = 24
    motor_ena_gpio = 12
    motor_ena_active_low = False
    motor_active_low = False
    brake_settle_seconds = 0.25
    motor_direction_seconds = 0.25
    motor_max_on_seconds = 1.25
    dwell_seconds = 2.0
    return_home = True
    return_seconds = 0.0
    home_every = 0
    home_extra = 0.35
    home_sensor_gpio = 0
    home_active_low = True
    home_timeout = 2.5
    home_settle = 0.05

    display_width = 1024
    display_height = 600
    windowed = False
    screens_dir = "slides"
    brand = "EcoCollect"
    theme = "blue"
    idle_seconds = 5.0
    prompt_timeout = 30.0
    confirm_seconds = 2.0
    splash_seconds = 1.5
    transition_seconds = 0.22
    scan_seconds = 0.6
    verdict_seconds = 1.6
    hud = False
    frame_seconds = 0.06
    kiosk = True

    admin_hold_seconds = 3.0
    admin_corner_frac = 0.16
    admin_corner_taps = 4
    staff_pin = "2244"
    pin_timeout = 10.0

    scan_button = False
    auto_detect = True
    presence_threshold = 3.0
    retrigger_cooldown = 2.5
    trigger_on_any_change = False
    any_change_floor = 0.05
    adaptive_pixel_cutoff = False
    auto_presence = False
    auto_presence_margin = 3.0
    auto_presence_floor = 0.35
    baseline_frames = 15
    baseline_adapt_rate = 0.03
    significant_hold_frames = 6
    require_stable_frames = 4
    stability_mad_threshold = 4.0
    noise_frames = 40
    stuck_frames = 240

    ask_age = True
    ask_guess = True
    age_seconds = 6.0
    guess_seconds = 7.0
    feedback_enabled = True
    feedback_dir = "feedback"
    feedback_seconds = 6.0

    save_dataset = True
    dataset_dir = "dataset"
    dataset_quality = 88
    dataset_max_images = 20000
    log_csv = "autocollect_events.csv"
    totals_path = "autocollect_totals.json"
    monitor = True
    monitor_port = 8080
    monitor_fps = 2.0

    auto_sort = True
    backend = "vision"
    vision_model = "haiku"
    roboflow_model = "taco_tn_uav_2/1"
    roboflow_fallbacks = ""
    roboflow_key_file = ""
    cloud_min_confidence = 0.40
    recycle_min_confidence = 0.75
    cloud_server_floor = 0.10
    cloud_timeout = 6.0
    require_agreement = True
    ensemble = True
    crop_to_item = True
    crop_padding = 0.25
    unsure_policy = "landfill"


CFG = Config()
