package com.example.vkproj

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vkproj.game.core.EnemySpec
import com.example.vkproj.game.core.GameEngine
import com.example.vkproj.game.core.GameMap
import com.example.vkproj.game.core.GamePoint
import com.example.vkproj.game.core.GameRoute
import com.example.vkproj.game.core.GameStatus
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mainRoute = GameRoute(
            id = "main",
            points = listOf(
                GamePoint(5.5, 2.5),
                GamePoint(5.5, 4.5),
                GamePoint(2.5, 4.5),
                GamePoint(2.5, 15.5),
                GamePoint(5.5, 15.5),
                GamePoint(5.5, 17.5),
            ),
        )
        val rightRoute = GameRoute(
            id = "right",
            points = listOf(
                GamePoint(5.5, 2.5),
                GamePoint(5.5, 4.5),
                GamePoint(8.5, 4.5),
                GamePoint(8.5, 15.5),
                GamePoint(5.5, 15.5),
                GamePoint(5.5, 17.5),
            ),
        )
        val map = GameMap(width = 11.0, height = 20.0, routes = listOf(mainRoute, rightRoute))
        val engine = GameEngine(
            map = map,
            enemies = listOf(
                EnemySpec(id = "mob-1", photoId = "photo-1", routeId = "main", speed = 2.0),
            ),
        )

        setContent {
            var state by remember { mutableStateOf(engine.snapshot()) }
            val background = Color(0xFF17212B)

            Column(
                Modifier.fillMaxSize().background(background).systemBarsPadding(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CoreButton("Шаг", enabled = state.status != GameStatus.FINISHED) {
                        engine.start()
                        val result = engine.step(0.5)
                        state = result.state
                        Log.d("GAME_CORE", result.toString())
                    }
                }

                Canvas(Modifier.fillMaxWidth().weight(1f)) {
                    val cell = floor(minOf(size.width / map.width.toFloat(), size.height / map.height.toFloat()))
                    if (cell <= 0f) return@Canvas
                    val gridWidth = 1.dp.toPx().roundToInt().coerceAtLeast(1).toFloat()
                    val pixelOffset = if (gridWidth.toInt() % 2 == 0) 0f else 0.5f
                    val gridX = ((size.width - map.width.toFloat() * cell) / 2f).roundToInt() + pixelOffset
                    val gridY = ((size.height - map.height.toFloat() * cell) / 2f).roundToInt() + pixelOffset

                    fun offset(point: GamePoint) = Offset(
                        gridX + point.x.toFloat() * cell,
                        gridY + point.y.toFloat() * cell,
                    )

                    val road = Path().apply {
                        map.routes.forEach { route ->
                            val start = offset(route.points.first())
                            moveTo(start.x, start.y)
                            route.points.drop(1).forEach { point ->
                                val next = offset(point)
                                lineTo(next.x, next.y)
                            }
                        }
                    }
                    drawPath(
                        path = road,
                        color = Color(0xFF526073),
                        style = Stroke(width = 0.72f * cell, join = StrokeJoin.Round),
                    )

                    val grid = Color(0x33FFFFFF)
                    val firstColumn = ceil(-gridX / cell).toInt()
                    val lastColumn = floor((size.width - gridX) / cell).toInt()
                    val firstRow = ceil(-gridY / cell).toInt()
                    val lastRow = floor((size.height - gridY) / cell).toInt()
                    for (column in firstColumn..lastColumn) {
                        val x = gridX + column * cell
                        drawLine(grid, Offset(x, 0f), Offset(x, size.height), gridWidth)
                    }
                    for (row in firstRow..lastRow) {
                        val y = gridY + row * cell
                        drawLine(grid, Offset(0f, y), Offset(size.width, y), gridWidth)
                    }

                    fun square(point: GamePoint, side: Float, color: Color) {
                        val center = offset(point)
                        drawRect(color, Offset(center.x - side / 2f, center.y - side / 2f), Size(side, side))
                    }

                    square(mainRoute.points.first(), 0.9f * cell, Color(0xFF6EB9CC))
                    square(mainRoute.points.last(), 0.9f * cell, Color(0xFF67AE86))
                    square(mainRoute.points.last(), 0.6f * cell, background)
                    state.enemies.forEach { enemy ->
                        square(enemy.position, 0.5f * cell, Color.White)
                        square(enemy.position, 0.34f * cell, Color(0xFF83C5FF))
                    }
                }

                BasicText(
                    text = state.enemies.firstOrNull()?.position?.let { "${it.x}, ${it.y}" }
                        ?: state.status.name,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    style = TextStyle(
                        color = Color(0xFF96A2AE),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CoreButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    BasicText(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (enabled) Color(0xFF365F7D) else Color(0xFF293541))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .sizeIn(minWidth = 64.dp, minHeight = 48.dp)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        style = TextStyle(
            color = if (enabled) Color.White else Color(0xFF96A2AE),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        ),
    )
}
