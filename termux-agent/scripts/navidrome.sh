#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="$HOME/music-server"
PID="$BASE/navidrome.pid"
BIN="$BASE/navidrome/navidrome"
case "${1:-}" in
 start)
   [ -x "$BIN" ] || { echo "Navidrome binary missing: $BIN"; exit 1; }
   if [ -f "$PID" ] && kill -0 "$(cat "$PID")" 2>/dev/null; then echo "Already running"; exit 0; fi
   nohup "$BIN" --configfile "$BASE/navidrome/navidrome.toml" >> "$BASE/logs/navidrome.log" 2>&1 &
   echo $! > "$PID"; echo "Navidrome start requested"
   ;;
 stop)
   if [ -f "$PID" ]; then kill "$(cat "$PID")" 2>/dev/null || true; rm -f "$PID"; fi
   ;;
 restart) "$0" stop; sleep 2; "$0" start ;;
 *) echo "Usage: $0 {start|stop|restart}"; exit 2 ;;
esac
