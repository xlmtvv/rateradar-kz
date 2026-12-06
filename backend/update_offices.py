"""
RateRadar backend.

Downloads exchange offices and their buy/sell rates from kurs.kz
and saves them as one JSON file: public/api/v1/offices.json

backend/publish.sh runs this script and publishes the file to the "data" branch,
so the Android app can read it with Retrofit:
https://raw.githubusercontent.com/xlmtvv/rateradar-kz/data/api/v1/offices.json

Run locally:  python3 backend/update_offices.py
"""

import json
import re
import time
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

CITIES = ["almaty", "astana", "shymkent", "pavlodar"]
CURRENCIES = ["USD", "EUR", "RUB", "CNY", "GBP", "KGS"]
DAYS = ["mon", "tue", "wed", "thu", "fri", "sat", "sun"]
OUTPUT_FILE = Path("public/api/v1/offices.json")
USER_AGENT = (
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0 Safari/537.36"
)


def download_page(city: str) -> str:
    request = urllib.request.Request(
        f"https://kurs.kz/site/index?city={city}",
        headers={"User-Agent": USER_AGENT, "Accept-Language": "ru-RU,ru;q=0.9"},
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read().decode("utf-8")


def read_offices(html: str) -> list[dict]:
    """kurs.kz keeps all offices of the page in a JavaScript variable `var punkts = [...]`."""
    match = re.search(r"var\s+punkts\s*=\s*(\[.*?\])\s*;", html, re.DOTALL)
    if match is None:
        return []
    without_trailing_commas = re.sub(r",\s*([}\]])", r"\1", match.group(1))
    return json.loads(without_trailing_commas)


def to_time(value: str) -> str:
    """kurs.kz writes times as 9:00, 9.00 or 9,00. The app shows them as 09:00."""
    match = re.fullmatch(r"(\d{1,2})\D(\d{2})", value.strip())
    if match is None:
        return value.strip()
    return f"{int(match.group(1)):02d}:{match.group(2)}"


def working_hours(modes: dict | None) -> str | None:
    if not modes:
        return None
    if modes.get("nonstop"):
        return "Круглосуточно"

    schedule = {}
    for day in DAYS:
        times = modes.get(day) or []
        if len(times) >= 2 and times[0] and times[1]:
            schedule[day] = f"{to_time(times[0])}–{to_time(times[1])}"
    if not schedule:
        return None

    weekdays = {schedule.get(day) for day in DAYS[:5]}
    weekend = {schedule.get(day) for day in DAYS[5:]}
    if len(schedule) == 7 and len(set(schedule.values())) == 1:
        return f"Ежедневно {schedule['mon']}"
    if len(weekdays) == 1 and None not in weekdays:
        weekday_hours = f"Пн–Пт {schedule['mon']}"
        if weekend == {None}:
            return f"{weekday_hours}, Сб–Вс выходной"
        if len(weekend) == 1:
            return f"{weekday_hours}, Сб–Вс {schedule['sat']}"
        return weekday_hours
    return next(iter(schedule.values()))


def to_office(raw: dict, city: str) -> dict | None:
    rates = []
    for currency in CURRENCIES:
        values = (raw.get("data") or {}).get(currency) or []
        if len(values) >= 2 and values[0] and values[1]:
            rates.append({"currency": currency, "buy": float(values[0]), "sell": float(values[1])})

    if not rates or raw.get("lat") is None or raw.get("lng") is None:
        return None

    phones = [phone for phone in (raw.get("phones") or []) if phone]
    return {
        "id": str(raw["id"]),
        "city": city,
        "name": raw.get("name", "").strip(),
        "address": raw.get("address", "").strip(),
        "phone": phones[0] if phones else None,
        "working_hours": working_hours(raw.get("workmodes")),
        "latitude": float(raw["lat"]),
        "longitude": float(raw["lng"]),
        "updated_at": int(raw.get("date") or 0),
        "rates": rates,
    }


def main() -> None:
    offices = {}
    for city in CITIES:
        page = download_page(city)
        for raw in read_offices(page):
            office = to_office(raw, city)
            if office is not None:
                offices[office["id"]] = office
        print(f"{city}: {sum(1 for o in offices.values() if o['city'] == city)} offices")
        time.sleep(2)  # be polite to kurs.kz

    if not offices:
        raise SystemExit("No offices were downloaded, keeping the previous file")

    OUTPUT_FILE.parent.mkdir(parents=True, exist_ok=True)
    result = {
        "generated_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "offices": list(offices.values()),
    }
    OUTPUT_FILE.write_text(json.dumps(result, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"Saved {len(offices)} offices to {OUTPUT_FILE}")


if __name__ == "__main__":
    main()
