import os
import subprocess
import sys
from pathlib import Path

from config import HERE

SERVICE_NAME = "ecorvm"
SCRIPT_NAMES = ["ecorvm.py", "autocollect.py", "ecocollect.py", "autorvm.py", "rvm.py"]

UNIT = """[Unit]
Description=BRAND reverse vending machine
After=graphical.target
Wants=graphical.target

[Service]
Type=simple
User=USERNAME
WorkingDirectory=FOLDER
Environment=DISPLAY=:0
Environment=XAUTHORITY=/home/USERNAME/.Xauthority
ExecStart=/usr/bin/python3 SCRIPT
Restart=on-failure
RestartSec=5
KillSignal=SIGTERM
TimeoutStopSec=15

[Install]
WantedBy=graphical.target
"""


def service_unit_text(cfg, script, user):
    text = UNIT.replace("BRAND", cfg.brand)
    text = text.replace("USERNAME", user)
    text = text.replace("FOLDER", str(script.parent))
    text = text.replace("SCRIPT", str(script))
    return text


def service_file():
    for name in [SERVICE_NAME, "autocollect"]:
        path = Path("/etc/systemd/system") / (name + ".service")
        if path.exists():
            return path
    return None


def mode_install_service(cfg):
    script = HERE / "ecorvm.py"
    user = os.environ.get("SUDO_USER") or os.environ.get("USER") or "pi"

    if os.geteuid() != 0:
        print("this needs root, run:")
        print(f"    sudo python3 {script} --install-service")
        return 1

    target = Path("/etc/systemd/system") / (SERVICE_NAME + ".service")
    try:
        target.write_text(service_unit_text(cfg, script, user))
    except OSError as e:
        print(f"couldn't write {target}: {e}", file=sys.stderr)
        return 1
    print(f"wrote {target}")

    for args in [["daemon-reload"], ["enable", SERVICE_NAME], ["restart", SERVICE_NAME]]:
        result = subprocess.run(["systemctl"] + args, capture_output=True, text=True)
        if result.returncode != 0:
            print(f"systemctl {args[0]} failed: {result.stderr.strip()}", file=sys.stderr)
            return 1
    print("it will start on boot now")
    print(f"    logs: journalctl -u {SERVICE_NAME} -f")
    print(f"    stop: sudo systemctl stop {SERVICE_NAME}")
    return 0


def other_instances():
    found = []
    for entry in Path("/proc").glob("[0-9]*"):
        pid = int(entry.name)
        if pid == os.getpid():
            continue
        try:
            args = (entry / "cmdline").read_bytes().decode("utf-8", "replace").split("\0")
        except OSError:
            continue
        if "python" not in Path(args[0]).name:
            continue
        for a in args[1:]:
            if Path(a).name in SCRIPT_NAMES:
                found.append((pid, " ".join(args).strip()))
                break
    return found


def warn_about_other_instances():
    others = other_instances()
    if len(others) == 0:
        return
    print("WARNING: another copy is already running and has the camera", file=sys.stderr)
    for pid, cmd in others:
        print(f"    {pid}: {cmd}", file=sys.stderr)
    print(f"stop it with: sudo systemctl stop {SERVICE_NAME}  (or kill the pid)", file=sys.stderr)


def shut_down_host():
    commands = [
        ["sudo", "-n", "shutdown", "-h", "now"],
        ["shutdown", "-h", "now"],
        ["sudo", "-n", "systemctl", "poweroff"],
    ]
    for c in commands:
        try:
            if subprocess.run(c, capture_output=True, timeout=10).returncode == 0:
                return True
        except (OSError, subprocess.SubprocessError):
            pass
    print("[main] couldn't shut down, this user needs passwordless sudo for shutdown", file=sys.stderr)
    return False
