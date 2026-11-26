#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
echo "Navidrome:"
curl -fsSI --max-time 3 http://127.0.0.1:4533 || true
echo
echo "Processes:"
pgrep -af 'navidrome|rclone|serveo' || true
echo
echo "Storage:"
df -h "$HOME"
