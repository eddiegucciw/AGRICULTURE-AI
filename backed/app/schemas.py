from pydantic import BaseModel, Field


class ChatRequest(BaseModel):
    message: str = Field(
        min_length=2,
        max_length=4000
    )

    countryCode: str = Field(
        default="KE",
        min_length=2,
        max_length=3
    )

    locale: str = Field(
        default="en-KE",
        max_length=20
    )

    currency: str = Field(
        default="KES",
        max_length=5
    )


class ChatResponse(BaseModel):
    answer: str
    mode: str
    disclaimer: str
