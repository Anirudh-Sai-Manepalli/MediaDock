#!/usr/bin/env python3
"""MediaDock local management agent. Only fixed, allowlisted actions are exposed."""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import json, os, subprocess, time

BASE = Path.home() / "music-server"
TOKEN_FILE = BASE / "agent.token"
LOG_DIR = BASE / "logs"
PORT = 8765

def token():
    return TOKEN_FILE.read_text().strip()

def run_script(service, action):
    allowed = {"navidrome", "mega", "serveo"}
    if service not in allowed or action not in {"start", "stop", "restart"}:
        raise ValueError("Unsupported service/action")
    script = BASE / "scripts" / f"{service}.sh"
    result = subprocess.run(["bash", str(script), action], capture_output=True, text=True, timeout=30)
    if result.returncode:
        raise RuntimeError((result.stderr or result.stdout or "Command failed")[-1500:])
    return result.stdout[-1500:] or f"{service} {action} completed"

def process_state(pattern):
    p = subprocess.run(["pgrep", "-af", pattern], capture_output=True, text=True)
    return "running" if p.returncode == 0 else "stopped"

def status():
    nav = subprocess.run(["curl", "-fsS", "--max-time", "2", "http://127.0.0.1:4533"], capture_output=True)
    return {
        "timestamp": int(time.time()),
        "services": {
            "navidrome": "online" if nav.returncode == 0 else process_state("navidrome"),
            "mega": process_state("rclone mount|rclone copy|rclone sync"),
            "serveo": process_state("ssh.*serveo")
        }
    }

class Handler(BaseHTTPRequestHandler):
    def send_json(self, code, obj):
        data = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(data)

    def authorized(self):
        return self.headers.get("Authorization", "") == "Bearer " + token()

    def do_GET(self):
        if not self.authorized():
            return self.send_json(401, {"error": "Unauthorized"})
        if self.path == "/v1/status":
            return self.send_json(200, status())
        if self.path == "/v1/logs":
            chunks = []
            for f in sorted(LOG_DIR.glob("*.log"))[-5:]:
                chunks.append(f"--- {f.name} ---\n" + f.read_text(errors="replace")[-5000:])
            return self.send_json(200, {"logs": "\n".join(chunks)[-15000:]})
        return self.send_json(404, {"error": "Not found"})

    def do_POST(self):
        if not self.authorized():
            return self.send_json(401, {"error": "Unauthorized"})
        if self.path != "/v1/action":
            return self.send_json(404, {"error": "Not found"})
        try:
            length = min(int(self.headers.get("Content-Length", "0")), 4096)
            body = json.loads(self.rfile.read(length) or b"{}")
            output = run_script(body.get("service", ""), body.get("action", ""))
            return self.send_json(200, {"ok": True, "output": output})
        except Exception as e:
            return self.send_json(400, {"error": str(e)})

    def log_message(self, fmt, *args):
        (LOG_DIR / "agent.log").open("a").write((fmt % args) + "\n")

if __name__ == "__main__":
    BASE.mkdir(parents=True, exist_ok=True); LOG_DIR.mkdir(parents=True, exist_ok=True)
    if not TOKEN_FILE.exists():
        raise SystemExit("Missing agent.token. Run install.sh first.")
    # Bind only to localhost by default. Remote access requires an explicitly
    # configured VPN-only network exposure; do not forward this port through Serveo.
    ThreadingHTTPServer(("127.0.0.1", PORT), Handler).serve_forever()
