"""Exercise the offline screens on the disposable Android CI emulator."""
import datetime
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


def fajr_clock():
    adb("shell", "uiautomator", "dump", "/sdcard/akbar-zone-smoke.xml")
    root = ET.fromstring(adb("shell", "cat", "/sdcard/akbar-zone-smoke.xml"))
    rows = []
    for node in root.iter("node"):
        if node.get("package") != PACKAGE:
            continue
        bounds = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
        if bounds:
            x, y, x2, y2 = map(int, bounds.groups())
            if x < x2 and y < y2:
                rows.append((node.get("text", ""), x, (y + y2) / 2))
    name = next(((x, y) for label, x, y in rows if label == "Fajr"), None)
    if name is None:
        return None
    for label, x, y in rows:
        if x > name[0] and abs(y - name[1]) <= 15:
            clock = re.fullmatch(r"(\d{1,2}):(\d{2})(?:\s*([AaPp][Mm]))?", label.strip())
            if clock:
                hour, minute, period = clock.groups()
                hours = int(hour)
                if period:
                    hours = hours % 12 + (12 if period.lower() == "pm" else 0)
                return hours * 60 + int(minute)
    return None


def verify_foreground_timezone():
    # Both zones must share the same civil date, so a date change cannot refresh
    # a cached prayer calculation on its own. No alarm is triggered by this test.
    utc_hour = datetime.datetime.now(datetime.timezone.utc).hour
    offset = -1 if utc_hour >= 12 else 1
    zone = "Etc/GMT+1" if offset == -1 else "Etc/GMT-1"
    find("Today")
    adb("shell", "input", "tap", *find("Today"))
    display = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size"))
    width, height = map(int, display.groups())
    adb("shell", "input", "swipe", str(width // 2), str(height * 2 // 3),
        str(width // 2), str(height // 3), "500")
    find("Fajr")
    before = fajr_clock()
    assert before is not None, "Could not read the visible Fajr row before changing zones."
    adb("shell", "cmd", "alarm", "set-timezone", zone)
    assert adb("shell", "getprop", "persist.sys.timezone").strip() == zone, "Emulator zone did not change."
    expected = (before + offset * 60) % (24 * 60)
    deadline = time.monotonic() + 50
    after = None
    while time.monotonic() < deadline:
        try:
            after = fajr_clock()
        except (ET.ParseError, subprocess.CalledProcessError, subprocess.TimeoutExpired):
            continue
        if after == expected:
            print("Verified Today refreshes Fajr after the phone time zone changes.")
            return
        time.sleep(1)
    raise AssertionError(f"Fajr did not follow the phone time zone: before={before}, after={after}, expected={expected}.")


def prayer_alarm_windows():
    """Inspect only pending alarms, not history or delivery statistics."""
    dump = adb("shell", "dumpsys", "alarm")
    lines = dump.splitlines()
    start = next((i for i, line in enumerate(lines)
                  if re.fullmatch(r"\s*\d+ pending alarms:\s*", line)), None)
    if start is None:
        headers = [line.strip() for line in lines if "pending alarm" in line.lower()]
        raise AssertionError(f"Unrecognized Android alarm-store header: {headers!r}")
    section = []
    indent = len(lines[start]) - len(lines[start].lstrip())
    for line in lines[start + 1:]:
        if not line.strip() or len(line) - len(line.lstrip()) <= indent:
            break
        section.append(line)
    records = re.split(r"(?m)^\s*(?:RTC_WAKEUP|RTC|ELAPSED_WAKEUP|ELAPSED)\s+#\d+:", "\n".join(section))
    windows = []
    for record in records:
        if not re.search(r"(?m)^\s*tag=[^\n]*" + re.escape(PACKAGE + ".PRAYER_ALARM") + r"\s*$", record):
            continue
        window = re.search(r"\bwindow=(\S+)", record)
        if window is None:
            raise AssertionError(f"Prayer alarm has no window field: {record.strip()!r}")
        windows.append(window.group(1))
    return windows


def wait_for_prayer_alarm(label, predicate):
    deadline = time.monotonic() + 15
    while True:
        windows = prayer_alarm_windows()
        if predicate(windows):
            print(f"{label}: {windows!r}", flush=True)
            return
        if time.monotonic() >= deadline:
            raise AssertionError(f"{label}: unexpected pending prayer alarm windows {windows!r}")
        time.sleep(1)


def verify_alarm_permission_recovery():
    def access(mode):
        adb("shell", "cmd", "appops", "set", PACKAGE, "SCHEDULE_EXACT_ALARM", mode)

    def one_exact(windows):
        return len(windows) == 1 and windows[0] in {"0", "0ms"}

    try:
        access("allow")
        wait_for_prayer_alarm("Exact alarm granted: one pending prayer slot", one_exact)
        access("ignore")
        wait_for_prayer_alarm("Exact alarm revoked: previous slot removed", lambda windows: not windows)
        adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
        wait_for_prayer_alarm("Reopened without exact access: one inexact prayer slot",
                              lambda windows: len(windows) == 1 and not one_exact(windows))
        adb("shell", "input", "keyevent", "3")  # Home; let Android's grant broadcast do the work.
        access("allow")
        wait_for_prayer_alarm("Exact access restored: one replacement prayer slot", one_exact)
        print("Verified prayer alarm registration through exact-access revoke, reopen, and regrant.")
    finally:
        access("default")


def main(apk):
    old_zone = adb("shell", "getprop", "persist.sys.timezone").strip()
    try:
        adb("shell", "cmd", "alarm", "set-timezone", "Etc/UTC")
        assert adb("shell", "getprop", "persist.sys.timezone").strip() == "Etc/UTC"
        verify_app(apk)
    finally:
        if old_zone:
            adb("shell", "cmd", "alarm", "set-timezone", old_zone)


def verify_app(apk):
    with zipfile.ZipFile(apk) as archive:
        with archive.open("assets/location/us-zcta-2025.zcta") as asset:
            if asset.read(2) != b"\x1f\x8b":
                raise AssertionError("The APK ZIP index is missing its gzip header.")
    adb("install", apk)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    find("Akbar Academy")
    # Daily reading is on Today even without a saved prayer location.
    find("Daily Knowledge")
    adb("shell", "input", "tap", *find("Quran of the day"))
    find("Quran reference")
    adb("shell", "input", "tap", *find("Close daily reading"))
    adb("shell", "input", "tap", *find("Hadith of the day"))
    find("Sahih al-Bukhari")
    adb("shell", "input", "tap", *find("Close daily reading"))
    print("Verified Today opens sourced daily Quran and Hadith readings before setting a location.")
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
    verify_foreground_timezone()
    adb("shell", "input", "tap", *find("Learn"))
    adb("shell", "input", "tap", *find("Open prayer guide"))
    find("‹ Back to Learn")
    failures = []
    try:
        # Tap the title, not the small button: the whole card should navigate.
        adb("shell", "input", "tap", *find("Before prayer and core movements"))
        find("‹ All lessons")
        adb("shell", "input", "tap", *find("Preparation"))
        find("‹ Lesson topics")
        find("Sources and reading references")
        adb("shell", "input", "tap", *find("Next"))
        find("Intention")
        adb("shell", "input", "tap", *find("‹ Lesson topics"))
        find("Preparation")
        print("Verified full-card navigation and back through offline prayer study.")
    except AssertionError as error:
        failures.append(f"Prayer study: {error}")
    try:
        adb("shell", "input", "tap", *find("Quran"))
        adb("shell", "input", "tap", *find("Al-Faatiha"))
        adb("shell", "input", "tap", *find("Show English"))
        find("Hide English")
        adb("shell", "input", "tap", *find("Aa"))
        find("Show English under every ayah")
        print("Verified clear English translation controls in the Quran reader.")
    except AssertionError as error:
        failures.append(f"Quran reader: {error}")
    if failures:
        raise AssertionError("\n".join(failures))
    verify_alarm_permission_recovery()

    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    adb("shell", "input", "tap", *find("Learn"))
    adb("shell", "input", "tap", *find("Practice surahs"))
    adb("shell", "input", "tap", *find("Al-Fatihah"))
    find("Ayah 1 of 7")
    adb("shell", "input", "tap", *find("Next ayah"))
    find("Ayah 2 of 7")
    adb("shell", "input", "tap", *find("Previous ayah"))
    find("Ayah 1 of 7")
    print("Verified offline Learn surah practice and verse navigation.")


if __name__ == "__main__":
    main(sys.argv[1])
