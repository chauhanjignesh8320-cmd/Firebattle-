package com.example.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ArmoryItemEntity
import com.example.data.PlayerProfile
import com.example.model.ArenaMode
import com.example.ui.MatchSummary
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmberRed
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameBright
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ArenaScreen(
    mode: ArenaMode,
    coinMultiplier: Float,
    totalWaves: Int,
    profile: PlayerProfile,
    equippedSkin: ArmoryItemEntity?,
    matchSummary: MatchSummary?,
    onMatchFinished: (wavesCleared: Int, kills: Int, arenaCoins: Int, victory: Boolean, durationSec: Int) -> Unit,
    onPlayAgain: () -> Unit,
    onExitArena: () -> Unit
) {
    var engine by remember(mode, coinMultiplier, totalWaves, profile.equippedSkinId, profile.blasterLevel, profile.shieldLevel, profile.magnetLevel) {
        mutableStateOf(FireBattleArenaEngine(mode, profile, equippedSkin, coinMultiplier, totalWaves))
    }
    var simState by remember { mutableStateOf(engine.state) }
    var isPaused by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var reportedFinish by remember { mutableStateOf(false) }

    var joyOrigin by remember { mutableStateOf<Offset?>(null) }
    var joyCurrent by remember { mutableStateOf<Offset?>(null) }
    var joyVector by remember { mutableStateOf(Offset.Zero) }

    BackHandler {
        if (simState.isFinished) {
            onExitArena()
        } else {
            isPaused = true
            showExitConfirm = true
        }
    }

    LaunchedEffect(engine, isPaused) {
        var lastNanos = 0L
        while (!simState.isFinished && !isPaused) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    engine.step(dt, joyVector.x, joyVector.y)
                    simState = engine.state
                }
                lastNanos = frameNanos
            }
        }
    }

    LaunchedEffect(simState.isFinished) {
        if (simState.isFinished && !reportedFinish) {
            reportedFinish = true
            val wavesCleared = if (simState.victory) simState.totalWaves else (simState.wave - 1).coerceAtLeast(0)
            onMatchFinished(
                wavesCleared,
                simState.kills,
                simState.coinsCollected,
                simState.victory,
                simState.elapsedSeconds.toInt().coerceAtLeast(1)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Interactive Arena Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isPaused, simState.isFinished) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            joyOrigin = startOffset
                            joyCurrent = startOffset
                            joyVector = Offset.Zero
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val origin = joyOrigin ?: change.position
                            val delta = change.position - origin
                            val maxRadius = 110f
                            val dist = hypot(delta.x, delta.y)
                            val clamped = if (dist > maxRadius && dist > 0f) {
                                Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                            } else {
                                delta
                            }
                            joyCurrent = origin + clamped
                            joyVector = Offset(clamped.x / maxRadius, clamped.y / maxRadius)
                        },
                        onDragEnd = {
                            joyOrigin = null
                            joyCurrent = null
                            joyVector = Offset.Zero
                        },
                        onDragCancel = {
                            joyOrigin = null
                            joyCurrent = null
                            joyVector = Offset.Zero
                        }
                    )
                }
        ) {
            val boardSize = min(size.width, size.height)
            val offsetX = (size.width - boardSize) / 2f
            val offsetY = (size.height - boardSize) / 2f
            val scale = boardSize / ARENA_WORLD_SIZE

            fun toScreen(wx: Float, wy: Float) = Offset(offsetX + wx * scale, offsetY + wy * scale)

            // Arena background & volcanic grid
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A1625), Color(0xFF0A0B10)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = boardSize * 0.72f
                )
            )

            // Arena boundary
            drawRect(
                color = Color(0xFF1F2334),
                topLeft = Offset(offsetX, offsetY),
                size = Size(boardSize, boardSize),
                style = Stroke(width = 3f)
            )

            val gridStep = 100f * scale
            for (i in 1..9) {
                val p = i * gridStep
                drawLine(
                    color = Color(0x18FFFFFF),
                    start = Offset(offsetX + p, offsetY),
                    end = Offset(offsetX + p, offsetY + boardSize),
                    strokeWidth = 1f
                )
                drawLine(
                    color = Color(0x18FFFFFF),
                    start = Offset(offsetX, offsetY + p),
                    end = Offset(offsetX + boardSize, offsetY + p),
                    strokeWidth = 1f
                )
            }

            // Firestorm safe zone ring
            val centerPt = toScreen(500f, 500f)
            val safeRadiusPx = simState.safeZoneRadius * scale
            drawCircle(
                color = Color(0x28FF3D00),
                radius = boardSize * 0.65f,
                center = centerPt,
                style = Stroke(width = (boardSize * 0.65f - safeRadiusPx).coerceAtLeast(4f) * 2f)
            )
            drawCircle(
                color = FlameOrange,
                radius = safeRadiusPx,
                center = centerPt,
                style = Stroke(width = 4f)
            )

            // Nova Blast expanding shockwave
            if (simState.novaWaveRadius > 0f) {
                val pScreen = toScreen(simState.playerX, simState.playerY)
                drawCircle(
                    color = MoltenAmber.copy(alpha = 0.75f),
                    radius = simState.novaWaveRadius * scale,
                    center = pScreen,
                    style = Stroke(width = 10f)
                )
            }

            // Drops (FireCoins, Medkits, Overdrive)
            simState.drops.forEach { drop ->
                val pt = toScreen(drop.x, drop.y)
                when (drop.kind) {
                    DropKind.COIN -> {
                        drawCircle(color = Color(0x44FFD54F), radius = 16f * scale, center = pt)
                        drawCircle(color = FireCoinGold, radius = 10f * scale, center = pt)
                        drawCircle(color = Color(0xFFB26A00), radius = 5f * scale, center = pt)
                    }
                    DropKind.MEDKIT -> {
                        drawCircle(color = Color(0x4000E676), radius = 16f * scale, center = pt)
                        drawCircle(color = EmeraldSafe, radius = 10f * scale, center = pt)
                    }
                    DropKind.OVERDRIVE -> {
                        drawCircle(color = Color(0x4400E5FF), radius = 16f * scale, center = pt)
                        drawCircle(color = CyanPulse, radius = 10f * scale, center = pt)
                    }
                }
            }

            // Projectiles
            simState.projectiles.forEach { proj ->
                val pt = toScreen(proj.x, proj.y)
                val color = if (proj.fromPlayer) MoltenAmber else EmberRed
                drawCircle(color = color.copy(alpha = 0.35f), radius = proj.radius * 1.9f * scale, center = pt)
                drawCircle(color = color, radius = proj.radius * scale, center = pt)
            }

            // Enemies
            simState.enemies.forEach { enemy ->
                val pt = toScreen(enemy.x, enemy.y)
                val r = enemy.kind.radius * scale
                val baseColor = when (enemy.kind) {
                    EnemyKind.SCOUT -> EmberRed
                    EnemyKind.BRUTE -> Color(0xFFFF6D00)
                    EnemyKind.BOSS -> Color(0xFFFF1744)
                }
                drawCircle(color = baseColor.copy(alpha = 0.28f), radius = r * 1.45f, center = pt)
                if (enemy.kind == EnemyKind.SCOUT) {
                    val path = Path().apply {
                        moveTo(pt.x, pt.y - r)
                        lineTo(pt.x + r, pt.y)
                        lineTo(pt.x, pt.y + r)
                        lineTo(pt.x - r, pt.y)
                        close()
                    }
                    drawPath(path, color = baseColor)
                } else {
                    drawCircle(color = baseColor, radius = r, center = pt)
                    drawCircle(color = ObsidianBg, radius = r * 0.45f, center = pt)
                }

                // Enemy health bar
                val hpRatio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)
                val barW = r * 2.1f
                drawRect(
                    color = Color(0xAA000000),
                    topLeft = Offset(pt.x - barW / 2f, pt.y - r - 10f),
                    size = Size(barW, 5f)
                )
                drawRect(
                    color = if (enemy.kind == EnemyKind.BOSS) MoltenAmber else EmberRed,
                    topLeft = Offset(pt.x - barW / 2f, pt.y - r - 10f),
                    size = Size(barW * hpRatio, 5f)
                )
            }

            // Sparks
            simState.sparks.forEach { spark ->
                val pt = toScreen(spark.x, spark.y)
                val alpha = (spark.life / spark.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(spark.colorHex).copy(alpha = alpha),
                    radius = 5f * scale,
                    center = pt
                )
            }

            // Player Striker
            val pPt = toScreen(simState.playerX, simState.playerY)
            val pRadius = 21f * scale
            val primaryColor = if (simState.hitFlashTimer > 0f) Color.White else Color(simState.primaryColorHex)
            val accentColor = Color(simState.accentColorHex)

            if (simState.overdriveTimer > 0f) {
                drawCircle(color = CyanPulse.copy(alpha = 0.28f), radius = pRadius * 1.85f, center = pPt)
            }
            drawCircle(color = primaryColor.copy(alpha = 0.26f), radius = pRadius * 1.55f, center = pPt)

            rotate(degrees = Math.toDegrees(simState.playerAngle.toDouble()).toFloat(), pivot = pPt) {
                val ship = Path().apply {
                    moveTo(pPt.x + pRadius * 1.25f, pPt.y)
                    lineTo(pPt.x - pRadius * 0.9f, pPt.y - pRadius * 0.85f)
                    lineTo(pPt.x - pRadius * 0.45f, pPt.y)
                    lineTo(pPt.x - pRadius * 0.9f, pPt.y + pRadius * 0.85f)
                    close()
                }
                drawPath(ship, color = primaryColor)
                drawCircle(color = accentColor, radius = pRadius * 0.34f, center = pPt)
            }

            // Virtual Joystick indicator
            val origin = joyOrigin
            val current = joyCurrent
            if (origin != null && current != null) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = 90f,
                    center = origin,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = FlameBright.copy(alpha = 0.65f),
                    radius = 34f,
                    center = current
                )
            }
        }

        // Top Tactical HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianCard.copy(alpha = 0.9f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E344B))
                ) {
                    IconButton(
                        onClick = {
                            isPaused = true
                            showExitConfirm = true
                        },
                        modifier = Modifier.testTag("arena_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit arena",
                            tint = TextPrimary
                        )
                    }
                }

                // Wave & Coin Pill
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ObsidianCard.copy(alpha = 0.92f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FlameOrange.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = FlameOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Wave ${simState.wave}/${simState.totalWaves}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = FireCoinGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+${simState.coinsCollected}",
                                style = MaterialTheme.typography.labelLarge,
                                color = FireCoinGold
                            )
                        }
                        Text(
                            text = "${simState.kills} KO",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanPulse
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = ObsidianCard.copy(alpha = 0.9f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E344B))
                ) {
                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier.testTag("arena_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "Resume" else "Pause",
                            tint = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // HP Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Health",
                    tint = EmeraldSafe,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = { (simState.playerHp / simState.playerMaxHp).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (simState.playerHp < simState.playerMaxHp * 0.3f) EmberRed else EmeraldSafe,
                    trackColor = ObsidianElevated
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${simState.playerHp.toInt()}/${simState.playerMaxHp.toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }

        // Wave Banner
        AnimatedVisibility(
            visible = simState.waveBannerTimer > 0f && !simState.isFinished,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 140.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard.copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, FlameOrange)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WAVE ${simState.wave}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FlameBright
                    )
                    Text(
                        text = if (simState.wave == simState.totalWaves) "FINAL INFERNO ASSAULT!" else "Collect FireCoins & stay inside the ring",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Drag hint + Nova Blast Skill Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianSurface.copy(alpha = 0.78f)
            ) {
                Text(
                    text = "Drag anywhere to move • Auto-fire active",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            val novaReady = simState.novaCooldown <= 0f
            Button(
                onClick = { engine.triggerNovaBlast() },
                enabled = novaReady && !isPaused && !simState.isFinished,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (novaReady) FlameOrange else ObsidianElevated,
                    contentColor = ObsidianBg,
                    disabledContainerColor = ObsidianCard,
                    disabledContentColor = TextSecondary
                ),
                modifier = Modifier
                    .size(74.dp)
                    .border(2.dp, if (novaReady) FireCoinGold else ObsidianElevated, CircleShape)
                    .testTag("nova_blast_button")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Nova Blast",
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (novaReady) "NOVA" else "${simState.novaCooldown.toInt() + 1}s",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Pause Overlay
        if (isPaused && !simState.isFinished && !showExitConfirm) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB0A0B10)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("ARENA PAUSED", style = MaterialTheme.typography.headlineMedium, color = FlameBright)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { isPaused = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg)
                        ) {
                            Text("Resume Battle")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onExitArena,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Retreat to Hub")
                        }
                    }
                }
            }
        }

        // Match Result Overlay
        if (simState.isFinished && matchSummary != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC0A0B10)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = MaterialTheme.shapes.extraLarge,
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (matchSummary.victory) FireCoinGold else EmberRed
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (matchSummary.victory) "ARENA VICTORY!" else "STRIKER DOWN",
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (matchSummary.victory) FireCoinGold else EmberRed,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = matchSummary.mode.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = ObsidianElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryStatRow("Waves Cleared", "${matchSummary.wavesCleared}/${matchSummary.totalWaves}")
                                SummaryStatRow("Bots Defeated", "${matchSummary.kills}")
                                SummaryStatRow("Arena Coins Picked", "+${matchSummary.arenaCoins} FC", FireCoinGold)
                                SummaryStatRow("Wave & Clear Bonus", "+${matchSummary.bonusCoins} FC", MoltenAmber)
                                Spacer(modifier = Modifier.height(4.dp))
                                SummaryStatRow(
                                    "Total Credited",
                                    "+${matchSummary.totalCoinsEarned} FireCoins",
                                    FireCoinGold,
                                    bold = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("play_again_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Battle Again")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = onExitArena,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("return_hub_button")
                        ) {
                            Text("Return to FireBattle Hub")
                        }
                    }
                }
            }
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = {
                    showExitConfirm = false
                    isPaused = false
                },
                containerColor = ObsidianCard,
                title = { Text("Retreat from Arena?", color = TextPrimary) },
                text = {
                    Text(
                        "Leaving early forfeits wave completion rewards for this match.",
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitConfirm = false
                            onExitArena()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberRed)
                    ) {
                        Text("Retreat")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showExitConfirm = false
                        isPaused = false
                    }) {
                        Text("Keep Fighting")
                    }
                }
            )
        }
    }
}

@Composable
private fun SummaryStatRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
            color = valueColor
        )
    }
}
