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
    fun severalStepsGiveSameResultAsOneLongStep() {
        engine.start()
        val oneStep = engine.step(2.5).state

        engine.reset()
        engine.start()
        repeat(5) { engine.step(0.5) }

        assertEquals(oneStep, engine.snapshot())
    }

    @Test
    fun enemiesFollowTheirOwnRoutes() {
        val secondRoute = GameRoute("right", listOf(GamePoint(1.0, 1.0), GamePoint(5.0, 1.0)))
        val twoRouteMap = GameMap(10.0, 10.0, listOf(route, secondRoute))
        val secondEnemy = EnemySpec("mob-2", "photo-2", "right", speed = 2.0)
        val game = GameEngine(twoRouteMap, listOf(enemy, secondEnemy))

        game.start()
        val enemies = game.step(0.5).state.enemies

        assertEquals(GamePoint(1.0, 2.0), enemies.single { it.id == "mob-1" }.position)
        assertEquals(GamePoint(2.0, 1.0), enemies.single { it.id == "mob-2" }.position)
    }

    @Test
    fun samePhotoCannotBeUsedForTwoEnemies() {
        val duplicatePhoto = enemy.copy(id = "mob-2")

        assertThrows(IllegalArgumentException::class.java) {
            GameEngine(map, listOf(enemy, duplicatePhoto))
        }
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
    fun eachStepReportsOnlyNewArrivals() {
        val slowEnemy = EnemySpec("mob-2", "photo-2", "main", speed = 1.0)
        val game = GameEngine(map, listOf(enemy, slowEnemy))
        game.start()
        val state = game.step(4.0).state

        assertEquals(GameStatus.RUNNING, state.status)
        assertEquals("mob-1", state.reachedBase.single().enemyId)
        assertEquals("mob-2", state.enemies.single().id)
        assertEquals(GamePoint(1.0, 5.0), state.enemies.single().position)

        val lastStep = game.step(4.5)
        assertEquals(GameStatus.FINISHED, lastStep.state.status)
        assertEquals("mob-2", lastStep.reachedBase.single().enemyId)
        assertEquals(listOf("mob-1", "mob-2"), lastStep.state.reachedBase.map { it.enemyId })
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
