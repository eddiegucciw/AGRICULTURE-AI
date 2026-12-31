def build_recommendation_context(
    country_code: str,
    location: str | None = None,
    farm_size: str | None = None,
    activities: str | None = None,
    goals: str | None = None,
) -> str:
    fields = {
        "Country": country_code,
        "Location": location or "Not supplied",
        "Farm size": farm_size or "Not supplied",
        "Farm activities": activities or "Not supplied",
        "Farmer goals": goals or "Not supplied",
    }
    return "\n".join(f"{key}: {value}" for key, value in fields.items())
