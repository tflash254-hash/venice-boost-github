# Venice Boost

Hybrid Android (Jetpack Compose + WebView with JS-injected Boost buttons) and FastAPI + Playwright backend for queuing and reposting TikTok videos.

## Repo Layout

- `backend/` — FastAPI API, SQLite queue, hook scoring, ffmpeg preflight gate, UCB1 hour-band scheduler, Playwright uploader, and velocity monitor.
- `android/` — Kotlin + Jetpack Compose Android app (`ai.venice.clone`) with WebView (`; wv` stripped from User-Agent) and native Boost/Dashboard UI.
- `.github/workflows/build.yml` — GitHub Actions workflow that compiles `app-debug.apk` on push/dispatch and uploads it as an artifact.

## Compile APK on GitHub

1. Push this repository to GitHub.
2. Open the **Actions** tab and run **Build Android APK** (or push to `main`).
3. Download the `venice-boost-debug-apk` artifact from the completed workflow run.

## Run Backend Locally

```bash
cd backend
pip install -r requirements.txt
playwright install chromium
uvicorn main:app --host 0.0.0.0 --port 8000
```

Log in to the posting account once (headed):

```bash
mkdir -p sessions
python -c "from playwright.sync_api import sync_playwright as s; \
p=s().start(); b=p.chromium.launch(headless=False); \
c=b.new_context(); pg=c.new_page(); pg.goto('https://tiktok.com/login'); \
input('Press Enter when logged in'); c.storage_state(path='sessions/primary.json'); b.close()"
```

> **Note:** `Api.kt` points to `http://10.0.2.2:8000/` for the Android emulator. Update `baseUrl` in `android/app/src/main/java/ai/venice/clone/net/Api.kt` to your machine's LAN IP when running on a physical device.
