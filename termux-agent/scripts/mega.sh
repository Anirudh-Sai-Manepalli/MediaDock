#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="$HOME/music-server"
PID="$BASE/rclone.pid"
case "${1:-}" in
 start)
   # Android/Termux FUSE mounting is not assumed. Use a copy/sync workflow
   # until mount support is verified on this device.
   echo "MEGA action not configured. Configure rclone remote 'mega:' first."
   echo "For reliable Android playback, consider rclone copy to $BASE/music/mega."
   exit 1
   ;;
 stop)
   if [ -f "$PID" ]; then kill "$(cat "$PID")" 2>/dev/null || true; rm -f "$PID"; fi
   ;;
 restart) "$0" stop; sleep 2; "$0" start ;;
 *) echo "Usage: $0 {start|stop|restart}"; exit 2 ;;
esac
