from fastapi import FastAPI, HTTPException
import httpx
from app.schemas import ChatRequest, ChatResponse
from app.services.assistant import answer_question

app = FastAPI(
    title="AGRICULTURE AI API",
    version="0.1.0",
    description="Kenya-first, internationally extensible agricultural intelligence API."
)

@app.get("/health")
async def health():
    return {"status": "ok", "service": "AGRICULTURE AI API", "version": "0.1.0"}

@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    try:
        return await answer_question(request)
    except httpx.HTTPStatusError as exc:
        raise HTTPException(status_code=502, detail="Configured AI provider returned an error.") from exc
    except httpx.HTTPError as exc:
        raise HTTPException(status_code=502, detail="Could not reach configured AI provider.") from exc
    except (KeyError, IndexError, TypeError) as exc:
        raise HTTPException(status_code=502, detail="AI provider response format was unexpected.") from exc
