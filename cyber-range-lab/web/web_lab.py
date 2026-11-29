"""Local training application, fixed fixture producer and acknowledged log reader."""
import json
import os
from datetime import datetime, timezone, timedelta
from http.client import HTTPConnection
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
import sqlite3
import sys
import time
from uuid import UUID

LOG = Path("/var/log/training")
STATE = Path("/var/lib/training/receipts.sqlite")
CHANNELS = ("ACCESS", "APPLICATION")
RESOURCES = ("/health", "/catalog", "/training/reports")
APPLICATION = "Training Portal"


def append(channel, key, when, resource, status, origin, source, run=None):
    # These are generated fields. Raw requests, queries and headers never enter storage.
    record = dict(channel=channel, recordKey=key, occurredAt=when.isoformat(), resource=resource,
                  httpMethod="GET", httpStatus=status, origin=origin, sourceAddress=source,
                  application=APPLICATION, runId=run)
    spool = LOG / (channel + "-" + key + ".json")
    if spool.exists():
        return
    temp = spool.with_suffix("." + str(os.getpid()) + ".part")
    temp.write_text(json.dumps(record), encoding="utf-8")
    temp.replace(spool)


def probe_http(host):
    conn = HTTPConnection(host, 8080, timeout=2)
    try:
        conn.request("GET", "/health")
        return conn.getresponse().status == 200
    finally:
        conn.close()


def serve(channel):
    class Handler(BaseHTTPRequestHandler):
        def log_message(self, fmt, *args):
            pass  # Only structured allowlisted fields are logged.

        def do_GET(self):
            if self.path == "/catalog":
                self.send_catalog()
                return
            if self.path != "/health":
                self.send_error(404)
                return
            ok = channel == "APPLICATION" or probe_http("web-application")
            now = datetime.now(timezone.utc)
            # One real service check per minute and channel is retained.
            append(channel, channel + "-" + now.strftime("%Y%m%d%H%M"), now, "/health",
                   200 if ok else 503, "OBSERVED", "127.0.0.1" if self.client_address[0] == "127.0.0.1" else self.client_address[0])
            self.send_response(200 if ok else 503)
            self.end_headers()

        def send_catalog(self):
            try:
                receipt = UUID(self.headers.get("X-Lab-Receipt", ""))
            except ValueError:
                self.send_error(400)
                return
            if channel == "ACCESS":
                status = catalog_request("web-application", receipt) or 503
                append("ACCESS", "catalog-" + str(receipt), datetime.now(timezone.utc),
                       "/catalog", status, "OBSERVED", self.client_address[0])
            else:
                status = 200
            self.send_response(status or 503)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            if status == 200:
                self.wfile.write(b'{"items":["Training guide","Practice checklist"]}')
    HTTPServer(("", 8080), Handler).serve_forever()

def catalog_request(host, receipt):
    conn = HTTPConnection(host, 8080, timeout=3)
    try:
        conn.request("GET", "/catalog", headers={"X-Lab-Receipt": str(receipt)})
        with conn.getresponse() as response:
            return response.status
    except OSError:
        return 0
    finally:
        conn.close()


def generate(run, start):
    rows = [
        ("ACCESS", "/catalog", 200, "192.0.2.18"),
        ("ACCESS", "/training/reports", 403, "192.0.2.25"),
        ("APPLICATION", "/training/reports", 403, "192.0.2.25"),
        ("ACCESS", "/training/reports", 403, "192.0.2.25"),
        ("APPLICATION", "/catalog", 200, "192.0.2.18"),
    ]
    for index, (channel, resource, status, source) in enumerate(rows):
        append(channel, str(run) + "-" + str(index), start - timedelta(seconds=len(rows)-index),
               resource, status, "SYNTHETIC", source, str(run))


def pending():
    with sqlite3.connect(STATE) as db:
        db.execute("CREATE TABLE IF NOT EXISTS received(key TEXT PRIMARY KEY)")
        known = {row[0] for row in db.execute("SELECT key FROM received")}
        records = []
        for path in sorted(LOG.glob("*.json")):
            try:
                row = json.loads(path.read_text(encoding="utf-8"))
                if (row["recordKey"] in known or row["channel"] not in CHANNELS
                        or row["resource"] not in RESOURCES or row["application"] != APPLICATION):
                    continue
                records.append({field: row[field] for field in (
                    "channel", "recordKey", "occurredAt", "resource", "httpMethod", "httpStatus",
                    "origin", "sourceAddress", "application", "runId")})
            except (ValueError, KeyError, OSError, TypeError):
                print("Skipped invalid training log record", file=sys.stderr)
            if len(records) == 100:
                break
        return records


def main(args):
    action = args[0]
    if action in ("server", "application"):
        serve("ACCESS" if action == "server" else "APPLICATION")
    elif action == "idle":
        while True:
            time.sleep(60)
    elif action == "generate":
        generate(UUID(args[1]), datetime.fromisoformat(args[2].replace("Z", "+00:00")))
    elif action == "catalog":
        print(catalog_request("web-server", UUID(args[1])))
    elif action == "probe":
        if args[1] == "target":
            return probe_http("web-server")
        if args[1] in ("server", "application"):
            return probe_http("127.0.0.1")
        if args[1] == "collector":
            return all(next(LOG.glob(channel + "-*.json"), None) for channel in CHANNELS) and os.access(STATE.parent, os.W_OK)
        return args[1] == "generator" and os.access(LOG, os.W_OK)
    elif action == "read":
        print(json.dumps(pending()))
    elif action == "ack":
        with sqlite3.connect(STATE) as db:
            db.executemany("INSERT OR IGNORE INTO received VALUES (?)", [(key,) for key in json.load(sys.stdin)])
    else:
        return False
    return True


if __name__ == "__main__":
    sys.exit(0 if main(sys.argv[1:]) else 1)
