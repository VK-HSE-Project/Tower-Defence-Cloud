package com.example.vkproj.game.core

class GameEngine(
    val map: GameMap,
    enemies: List<EnemySpec>,
) {
    private val initialEnemies = enemies.toList()
    private val activeEnemies = mutableListOf<EnemyState>()
    private val reachedBase = mutableListOf<EnemyReachedBase>()
    private var elapsedSeconds = 0.0

    var status: GameStatus = GameStatus.READY
        private set

    init {
        require(
            initialEnemies.map { it.id }.distinct().size ==
                    initialEnemies.size
        ) {
            "Enemy ids must be unique"
        }
        require(
            initialEnemies.map { it.photoId }.distinct().size ==
                    initialEnemies.size
        ) {
            "A photo can appear only once per session"
        }

        initialEnemies.forEach { map.route(it.routeId) }
        reset()
    }

    fun snapshot(): GameState = GameState(
        status = status,
        elapsedSeconds = elapsedSeconds,
        enemies = immutableCopy(activeEnemies),
        reachedBase = immutableCopy(reachedBase),
    )

    fun start(): GameState {
        if (status == GameStatus.READY) {
            status = if (activeEnemies.isEmpty()) {
                GameStatus.FINISHED
            } else {
                GameStatus.RUNNING
            }
        }

        return snapshot()
    }

    fun finish(): GameState {
        status = GameStatus.FINISHED
        return snapshot()
    }

    fun reset(): GameState {
        status = GameStatus.READY
        elapsedSeconds = 0.0
        reachedBase.clear()
        activeEnemies.clear()

        initialEnemies.mapTo(activeEnemies) { spec ->
            EnemyState(
                id = spec.id,
                photoId = spec.photoId,
                routeId = spec.routeId,
                speed = spec.speed,
                distance = 0.0,
                position = map.route(spec.routeId).points.first(),
            )
        }

        return snapshot()
    }

    fun step(deltaSeconds: Double): StepResult {
        require(deltaSeconds.isFinite() && deltaSeconds >= 0.0) {
            "Invalid time step"
        }

        if (status != GameStatus.RUNNING || deltaSeconds == 0.0) {
            return StepResult(snapshot(), emptyList())
        }

        val nextTime = elapsedSeconds + deltaSeconds
        require(nextTime.isFinite()) {
            "Game time overflow"
        }

        val survivors = mutableListOf<EnemyState>()
        val events = mutableListOf<EnemyReachedBase>()

        for (enemy in activeEnemies) {
            val route = map.route(enemy.routeId)
            val distance = minOf(
                route.length,
                enemy.distance + enemy.speed * deltaSeconds,
            )

            if (distance >= route.length * (1.0 - DISTANCE_EPSILON)) {
                events += EnemyReachedBase(enemy.id, enemy.photoId)
            } else {
                survivors += enemy.copy(
                    distance = distance,
                    position = route.positionAt(distance),
                )
            }
        }

        activeEnemies.clear()
        activeEnemies.addAll(survivors)
        reachedBase.addAll(events)
        elapsedSeconds = nextTime

        if (activeEnemies.isEmpty()) {
            status = GameStatus.FINISHED
        }

        return StepResult(snapshot(), immutableCopy(events))
    }

    private companion object {
        const val DISTANCE_EPSILON = 1e-12
    }
}
