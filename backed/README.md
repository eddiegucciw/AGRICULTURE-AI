
# AGRICULTURE AI API

FastAPI backend for AGRICULTURE AI.

## Deployment

Deploy using the root-level render.yaml Blueprint.

Configure LLM_API_KEY as a private environment variable
in Render. Never commit your real API key.

## Local installation

Create a virtual environment:

    python -m venv .venv

Install dependencies:

    pip install -r requirements.txt

Create a private .env file using .env.example.

Start the API:

    uvicorn app.main:app --reload --host 0.0.0.0 --port 8000

## Environment variables

- LLM_PROVIDER=gemini
- LLM_API_KEY=your_private_key
- LLM_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai
- LLM_MODEL=gemini-2.5-flash

## Endpoints

- GET /
- GET /health
- POST /v1/chat

API documentation: /docs

## Security

- Keep API keys server-side.
- Never expose secrets in Android source code.
- Add authentication and rate limiting before public production use.
- Verify important agricultural recommendations against current local guidance.
