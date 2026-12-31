import base64
import os

import httpx

from app.schemas import ImageAnalysisRequest, ImageAnalysisResponse


SYSTEM_INSTRUCTIONS = """
You are AGRICULTURE AI, a careful agricultural image-analysis assistant.
Analyse only what is visibly supported by the image. First describe observable
features, then give possible explanations with confidence levels, then list
safe practical next steps and the extra information needed to narrow the cause.
Never claim a confirmed pest, disease, nutrient deficiency, animal illness or
treatment from an image alone. Do not invent pesticide, veterinary-drug or
fertiliser dosages. For potentially serious animal-health or crop-loss concerns,
recommend an appropriate local extension officer, veterinarian or laboratory.
Be clear, useful, calm and conversational. Kenya is the default context unless
the user says otherwise.
"""


def _endpoint(base_url: str) -> str:
    return base_url.rstrip("/") + "/chat/completions"


async def analyse_image(request: ImageAnalysisRequest) -> ImageAnalysisResponse:
    api_key = os.getenv("LLM_API_KEY", "").strip()
    base_url = os.getenv(
        "LLM_BASE_URL",
        "https://generativelanguage.googleapis.com/v1beta/openai"
    ).strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not api_key:
        raise ValueError("Image analysis is not configured: LLM_API_KEY is missing.")
    if not model:
        raise ValueError("Image analysis is not configured: LLM_MODEL is missing.")

    try:
        decoded = base64.b64decode(request.image_base64, validate=True)
    except Exception as exc:
        raise ValueError("The uploaded image data is invalid.") from exc

    if len(decoded) > 8 * 1024 * 1024:
        raise ValueError("The image is larger than the 8 MB limit.")

    data_url = f"data:{request.mime_type};base64,{request.image_base64}"
    payload = {
        "model": model,
        "temperature": 0.25,
        "messages": [
            {"role": "system", "content": SYSTEM_INSTRUCTIONS},
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": request.question},
                    {"type": "image_url", "image_url": {"url": data_url}}
                ]
            }
        ]
    }

    async with httpx.AsyncClient(timeout=75.0) as client:
        response = await client.post(
            _endpoint(base_url),
            headers={
                "Authorization": f"Bearer {api_key}",
                "Content-Type": "application/json"
            },
            json=payload
        )
        response.raise_for_status()
        data = response.json()

    try:
        answer = data["choices"][0]["message"]["content"]
    except (KeyError, IndexError, TypeError) as exc:
        raise ValueError("The vision model returned an unexpected response.") from exc

    if isinstance(answer, list):
        answer = "\n".join(
            str(part.get("text", ""))
            for part in answer
            if isinstance(part, dict)
        )
    answer = str(answer).strip()
    if not answer:
        raise ValueError("The vision model returned an empty assessment.")

    return ImageAnalysisResponse(
        answer=answer,
        mode="live-vision-model",
        disclaimer=(
            "Image-based observations are not a confirmed diagnosis. "
            "Verify important decisions with local field assessment or a qualified specialist."
        )
    )
