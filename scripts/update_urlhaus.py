
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError


ROOT = Path(__file__).resolve().parent.parent
OUTPUT_FILE = ROOT / "threat-intelligence" / "url-threats.json"

API_URL = "https://urlhaus-api.abuse.ch/v1/urls/recent/limit/1000/"


def main():
    auth_key = os.environ.get("URLHAUS_AUTH_KEY", "").strip()

    if not auth_key:
        print("ERROR: URLHAUS_AUTH_KEY is not configured.")
        return 1

    request = Request(
        API_URL,
        headers={
            "Auth-Key": auth_key,
            "User-Agent": "NammaSafe-ThreatIntel/1.0",
            "Accept": "application/json"
        }
    )

    try:
        with urlopen(request, timeout=90) as response:
            if response.status != 200:
                print("ERROR: URLhaus API request failed.")
                return 1

            data = json.loads(response.read().decode("utf-8"))

    except (HTTPError, URLError, TimeoutError, OSError, ValueError):
        print("ERROR: Could not retrieve or parse URLhaus response.")
        return 1

    if not isinstance(data, dict):
        print("ERROR: Unexpected URLhaus response.")
        return 1

    if data.get("query_status") != "ok":
        print("ERROR: URLhaus query status:", data.get("query_status"))
        return 1

    urls = data.get("urls")

    if not isinstance(urls, list):
        print("ERROR: URLhaus response has no valid URL list.")
        return 1

    indicators = {}

    for item in urls:
        if not isinstance(item, dict):
            continue

        if item.get("url_status") != "online":
            continue

        indicator_url = item.get("url", "").strip()

        if not indicator_url.startswith(("http://", "https://")):
            continue

        indicators[indicator_url] = {
            "id": str(item.get("id", "")),
            "url": indicator_url,
            "host": item.get("host", ""),
            "threat": item.get("threat", ""),
            "tags": item.get("tags") or [],
            "date_added": item.get("date_added", ""),
            "status": "online"
        }

    if not indicators:
        print("ERROR: No valid online URL indicators found.")
        return 1

    result = {
        "source": "URLhaus",
        "source_url": "https://urlhaus.abuse.ch/",
        "last_updated": datetime.now(timezone.utc).isoformat(),
        "coverage": "Recent additions from the past 3 days, maximum 1000 records",
        "description": (
            "Known malware-distribution URLs from URLhaus. "
            "This is not a general phishing or scam website database."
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

    print(f"Successfully retrieved {len(indicators)} online indicators.")
    print("URLhaus JSON database updated successfully.")

    return 0


if __name__ == "__main__":
    sys.exit(main())
