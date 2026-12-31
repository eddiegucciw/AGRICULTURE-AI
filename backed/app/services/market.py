def get_market_status() -> dict:
    # No verified market-data provider is configured. Never fabricate prices.
    return {
        "available": False,
        "source": None,
        "message": (
            "Verified live agricultural market prices are not connected yet. "
            "Prices will only be displayed after a reliable provider is configured."
        )
    }
