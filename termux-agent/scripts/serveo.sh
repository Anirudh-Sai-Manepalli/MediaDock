#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="$HOME/music-server"
PID="$BASE/serveo.pid"
case "${1:-}" in
 start)
   if [ -f "$PID" ] && kill -0 "$(cat "$PID")" 2>/dev/null; then echo "Already running"; exit 0; fi
   mkdir -p "$HOME/.ssh"
   [ -f "$HOME/.ssh/id_ed25519" ] || { echo "SSH key missing"; exit 1; }
   nohup ssh -N -p 443 -i "$HOME/.ssh/id_ed25519" \
     -o IdentitiesOnly=yes -o ExitOnForwardFailure=yes \
     -o ServerAliveInterval=30 -o ServerAliveCountMax=3 \
     -R "anirudh-media:80:127.0.0.1:4533" serveo.net \
     >> "$BASE/logs/serveo.log" 2>&1 &
   echo $! > "$PID"; echo "Serveo tunnel start requested"
   ;;
 stop)
   if [ -f "$PID" ]; then kill "$(cat "$PID")" 2>/dev/null || true; rm -f "$PID"; fi
   ;;
 restart) "$0" stop; sleep 2; "$0" start ;;
 *) echo "Usage: $0 {start|stop|restart}"; exit 2 ;;
esac
