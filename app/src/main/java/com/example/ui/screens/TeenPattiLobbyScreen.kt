package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.TableTier
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ArcadeBlueDeep
import com.example.ui.theme.ArcadeBlueTop
import com.example.ui.theme.ArcadeCardCharcoal
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeGoldDark
import com.example.ui.theme.ArcadeGoldMid
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeGreenPlus
import com.example.ui.theme.ArcadeMagentaGlow
import com.example.ui.theme.ArcadePurpleBright
import com.example.ui.theme.ArcadePurpleDeep
import com.example.ui.theme.ArcadePurpleMid
import com.example.ui.theme.ArcadeRailBg
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnGold
import java.text.NumberFormat
import java.util.Locale

private enum class ArcadeCategory(val label: String, val icon: ImageVector) {
    HOT("Hot", Icons.Default.LocalFireDepartment),
    CARDS("Cards", Icons.Default.Style),
    FAV("Fav", Icons.Default.Star),
    MINI("Mini", Icons.Default.Casino),
    TABLES("VIP", Icons.Default.WorkspacePremium)
}

private enum class ArcadeTileKind {
    CLASSIC, JOKER, AK47, MUFLIS, SKY_FLIGHT, ROYAL_SPIN, HIGH_LOW, ROYAL_TABLE, VIP_TABLE,
    ANDAR_BAHAR, DRAGON_TIGER, SEVEN_UP_DOWN, LUCKY_GEMS
}

private data class ArcadeGameCardData(
    val id: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val kind: ArcadeTileKind,
    val categories: Set<ArcadeCategory>,
    val gradient: List<Color>,
    val accent: Color
)

