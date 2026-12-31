import httpx

from app.schemas import WeatherResponse


OPEN_METEO_URL = "https://api.open-meteo.com/v1/forecast"


async def get_current_weather(
    latitude: float,
    longitude: float,
    location: str
) -> WeatherResponse:
    if not -90 <= latitude <= 90:
        raise ValueError("Latitude must be between -90 and 90.")

    if not -180 <= longitude <= 180:
        raise ValueError("Longitude must be between -180 and 180.")

    params = {
        "latitude": latitude,
        "longitude": longitude,
        "current": (
            "temperature_2m,"
            "relative_humidity_2m,"
            "apparent_temperature,"
            "precipitation,"
            "weather_code,"
            "wind_speed_10m"
        ),
        "timezone": "auto",
        "forecast_days": 1
    }

    async with httpx.AsyncClient(timeout=20.0) as client:
        response = await client.get(OPEN_METEO_URL, params=params)
        response.raise_for_status()
        data = response.json()

    current = data.get("current")

    if not isinstance(current, dict):
        raise ValueError("Weather provider returned incomplete data.")

    required = [
        "temperature_2m",
        "relative_humidity_2m",
        "apparent_temperature",
        "precipitation",
        "weather_code",
        "wind_speed_10m",
        "time"
    ]

    if any(key not in current for key in required):
        raise ValueError("Weather provider response is incomplete.")

    return WeatherResponse(
        location=location,
        temperature_c=float(current["temperature_2m"]),
        apparent_temperature_c=float(current["apparent_temperature"]),
        humidity_percent=int(current["relative_humidity_2m"]),
        precipitation_mm=float(current["precipitation"]),
        wind_speed_kmh=float(current["wind_speed_10m"]),
        weather_code=int(current["weather_code"]),
        observed_at=str(current["time"]),
        source="Open-Meteo"
    )
