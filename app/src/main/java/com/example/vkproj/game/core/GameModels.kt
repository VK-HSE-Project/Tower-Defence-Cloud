package com.example.vkproj.game.core

import java.util.Collections
import kotlin.math.hypot

data class GamePoint(val x: Double, val y: Double) {
    init {
        require(x.isFinite() && y.isFinite()) {
            "Coordinates must be finite"
        }
    }
}

class GameRoute(val id: String, points: List<GamePoint>) {
    val points: List<GamePoint> = immutableCopy(points)
    private val segmentLengths: List<Double>
    val length: Double

    init {
        require(id.isNotBlank()) {
            "Route id must not be blank"
        }
        require(this.points.size >= 2) {
            "Route needs at least two points"
        }

        segmentLengths = this.points.zipWithNext { from, to ->
            hypot(to.x - from.x, to.y - from.y).also {
                require(it.isFinite() && it > 0.0) {
                    "Invalid route segment"
                }
            }
        }

        length = segmentLengths.sum()
        require(length.isFinite()) {
            "Route length must be finite"
        }
    }

    fun positionAt(distance: Double): GamePoint {
        require(distance.isFinite() && distance >= 0.0) {
            "Invalid distance"
        }
        if (distance >= length) return points.last()

        var remaining = distance

        for (index in segmentLengths.indices) {
            val segmentLength = segmentLengths[index]

            if (remaining <= segmentLength) {
                val from = points[index]
                val to = points[index + 1]
                val fraction = remaining / segmentLength

                return GamePoint(
                    from.x + (to.x - from.x) * fraction,
                    from.y + (to.y - from.y) * fraction,
                )
            }

            remaining -= segmentLength
        }

        return points.last()
    }
}

class GameMap(
    val width: Double,
    val height: Double,
    routes: List<GameRoute>,
) {
    val routes: List<GameRoute> = immutableCopy(routes)
    private val routesById: Map<String, GameRoute>

    init {
        require(width.isFinite() && width > 0.0) {
            "Invalid map width"
        }
        require(height.isFinite() && height > 0.0) {
            "Invalid map height"
        }
        require(this.routes.isNotEmpty()) {
            "Map needs at least one route"
        }
        require(
            this.routes.map { it.id }.distinct().size == this.routes.size
        ) {
            "Route ids must be unique"
        }
        require(this.routes.all { route ->
            route.points.all {
                it.x in 0.0..width && it.y in 0.0..height
            }
        }) {
            "Route points must be inside the map"
        }

        routesById = this.routes.associateBy { it.id }
    }

    fun route(id: String): GameRoute =
        requireNotNull(routesById[id]) {
            "Unknown route: $id"
        }
}

data class EnemySpec(
    val id: String,
    val photoId: String,
    val routeId: String,
    val speed: Double,
) {
    init {
        require(
            id.isNotBlank() &&
                    photoId.isNotBlank() &&
                    routeId.isNotBlank()
        ) {
            "Enemy identifiers must not be blank"
        }
        require(speed.isFinite() && speed >= 0.0) {
            "Invalid speed"
        }
    }
}

data class EnemyState(
    val id: String,
    val photoId: String,
    val routeId: String,
    val speed: Double,
    val distance: Double,
    val position: GamePoint,
)

enum class GameStatus {
    READY,
    RUNNING,
    FINISHED,
}

data class EnemyReachedBase(
    val enemyId: String,
    val photoId: String,
)

data class GameState(
    val status: GameStatus,
    val elapsedSeconds: Double,
    val enemies: List<EnemyState>,
    val reachedBase: List<EnemyReachedBase>,
)

data class StepResult(
    val state: GameState,
    val reachedBase: List<EnemyReachedBase>,
)

internal fun <T> immutableCopy(items: Collection<T>): List<T> =
    Collections.unmodifiableList(items.toList())
