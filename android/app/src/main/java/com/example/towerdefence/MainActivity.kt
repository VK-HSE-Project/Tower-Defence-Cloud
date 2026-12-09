package com.example.towerdefence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.towerdefence.ui.theme.TowerDefenceTheme
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TowerDefenceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GameScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

class Mob(startY: Float) {
    var y by mutableStateOf(startY)
}
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    val mobs = remember { mutableStateListOf<Mob>() }
    val waveSizes = listOf(3, 5, 7)
    val radius = 40f

    var fieldHeight by remember { mutableStateOf(0f) }
    var wave by remember { mutableStateOf(1) }
    var gameOver by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (fieldHeight <= radius * 2) {
            delay(16L)
        }
        for (waveIndex in waveSizes.indices) {
            wave = waveIndex + 1
            var spawned = 0
            var spawnTimer = 0
            while (spawned < waveSizes[waveIndex] || mobs.isNotEmpty()) {
                if (spawned < waveSizes[waveIndex] && spawnTimer <= 0) {
                    mobs.add(Mob(radius))
                    spawned++
                    spawnTimer = 60
                }
                for (mob in mobs) {
                    mob.y += 4f
                }
                if (mobs.any { it.y + radius >= fieldHeight }) {
                    gameOver = true
                    return@LaunchedEffect
                }
                spawnTimer--
                delay(16L)
            }
            if (waveIndex < waveSizes.lastIndex) {
                delay(1000L)
            }
        }

        won = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged {
                    fieldHeight = it.height.toFloat()
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        if (!gameOver && !won) {
                            val index = mobs.indexOfFirst { mob ->
                                val dx = tap.x - size.width / 2f
                                val dy = tap.y - mob.y

                                dx * dx + dy * dy <= radius * radius
                            }

                            if (index != -1) {
                                mobs.removeAt(index)
                            }
                        }
                    }
                }
        ) {
            drawRect(color = Color(0xFFB5DEC9))

            drawLine(
                color = Color(0xFFC4BBB8),
                start = Offset(size.width / 2, 0f),
                end = Offset(size.width / 2, size.height),
                strokeWidth = 100f
            )

            for (mob in mobs) {
                drawCircle(
                    color = Color(0xFF640D14),
                    radius = radius,
                    center = Offset(size.width / 2, mob.y)
                )
            }
        }

        Text(
            text = when {
                gameOver -> "Game Over"
                won -> "Victory!"
                else -> "Wave $wave / ${waveSizes.size}"
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )
    }
}




@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TowerDefenceTheme {
        GameScreen()
    }
}