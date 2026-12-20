package com.example.ui.screens

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.TableTier
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeGoldMid
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadeGreenPlus
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltEmeraldDark
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import java.text.NumberFormat
import java.util.Locale

private enum class SimpleFilter(val label: String) {
    ALL("All"),
    TEEN_PATTI("Teen Patti"),
    CARDS("Card Games"),
    MINI("Mini Games")
}

private enum class SimpleGameKind {
    CLASSIC, JOKER, AK47, MUFLIS, ROYAL_TABLE, VIP_TABLE,
    ANDAR_BAHAR, DRAGON_TIGER, HIGH_LOW, SKY_FLIGHT, ROYAL_SPIN, LUCKY_GEMS, SEVEN_UP_DOWN
}

private data class SimpleGameCard(
    val id: String,
    val title: String,
    val badge: String,
    val kind: SimpleGameKind,
    val filter: SimpleFilter,
    @DrawableRes val imageRes: Int,
    val tintOverlay: Color,
    val badgeColor: Color = RoyalGold
)

private val AllPhotoGames = listOf(
    SimpleGameCard(
        id = "classic_patti",
        title = "Classic Patti",
        badge = "Boot 10",
        kind = SimpleGameKind.CLASSIC,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.img_teen_patti_hero_1797761515585,
        tintOverlay = Color(0x220B4D38)
    ),
    SimpleGameCard(
        id = "dragon_tiger",
        title = "Dragon Tiger",
        badge = "8X Tie",
        kind = SimpleGameKind.DRAGON_TIGER,
        filter = SimpleFilter.CARDS,
        imageRes = R.drawable.img_game_card_duel_1797765222939,
        tintOverlay = Color(0x18000000),
        badgeColor = ArcadeCrimson
    ),
    SimpleGameCard(
        id = "sky_flight",
        title = "Sky Flight",
        badge = "Multiplier",
        kind = SimpleGameKind.SKY_FLIGHT,
        filter = SimpleFilter.MINI,
        imageRes = R.drawable.img_game_sky_flight_1797765222134,
        tintOverlay = Color(0x18000000),
        badgeColor = ArcadeCrimson
    ),
    SimpleGameCard(
        id = "lucky_gems",
        title = "Lucky Gems",
        badge = "20X",
        kind = SimpleGameKind.LUCKY_GEMS,
        filter = SimpleFilter.MINI,
        imageRes = R.drawable.img_game_gems_dice_1797765223127,
        tintOverlay = Color(0x246D28D9)
    ),
    SimpleGameCard(
        id = "joker_patti",
        title = "Joker Patti",
        badge = "Wild Card",
        kind = SimpleGameKind.JOKER,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.teen_patti_icon_fg_1797761513784,
        tintOverlay = Color(0x389F1239),
        badgeColor = ArcadeCrimson
    ),
    SimpleGameCard(
        id = "andar_bahar",
        title = "Andar Bahar",
        badge = "Classic",
        kind = SimpleGameKind.ANDAR_BAHAR,
        filter = SimpleFilter.CARDS,
        imageRes = R.drawable.img_game_card_duel_1797765222939,
        tintOverlay = Color(0x381D4ED8),
        badgeColor = Color(0xFF2563EB)
    ),
    SimpleGameCard(
        id = "seven_up_down",
        title = "7 Up 7 Down",
        badge = "5X Lucky 7",
        kind = SimpleGameKind.SEVEN_UP_DOWN,
        filter = SimpleFilter.MINI,
        imageRes = R.drawable.img_game_gems_dice_1797765223127,
        tintOverlay = Color(0x34065F46),
        badgeColor = Color(0xFF16A34A)
    ),
    SimpleGameCard(
        id = "ak47_patti",
        title = "AK47 Patti",
        badge = "A•K•4•7",
        kind = SimpleGameKind.AK47,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.img_teen_patti_hero_1797761515585,
        tintOverlay = Color(0x381E3A8A),
        badgeColor = Color(0xFF2563EB)
    ),
    SimpleGameCard(
        id = "royal_spin",
        title = "Fortune Spin",
        badge = "Win 100",
        kind = SimpleGameKind.ROYAL_SPIN,
        filter = SimpleFilter.MINI,
        imageRes = R.drawable.img_game_gems_dice_1797765223127,
        tintOverlay = Color(0x38B45309)
    ),
    SimpleGameCard(
        id = "high_low",
        title = "High-Low",
        badge = "2X Guess",
        kind = SimpleGameKind.HIGH_LOW,
        filter = SimpleFilter.CARDS,
        imageRes = R.drawable.teen_patti_icon_fg_1797761513784,
        tintOverlay = Color(0x34EA580C),
        badgeColor = Color(0xFFD97706)
    ),
    SimpleGameCard(
        id = "muflis_patti",
        title = "Muflis",
        badge = "Lowball",
        kind = SimpleGameKind.MUFLIS,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.teen_patti_icon_fg_1797761513784,
        tintOverlay = Color(0x380F766E),
        badgeColor = Color(0xFF0D9488)
    ),
    SimpleGameCard(
        id = "royal_table",
        title = "Royal Table",
        badge = "Boot 50",
        kind = SimpleGameKind.ROYAL_TABLE,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.img_teen_patti_hero_1797761515585,
        tintOverlay = Color(0x3292400E)
    ),
    SimpleGameCard(
        id = "vip_table",
        title = "VIP Crown",
        badge = "Boot 100",
        kind = SimpleGameKind.VIP_TABLE,
        filter = SimpleFilter.TEEN_PATTI,
        imageRes = R.drawable.img_game_gems_dice_1797765223127,
        tintOverlay = Color(0x28881337)
    )
)

