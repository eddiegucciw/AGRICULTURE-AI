from math import isfinite

def _positive(value: float, name: str) -> float:
    if not isfinite(value) or value <= 0:
        raise ValueError(f"{name} must be a positive number.")
    return value

def area_hectares(length_metres: float, width_metres: float) -> float:
    length = _positive(length_metres, "Length")
    width = _positive(width_metres, "Width")
    return (length * width) / 10000.0

def seed_rate_total(rate_per_hectare: float, area_hectares_value: float) -> float:
    rate = _positive(rate_per_hectare, "Rate")
    area = _positive(area_hectares_value, "Area")
    return rate * area
