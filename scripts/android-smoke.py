"""Exercise the offline screens on the disposable Android CI emulator."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
import zipfile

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
    with zipfile.ZipFile(apk) as archive:
        with archive.open("assets/location/us-zcta-2025.zcta") as asset:
            if asset.read(2) != b"\x1f\x8b":
                raise AssertionError("The APK ZIP index is missing its gzip header.")
    adb("install", apk)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    find("Akbar Academy")
    adb("shell", "input", "tap", *find("Settings"))
    adb("shell", "input", "tap", *find("Enter U.S. ZIP code"))
    adb("shell", "input", "tap", *find("5-digit U.S. ZIP code"))
    adb("shell", "input", "text", "02108")
    find("ZIP 02108 area found. This uses an approximate point, not your address.")
    adb("shell", "input", "keyevent", "4")  # Dismiss only the numeric keyboard.
    # Synthetic I/O failure: keep settings readable while preventing DataStore's
    # atomic write from creating a temp file. Only the disposable emulator is used.
    adb("shell", "run-as", PACKAGE, "mkdir", "-p", "files/datastore")
    adb("shell", "run-as", PACKAGE, "chmod", "500", "files/datastore")
    try:
        adb("shell", "input", "tap", *find("Use this ZIP"))
        find("Could not save this ZIP. Your previous location was not changed.")
        find("ZIP 02108 area found. This uses an approximate point, not your address.")
    except AssertionError:
        print(adb("logcat", "-d", "-s", "AndroidRuntime:E"), flush=True)
        raise
    finally:
        adb("shell", "run-as", PACKAGE, "chmod", "700", "files/datastore")
    adb("shell", "input", "tap", *find("Use this ZIP"))
    find("U.S. ZIP 02108")
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    find("Akbar Academy")
    adb("shell", "input", "tap", *find("Settings"))
    find("U.S. ZIP 02108")
    print("Verified ZIP save failure, successful retry, and persistence after restart.")
    adb("shell", "input", "tap", *find("Learn"))
    adb("shell", "input", "tap", *find("Open prayer guide"))
    find("‹ Back to Learn")
    find("Browse topics")
    print("Verified Today → Learn → Maliki prayer study outline.")


if __name__ == "__main__":
    main(sys.argv[1])
