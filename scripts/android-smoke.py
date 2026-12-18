"""Exercise the offline screens on the disposable Android CI emulator."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PACKAGE = "com.victorious.akbaracademy"


def adb(*args):
    return subprocess.check_output(["adb", "-e", *args], text=True, timeout=25)


def find(label):
    visible = set()
    for _ in range(8):
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/akbar-smoke.xml")
            root = ET.fromstring(adb("shell", "cat", "/sdcard/akbar-smoke.xml"))
        except (ET.ParseError, subprocess.CalledProcessError, subprocess.TimeoutExpired):
            time.sleep(1)
            continue
        for node in root.iter("node"):
            if node.get("package") != PACKAGE:
                continue
            labels = {node.get("text", ""), node.get("content-desc", "")}
            visible.update(value for value in labels if value)
            if label in labels:
                bounds = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
                if bounds:
                    x, y, x2, y2 = map(int, bounds.groups())
                    if x < x2 and y < y2:
                        return (str((x + x2) // 2), str((y + y2) // 2))
        time.sleep(1)
    raise AssertionError(f"Akbar Academy did not render {label!r}; app labels: {sorted(visible)}")


def main(apk):
    adb("install", apk)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    find("Akbar Academy")
    adb("shell", "input", "tap", *find("Learn"))
    adb("shell", "input", "tap", *find("Open prayer guide"))
    find("‹ Back to Learn")
    find("Browse topics")
    print("Verified Today → Learn → Maliki prayer study outline.")


if __name__ == "__main__":
    main(sys.argv[1])
