"""
RateRadar backend server.

Every 10 minutes it downloads fresh rates from kurs.kz (update_offices.py) and keeps
the last good result in memory and in a cache file. The Android app reads it with Retrofit:

    GET /api/v1/offices   all offices with their buy and sell rates (JSON)
    GET /health           when the rates were downloaded and how many offices there are

Run locally:  python3 backend/server.py   then open http://127.0.0.1:4200/api/v1/offices
On the server it runs as the systemd service "rateradar" behind nginx (see backend/deploy/).
"""

import json
import logging
import os
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

from update_offices import download_offices

PORT = int(os.environ.get("RATERADAR_PORT", "4200"))
CACHE_FILE = Path(os.environ.get("RATERADAR_CACHE", "offices-cache.json"))
REFRESH_SECONDS = 10 * 60

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")

# The last good answer. Requests read it while the refresh thread replaces it.
latest = {"body": b"", "generated_at": None, "offices": 0}
latest_lock = threading.Lock()


def save(result: dict) -> None:
    body = json.dumps(result, ensure_ascii=False).encode("utf-8")
    with latest_lock:
        latest.update(body=body, generated_at=result["generated_at"], offices=len(result["offices"]))
    temp_file = CACHE_FILE.with_suffix(".tmp")
    temp_file.write_bytes(body)
    temp_file.replace(CACHE_FILE)  # the cache file is never half-written


def load_cache() -> None:
    """After a restart the previous rates are served at once, before the first download ends."""
    if CACHE_FILE.exists():
        save(json.loads(CACHE_FILE.read_text(encoding="utf-8")))
        logging.info("Loaded %s offices from %s", latest["offices"], CACHE_FILE)


def refresh_forever() -> None:
    while True:
        try:
            save(download_offices())
            logging.info("Downloaded %s offices", latest["offices"])
        except Exception:  # kurs.kz is down or changed its page: keep serving the previous rates
            logging.exception("Refresh failed, the previous rates stay")
        time.sleep(REFRESH_SECONDS)


class Handler(BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        path = self.path.split("?")[0]
        with latest_lock:
            body, generated_at, offices = latest["body"], latest["generated_at"], latest["offices"]

        if path == "/api/v1/offices":
            if body:
                self.send(200, body)
            else:
                self.send(503, b'{"error": "The rates are still loading"}')
        elif path == "/health":
            status = {"status": "ok" if body else "loading", "generated_at": generated_at, "offices": offices}
            self.send(200, json.dumps(status).encode("utf-8"))
        else:
            self.send(404, b'{"error": "Not found"}')

    def send(self, code: int, body: bytes) -> None:
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, format: str, *args) -> None:
        pass  # nginx already writes the access log


if __name__ == "__main__":
    load_cache()
    threading.Thread(target=refresh_forever, daemon=True).start()
    logging.info("RateRadar backend on http://127.0.0.1:%s", PORT)
    ThreadingHTTPServer(("127.0.0.1", PORT), Handler).serve_forever()