@Composable
fun TeenPattiLobbyScreen(
    uiState: CoinPayUiState,
    selectedMode: GameMode,
    selectedTier: TableTier,
    onSelectMode: (GameMode) -> Unit,
    onSelectTier: (TableTier) -> Unit,
    onPlayNow: () -> Unit,
    onOpenSkyFlight: () -> Unit,
    onOpenHighLow: () -> Unit,
    onOpenRoyalSpin: () -> Unit,
    onOpenAndarBahar: () -> Unit,
    onOpenDragonTiger: () -> Unit,
    onOpenSevenUpDown: () -> Unit,
    onOpenLuckyGems: () -> Unit,
    onClaimStarterOrRefill: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(SimpleFilter.ALL) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val gameConfig = uiState.gameConfig

    val visibleGames = remember(activeFilter) {
        if (activeFilter == SimpleFilter.ALL) AllPhotoGames
        else AllPhotoGames.filter { it.filter == activeFilter }
    }

    val launchGame: (SimpleGameCard) -> Unit = { card ->
        if (!gameConfig.isGameEnabled(card.id) && !uiState.isAdmin) {
            val msg = if (gameConfig.maintenanceMode) {
                "All games are paused for Maintenance by Admin."
            } else {
                "${card.title} is paused by Admin."
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } else {
            when (card.kind) {
                SimpleGameKind.CLASSIC -> { onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.FRIENDLY); onPlayNow() }
                SimpleGameKind.JOKER -> { onSelectMode(GameMode.JOKER); onSelectTier(TableTier.FRIENDLY); onPlayNow() }
                SimpleGameKind.AK47 -> { onSelectMode(GameMode.AK47); onSelectTier(TableTier.FRIENDLY); onPlayNow() }
                SimpleGameKind.MUFLIS -> { onSelectMode(GameMode.MUFLIS); onSelectTier(TableTier.FRIENDLY); onPlayNow() }
                SimpleGameKind.ROYAL_TABLE -> { onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.ROYAL); onPlayNow() }
                SimpleGameKind.VIP_TABLE -> { onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.VIP); onPlayNow() }
                SimpleGameKind.ANDAR_BAHAR -> onOpenAndarBahar()
                SimpleGameKind.DRAGON_TIGER -> onOpenDragonTiger()
                SimpleGameKind.HIGH_LOW -> onOpenHighLow()
                SimpleGameKind.SKY_FLIGHT -> onOpenSkyFlight()
                SimpleGameKind.ROYAL_SPIN -> onOpenRoyalSpin()
                SimpleGameKind.LUCKY_GEMS -> onOpenLuckyGems()
                SimpleGameKind.SEVEN_UP_DOWN -> onOpenSevenUpDown()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(FeltEmeraldDark, FeltDeepNight)))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter)
        ) {
            val columns = if (maxWidth >= 600.dp) 3 else 2
            val rows = remember(visibleGames, columns) { visibleGames.chunked(columns) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Super Clean Header: Title + Free Chips + Admin Button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Royal Teen Patti",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalGoldBright,
                                maxLines = 1
                            )
                            Text(
                                text = "${uiState.profile.callsign.ifBlank { "Player" }} • Free Virtual Chips",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOnFeltMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = FeltSurface,
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.2.dp, RoyalGold),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        val isStarter = uiState.profile.totalCoinsEarned == 0 && uiState.profile.coins == 0
                                        if (isStarter || uiState.profile.coins < 300) onClaimStarterOrRefill() else onOpenRewards()
                                    }
                                    .testTag("lobby_chip_balance")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PokerChipBadge(amount = uiState.profile.coins, size = 18.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = numFmt.format(uiState.profile.coins),
                                        color = RoyalGoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Get free chips",
                                        tint = ArcadeGreenPlus,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (uiState.isAdmin) {
                                IconButton(
                                    onClick = onOpenAdmin,
                                    modifier = Modifier.testTag("lobby_settings_or_admin_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Admin Control Panel",
                                        tint = RoyalGoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Optional Admin Ticker Banner (only shown if set or Maintenance ON)
                if (gameConfig.maintenanceMode || gameConfig.tickerMessage.isNotBlank()) {
                    item {
                        Surface(
                            color = if (gameConfig.maintenanceMode) ArcadeCrimson.copy(alpha = 0.25f) else RoyalGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (gameConfig.maintenanceMode) ArcadeCrimson else RoyalGold.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = if (gameConfig.maintenanceMode) Color(0xFFFCA5A5) else RoyalGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (gameConfig.maintenanceMode) {
                                        "Games are currently paused for Maintenance by Admin."
                                    } else gameConfig.tickerMessage,
                                    color = TextOnFelt,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                // 3. Simple 4-Chip Filter Row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SimpleFilter.entries) { filter ->
                            val selected = filter == activeFilter
                            Surface(
                                color = if (selected) RoyalGold else FeltSurface,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, if (selected) ArcadeGoldTop else Color.White.copy(alpha = 0.15f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { activeFilter = filter }
                                    .testTag("filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = filter.label,
                                    color = if (selected) TextOnGold else TextOnFelt,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Clean Full-Bleed Photo Game Cards Grid
                items(rows) { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCards.forEach { card ->
                            SimplePhotoGameCard(
                                card = card,
                                isPaused = !gameConfig.isGameEnabled(card.id),
                                onClick = { launchGame(card) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(148.dp)
                            )
                        }
                        repeat(columns - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                item { Spacer(Modifier.height(6.dp)) }
            }
        }
    }
}

@Composable
private fun SimplePhotoGameCard(
    card: SimpleGameCard,
    isPaused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, if (isPaused) ArcadeCrimson else RoyalGold.copy(alpha = 0.72f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("tile_${card.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed Game Photo
            Image(
                painter = painterResource(id = card.imageRes),
                contentDescription = card.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle theme tint so each card feels distinct
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(card.tintOverlay)
            )
            // Bottom readability gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.86f)
                            )
                        )
                    )
            )

            // Crisp small top-left badge
            Surface(
                color = if (isPaused) ArcadeCrimson else card.badgeColor,
                shape = RoundedCornerShape(bottomEnd = 10.dp),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = if (isPaused) "PAUSED" else card.badge,
                    color = if (!isPaused && card.badgeColor == RoyalGold) TextOnGold else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Crisp bottom title
            Text(
                text = card.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )

            if (isPaused) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                )
            }
        }
    }
}
