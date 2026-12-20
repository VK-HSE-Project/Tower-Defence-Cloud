package com.example.vkproj.game.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    private val route = GameRoute(
        "main",
        listOf(GamePoint(1.0, 1.0), GamePoint(1.0, 5.0), GamePoint(5.0, 5.0)),
    )
    private val map = GameMap(10.0, 10.0, listOf(route))
    private val enemy = EnemySpec("mob-1", "photo-1", "main", speed = 2.0)
    private val engine = GameEngine(map, listOf(enemy))

    @Test
    fun stepBeforeStartDoesNothing() {
        val state = engine.step(0.5).state

        assertEquals(GameStatus.READY, state.status)
        assertEquals(0.0, state.elapsedSeconds, 0.0)
        assertEquals(GamePoint(1.0, 1.0), state.enemies.single().position)
    }

    @Test
    fun enemyMovesOneCellInHalfASecond() {
        engine.start()
        val state = engine.step(0.5).state

        assertEquals(GameStatus.RUNNING, state.status)
        assertEquals(0.5, state.elapsedSeconds, 0.0)
        assertEquals(GamePoint(1.0, 2.0), state.enemies.single().position)
    }

    @Test
    fun enemyContinuesAfterTurnInSameStep() {
        engine.start()
        val state = engine.step(2.5).state

        assertEquals(GamePoint(2.0, 5.0), state.enemies.single().position)
    }

    @Test
    fun reachingBaseFinishesGameAndReportsEnemyOnlyOnce() {
        engine.start()
        val result = engine.step(4.0)

        assertEquals(GameStatus.FINISHED, result.state.status)
        assertTrue(result.state.enemies.isEmpty())
        assertEquals(listOf(EnemyReachedBase("mob-1", "photo-1")), result.reachedBase)

        val next = engine.step(0.5)
        assertTrue(next.reachedBase.isEmpty())
        assertEquals(result.reachedBase, next.state.reachedBase)
    }

    @Test
    fun gameContinuesWhileAnotherEnemyIsMoving() {
        val slowEnemy = EnemySpec("mob-2", "photo-2", "main", speed = 1.0)
        val game = GameEngine(map, listOf(enemy, slowEnemy))
        game.start()
        val state = game.step(4.0).state

        assertEquals(GameStatus.RUNNING, state.status)
        assertEquals("mob-1", state.reachedBase.single().enemyId)
        assertEquals("mob-2", state.enemies.single().id)
        assertEquals(GamePoint(1.0, 5.0), state.enemies.single().position)
    }

    @Test
    fun resetRestoresInitialState() {
        val initial = engine.snapshot()
        engine.start()
        engine.step(4.0)

        assertEquals(initial, engine.reset())
    }

    @Test
    fun negativeTimeStepIsRejected() {
        engine.start()
        assertThrows(IllegalArgumentException::class.java) {
            engine.step(-0.5)
        }
    }
}
