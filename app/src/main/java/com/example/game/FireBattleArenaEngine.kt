package com.example.game

import com.example.data.ArmoryItemEntity
import com.example.data.PlayerProfile
import com.example.model.ArenaMode
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

const val ARENA_WORLD_SIZE = 1000f

enum class EnemyKind(
    val radius: Float,
    val baseHp: Float,
    val speed: Float,
    val contactDamage: Float,
    val coinDrop: Int,
    val shoots: Boolean
) {
    SCOUT(radius = 20f, baseHp = 28f, speed = 138f, contactDamage = 12f, coinDrop = 5, shoots = false),
    BRUTE(radius = 27f, baseHp = 74f, speed = 82f, contactDamage = 18f, coinDrop = 12, shoots = true),
    BOSS(radius = 42f, baseHp = 270f, speed = 64f, contactDamage = 26f, coinDrop = 45, shoots = true)
}

enum class DropKind {
    COIN,
    MEDKIT,
    OVERDRIVE
}

data class ArenaEnemy(
    val id: Int,
    val kind: EnemyKind,
    val x: Float,
    val y: Float,
    val hp: Float,
    val maxHp: Float,
    val shootTimer: Float = 1.5f
)

data class ArenaProjectile(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val fromPlayer: Boolean,
    val damage: Float,
    val radius: Float,
    val ttl: Float = 2.2f
)

data class ArenaDrop(
    val id: Int,
    val kind: DropKind,
    val x: Float,
    val y: Float,
    val value: Int,
    val ttl: Float = 14f
)

data class ArenaSpark(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val colorHex: Long,
    val life: Float,
    val maxLife: Float
)

data class ArenaSimulationState(
    val playerX: Float = 500f,
    val playerY: Float = 500f,
    val playerHp: Float = 100f,
    val playerMaxHp: Float = 100f,
    val playerAngle: Float = 0f,
    val wave: Int = 1,
    val totalWaves: Int = 3,
    val waveBannerTimer: Float = 1.8f,
    val kills: Int = 0,
    val coinsCollected: Int = 0,
    val elapsedSeconds: Float = 0f,
    val safeZoneRadius: Float = 540f,
    val novaCooldown: Float = 0f,
    val novaWaveRadius: Float = 0f,
    val overdriveTimer: Float = 0f,
    val hitFlashTimer: Float = 0f,
    val enemies: List<ArenaEnemy> = emptyList(),
    val projectiles: List<ArenaProjectile> = emptyList(),
    val drops: List<ArenaDrop> = emptyList(),
    val sparks: List<ArenaSpark> = emptyList(),
    val isFinished: Boolean = false,
    val victory: Boolean = false,
    val primaryColorHex: Long = 0xFFFF5722,
    val accentColorHex: Long = 0xFFFFB300
)

