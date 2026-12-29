import os
import httpx
from app.schemas import ChatRequest, ChatResponse

SYSTEM_PROMPT = (
    "You are AGRICULTURE AI, an evidence-aware agricultural information assistant. "
    "Help with crop production, livestock, poultry, aquaculture, soil, weather, "
    "farm management and agribusiness. Adapt examples to the user's country, locale "
    "and currency. Kenya is the initial market, but do not assume every user is in "
    "Kenya. Ask for missing context when it materially affects the answer. Do not "
    "claim certainty from incomplete evidence or present a text-only disease guess "
    "as a confirmed diagnosis. For serious crop or animal health issues, recommend "
    "assessment by a qualified local professional. Do not invent live weather, "
    "market prices, pesticide labels, legal approvals or research citations. "
    "Explain assumptions and distinguish general education from verified advice."
)

async def answer_question(request: ChatRequest) -> ChatResponse:
    base_url = os.getenv("LLM_BASE_URL", "").strip().rstrip("/")
    api_key = os.getenv("LLM_API_KEY", "").strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not (base_url and api_key and model):
        return ChatResponse(
            answer=(
                "The AGRICULTURE AI service is running in DEMO MODE because no "
                "language-model provider is configured. Your question reached the "
                "backend. Configure LLM_BASE_URL, LLM_API_KEY and LLM_MODEL to "
                "enable live AI answers. Do not use this demo response as a farming prescription."
            ),
            mode="demo",
            disclaimer="Demo mode: this is not a diagnosis or verified agronomic recommendation."
        )

    payload = {
        "model": model,
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": (
                f"Country={request.countryCode}; locale={request.locale}; "
                f"currency={request.currency}. Question: {request.message}"
            )}
        ],
        "temperature": 0.3
    }
    async with httpx.AsyncClient(timeout=45.0) as client:
        response = await client.post(
            f"{base_url}/chat/completions",
            headers={"Authorization": f"Bearer {api_key}"},
            json=payload
        )
        response.raise_for_status()
        data = response.json()

    answer = data["choices"][0]["message"]["content"]
    return ChatResponse(
        answer=answer,
        mode="live-model",
        disclaimer=(
            "AI-generated agricultural information. Verify high-impact decisions "
            "with current local guidance and qualified agricultural professionals."
        )
    )
