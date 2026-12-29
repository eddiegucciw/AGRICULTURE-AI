# AGRICULTURE AI

Hybrid Agricultural Intelligence Platform.

## Technology

- Python
- FastAPI
- Google Gemini
- Pydantic
- HTTPX

## Initial market

Kenya, with international expansion support.

## Installation

From the backed directory:

```bash
python -m venv .venv

Activate the environment and install:

pip install -r requirements.txt

Create a private ".env" file using ".env.example"
as the template.

Configure:

- LLM_PROVIDER
- LLM_API_KEY
- LLM_BASE_URL
- LLM_MODEL

Never commit ".env" to GitHub.

Start API

uvicorn app.main:app --reload --host 0.0.0.0 --port 8000

Endpoints

GET /

GET /health

POST /v1/chat

Interactive API documentation:

/docs

Chat example

{
  "message": "How should I plan tomato production?",
  "countryCode": "KE",
  "locale": "en-KE",
  "currency": "KES"
}

Security

- Keep provider API keys server-side.
- Never expose secrets in Android source code.
- Configure authentication and rate limiting before
  public production deployment.
- Restrict CORS to approved application origins.
- Do not log API keys or sensitive user information.

Intelligence roadmap

1. Gemini conversational reasoning.
2. Structured agricultural knowledge.
3. Farm profiles and historical records.
4. Weather intelligence.
5. Market intelligence.
6. Crop image analysis.
7. Multilingual agricultural assistance.
8. International agricultural knowledge expansion.
