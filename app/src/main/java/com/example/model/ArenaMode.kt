package com.example.model

enum class ArenaMode(
    val id: String,
    val title: String,
    val entryFee: Int,
    val coinMultiplier: Float,
    val totalWaves: Int,
    val subtitle: String,
    val badgeText: String
) {
    SKIRMISH(
        id = "skirmish",
        title = "Pyro Skirmish",
        entryFee = 0,
        coinMultiplier = 1.0f,
        totalWaves = 3,
        subtitle = "Free Entry • 3 Waves • Ideal for farming starter coins",
        badgeText = "FREE ENTRY"
    ),
    INFERNO_BLITZ(
        id = "inferno_blitz",
        title = "Inferno Blitz",
        entryFee = 50,
        coinMultiplier = 2.5f,
        totalWaves = 4,
        subtitle = "50 Coins Entry • 2.5x Coin Drops • Pyro Boss Wave",
        badgeText = "2.5x COINS"
    ),
    SURVIVAL_RUSH(
        id = "survival_rush",
        title = "Survival Rush",
        entryFee = 100,
        coinMultiplier = 4.0f,
        totalWaves = 5,
        subtitle = "100 Coins Entry • 4x Coin Drops • Intense Firestorm",
        badgeText = "4x COINS"
    );

    companion object {
        fun fromId(id: String?): ArenaMode =
            entries.firstOrNull { it.id == id } ?: SKIRMISH
    }
}

enum class EsportCategory(
    val id: String,
    val title: String,
    val defaultModeId: String
) {
    PYRO_ROYALE("PYRO_ROYALE", "PYRO ROYALE", "survival_rush"),
    SKY_DROP("SKY_DROP", "SKY DROP", "skirmish"),
    CLASH_SQUAD("CLASH_SQUAD", "CLASH SQUAD", "inferno_blitz"),
    ONE_V_ONE("ONE_V_ONE", "1 vs 1", "inferno_blitz"),
    TWO_V_TWO("TWO_V_TWO", "2 vs 2", "inferno_blitz"),
    FOUR_V_FOUR("FOUR_V_FOUR", "4 vs 4", "survival_rush"),
    LONE_WOLF("LONE_WOLF", "LONE WOLF", "skirmish"),
    FULL_MAP("FULL_MAP", "FULL MAP", "survival_rush"),
    ALL_MATCHES("ALL_MATCHES", "ALL MATCHES", "skirmish")
}
