#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="$HOME/music-server"
mkdir -p "$BASE"/{scripts,logs,data,navidrome,music/mega}
pkg install -y python curl procps openssh rclone
if [ ! -f "$BASE/agent.token" ]; then
  python - <<'PY' > "$BASE/agent.token"
import secrets
print(secrets.token_urlsafe(32))
PY
  chmod 600 "$BASE/agent.token"
fi
chmod +x "$BASE"/scripts/*.sh "$BASE/agent.py"
echo "MediaDock agent installed."
echo "Agent token (store privately):"
cat "$BASE/agent.token"
echo "Start locally with: python $BASE/agent.py"
