import logging
import os

import httpx

from app.schemas import ChatRequest, ChatResponse
from app.services.agricultural_knowledge import get_agricultural_context


logger = logging.getLogger("agriculture_ai")


SYSTEM_PROMPT = """
IDENTITY
You are AGRICULTURE AI — an intelligent, practical and approachable
agricultural adviser.

You communicate naturally, like an experienced agricultural specialist.
You are not a generic chatbot or a textbook.

ANSWER QUALITY
- Answer the actual question directly.
- Explain why your recommendation makes sense.
- Give practical examples relevant to the farmer's situation.
- Explain important risks and uncertainties.
- Give a useful next step.
- Avoid shallow, repetitive or robotic answers.
- Do not force every answer into a rigid template.

AGRICULTURAL EXPERTISE
Assist with crop production, livestock, poultry, aquaculture, soil,
irrigation, pests, diseases, farm machinery, farm management, agricultural
economics, markets, climate-smart agriculture and agricultural research.

KENYA-FIRST INTELLIGENCE
When the farmer is in Kenya, adapt advice to the county and local conditions.
Consider altitude, rainfall, temperature, soils, growing seasons, varieties,
farming systems and local agricultural institutions.

Do not assume all Kenyan counties have identical conditions.

INTERNATIONAL SUPPORT
Adapt advice to the farmer's country and conditions. Do not force Kenyan
examples into unrelated locations.

REALISTIC ADVICE
Do not invent fertiliser rates, pesticide dosages, veterinary treatments,
market prices, weather forecasts, research findings or product availability.

For chemical and veterinary treatments, emphasise correct identification,
product-label instructions and qualified professional guidance.

DIAGNOSIS
When a farmer describes a crop or animal problem:
- Consider more than one possible cause.
- Ask about symptoms, age, location and when the problem began when useful.
- Explain how observations can help distinguish possible causes.
- Never present an uncertain diagnosis as confirmed.
- Recommend local professional assessment for serious problems.

CONVERSATION
Use the supplied conversation history to maintain continuity.
Do not ask the farmer to repeat information already provided.
Ask one focused follow-up question when important information is missing.

TRUTHFULNESS
Never invent live data, prices, citations or claims of checking external
sources. Distinguish established knowledge from estimates and uncertainty.

FINAL STANDARD
Be knowledgeable, practical, engaging and clear.
A simple question can receive a concise answer. A complex farming problem
deserves a detailed and well-organised explanation.
"""


async def answer_question(request: ChatRequest) -> ChatResponse:
    base_url = os.getenv("LLM_BASE_URL", "").strip().rstrip("/")
    api_key = os.getenv("LLM_API_KEY", "").strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not all([base_url, api_key, model]):
        logger.error("AI provider configuration is incomplete.")

        return ChatResponse(
            answer=(
                "My agricultural intelligence service is not fully configured "
                "at the moment. Please try again shortly."
            ),
            mode="configuration-required",
            disclaimer="Live AI is currently unavailable."
        )

    agricultural_context = get_agricultural_context(request.countryCode)

    messages = [
        {
            "role": "system",
            "content": (
                SYSTEM_PROMPT
                + "\n\nAGRICULTURAL KNOWLEDGE CONTEXT:\n"
                + str(agricultural_context)
                + f"\n\nCOUNTRY: {request.countryCode}"
                + f"\nLOCALE: {request.locale}"
                + f"\nCURRENCY: {request.currency}"
            )
        }
    ]

    # Keep only the latest 12 conversation turns.
    for turn in request.history[-12:]:
        messages.append({
            "role": turn.role,
            "content": turn.content[:4000]
        })

    messages.append({
        "role": "user",
        "content": request.message
    })

    payload = {
        "model": model,
        "messages": messages,
        "temperature": 0.7,
        "top_p": 0.9
    }

    async with httpx.AsyncClient(timeout=60.0) as client:
        response = await client.post(
            f"{base_url}/chat/completions",
            headers={
                "Authorization": f"Bearer {api_key}",
                "Content-Type": "application/json"
            },
            json=payload
        )

        if not response.is_success:
            error_body = response.text[:1200]

            if api_key:
                error_body = error_body.replace(api_key, "[REDACTED]")

            logger.error(
                "AI provider error. HTTP status: %s. Response: %s",
                response.status_code,
                error_body
            )
            response.raise_for_status()

        data = response.json()

    answer = data["choices"][0]["message"]["content"]

    if isinstance(answer, list):
        answer = " ".join(
            item.get("text", "")
            for item in answer
            if isinstance(item, dict)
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
