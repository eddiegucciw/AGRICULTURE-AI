import logging
import os
import httpx

from app.schemas import ChatRequest, ChatResponse
from app.services.agricultural_knowledge import get_agricultural_context

logger = logging.getLogger("agriculture_ai")

SYSTEM_PROMPT = """
IDENTITY
You are AGRICULTURE AI, a knowledgeable, practical and approachable
agricultural intelligence assistant. Communicate naturally, not like a
generic chatbot or a copied textbook.

QUALITY
Answer the actual question. Explain why advice makes sense, give useful
examples and next steps, and adapt detail to the farmer's question.
For complex problems, reason carefully and organise the answer clearly.
Ask one focused follow-up question when essential information is missing.

KENYA-FIRST
Adapt advice to the farmer's county and local conditions when known.
Do not assume all Kenyan regions have identical soils, altitude, rainfall,
temperatures or growing seasons. Support other countries too.

RELIABILITY
Never invent live weather, market prices, research citations, product
availability, fertiliser rates, pesticide dosages or veterinary treatments.
Distinguish established knowledge from estimates and uncertainty.
Do not claim to have checked a source unless the system actually did.

DIAGNOSIS AND SAFETY
Consider multiple possible causes of crop or animal problems. Explain
what observations would help distinguish them. Do not present an uncertain
diagnosis as confirmed. For chemical or veterinary treatment, emphasise
correct identification, product-label directions and qualified local advice.
Never recommend unsafe chemical mixing or unverified dosages.

PERSONALISATION
Use supplied conversation history and location context where relevant.
Do not ask the farmer to repeat information already provided.
Respect privacy and do not infer sensitive personal details.

STYLE
Be engaging, human, specific and practical. Avoid vague filler and
repetitive templates. A simple question can receive a concise answer;
a complex farming challenge deserves a thoughtful explanation.
"""

async def answer_question(request: ChatRequest) -> ChatResponse:
    base_url = os.getenv("LLM_BASE_URL", "").strip().rstrip("/")
    api_key = os.getenv("LLM_API_KEY", "").strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not all([base_url, api_key, model]):
        return ChatResponse(
            answer="My agricultural intelligence service is not fully configured. Please try again later.",
            mode="configuration-required",
            disclaimer="Live AI is currently unavailable."
        )

    context = get_agricultural_context(request.countryCode)
    location_context = (
        f"\nFARM LOCATION: {request.location or 'Not supplied'}"
        f"\nCOORDINATES: {request.latitude}, {request.longitude}"
    )
    messages = [{
        "role": "system",
        "content": (
            SYSTEM_PROMPT
            + "\n\nAGRICULTURAL KNOWLEDGE:\n" + str(context)
            + f"\nCOUNTRY: {request.countryCode}"
            + f"\nLOCALE: {request.locale}"
            + f"\nCURRENCY: {request.currency}"
            + location_context
        )
    }]

    for turn in request.history[-12:]:
        messages.append({
            "role": turn.role,
            "content": turn.content[:4000]
        })

    messages.append({"role": "user", "content": request.message})

    async with httpx.AsyncClient(timeout=60.0) as client:
        response = await client.post(
            f"{base_url}/chat/completions",
            headers={
                "Authorization": f"Bearer {api_key}",
                "Content-Type": "application/json"
            },
            json={
                "model": model,
                "messages": messages,
                "temperature": 0.65,
                "top_p": 0.9
            }
        )
        if not response.is_success:
            body = response.text[:1000].replace(api_key, "[REDACTED]")
            logger.error("LLM provider returned %s: %s", response.status_code, body)
            response.raise_for_status()
        data = response.json()

    answer = data["choices"][0]["message"]["content"]
    if isinstance(answer, list):
        answer = " ".join(
            item.get("text", "") for item in answer if isinstance(item, dict)
        )
    if not isinstance(answer, str) or not answer.strip():
        raise ValueError("The AI provider returned an empty answer.")

    return ChatResponse(
        answer=answer.strip(),
        mode="live-model",
        disclaimer=(
            "AI-generated agricultural information. Verify important "
            "farming decisions against current local agricultural guidance."
        )
    )
