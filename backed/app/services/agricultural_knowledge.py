"""
AGRICULTURE AI
Agricultural Intelligence Knowledge Layer
Initial market: Kenya
Architecture: Internationally extensible
"""

AGRICULTURAL_KNOWLEDGE = {
    "crops": {
        "maize": {
            "category": "Cereal",
            "topics": [
                "land preparation",
                "seed selection",
                "planting",
                "soil fertility",
                "weed management",
                "pest monitoring",
                "harvesting",
                "storage"
            ]
        },
        "beans": {
            "category": "Legume",
            "topics": [
                "variety selection",
                "planting",
                "soil fertility",
                "water management",
                "disease monitoring",
                "harvesting"
            ]
        },
        "tomatoes": {
            "category": "Vegetable",
            "topics": [
                "nursery management",
                "transplanting",
                "irrigation",
                "soil fertility",
                "pest monitoring",
                "disease monitoring",
                "harvesting"
            ]
        },
        "potatoes": {
            "category": "Tuber",
            "topics": [
                "certified seed selection",
                "planting",
                "earthing up",
                "soil fertility",
                "disease monitoring",
                "harvesting",
                "storage"
            ]
        }
    },

    "livestock": [
        "cattle",
        "goats",
        "sheep",
        "poultry",
        "pigs",
        "rabbits"
    ],

    "agricultural_domains": [
        "soil science",
        "irrigation",
        "crop production",
        "animal husbandry",
        "poultry production",
        "aquaculture",
        "agricultural economics",
        "farm management",
        "climate-smart agriculture",
        "agricultural technology"
    ]
}


def get_agricultural_context(country_code: str) -> str:
    country = country_code.upper()

    if country == "KE":
        region_context = (
            "The initial market is Kenya. Consider local agroecological "
            "conditions, regional differences, rainfall patterns, soil "
            "characteristics and locally applicable agricultural guidance. "
            "Never assume all Kenyan regions have identical conditions."
        )
    else:
        region_context = (
            f"The user's country code is {country}. Adapt advice to "
            "the country's actual agricultural conditions and regulations. "
            "Do not assume Kenyan conditions apply."
        )

    return (
        "AGRICULTURAL KNOWLEDGE DOMAINS:\n"
        + ", ".join(AGRICULTURAL_KNOWLEDGE["agricultural_domains"])
        + "\n\nCROP KNOWLEDGE:\n"
        + str(AGRICULTURAL_KNOWLEDGE["crops"])
        + "\n\nLIVESTOCK:\n"
        + ", ".join(AGRICULTURAL_KNOWLEDGE["livestock"])
        + "\n\nREGIONAL CONTEXT:\n"
        + region_context
    )
