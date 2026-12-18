package com.example

import com.example.data.PlayerProfile
import com.example.game.FireBattleArenaEngine
import com.example.model.ArenaMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FireBattleEngineTest {

    @Test
    fun `arena engine moves player and triggers nova cooldown`() {
        val engine = FireBattleArenaEngine(
            mode = ArenaMode.SKIRMISH,
            profile = PlayerProfile(blasterLevel = 2, shieldLevel = 2),
            equippedSkin = null
        )

        val startX = engine.state.playerX
        repeat(15) {
            engine.step(0.03f, 1f, 0f)
        }
        assertTrue("Player should move right", engine.state.playerX > startX)
        assertTrue("Enemies should spawn in wave 1", engine.state.enemies.isNotEmpty())

        engine.triggerNovaBlast()
        assertTrue("Nova blast should go on cooldown", engine.state.novaCooldown > 0f)
        assertEquals(1, engine.state.wave)
    }
}
