from pathlib import Path

from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException
import httpx

from app.schemas import ChatRequest, ChatResponse
from app.services.assistant import answer_question


# Load private backend configuration.
BACKEND_DIR = Path(__file__).resolve().parents[1]
load_dotenv(BACKEND_DIR / ".env")


app = FastAPI(
    title="AGRICULTURE AI API",
    version="0.2.0",
    description=(
        "Hybrid agricultural intelligence platform. "
        "Kenya-first, internationally extensible."
    )
)


@app.get("/")
async def root():
    return {
        "service": "AGRICULTURE AI",
        "status": "running",
        "version": "0.2.0"
    }


@app.get("/health")
async def health():
    return {
        "status": "ok",
        "service": "AGRICULTURE AI API",
        "version": "0.2.0"
    }


@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    try:
        return await answer_question(request)

    except httpx.HTTPStatusError as exc:
        raise HTTPException(
            status_code=502,
            detail=(
                "The AI provider returned an error. "
                "Check the backend provider configuration."
            )
        ) from exc

    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="Could not connect to the AI provider."
        ) from exc

    except (KeyError, IndexError, TypeError, ValueError) as exc:
        raise HTTPException(
            status_code=502,
            detail="Unexpected AI provider response."
        ) from exc
