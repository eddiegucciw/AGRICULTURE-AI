from typing import Literal, Optional
from pydantic import BaseModel, Field

class ChatTurn(BaseModel):
    role: Literal["user", "assistant"]
    content: str = Field(min_length=1, max_length=4000)

class ChatRequest(BaseModel):
    message: str = Field(min_length=2, max_length=4000)
    countryCode: str = Field(default="KE", min_length=2, max_length=3)
    locale: str = Field(default="en-KE", max_length=20)
    currency: str = Field(default="KES", max_length=5)
    history: list[ChatTurn] = Field(default_factory=list, max_length=20)
    latitude: Optional[float] = Field(default=None, ge=-90, le=90)
    longitude: Optional[float] = Field(default=None, ge=-180, le=180)
    location: Optional[str] = Field(default=None, max_length=100)

class ChatResponse(BaseModel):
    answer: str
    mode: str
    disclaimer: str

class WeatherResponse(BaseModel):
    location: str
    temperature_c: float
    apparent_temperature_c: float
    humidity_percent: int
    precipitation_mm: float
    wind_speed_kmh: float
    weather_code: int
    observed_at: str
    source: str

class ImageAnalysisRequest(BaseModel):
    image_base64: str = Field(min_length=100, max_length=12000000)
    mime_type: Literal["image/jpeg", "image/png", "image/webp"]
    question: str = Field(default="Assess this agricultural image carefully.", max_length=2000)

class ImageAnalysisResponse(BaseModel):
    answer: str
    mode: str
    disclaimer: str
