"""Convert the pinned Census Gazetteer ZIP archive to the offline prayer index."""
import csv
import gzip
import hashlib
import io
from pathlib import Path
import re
import struct
import sys
import zipfile
from decimal import Decimal

SOURCE_SHA256 = "51516a4283bab5cd2376eec75609ddc4b363a18297e8adeeaac7b03cf7c84dbe"
ROW_COUNT = 33791

def convert(archive: bytes) -> bytes:
    if hashlib.sha256(archive).hexdigest() != SOURCE_SHA256:
        raise ValueError("Unexpected Census source archive")
    with zipfile.ZipFile(io.BytesIO(archive)) as z:
        text = z.read("2025_Gaz_zcta_national.txt").decode("ascii")
    rows = {}
    for row in csv.DictReader(text.splitlines(), delimiter="|"):
        code = row["GEOID"]
        lat, lon = Decimal(row["INTPTLAT"]), Decimal(row["INTPTLONG"])
        if not re.fullmatch(r"[0-9]{5}", code) or code in rows or not (-90 <= lat <= 90 and -180 <= lon <= 180):
            raise ValueError(f"Invalid row: {code}")
        rows[code] = (round(lat * 1_000_000), round(lon * 1_000_000))
    if len(rows) != ROW_COUNT:
        raise ValueError("Unexpected ZIP area count")
    raw = struct.pack(">i", ROW_COUNT) + b"".join(
        struct.pack(">iii", int(code), *rows[code]) for code in sorted(rows)
    )
    return gzip.compress(raw, mtime=0)

if __name__ == "__main__":
    Path(sys.argv[2]).write_bytes(convert(Path(sys.argv[1]).read_bytes()))
