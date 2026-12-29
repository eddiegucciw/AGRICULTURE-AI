# AGRICULTURE AI API

Install and run:

```bash
python -m venv .venv
pip install -r requirements.txt
cp .env.example .env
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Endpoints:
- `GET /health`
- `POST /v1/chat`

Example body:
```json
{
  "message": "What information should I collect before planning a tomato crop?",
  "countryCode": "KE",
  "locale": "en-KE",
  "currency": "KES"
}
```

The API uses demo mode unless all three provider environment variables are set. Use a trusted OpenAI-compatible provider and keep the key server-side. Before public deployment, restrict CORS, add authentication, rate limiting, privacy-aware logging and abuse protection.
