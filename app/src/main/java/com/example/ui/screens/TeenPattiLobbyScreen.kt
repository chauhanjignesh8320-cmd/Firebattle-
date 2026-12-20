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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ads.AdMobBannerStrip
import com.example.game.GameMode
import com.example.game.TableTier
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ArcadeCrimson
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
    CARDS("Cards"),
    MINI("Mini Games")
}

private enum class OriginalGameKind {
    TEEN_PATTI,
    DRAGON_TIGER,
    SKY_FLIGHT,
    LUCKY_GEMS,
    ANDAR_BAHAR,
    SEVEN_UP_DOWN,
    ROYAL_SPIN,
    HIGH_LOW
}

private sealed interface CardArtwork {
    data class Photo(@DrawableRes val resId: Int) : CardArtwork
    data object AndarBahar : CardArtwork
    data object SevenUpDown : CardArtwork
    data object FortuneWheel : CardArtwork
    data object HighLow : CardArtwork
}

private data class OriginalGameCard(
    val id: String,
    val title: String,
    val badge: String,
    val kind: OriginalGameKind,
    val filter: SimpleFilter,
    val artwork: CardArtwork,
    val badgeColor: Color = RoyalGold
)

private val OriginalGames = listOf(
    OriginalGameCard(
        id = "teen_patti",
        title = "Teen Patti",
        badge = "4 Modes",
        kind = OriginalGameKind.TEEN_PATTI,
        filter = SimpleFilter.CARDS,
        artwork = CardArtwork.Photo(R.drawable.img_teen_patti_hero_1797761515585),
        badgeColor = RoyalGold
    ),
    OriginalGameCard(
        id = "dragon_tiger",
        title = "Dragon Tiger",
        badge = "8X Tie",
        kind = OriginalGameKind.DRAGON_TIGER,
        filter = SimpleFilter.CARDS,
        artwork = CardArtwork.Photo(R.drawable.img_game_card_duel_1797765222939),
        badgeColor = ArcadeCrimson
    ),
    OriginalGameCard(
        id = "sky_flight",
        title = "Sky Flight",
        badge = "Multiplier",
        kind = OriginalGameKind.SKY_FLIGHT,
        filter = SimpleFilter.MINI,
        artwork = CardArtwork.Photo(R.drawable.img_game_sky_flight_1797765222134),
        badgeColor = ArcadeCrimson
    ),
    OriginalGameCard(
        id = "lucky_gems",
        title = "Lucky Gems",
        badge = "20X",
        kind = OriginalGameKind.LUCKY_GEMS,
        filter = SimpleFilter.MINI,
        artwork = CardArtwork.Photo(R.drawable.img_game_gems_dice_1797765223127),
        badgeColor = RoyalGold
    ),
    OriginalGameCard(
        id = "andar_bahar",
        title = "Andar Bahar",
        badge = "Card Duel",
        kind = OriginalGameKind.ANDAR_BAHAR,
        filter = SimpleFilter.CARDS,
        artwork = CardArtwork.AndarBahar,
        badgeColor = Color(0xFF2563EB)
    ),
    OriginalGameCard(
        id = "seven_up_down",
        title = "7 Up 7 Down",
        badge = "5X Lucky 7",
        kind = OriginalGameKind.SEVEN_UP_DOWN,
        filter = SimpleFilter.MINI,
        artwork = CardArtwork.SevenUpDown,
        badgeColor = Color(0xFF16A34A)
    ),
    OriginalGameCard(
        id = "royal_spin",
        title = "Fortune Spin",
        badge = "Wheel",
        kind = OriginalGameKind.ROYAL_SPIN,
        filter = SimpleFilter.MINI,
        artwork = CardArtwork.FortuneWheel,
        badgeColor = RoyalGold
    ),
    OriginalGameCard(
        id = "high_low",
        title = "High-Low",
        badge = "2X Guess",
        kind = OriginalGameKind.HIGH_LOW,
        filter = SimpleFilter.CARDS,
        artwork = CardArtwork.HighLow,
        badgeColor = Color(0xFFD97706)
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
    onWatchRewardedAd: () -> Unit = {},
    isRewardedAdReady: Boolean = false,
    onOpenRewards: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(SimpleFilter.ALL) }
    var showTeenPattiPicker by remember { mutableStateOf(false) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val gameConfig = uiState.gameConfig

    val visibleGames = remember(activeFilter) {
        if (activeFilter == SimpleFilter.ALL) OriginalGames
        else OriginalGames.filter { it.filter == activeFilter }
    }

    val launchGame: (OriginalGameCard) -> Unit = { card ->
        if (!gameConfig.isGameEnabled(card.id) && !uiState.isAdmin) {
            val msg = if (gameConfig.maintenanceMode) {
                "All games are paused for Maintenance by Admin."
            } else {
                "${card.title} is paused by Admin."
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } else {
            when (card.kind) {
                OriginalGameKind.TEEN_PATTI -> showTeenPattiPicker = true
                OriginalGameKind.ANDAR_BAHAR -> onOpenAndarBahar()
                OriginalGameKind.DRAGON_TIGER -> onOpenDragonTiger()
                OriginalGameKind.HIGH_LOW -> onOpenHighLow()
                OriginalGameKind.SKY_FLIGHT -> onOpenSkyFlight()
                OriginalGameKind.ROYAL_SPIN -> onOpenRoyalSpin()
                OriginalGameKind.LUCKY_GEMS -> onOpenLuckyGems()
                OriginalGameKind.SEVEN_UP_DOWN -> onOpenSevenUpDown()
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
                // 1. Clean Header: Title + Free Chips + Admin Button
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
                                    .minimumInteractiveComponentSize()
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

                // 3. Simple 3-Pill Filter Row (All / Cards / Mini Games)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SimpleFilter.entries) { filter ->
                                val selected = filter == activeFilter
                                Surface(
                                    color = if (selected) RoyalGold else FeltSurface,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) ArcadeGoldTop else Color.White.copy(alpha = 0.15f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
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

                        Text(
                            text = "${visibleGames.size} games",
                            color = TextOnFeltMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // 3. Watch Video Ad for Free Chips (Real Google AdMob Rewarded Ad)
                if (uiState.adConfig.adsEnabled && uiState.adConfig.rewardedEnabled) {
                    item {
                        Surface(
                            color = Color(0xFF1F2D27),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onWatchRewardedAd() }
                                .testTag("lobby_watch_ad_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = "Watch video ad",
                                        tint = RoyalGoldBright,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Watch Ad • +${uiState.adConfig.rewardChipsPerAd} Free Chips",
                                            color = RoyalGoldBright,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (isRewardedAdReady) "Video ready • Tap to earn bonus chips" else "Loading video ad...",
                                            color = TextOnFeltMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = RoyalGold,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isRewardedAdReady) "WATCH" else "LOAD",
                                        color = TextOnGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Clean Unique-Artwork Game Cards Grid (8 Original Games)
                items(rows, key = { row -> row.joinToString("-") { it.id } }) { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCards.forEach { card ->
                            OriginalGameCardTile(
                                card = card,
                                isPaused = !gameConfig.isGameEnabled(card.id),
                                onClick = { launchGame(card) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(152.dp)
                            )
                        }
                        repeat(columns - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                if (uiState.adConfig.adsEnabled && uiState.adConfig.bannerEnabled) {
                    item {
                        AdMobBannerStrip(
                            adUnitId = uiState.adConfig.effectiveBannerId,
                            enabled = true,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                item { Spacer(Modifier.height(6.dp)) }
            }
        }
    }

    if (showTeenPattiPicker) {
        TeenPattiTablePickerDialog(
            initialMode = selectedMode,
            initialTier = selectedTier,
            userCoins = uiState.profile.coins,
            onDismiss = { showTeenPattiPicker = false },
            onStartTable = { mode, tier ->
                onSelectMode(mode)
                onSelectTier(tier)
                showTeenPattiPicker = false
                onPlayNow()
            }
        )
    }
}

@Composable
private fun OriginalGameCardTile(
    card: OriginalGameCard,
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
            when (val art = card.artwork) {
                is CardArtwork.Photo -> Image(
                    painter = painterResource(id = art.resId),
                    contentDescription = card.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                CardArtwork.AndarBahar -> AndarBaharCardArt(modifier = Modifier.fillMaxSize())
                CardArtwork.SevenUpDown -> SevenUpDownCardArt(modifier = Modifier.fillMaxSize())
                CardArtwork.FortuneWheel -> FortuneWheelCardArt(modifier = Modifier.fillMaxSize())
                CardArtwork.HighLow -> HighLowCardArt(modifier = Modifier.fillMaxSize())
            }

            // Bottom readability gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.84f)
                            )
                        )
                    )
            )

            // Crisp top-left badge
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

@Composable
private fun TeenPattiTablePickerDialog(
    initialMode: GameMode,
    initialTier: TableTier,
    userCoins: Int,
    onDismiss: () -> Unit,
    onStartTable: (GameMode, TableTier) -> Unit
) {
    var pickedMode by remember { mutableStateOf(initialMode) }
    var pickedTier by remember { mutableStateOf(initialTier) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = FeltDeepNight,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, RoyalGold),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Choose Table",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalGoldBright
                        )
                        Text(
                            text = "Pick your Teen Patti mode & boot stake",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextOnFeltMuted
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("teen_patti_picker_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextOnFelt
                        )
                    }
                }

                // Mode section
                Text(
                    text = "Game Mode",
                    color = RoyalGoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameMode.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { mode ->
                                val selected = mode == pickedMode
                                Surface(
                                    color = if (selected) RoyalGold.copy(alpha = 0.22f) else FeltSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) ArcadeGoldTop else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { pickedMode = mode }
                                        .testTag("teen_patti_mode_${mode.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mode.title,
                                                color = if (selected) RoyalGoldBright else TextOnFelt,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = mode.shortTag,
                                                color = TextOnFeltMuted,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = RoyalGoldBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected mode description
                Text(
                    text = pickedMode.subtitle,
                    color = TextOnFeltMuted,
                    fontSize = 12.sp
                )

                // Table tier section
                Text(
                    text = "Boot Stake",
                    color = RoyalGoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TableTier.entries.forEach { tier ->
                        val selected = tier == pickedTier
                        val lowBalance = userCoins < tier.minChips
                        Surface(
                            color = if (selected) RoyalGold.copy(alpha = 0.22f) else FeltSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (selected) 1.8.dp else 1.dp,
                                color = if (selected) ArcadeGoldTop else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { pickedTier = tier }
                                .testTag("teen_patti_tier_${tier.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tier.title,
                                        color = if (selected) RoyalGoldBright else TextOnFelt,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Min ${numFmt.format(tier.minChips)} • Pot limit ${numFmt.format(tier.potLimit)}",
                                        color = if (lowBalance) Color(0xFFFCA5A5) else TextOnFeltMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Surface(
                                    color = if (selected) RoyalGold else FeltEmeraldDark,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "Boot ${tier.boot}",
                                        color = if (selected) TextOnGold else RoyalGoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Play button
                Button(
                    onClick = { onStartTable(pickedMode, pickedTier) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalGold,
                        contentColor = TextOnGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("teen_patti_play_table_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Play ${pickedMode.title} • Boot ${pickedTier.boot}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
