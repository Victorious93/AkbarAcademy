"""Smoke-test preference persistence without playing or distributing any audio."""
import hashlib
from pathlib import Path
import re
import sys
import time
import zipfile
import xml.etree.ElementTree as ET
import subprocess

# This file is invoked as a command, alongside android-smoke.py.
PACKAGE = "com.victorious.akbaracademy"
HEADER = "Adhan alerts"
CHOICE = "Fajr: Phone notification sound"
SAVED = "Fajr: Fixture voice 5"


def adb(*args):
    return subprocess.check_output(["adb", "-e", *args], text=True, timeout=25)


def fixtures(directory):
    asset = Path(directory)
    asset.mkdir(parents=True, exist_ok=False)
    rows = []
    for number in range(1, 6):
        # Deliberately not audio. The smoke test never taps a preview button.
        content = f"Test-only adhan preference fixture {number}\n".encode()
        key = f"fixture_{number}"
        (asset / f"{key}.ogg").write_bytes(content)
        digest = hashlib.sha256(content).hexdigest()
        kind = "FAJR" if number == 5 else "STANDARD"
        rows.append(f"{key}\tFixture voice {number}\tSynthetic fixture\tCC0-1.0\t{digest}\t{kind}")
    (asset / "catalog.tsv").write_text("\n".join(rows) + "\n", encoding="utf-8")


def labels():
    adb("shell", "uiautomator", "dump", "/sdcard/adhan-preference-smoke.xml")
    root = ET.fromstring(adb("shell", "cat", "/sdcard/adhan-preference-smoke.xml"))
    result = {}
    for node in root.iter("node"):
        if node.get("package") != PACKAGE:
            continue
        match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
        if not match:
            continue
        x1, y1, x2, y2 = map(int, match.groups())
        if x1 >= x2 or y1 >= y2:
            continue
        for key in ("text", "content-desc"):
            if node.get(key):
                result[node.get(key)] = (str((x1 + x2) // 2), str((y1 + y2) // 2))
    return result


def locate(label, *, scroll=False):
    seen = {}
    if scroll:
        width, height = map(int, re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size"))[-1])
    for attempt in range(18 if scroll else 8):
        try:
            visible = labels()
        except (ET.ParseError, subprocess.CalledProcessError, subprocess.TimeoutExpired):
            time.sleep(0.6)
            continue
        seen.update(visible)
        if label in visible:
            return visible[label]
        if scroll:
            # Starting at the top, find the editor. Search backwards if the
            # selection moved layout above the current scroll position.
            y1, y2 = int(height * 0.72), int(height * 0.28)
            if attempt >= 10:
                y1, y2 = y2, y1
            x = str(int(width * 0.55))
            adb("shell", "input", "swipe", x, str(y1), x, str(y2), "430")
        else:
            time.sleep(0.6)
    raise AssertionError(f"Missing {label!r}; app labels: {sorted(seen)}")


def tap(label, *, scroll=False):
    adb("shell", "input", "tap", *locate(label, scroll=scroll))


def open_settings():
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    tap("Settings")
    locate(HEADER, scroll=True)


def smoke(apk, clean):
    with zipfile.ZipFile(clean) as archive:
        if any(re.fullmatch(r"assets/adhan/fixture_[1-5]\.ogg", name) for name in archive.namelist()):
            raise AssertionError("A synthetic fixture leaked into the clean APK.")
    with zipfile.ZipFile(apk) as archive:
        catalog = archive.read("assets/adhan/catalog.tsv").decode()
        if "Fixture voice 5" not in catalog:
            raise AssertionError("The fixture APK does not contain the synthetic catalog.")
    adb("install", "-r", apk)
    adb("shell", "pm", "clear", PACKAGE)
    open_settings()
    tap(CHOICE, scroll=True)
    tap("Save Fixture voice 5 for Fajr", scroll=True)
    locate(SAVED, scroll=True)
    open_settings()
    tap(SAVED, scroll=True)
    tap("Use phone notification sound for Fajr", scroll=True)
    locate(CHOICE, scroll=True)
    open_settings()
    locate(CHOICE, scroll=True)
    print("Verified Fajr preference save, process restart, and persistent reset. No audio played.")


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "fixtures":
        fixtures(sys.argv[2])
    elif len(sys.argv) == 4 and sys.argv[1] == "smoke":
        smoke(sys.argv[2], sys.argv[3])
    else:
        raise SystemExit("usage: fixtures <asset-path> | smoke <fixture-apk> <clean-apk>")