private val ArcadeGameCatalog = listOf(
    ArcadeGameCardData(
        id = "sky_flight",
        title = "Sky Flight",
        badge = "HOT",
        subtitle = "Multiplier",
        kind = ArcadeTileKind.SKY_FLIGHT,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.MINI),
        gradient = listOf(Color(0xFF2B2B30), ArcadeCardCharcoal),
        accent = ArcadeCrimson
    ),
    ArcadeGameCardData(
        id = "classic_patti",
        title = "Classic Patti",
        badge = "BOOT 10",
        subtitle = "3 Cards",
        kind = ArcadeTileKind.CLASSIC,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFF14532D), Color(0xFF052E16)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "joker_patti",
        title = "Joker Patti",
        badge = "WILD",
        subtitle = "1 Joker Rank",
        kind = ArcadeTileKind.JOKER,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFF9F1239), Color(0xFF4C0519)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "royal_spin",
        title = "Fortune Spin",
        badge = "WIN 100",
        subtitle = "Chip Wheel",
        kind = ArcadeTileKind.ROYAL_SPIN,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.MINI),
        gradient = listOf(Color(0xFF9333EA), Color(0xFF3B0764)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "ak47_patti",
        title = "AK47 Patti",
        badge = "A•K•4•7",
        subtitle = "4 Wilds",
        kind = ArcadeTileKind.AK47,
        categories = setOf(ArcadeCategory.CARDS, ArcadeCategory.HOT),
        gradient = listOf(Color(0xFF1D4ED8), Color(0xFF1E3A8A)),
        accent = Color(0xFF7DD3FC)
    ),
    ArcadeGameCardData(
        id = "high_low",
        title = "High-Low",
        badge = "2X",
        subtitle = "Guess Card",
        kind = ArcadeTileKind.HIGH_LOW,
        categories = setOf(ArcadeCategory.MINI, ArcadeCategory.HOT),
        gradient = listOf(Color(0xFFEA580C), Color(0xFF7C2D12)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "muflis_patti",
        title = "Muflis",
        badge = "LOWBALL",
        subtitle = "Lowest Wins",
        kind = ArcadeTileKind.MUFLIS,
        categories = setOf(ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFF0F766E), Color(0xFF042F2E)),
        accent = Color(0xFF5EEAD4)
    ),
    ArcadeGameCardData(
        id = "royal_table",
        title = "Royal Table",
        badge = "BOOT 50",
        subtitle = "Pot 2,000",
        kind = ArcadeTileKind.ROYAL_TABLE,
        categories = setOf(ArcadeCategory.TABLES, ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFFB45309), Color(0xFF451A03)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "andar_bahar",
        title = "Andar Bahar",
        badge = "HOT",
        subtitle = "Match Joker",
        kind = ArcadeTileKind.ANDAR_BAHAR,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFF1E3A8A), Color(0xFF7F1D1D)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "dragon_tiger",
        title = "Dragon Tiger",
        badge = "8X TIE",
        subtitle = "Fast Duel",
        kind = ArcadeTileKind.DRAGON_TIGER,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.CARDS),
        gradient = listOf(Color(0xFF991B1B), Color(0xFF92400E)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "lucky_gems",
        title = "Lucky Gems",
        badge = "20X",
        subtitle = "3-Reel Slot",
        kind = ArcadeTileKind.LUCKY_GEMS,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.MINI),
        gradient = listOf(Color(0xFF6D28D9), Color(0xFFBE185D)),
        accent = ArcadeGoldTop
    ),
    ArcadeGameCardData(
        id = "seven_up_down",
        title = "7 Up 7 Down",
        badge = "5X",
        subtitle = "Dice Game",
        kind = ArcadeTileKind.SEVEN_UP_DOWN,
        categories = setOf(ArcadeCategory.HOT, ArcadeCategory.MINI),
        gradient = listOf(Color(0xFF065F46), Color(0xFF115E59)),
        accent = Color(0xFF6EE7B7)
    ),
    ArcadeGameCardData(
        id = "vip_table",
        title = "VIP Crown",
        badge = "BOOT 100",
        subtitle = "Pot 4,500",
        kind = ArcadeTileKind.VIP_TABLE,
        categories = setOf(ArcadeCategory.TABLES, ArcadeCategory.HOT),
        gradient = listOf(Color(0xFF881337), Color(0xFF2E1065)),
        accent = ArcadeGoldTop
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
    val context = androidx.compose.ui.platform.LocalContext.current
    var activeCategory by remember { mutableStateOf(ArcadeCategory.HOT) }
    var favoriteIds by remember { mutableStateOf(setOf("classic_patti", "sky_flight", "joker_patti")) }
    var showRankings by remember { mutableStateOf(false) }
    var showNotices by remember { mutableStateOf(false) }
    val gameConfig = uiState.gameConfig

    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val shortId = remember(uiState.profile.userId) {
        uiState.profile.userId.filter { it.isDigit() }.takeLast(6).ifBlank {
            uiState.profile.userId.takeLast(6).uppercase()
        }
    }

    val filteredGames = remember(activeCategory, favoriteIds) {
        when (activeCategory) {
            ArcadeCategory.FAV -> ArcadeGameCatalog.filter { it.id in favoriteIds }
            ArcadeCategory.HOT -> ArcadeGameCatalog
            else -> ArcadeGameCatalog.filter { activeCategory in it.categories }
        }
    }

    val launchTile: (ArcadeGameCardData) -> Unit = { card ->
        if (!gameConfig.isGameEnabled(card.id) && !uiState.isAdmin) {
            val msg = if (gameConfig.maintenanceMode) {
                "All games are paused for Maintenance by Admin."
            } else {
                "${card.title} is currently paused by Admin."
            }
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
        } else {
            when (card.kind) {
                ArcadeTileKind.CLASSIC -> {
                    onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.FRIENDLY); onPlayNow()
                }
                ArcadeTileKind.JOKER -> {
                    onSelectMode(GameMode.JOKER); onSelectTier(TableTier.FRIENDLY); onPlayNow()
                }
                ArcadeTileKind.AK47 -> {
                    onSelectMode(GameMode.AK47); onSelectTier(TableTier.FRIENDLY); onPlayNow()
                }
                ArcadeTileKind.MUFLIS -> {
                    onSelectMode(GameMode.MUFLIS); onSelectTier(TableTier.FRIENDLY); onPlayNow()
                }
                ArcadeTileKind.ROYAL_TABLE -> {
                    onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.ROYAL); onPlayNow()
                }
                ArcadeTileKind.VIP_TABLE -> {
                    onSelectMode(GameMode.CLASSIC); onSelectTier(TableTier.VIP); onPlayNow()
                }
                ArcadeTileKind.SKY_FLIGHT -> onOpenSkyFlight()
                ArcadeTileKind.ROYAL_SPIN -> onOpenRoyalSpin()
                ArcadeTileKind.HIGH_LOW -> onOpenHighLow()
                ArcadeTileKind.ANDAR_BAHAR -> onOpenAndarBahar()
                ArcadeTileKind.DRAGON_TIGER -> onOpenDragonTiger()
                ArcadeTileKind.SEVEN_UP_DOWN -> onOpenSevenUpDown()
                ArcadeTileKind.LUCKY_GEMS -> onOpenLuckyGems()
            }
        }
    }

    val latestTx = uiState.transactions.firstOrNull()
    val tickerText = when {
        gameConfig.maintenanceMode -> "MAINTENANCE MODE • Games paused temporarily by Admin"
        gameConfig.tickerMessage.isNotBlank() -> gameConfig.tickerMessage
        latestTx != null -> {
            val sign = if (latestTx.earn) "+" else "-"
            "${latestTx.title}  •  $sign${numFmt.format(latestTx.amount)} Free Chips"
        }
        else -> "Free Virtual Chips • Entertainment Only • Claim +${numFmt.format(gameConfig.starterChips)} Starter Chips!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(ArcadeMagentaGlow.copy(alpha = 0.45f), ArcadePurpleMid, ArcadePurpleDeep),
                    radius = 1100f
                )
            )
    ) {
        // Decorative subtle sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pts = listOf(
                Offset(size.width * 0.14f, size.height * 0.72f),
                Offset(size.width * 0.34f, size.height * 0.28f),
                Offset(size.width * 0.56f, size.height * 0.80f),
                Offset(size.width * 0.78f, size.height * 0.34f),
                Offset(size.width * 0.90f, size.height * 0.68f)
            )
            pts.forEach { pt ->
                drawCircle(color = ArcadeGoldTop.copy(alpha = 0.22f), radius = 3.dp.toPx(), center = pt)
                drawCircle(color = Color.White.copy(alpha = 0.12f), radius = 9.dp.toPx(), center = pt)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Glossy Royal Gold Top Bar (exact screenshot style!)
            ArcadeTopBar(
                callsign = uiState.profile.callsign.ifBlank { "Player" },
                playerId = shortId,
                chips = uiState.profile.coins,
                isAdmin = uiState.isAdmin,
                onPlusClick = {
                    val isStarter = uiState.profile.totalCoinsEarned == 0 && uiState.profile.coins == 0
                    if (isStarter || uiState.profile.coins < 300) onClaimStarterOrRefill() else onOpenRewards()
                },
                onCalendarClick = {
                    if (uiState.canClaimDailyBonus) onClaimDailyBonus() else onOpenRewards()
                },
                onGiftClick = onOpenRewards,
                onHelpClick = { showRankings = true },
                onNoticeClick = { showNotices = true },
                onSettingsClick = if (uiState.isAdmin) onOpenAdmin else onOpenProfile
            )

            // 2. Dark Translucent Live Ticker Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tickerText,
                    color = ArcadeGoldTop,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Responsive Main Arcade Grid (Landscape exact match + Portrait adaptation)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                val isLandscape = maxWidth >= 560.dp

                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Category Rail
                        VerticalCategoryRail(
                            activeCategory = activeCategory,
                            onSelect = { activeCategory = it },
                            modifier = Modifier
                                .width(68.dp)
                                .fillMaxHeight()
                        )

                        // Ornate Featured Refer & Earn Banner
                        FeaturedPromoCard(
                            onClick = onOpenRewards,
                            modifier = Modifier
                                .width(136.dp)
                                .fillMaxHeight()
                        )

                        // Rotated "CATEGORY" divider label
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "GAMES",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.rotate(-90f)
                            )
                        }

                        // Horizontal 2-Row Game Grid
                        if (filteredGames.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tap ★ on any game to add it to Favorites!",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            val columns = remember(filteredGames) { filteredGames.chunked(2) }
                            LazyRow(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(end = 8.dp)
                            ) {
                                items(columns) { pair ->
                                    Column(
                                        modifier = Modifier
                                            .width(156.dp)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { game ->
                                            ArcadeGameTile(
                                                data = game,
                                                isFavorite = game.id in favoriteIds,
                                                isPaused = !gameConfig.isGameEnabled(game.id),
                                                onToggleFavorite = {
                                                    favoriteIds = if (game.id in favoriteIds) {
                                                        favoriteIds - game.id
                                                    } else favoriteIds + game.id
                                                },
                                                onClick = { launchTile(game) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Compact Portrait layout keeping the exact purple & gold arcade feel
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Horizontal category chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ArcadeCategory.entries) { cat ->
                                val selected = cat == activeCategory
                                Surface(
                                    color = if (selected) ArcadeGoldMid else ArcadeRailBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) Color.White else ArcadeGoldMid.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeCategory = cat }
                                        .testTag("cat_${cat.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = cat.icon,
                                            contentDescription = null,
                                            tint = if (selected) TextOnGold else ArcadeGoldTop,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = cat.label,
                                            color = if (selected) TextOnGold else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Promo Banner
                        FeaturedPromoStrip(
                            onClick = onOpenRewards,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                        )

                        // Horizontal 2-Row Game Grid
                        if (filteredGames.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tap ★ on any game to add it to Favorites!",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            val columns = remember(filteredGames) { filteredGames.chunked(2) }
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(columns) { pair ->
                                    Column(
                                        modifier = Modifier
                                            .width(164.dp)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { game ->
                                            ArcadeGameTile(
                                                data = game,
                                                isFavorite = game.id in favoriteIds,
                                                isPaused = !gameConfig.isGameEnabled(game.id),
                                                onToggleFavorite = {
                                                    favoriteIds = if (game.id in favoriteIds) {
                                                        favoriteIds - game.id
                                                    } else favoriteIds + game.id
                                                },
                                                onClick = { launchTile(game) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Glossy Blue-Cyan & Gold Bottom Dock (exact screenshot silhouette!)
            ArcadeBottomDock(
                onVipClick = onOpenProfile,
                onHistoryClick = onOpenHistory,
                onPlayNowClick = onPlayNow,
                onFreeChipsClick = {
                    val isStarter = uiState.profile.totalCoinsEarned == 0 && uiState.profile.coins == 0
                    if (isStarter || uiState.profile.coins < 300) onClaimStarterOrRefill() else onOpenRewards()
                },
                onReferClick = onOpenRewards
            )
        }
    }

    if (showRankings) {
        HandRankingsDialog(onDismiss = { showRankings = false })
    }
    if (showNotices) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { showNotices = false }
        )
    }
}

@Composable
private fun ArcadeTopBar(
    callsign: String,
    playerId: String,
    chips: Int,
    isAdmin: Boolean,
    onPlusClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onGiftClick: () -> Unit,
    onHelpClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldMid, ArcadeGoldDark))
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Player VIP badge + ID pill
            Surface(
                color = Color(0xFF6B3E00),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, ArcadeGoldTop)
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(end = 6.dp)) {
                        Text(
                            text = callsign.take(10),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = "ID:$playerId",
                            color = ArcadeGoldTop,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ArcadePurpleBright, ArcadePurpleDeep)))
                            .border(1.5.dp, ArcadeGoldTop, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = callsign.take(1).uppercase(),
                            color = ArcadeGoldTop,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Free Chips pill + Glossy Green '+' refill button
            Surface(
                color = Color(0xFF5A2E00),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, ArcadeGoldTop),
                modifier = Modifier.testTag("lobby_chip_balance")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                ) {
                    PokerChipBadge(amount = chips, size = 20.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = numFmt.format(chips),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.verticalGradient(listOf(ArcadeGreenPlus, ArcadeGreenDark)))
                            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(7.dp))
                            .clickable { onPlusClick() }
                            .testTag("lobby_add_free_chips_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Get free chips",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Right quick icons row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            IconButton(onClick = onCalendarClick, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Daily Bonus", tint = TextOnGold, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onGiftClick, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.CardGiftcard, contentDescription = "Rewards", tint = TextOnGold, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onHelpClick, modifier = Modifier.size(38.dp).testTag("lobby_rules_button")) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Rules", tint = TextOnGold, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onNoticeClick, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.MailOutline, contentDescription = "Notices", tint = TextOnGold, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = onSettingsClick, modifier = Modifier.size(38.dp).testTag("lobby_settings_or_admin_btn")) {
                Icon(
                    imageVector = if (isAdmin) Icons.Default.WorkspacePremium else Icons.Default.Settings,
                    contentDescription = if (isAdmin) "Admin Control Panel" else "Settings",
                    tint = if (isAdmin) Color(0xFF7B1626) else TextOnGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun VerticalCategoryRail(
    activeCategory: ArcadeCategory,
    onSelect: (ArcadeCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArcadeRailBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, ArcadeGoldMid),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ArcadeCategory.entries.forEach { cat ->
                val selected = cat == activeCategory
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) {
                                Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldMid))
                            } else {
                                Brush.verticalGradient(listOf(Color(0xFF4C0F85), Color(0xFF33075C)))
                            }
                        )
                        .clickable { onSelect(cat) }
                        .testTag("cat_${cat.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = cat.label,
                            tint = if (selected) Color(0xFF8C1D00) else ArcadeGoldTop,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = cat.label,
                            color = if (selected) TextOnGold else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPromoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .border(2.5.dp, Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldDark)), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("featured_promo_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_teen_patti_hero_1797761515585),
            contentDescription = "Refer and earn free virtual chips",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f), Color(0xFF2B0047).copy(alpha = 0.92f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "+50",
                color = ArcadeGoldTop,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "FREE CHIPS",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Surface(color = ArcadeGoldMid, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "REFER & EARN",
                    color = TextOnGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedPromoStrip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, ArcadeGoldMid, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("featured_promo_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_teen_patti_hero_1797761515585),
            contentDescription = "Refer and earn free chips",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2B0047).copy(alpha = 0.9f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(14.dp)
        ) {
            Text("+50 FREE CHIPS", color = ArcadeGoldTop, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("Invite Friends • Refer & Earn", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ArcadeGameTile(
    data: ArcadeGameCardData,
    isFavorite: Boolean,
    isPaused: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(data.gradient))
            .border(2.dp, Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldDark)), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("tile_${data.id}")
    ) {
        // Decorative vector art per game tile
        when (data.kind) {
            ArcadeTileKind.SKY_FLIGHT -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = Path().apply {
                        moveTo(size.width * 0.1f, size.height * 0.78f)
                        quadraticTo(size.width * 0.5f, size.height * 0.65f, size.width * 0.85f, size.height * 0.2f)
                    }
                    drawPath(p, ArcadeCrimson.copy(alpha = 0.75f), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(ArcadeGoldTop.copy(alpha = 0.4f), radius = 20.dp.toPx(), center = Offset(size.width * 0.85f, size.height * 0.2f))
                }
            }
            ArcadeTileKind.ROYAL_SPIN -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = ArcadeGoldTop.copy(alpha = 0.2f),
                        radius = size.minDimension * 0.52f,
                        center = Offset(size.width * 0.8f, size.height * 0.5f),
                        style = Stroke(10.dp.toPx())
                    )
                }
            }
            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = data.accent.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width * 0.85f, size.height * 0.25f)
                    )
                }
            }
        }

        // Badge top-left
        Surface(
            color = data.accent,
            shape = RoundedCornerShape(bottomEnd = 8.dp),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = data.badge,
                color = if (data.accent == ArcadeGoldTop) TextOnGold else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Star favorite button top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable { onToggleFavorite() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                contentDescription = "Favorite ${data.title}",
                tint = if (isFavorite) ArcadeGoldTop else Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(16.dp)
            )
        }

        // Center Icon + Title + Subtitle
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = when (data.kind) {
                    ArcadeTileKind.SKY_FLIGHT -> Icons.Default.FlightTakeoff
                    ArcadeTileKind.ROYAL_SPIN, ArcadeTileKind.SEVEN_UP_DOWN -> Icons.Default.Casino
                    ArcadeTileKind.HIGH_LOW, ArcadeTileKind.DRAGON_TIGER -> Icons.Default.SwapVert
                    ArcadeTileKind.VIP_TABLE, ArcadeTileKind.ROYAL_TABLE, ArcadeTileKind.LUCKY_GEMS -> Icons.Default.WorkspacePremium
                    ArcadeTileKind.MUFLIS -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Style
                },
                contentDescription = null,
                tint = data.accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = data.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = data.subtitle,
                color = RoyalGoldBright,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        if (isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = ArcadeCrimson,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ArcadeGoldTop)
                ) {
                    Text(
                        text = "PAUSED",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArcadeBottomDock(
    onVipClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onPlayNowClick: () -> Unit,
    onFreeChipsClick: () -> Unit,
    onReferClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
    ) {
        // Curved glossy blue & gold dock rail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 6.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(Brush.verticalGradient(listOf(ArcadeBlueTop, ArcadeBlueDeep)))
                .border(
                    width = 2.dp,
                    color = ArcadeGoldTop,
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DockActionItem(Icons.Default.WorkspacePremium, "VIP", onVipClick, "dock_vip")
                DockActionItem(Icons.Default.History, "HISTORY", onHistoryClick, "dock_history")
                Spacer(modifier = Modifier.width(86.dp))
                DockActionItem(Icons.Default.CardGiftcard, "FREE CHIPS", onFreeChipsClick, "dock_free_chips")
                DockActionItem(Icons.Default.GroupAdd, "REFER", onReferClick, "dock_refer")
            }
        }

        // Elevated Center Golden CTA ("PLAY NOW" instead of real-money "MAKE MONEY")
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .shadow(10.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldMid, ArcadeGoldDark)))
                .border(2.dp, Color.White, RoundedCornerShape(18.dp))
                .clickable { onPlayNowClick() }
                .testTag("play_now_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                PokerChipBadge(amount = 100, size = 20.dp)
                Text(
                    text = "PLAY NOW",
                    color = TextOnGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun DockActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = ArcadeGoldTop,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
