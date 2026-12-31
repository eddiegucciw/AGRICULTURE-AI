import base64
import os
import httpx

from app.schemas import ImageAnalysisRequest, ImageAnalysisResponse

SYSTEM = """
You are AGRICULTURE AI, an agricultural image-assessment assistant.
Describe only details visible in the supplied image. Distinguish observations
from possible explanations. Never claim a disease, pest, nutrient deficiency,
or animal condition is confirmed from an image alone. Mention image limitations,
suggest useful additional observations, and recommend qualified local assessment
for serious or spreading crop or animal-health problems. Do not invent pesticide
dosages, veterinary treatments, or product instructions. Give practical,
cautious next steps.
"""

async def analyse_image(request: ImageAnalysisRequest) -> ImageAnalysisResponse:
    base_url = os.getenv("LLM_BASE_URL", "").strip().rstrip("/")
    api_key = os.getenv("LLM_API_KEY", "").strip()
    model = os.getenv("LLM_MODEL", "").strip()

    if not all([base_url, api_key, model]):
        return ImageAnalysisResponse(
            answer="Image analysis is not configured on the AI service yet.",
            mode="configuration-required",
            disclaimer="No image diagnosis has been performed."
        )

    try:
        raw = base64.b64decode(request.image_base64, validate=True)
    except Exception as exc:
        raise ValueError("The image data is invalid.") from exc

    if len(raw) > 8 * 1024 * 1024:
        raise ValueError("The image exceeds the 8 MB analysis limit.")

    encoded = base64.b64encode(raw).decode("ascii")
    payload = {
        "model": model,
        "temperature": 0.2,
        "messages": [
            {"role": "system", "content": SYSTEM},
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": request.question},
                    {
                        "type": "image_url",
                        "image_url": {
                            "url": f"data:{request.mime_type};base64,{encoded}"
                        }
                    }
                ]
            }
        ]
    }

    async with httpx.AsyncClient(timeout=90.0) as client:
        response = await client.post(
            f"{base_url}/chat/completions",
            headers={"Authorization": f"Bearer {api_key}"},
            json=payload
        )
        response.raise_for_status()
        data = response.json()

    answer = data["choices"][0]["message"]["content"]
    if isinstance(answer, list):
        answer = " ".join(
            part.get("text", "") for part in answer if isinstance(part, dict)
        )
    if not isinstance(answer, str) or not answer.strip():
        raise ValueError("The vision model returned an empty response.")

    return ImageAnalysisResponse(
        answer=answer.strip(),
        mode="live-vision-model",
        disclaimer=(
            "Image-based observations are not a confirmed diagnosis. "
            "Verify important crop or animal-health decisions with a "
            "qualified local agricultural professional."
        )
    )
