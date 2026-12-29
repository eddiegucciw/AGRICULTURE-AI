# AGRICULTURE AI — Phase 1

Native Android foundation for a Kenya-first, internationally extensible agricultural intelligence platform.

## Included
- Kotlin + Jetpack Compose Android application
- Five working destinations: Home, AI, Explore, My Farm, Profile
- Black, neon-green and gold visual system
- Assistant screen connected to a FastAPI service
- FastAPI demo mode when no language-model provider is configured
- International request context: country code, locale and currency

## Requirements
- Android Studio, JDK 17 and Android SDK 35
- Python 3.11+
- Android emulator or physical Android device

## Run Android
1. Open the `android/` folder in Android Studio.
2. Allow Gradle sync.
3. Run the `app` configuration.
4. The default API URL is `http://10.0.2.2:8000/` (Android emulator to host computer).

For a physical phone, change `API_BASE_URL` in `android/app/build.gradle.kts` to your computer's LAN address, such as `http://192.168.1.20:8000/`. Both devices must be on the same network. This is development-only HTTP; use HTTPS in production.

## Run backend
```bash
cd backend
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

The backend starts in demo mode until `LLM_BASE_URL`, `LLM_API_KEY` and `LLM_MODEL` are configured. Keep provider keys on the server, never in Android source code.

## Phase 1 boundaries
This is a runnable foundation, not a finished agricultural product. Firebase authentication, cloud-synced farm records, verified weather/market feeds, image diagnosis models, voice interaction and expert-reviewed knowledge are later milestones. Demo responses are not agronomic prescriptions.

## GitHub
Create an empty repository named `AGRICULTURE-AI`, then upload/push the contents of this folder. Never commit `.env`, API keys, service-account files or signing keys.
