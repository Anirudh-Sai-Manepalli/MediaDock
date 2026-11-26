# MediaDock 0.1.0

MediaDock is a native Android dashboard plus a local Termux management agent for a self-hosted Navidrome server.

## Architecture

- Android app: Kotlin, Jetpack Compose, OkHttp.
- Termux agent: Python standard-library HTTP server.
- Local management endpoint: `127.0.0.1:8765`.
- Navidrome: `127.0.0.1:4533`.
- Remote administration: planned through Tailscale; do not expose port 8765 through Serveo.
- Public music access: separate Serveo tunnel to Navidrome only.

## Important MVP limitations

1. The agent binds to localhost only. Remote administration is not enabled in this starter.
2. The MEGA script is intentionally a safe placeholder. Android/Termux FUSE support varies; test before relying on `rclone mount`. An rclone copy/sync workflow is the fallback.
3. The Serveo script contains the hostname previously discussed. Confirm the current Serveo reverse-forward syntax and hostname before enabling it.
4. The app currently has basic dashboard, service controls, logs and connection settings. Settings are not yet persisted securely; do not distribute this build with a real token.
5. No high-availability failover is implemented. Secondary server support is reserved for a later release.

## Termux setup

Copy `termux-agent/` to the phone, then in Termux:

```bash
pkg update && pkg upgrade
bash install.sh
```

If the folder was copied elsewhere, run the installer from that folder. It creates `~/music-server/agent.token`. Keep this token secret.

Start the agent:

```bash
python ~/music-server/agent.py
```

The Android app's default endpoint is `http://127.0.0.1:8765`. Replace `CHANGE_ME` in Settings with the token printed by the installer.

## Navidrome files

Place the Navidrome executable at:

`~/music-server/navidrome/navidrome`

Create `~/music-server/navidrome/navidrome.toml` with at minimum:

```toml
MusicFolder = "/data/data/com.termux/files/home/music-server/music/mega"
DataFolder = "/data/data/com.termux/files/home/music-server/data"
Address = "127.0.0.1"
Port = 4533
```

## Build APK

Open the `android/` directory in Android Studio, allow Gradle sync, then use:

Build > Build Bundle(s) / APK(s) > Build APK(s)

The APK will be under `android/app/build/outputs/apk/debug/`.

## Remote administration design

Install Tailscale on the server phone and controlling phone. Configure the agent to listen on a Tailscale-only interface or put a VPN/firewall-restricted authenticated proxy in front of it. Add HTTPS or VPN transport and persist credentials using Android Keystore before production use.

Never forward the agent port to the public internet. The Serveo tunnel is for Navidrome only.


## Build with GitHub Actions

1. Push this project to a GitHub repository.
2. Open the repository's **Actions** tab.
3. Select **Build MediaDock APK** and choose **Run workflow**, or push a commit to `main`/`master`.
4. Open the completed workflow run.
5. Under **Artifacts**, download `MediaDock-debug-apk`.
6. Extract the ZIP artifact and install `app-debug.apk` on Android.

The workflow builds a debug APK. It is suitable for testing, not a production release.
For release distribution, configure Android signing with GitHub Actions secrets and build a signed release APK.
"# MediaDock" 