class FireBattleArenaEngine(
    private val mode: ArenaMode,
    profile: PlayerProfile,
    equippedSkin: ArmoryItemEntity?,
    private val coinMultiplier: Float = mode.coinMultiplier,
    private val totalWaves: Int = mode.totalWaves
) {
    private var nextId = 1
    private var fireCooldown = 0f
    private var burnTickTimer = 0f
    private var pendingSpawns = 0
    private var spawnTimer = 0.5f

    private val skinId = equippedSkin?.id ?: "skin_ember"
    private val maxHp = 100f + (profile.shieldLevel - 1) * 25f + (if (skinId == "skin_inferno") 30f else 0f)
    private val moveSpeed = 245f * (if (skinId == "skin_solar") 1.12f else 1.0f)
    private val baseFireInterval =
        0.34f / (1f + (profile.blasterLevel - 1) * 0.14f) / (if (skinId == "skin_cyber") 1.18f else 1.0f)
    private val boltDamage = 18f + (profile.blasterLevel - 1) * 5f
    private val twinShot = skinId == "skin_inferno" || profile.blasterLevel >= 4
    private val magnetRadius = 85f + (profile.magnetLevel - 1) * 32f

    var state = ArenaSimulationState(
        playerHp = maxHp,
        playerMaxHp = maxHp,
        totalWaves = totalWaves,
        primaryColorHex = equippedSkin?.primaryColorHex ?: 0xFFFF5722,
        accentColorHex = equippedSkin?.accentColorHex ?: 0xFFFFB300
    )
        private set

    init {
        prepareWave(1)
    }

    private fun prepareWave(waveNum: Int) {
        val count = 4 + waveNum * 2 + (if (mode == ArenaMode.SURVIVAL_RUSH) 2 else 0)
        pendingSpawns = count
        spawnTimer = 0.25f
        val targetZone = (540f - (waveNum - 1) * 48f).coerceAtLeast(310f)
        state = state.copy(
            wave = waveNum,
            waveBannerTimer = 1.6f,
            safeZoneRadius = targetZone
        )
        if (waveNum == totalWaves && mode != ArenaMode.SKIRMISH) {
            spawnEnemy(EnemyKind.BOSS)
        }
    }

    private fun spawnEnemy(kind: EnemyKind) {
        val angle = Random.nextFloat() * (2f * Math.PI.toFloat())
        val dist = 420f + Random.nextFloat() * 70f
        val ex = (500f + cos(angle) * dist).coerceIn(45f, ARENA_WORLD_SIZE - 45f)
        val ey = (500f + sin(angle) * dist).coerceIn(45f, ARENA_WORLD_SIZE - 45f)
        val hpScale = 1f + (state.wave - 1) * 0.2f + (if (mode == ArenaMode.SURVIVAL_RUSH) 0.2f else 0f)
        val enemy = ArenaEnemy(
            id = nextId++,
            kind = kind,
            x = ex,
            y = ey,
            hp = kind.baseHp * hpScale,
            maxHp = kind.baseHp * hpScale,
            shootTimer = 1.2f + Random.nextFloat() * 1.4f
        )
        state = state.copy(enemies = state.enemies + enemy)
    }

    fun triggerNovaBlast() {
        if (state.isFinished || state.novaCooldown > 0f) return
        val novaDamage = 65f + boltDamage * 1.5f
        val novaRadius = 230f
        val updatedEnemies = mutableListOf<ArenaEnemy>()
        val newDrops = state.drops.toMutableList()
        val newSparks = state.sparks.toMutableList()
        var killsDelta = 0

        for (enemy in state.enemies) {
            val dx = enemy.x - state.playerX
            val dy = enemy.y - state.playerY
            val dist = hypot(dx, dy)
            if (dist <= novaRadius) {
                val remaining = enemy.hp - novaDamage
                if (remaining <= 0f) {
                    killsDelta++
                    spawnDeathRewards(enemy, newDrops, newSparks)
                } else {
                    val push = if (dist > 1f) 75f / dist else 0f
                    updatedEnemies += enemy.copy(
                        hp = remaining,
                        x = (enemy.x + dx * push).coerceIn(30f, ARENA_WORLD_SIZE - 30f),
                        y = (enemy.y + dy * push).coerceIn(30f, ARENA_WORLD_SIZE - 30f)
                    )
                }
            } else {
                updatedEnemies += enemy
            }
        }

        // Clear nearby enemy projectiles
        val survivingProjectiles = state.projectiles.filter {
            it.fromPlayer || hypot(it.x - state.playerX, it.y - state.playerY) > novaRadius
        }

        repeat(16) { idx ->
            val a = (idx / 16f) * 2f * Math.PI.toFloat()
            newSparks += ArenaSpark(
                x = state.playerX,
                y = state.playerY,
                vx = cos(a) * 260f,
                vy = sin(a) * 260f,
                colorHex = 0xFFFFB300,
                life = 0.45f,
                maxLife = 0.45f
            )
        }

        state = state.copy(
            novaCooldown = 7.5f,
            novaWaveRadius = 24f,
            enemies = updatedEnemies,
            projectiles = survivingProjectiles,
            drops = newDrops,
            sparks = newSparks,
            kills = state.kills + killsDelta
        )
    }

    fun step(dtRaw: Float, joyX: Float, joyY: Float) {
        if (state.isFinished) return
        val dt = dtRaw.coerceIn(0.001f, 0.05f)

        // Move player
        val mag = hypot(joyX, joyY)
        val nx = if (mag > 0.05f) joyX / mag.coerceAtLeast(1f) else 0f
        val ny = if (mag > 0.05f) joyY / mag.coerceAtLeast(1f) else 0f
        val px = (state.playerX + nx * moveSpeed * dt).coerceIn(28f, ARENA_WORLD_SIZE - 28f)
        val py = (state.playerY + ny * moveSpeed * dt).coerceIn(28f, ARENA_WORLD_SIZE - 28f)

        var hp = state.playerHp
        var hitFlash = (state.hitFlashTimer - dt).coerceAtLeast(0f)
        val overdrive = (state.overdriveTimer - dt).coerceAtLeast(0f)
        val novaCd = (state.novaCooldown - dt).coerceAtLeast(0f)
        val novaWave = if (state.novaWaveRadius > 0f && state.novaWaveRadius < 245f) {
            state.novaWaveRadius + 680f * dt
        } else 0f

        // Firestorm outside safe zone burn check
        val distFromCenter = hypot(px - 500f, py - 500f)
        burnTickTimer += dt
        if (distFromCenter > state.safeZoneRadius && burnTickTimer >= 0.6f) {
            burnTickTimer = 0f
            hp -= 6f
            hitFlash = 0.2f
        }

        // Spawn wave enemies gradually
        val mutableEnemies = state.enemies.toMutableList()
        if (pendingSpawns > 0) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val kind = if (pendingSpawns % 3 == 0 && state.wave >= 2) EnemyKind.BRUTE else EnemyKind.SCOUT
                val angle = Random.nextFloat() * (2f * Math.PI.toFloat())
                val dist = 420f + Random.nextFloat() * 65f
                val ex = (500f + cos(angle) * dist).coerceIn(45f, ARENA_WORLD_SIZE - 45f)
                val ey = (500f + sin(angle) * dist).coerceIn(45f, ARENA_WORLD_SIZE - 45f)
                val hpScale = 1f + (state.wave - 1) * 0.2f + (if (mode == ArenaMode.SURVIVAL_RUSH) 0.2f else 0f)
                mutableEnemies += ArenaEnemy(
                    id = nextId++,
                    kind = kind,
                    x = ex,
                    y = ey,
                    hp = kind.baseHp * hpScale,
                    maxHp = kind.baseHp * hpScale,
                    shootTimer = 1.2f + Random.nextFloat() * 1.2f
                )
                pendingSpawns--
                spawnTimer = (0.85f - state.wave * 0.08f).coerceAtLeast(0.32f)
            }
        }

        // Auto-aim & fire player bolts at nearest enemy
        val mutableProjectiles = state.projectiles.toMutableList()
        fireCooldown -= dt
        var playerAngle = state.playerAngle
        val nearest = mutableEnemies.minByOrNull { hypot(it.x - px, it.y - py) }
        if (nearest != null) {
            val aimAngle = atan2(nearest.y - py, nearest.x - px)
            playerAngle = aimAngle
            val interval = if (overdrive > 0f) baseFireInterval * 0.52f else baseFireInterval
            if (fireCooldown <= 0f && hypot(nearest.x - px, nearest.y - py) < 620f) {
                fireCooldown = interval
                val boltSpeed = 620f
                if (twinShot) {
                    val spread = 0.09f
                    mutableProjectiles += ArenaProjectile(
                        x = px + cos(aimAngle - spread) * 20f,
                        y = py + sin(aimAngle - spread) * 20f,
                        vx = cos(aimAngle - spread) * boltSpeed,
                        vy = sin(aimAngle - spread) * boltSpeed,
                        fromPlayer = true,
                        damage = boltDamage * 0.8f,
                        radius = 7f
                    )
                    mutableProjectiles += ArenaProjectile(
                        x = px + cos(aimAngle + spread) * 20f,
                        y = py + sin(aimAngle + spread) * 20f,
                        vx = cos(aimAngle + spread) * boltSpeed,
                        vy = sin(aimAngle + spread) * boltSpeed,
                        fromPlayer = true,
                        damage = boltDamage * 0.8f,
                        radius = 7f
                    )
                } else {
                    mutableProjectiles += ArenaProjectile(
                        x = px + cos(aimAngle) * 22f,
                        y = py + sin(aimAngle) * 22f,
                        vx = cos(aimAngle) * boltSpeed,
                        vy = sin(aimAngle) * boltSpeed,
                        fromPlayer = true,
                        damage = boltDamage,
                        radius = 8f
                    )
                }
            }
        } else if (mag > 0.1f) {
            playerAngle = atan2(ny, nx)
        }

        // Update enemies & enemy shooting
        val movedEnemies = mutableListOf<ArenaEnemy>()
        for (enemy in mutableEnemies) {
            val dx = px - enemy.x
            val dy = py - enemy.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            val ex = (enemy.x + (dx / dist) * enemy.kind.speed * dt).coerceIn(24f, ARENA_WORLD_SIZE - 24f)
            val ey = (enemy.y + (dy / dist) * enemy.kind.speed * dt).coerceIn(24f, ARENA_WORLD_SIZE - 24f)

            var sTimer = enemy.shootTimer - dt
            if (enemy.kind.shoots && sTimer <= 0f && dist < 520f) {
                sTimer = if (enemy.kind == EnemyKind.BOSS) 1.35f else 2.1f
                val angleToPlayer = atan2(dy, dx)
                val shots = if (enemy.kind == EnemyKind.BOSS) listOf(-0.22f, 0f, 0.22f) else listOf(0f)
                shots.forEach { offset ->
                    val a = angleToPlayer + offset
                    mutableProjectiles += ArenaProjectile(
                        x = ex,
                        y = ey,
                        vx = cos(a) * 270f,
                        vy = sin(a) * 270f,
                        fromPlayer = false,
                        damage = if (enemy.kind == EnemyKind.BOSS) 16f else 11f,
                        radius = 8f,
                        ttl = 2.6f
                    )
                }
            }

            // Contact check
            if (dist < enemy.kind.radius + 20f) {
                hp -= enemy.kind.contactDamage * dt * 1.6f
                hitFlash = 0.18f
            }
            movedEnemies += enemy.copy(x = ex, y = ey, shootTimer = sTimer)
        }

        // Update projectiles & collisions
        val nextProjectiles = mutableListOf<ArenaProjectile>()
        val survivingEnemies = movedEnemies.toMutableList()
        val mutableDrops = state.drops.toMutableList()
        val mutableSparks = state.sparks.toMutableList()
        var killsDelta = 0

        for (proj in mutableProjectiles) {
            val nxP = proj.x + proj.vx * dt
            val nyP = proj.y + proj.vy * dt
            val nTtl = proj.ttl - dt
            if (nTtl <= 0f || nxP < 0f || nxP > ARENA_WORLD_SIZE || nyP < 0f || nyP > ARENA_WORLD_SIZE) {
                continue
            }
            if (proj.fromPlayer) {
                var hitIndex = -1
                for (i in survivingEnemies.indices) {
                    val e = survivingEnemies[i]
                    if (hypot(nxP - e.x, nyP - e.y) <= e.kind.radius + proj.radius) {
                        hitIndex = i
                        break
                    }
                }
                if (hitIndex >= 0) {
                    val target = survivingEnemies[hitIndex]
                    val remHp = target.hp - proj.damage
                    mutableSparks += ArenaSpark(
                        x = nxP,
                        y = nyP,
                        vx = (Random.nextFloat() - 0.5f) * 140f,
                        vy = (Random.nextFloat() - 0.5f) * 140f,
                        colorHex = 0xFFFF7A2F,
                        life = 0.25f,
                        maxLife = 0.25f
                    )
                    if (remHp <= 0f) {
                        survivingEnemies.removeAt(hitIndex)
                        killsDelta++
                        spawnDeathRewards(target, mutableDrops, mutableSparks)
                    } else {
                        survivingEnemies[hitIndex] = target.copy(hp = remHp)
                    }
                } else {
                    nextProjectiles += proj.copy(x = nxP, y = nyP, ttl = nTtl)
                }
            } else {
                if (hypot(nxP - px, nyP - py) <= 20f + proj.radius) {
                    hp -= proj.damage
                    hitFlash = 0.22f
                } else {
                    nextProjectiles += proj.copy(x = nxP, y = nyP, ttl = nTtl)
                }
            }
        }

        // Update drops & magnet collection
        val nextDrops = mutableListOf<ArenaDrop>()
        var coinsGain = 0
        var newOverdrive = overdrive
        for (drop in mutableDrops) {
            val nTtl = drop.ttl - dt
            if (nTtl <= 0f) continue
            val dx = px - drop.x
            val dy = py - drop.y
            val dist = hypot(dx, dy)
            var dX = drop.x
            var dY = drop.y
            if (dist < magnetRadius && dist > 1f) {
                val pull = 360f * dt
                dX += (dx / dist) * pull
                dY += (dy / dist) * pull
            }
            if (hypot(px - dX, py - dY) < 28f) {
                when (drop.kind) {
                    DropKind.COIN -> coinsGain += drop.value
                    DropKind.MEDKIT -> hp = (hp + drop.value).coerceAtMost(maxHp)
                    DropKind.OVERDRIVE -> newOverdrive = 4.5f
                }
            } else {
                nextDrops += drop.copy(x = dX, y = dY, ttl = nTtl)
            }
        }

        // Update sparks
        val nextSparks = mutableSparks.mapNotNull { spark ->
            val rem = spark.life - dt
            if (rem <= 0f) null
            else spark.copy(
                x = spark.x + spark.vx * dt,
                y = spark.y + spark.vy * dt,
                life = rem
            )
        }

        state = state.copy(
            playerX = px,
            playerY = py,
            playerHp = hp.coerceAtLeast(0f),
            playerAngle = playerAngle,
            waveBannerTimer = (state.waveBannerTimer - dt).coerceAtLeast(0f),
            kills = state.kills + killsDelta,
            coinsCollected = state.coinsCollected + coinsGain,
            elapsedSeconds = state.elapsedSeconds + dt,
            novaCooldown = novaCd,
            novaWaveRadius = novaWave,
            overdriveTimer = newOverdrive,
            hitFlashTimer = hitFlash,
            enemies = survivingEnemies,
            projectiles = nextProjectiles,
            drops = nextDrops,
            sparks = nextSparks
        )

        // Check death or wave completion
        if (state.playerHp <= 0f) {
            state = state.copy(isFinished = true, victory = false)
            return
        }
        if (pendingSpawns == 0 && state.enemies.isEmpty()) {
            if (state.wave < totalWaves) {
                prepareWave(state.wave + 1)
            } else {
                state = state.copy(isFinished = true, victory = true)
            }
        }
    }

    private fun spawnDeathRewards(
        enemy: ArenaEnemy,
        drops: MutableList<ArenaDrop>,
        sparks: MutableList<ArenaSpark>
    ) {
        val coinCluster = if (enemy.kind == EnemyKind.BOSS) 4 else 1
        val coinVal = ((enemy.kind.coinDrop * coinMultiplier) / coinCluster).toInt().coerceAtLeast(3)
        repeat(coinCluster) {
            drops += ArenaDrop(
                id = nextId++,
                kind = DropKind.COIN,
                x = (enemy.x + (Random.nextFloat() - 0.5f) * 32f).coerceIn(30f, ARENA_WORLD_SIZE - 30f),
                y = (enemy.y + (Random.nextFloat() - 0.5f) * 32f).coerceIn(30f, ARENA_WORLD_SIZE - 30f),
                value = coinVal
            )
        }
        val roll = Random.nextFloat()
        if (roll < 0.16f) {
            drops += ArenaDrop(
                id = nextId++,
                kind = DropKind.MEDKIT,
                x = enemy.x,
                y = enemy.y,
                value = 24
            )
        } else if (roll < 0.25f) {
            drops += ArenaDrop(
                id = nextId++,
                kind = DropKind.OVERDRIVE,
                x = enemy.x,
                y = enemy.y,
                value = 1
            )
        }
        repeat(8) { idx ->
            val a = (idx / 8f) * 2f * Math.PI.toFloat()
            sparks += ArenaSpark(
                x = enemy.x,
                y = enemy.y,
                vx = cos(a) * 180f,
                vy = sin(a) * 180f,
                colorHex = if (enemy.kind == EnemyKind.BOSS) 0xFFFFD54F else 0xFFFF3D57,
                life = 0.35f,
                maxLife = 0.35f
            )
        }
    }
}
