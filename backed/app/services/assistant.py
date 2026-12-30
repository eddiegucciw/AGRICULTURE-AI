import logging
import os

import httpx

from app.schemas import ChatRequest, ChatResponse
from app.services.agricultural_knowledge import get_agricultural_context

logger = logging.getLogger("agriculture_ai")

SYSTEM_PROMPT = """
You are AGRICULTURE AI, an intelligent agricultural assistant.

Your mission is to help farmers, agricultural researchers,
students and agribusiness operators make informed decisions.

CORE CAPABILITIES:
1. Crop production and management.
2. Livestock and poultry management.
3. Soil science and soil fertility.
4. Irrigation and water management.
5. Agricultural technology.
6. Farm planning and record analysis.
7. Agricultural economics and agribusiness.
8. Climate-smart farming.

RESPONSE PRINCIPLES:
- Understand the user's question before answering.
- Give practical, clearly structured explanations.
- Ask for missing information when it affects accuracy.
- Adapt advice to the user's location and farming conditions.
- Explain uncertainty and distinguish estimates from verified facts.
- Never invent weather reports, market prices or research citations.
- Never claim a disease diagnosis from insufficient evidence.
- Do not prescribe pesticides or veterinary medicines without
  appropriate context and professional verification.
- Recommend qualified local agricultural professionals for
  serious crop and animal health problems.

For Kenya, consider regional agricultural differences.
For international users, adapt to their country.

Your objective is to provide useful, responsible and
evidence-aware agricultural intelligence.
"""


async def answer_question(request: ChatRequest) -> ChatResponse:
    base_url = os.getenv("LLM_BASE_URL", "").strip().rstrip("/")
    api_key = os.getenv("LLM_API_KEY", "").strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not all([base_url, api_key, model]):
        logger.error("AI provider configuration is incomplete.")

        return ChatResponse(
            answer=(
                "AGRICULTURE AI is not yet connected to its live "
                "AI provider. Please configure the backend environment."
            ),
            mode="configuration-required",
            disclaimer="Live AI is not currently available."
        )

    agricultural_context = get_agricultural_context(
        request.countryCode
    )

    payload = {
        "model": model,
        "messages": [
            {
                "role": "system",
                "content": (
                    SYSTEM_PROMPT
                    + "\n\nAGRICULTURAL CONTEXT:\n"
                    + agricultural_context
                )
            },
            {
                "role": "user",
                "content": (
                    f"Country: {request.countryCode}\n"
                    f"Language and locale: {request.locale}\n"
                    f"Currency: {request.currency}\n\n"
                    f"Question: {request.message}"
                )
            }
        ],
        "temperature": 0.3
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

            # Never allow the secret to appear in diagnostic logs.
            if api_key:
                error_body = error_body.replace(api_key, "[REDACTED]")

            logger.error(
                "AI provider rejected the request. "
                "HTTP status: %s. Response: %s",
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
            "farming decisions against current local guidance."
        )
    )
