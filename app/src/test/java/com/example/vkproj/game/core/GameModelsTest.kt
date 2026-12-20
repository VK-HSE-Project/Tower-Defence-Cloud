package com.example.vkproj.game.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GameModelsTest {
    @Test
    fun distanceBeyondRouteEndsAtLastPoint() {
        val route = GameRoute("main", listOf(GamePoint(0.0, 0.0), GamePoint(3.0, 4.0)))

        assertEquals(5.0, route.length, 0.0)
        assertEquals(GamePoint(3.0, 4.0), route.positionAt(6.0))
    }

    @Test
    fun mapRejectsRouteOutsideItsBounds() {
        val route = GameRoute("main", listOf(GamePoint(1.0, 1.0), GamePoint(11.0, 5.0)))

        assertThrows(IllegalArgumentException::class.java) {
            GameMap(10.0, 10.0, listOf(route))
        }
    }

    @Test
    fun enemyCannotHaveNegativeSpeed() {
        assertThrows(IllegalArgumentException::class.java) {
            EnemySpec("mob-1", "photo-1", "main", speed = -1.0)
        }
    }
}
