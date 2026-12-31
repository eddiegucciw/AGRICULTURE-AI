from pathlib import Path

from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException, Query
import httpx

from app.schemas import ChatRequest, ChatResponse
from app.services.assistant import answer_question
from app.services.weather import get_current_weather


BACKEND_DIR = Path(__file__).resolve().parents[1]
load_dotenv(BACKEND_DIR / ".env")


app = FastAPI(
    title="AGRICULTURE AI API",
    version="0.3.0",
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
        "version": "0.3.0"
    }


@app.get("/health")
async def health():
    return {
        "status": "ok",
        "service": "AGRICULTURE AI API",
        "version": "0.3.0"
    }


@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    try:
        return await answer_question(request)

    except httpx.HTTPStatusError as exc:
        raise HTTPException(
            status_code=502,
            detail="The AI provider returned an error. Check backend configuration."
        ) from exc

    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="Could not connect to the AI provider."
        ) from exc

    except (KeyError, IndexError, TypeError, ValueError) as exc:
        raise HTTPException(
            status_code=502,
            detail="The AI provider returned an unexpected response."
        ) from exc


@app.get("/v1/weather")
async def weather(
    latitude: float = Query(..., ge=-90, le=90),
    longitude: float = Query(..., ge=-180, le=180),
    location: str = Query(default="Selected farm location", max_length=100)
):
    try:
        return await get_current_weather(
            latitude=latitude,
            longitude=longitude,
            location=location
        )

    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="The weather provider is temporarily unavailable."
        ) from exc

    except ValueError as exc:
        raise HTTPException(
            status_code=502,
            detail=str(exc)
        ) from exc


@app.get("/v1/markets")
async def markets():
    return {
        "available": False,
        "source": None,
        "message": (
            "Verified live Kenyan agricultural market prices are not "
            "connected yet. Prices will not be displayed until a reliable "
            "market-data provider is configured."
        )
    }
