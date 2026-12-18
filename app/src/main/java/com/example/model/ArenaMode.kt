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
        subtitle = "50 FC Entry • 2.5x Coin Drops • Pyro Boss Wave",
        badgeText = "2.5x COINS"
    ),
    SURVIVAL_RUSH(
        id = "survival_rush",
        title = "Survival Rush",
        entryFee = 100,
        coinMultiplier = 4.0f,
        totalWaves = 5,
        subtitle = "100 FC Entry • 4.0x Coin Drops • Intense Firestorm",
        badgeText = "4x COINS"
    );

    companion object {
        fun fromId(id: String?): ArenaMode =
            entries.firstOrNull { it.id == id } ?: SKIRMISH
    }
}
