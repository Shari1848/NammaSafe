
import csv
import io
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import URLError, HTTPError


ROOT = Path(__file__).resolve().parent.parent
OUTPUT_FILE = ROOT / "threat-intelligence" / "url-threats.json"


def main():
    auth_key = os.environ.get("URLHAUS_AUTH_KEY", "").strip()

    if not auth_key:
        print("ERROR: URLHAUS_AUTH_KEY is not configured.")
        return 1

    # URLhaus requires the Auth-Key in this export URL.
    url = (
        "https://urlhaus-api.abuse.ch/v2/files/exports/"
        + auth_key
        + "/recent.csv"
    )

    request = Request(
        url,
        headers={"User-Agent": "NammaSafe-ThreatIntel/1.0"}
    )

    try:
        with urlopen(request, timeout=90) as response:
            if response.status != 200:
                print("ERROR: URLhaus download failed.")
                return 1

            csv_text = response.read().decode("utf-8-sig")

    except (HTTPError, URLError, TimeoutError, OSError):
        # Do not print the exception: it could contain the secret URL.
        print("ERROR: Could not download the URLhaus feed.")
        return 1

    lines = csv_text.splitlines()

    if not lines:
        print("ERROR: URLhaus returned an empty response.")
        return 1

    # URLhaus CSV begins with a comment marker before its header.
    lines[0] = lines[0].lstrip("# ").strip()

    try:
        reader = csv.DictReader(io.StringIO("\n".join(lines)))

        required = {"id", "url", "url_status", "threat"}
        if not reader.fieldnames or not required.issubset(reader.fieldnames):
            print("ERROR: Unexpected URLhaus CSV format.")
            return 1

        indicators = {}
        for row in reader:
            if row.get("url_status", "").strip().lower() != "online":
                continue

            indicator_url = row.get("url", "").strip()
            if not indicator_url.startswith(("http://", "https://")):
                continue

            indicators[indicator_url] = {
                "id": row.get("id", "").strip(),
                "url": indicator_url,
                "threat": row.get("threat", "").strip(),
                "tags": [
                    tag.strip()
                    for tag in row.get("tags", "").split(",")
                    if tag.strip() and tag.strip().lower() != "none"
                ],
                "date_added": row.get("dateadded", "").strip(),
                "status": "online"
            }

    except (csv.Error, UnicodeError, AttributeError):
        print("ERROR: Could not parse the URLhaus CSV.")
        return 1

    if not indicators:
        print("ERROR: No valid online URL indicators were found.")
        return 1

    result = {
        "source": "URLhaus",
        "source_url": "https://urlhaus.abuse.ch/",
        "last_updated": datetime.now(timezone.utc).isoformat(),
        "description": (
            "Known malware-distribution URLs from URLhaus. "
            "This feed does not represent all phishing or scam websites."
        ),
        "count": len(indicators),
        "indicators": sorted(
            indicators.values(),
            key=lambda item: item["url"]
        )
    }

    OUTPUT_FILE.parent.mkdir(parents=True, exist_ok=True)

    temporary_file = OUTPUT_FILE.with_suffix(".json.tmp")
    temporary_file.write_text(
        json.dumps(result, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8"
    )
    temporary_file.replace(OUTPUT_FILE)

    print(f"Successfully updated URLhaus indicators: {len(indicators)}")
    print(f"Output: {OUTPUT_FILE.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
