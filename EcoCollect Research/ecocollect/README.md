# EcoCollect

Runs on a Raspberry Pi 5 with an Arducam IMX519, a 7" HDMI touchscreen and an XY-160D motor driver.

    sudo apt install -y python3-picamera2 python3-opencv python3-lgpio python3-numpy python3-pil
    python3 ecorvm.py --preflight
    python3 ecorvm.py

## Wiring

| driver | Pi |
|---|---|
| +5V | physical pin 1 (3.3V, **not** 5V, or the motor won't move) |
| GND | physical pin 6 |
| ENA | GPIO 12 (pin 32) |
| IN1 | GPIO 23 (pin 16) |
| IN2 | GPIO 24 (pin 18) |

12V goes to the screw terminal on the driver. The driver needs at least 0.1s of braking before it reverses.

## Classifier

Photos go to Claude Haiku with the rules in `prompt.txt`. Put the API key in
`~/.config/autocollect/anthropic.key`. `--backend roboflow` uses a Roboflow model instead.

## Useful commands

    python3 ecorvm.py --test-motor
    python3 ecorvm.py --focus-sweep
    python3 ecorvm.py --tune-presence
    python3 ecorvm.py --self-test
    sudo python3 ecorvm.py --install-service

## Screens

Recycling is blue and landfill is grey. If your recycling bin is green, run with `--theme green`.
The font is Barlow, license in `fonts/OFL.txt`.
