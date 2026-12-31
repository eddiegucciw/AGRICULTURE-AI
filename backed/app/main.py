from pathlib import Path

from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException, Query
import httpx

from app.schemas import (
    ChatRequest,
    ChatResponse,
    ImageAnalysisRequest,
    ImageAnalysisResponse,
)
from app.services.assistant import answer_question
from app.services.image_analysis import analyse_image
from app.services.market import get_market_status
from app.services.weather import get_current_weather

BACKEND_DIR = Path(__file__).resolve().parents[1]
load_dotenv(BACKEND_DIR / ".env")

app = FastAPI(
    title="AGRICULTURE AI API",
    version="0.4.0",
    description="Kenya-first agricultural intelligence platform."
)


@app.get("/")
async def root():
    return {
        "service": "AGRICULTURE AI",
        "status": "running",
        "version": "0.4.0",
    }


@app.get("/health")
async def health():
    return {"status": "ok", "service": "AGRICULTURE AI API"}


@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    try:
        return await answer_question(request)
    except httpx.HTTPStatusError as exc:
        raise HTTPException(
            status_code=502,
            detail="The AI provider returned an error. Check backend configuration.",
        ) from exc
    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="Could not connect to the AI provider.",
        ) from exc
    except (KeyError, IndexError, TypeError, ValueError) as exc:
        raise HTTPException(
            status_code=502,
            detail="The AI provider returned an unexpected response.",
        ) from exc


@app.post("/v1/image-analysis", response_model=ImageAnalysisResponse)
async def image_analysis(request: ImageAnalysisRequest):
    try:
        return await analyse_image(request)
    except httpx.HTTPStatusError as exc:
        raise HTTPException(
            status_code=502,
            detail=(
                "The configured AI model could not analyse the image. "
                "Confirm that LLM_MODEL supports image input."
            ),
        ) from exc
    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="Could not connect to the image-analysis service.",
        ) from exc
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc


@app.get("/v1/weather")
async def weather(
    latitude: float = Query(..., ge=-90, le=90),
    longitude: float = Query(..., ge=-180, le=180),
    location: str = Query(default="Selected farm location", max_length=100),
):
    try:
        return await get_current_weather(latitude, longitude, location)
    except httpx.HTTPError as exc:
        raise HTTPException(
            status_code=502,
            detail="The weather provider is temporarily unavailable.",
        ) from exc
    except ValueError as exc:
        raise HTTPException(status_code=502, detail=str(exc)) from exc


@app.get("/v1/markets")
async def markets():
    return get_market_status()
