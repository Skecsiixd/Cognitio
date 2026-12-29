package com.example.cognitio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight

private enum class PVASATPhase {
    TUTORIAL,
    INTRO,
    PLAYING,
    FINISHED
}

@Composable
private fun Indicator(szam: Int, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }

    LaunchedEffect(szam) {
        progress.snapTo(1f)
        progress.animateTo(0f, tween(3000, easing = LinearEasing))
    }

    Box(modifier = modifier.size(160.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress.value },
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFE5836D),
            trackColor = Color(0xFFDBE8D3),
            strokeWidth = 8.dp,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp
        )
        Text(
            szam.toString(),
            fontSize = 70.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF55734A)
        )
    }
}

@Composable
private fun Tutorial(clickFun: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("elvan magyarazva hogy mivan")
        Button(onClick = { clickFun() }, modifier = Modifier.size(200.dp)) {
            Text("SHOW", fontSize = 25.sp)
        }
    }
}

@Composable
private fun PVASAT_Start(num: Int) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Kezdoszam: $num", fontSize = 60.sp)
    }
}

@Composable
private fun PVASAT_End(num: Int, clickFun: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Vegso Pontszam: $num",
            fontSize = 40.sp
        )
        Button(onClick = { clickFun() }, modifier = Modifier.size(200.dp)) {
            Text("SHOW", fontSize = 25.sp)
        }
    }
}


@Composable
fun PVASAT(
    modifier: Modifier = Modifier,
    onFinished: (finalScore: Int) -> Unit,
    onExit: () -> Unit
) {
    var kivalasztott by rememberSaveable { mutableStateOf<Int?>(null) }
    var current by rememberSaveable { mutableIntStateOf(Random.nextInt(1, 10)) }
    var prev by rememberSaveable { mutableIntStateOf(0) }
    var potentialcur: Int
    var score by rememberSaveable { mutableIntStateOf(0) }
    var didchose by rememberSaveable { mutableStateOf(false) }
    var currentphase by rememberSaveable { mutableStateOf(PVASATPhase.TUTORIAL) }

    when (currentphase) {
        PVASATPhase.TUTORIAL -> {
            Tutorial { currentphase = PVASATPhase.INTRO }
        }

        PVASATPhase.INTRO -> {
            PVASAT_Start(num = current)
            LaunchedEffect(Unit) {
                delay(3000.milliseconds)
                currentphase = PVASATPhase.PLAYING
            }
        }

        PVASATPhase.PLAYING -> {
            LaunchedEffect(Unit) {
                repeat(10) {
                    didchose = false
                    prev = current
                    potentialcur = Random.nextInt(1, 10)
                    while (potentialcur == current) {
                        potentialcur = Random.nextInt(1, 10)
                    }
                    current = potentialcur
                    kivalasztott = null
                    delay(3000.milliseconds)
                }
                currentphase = PVASATPhase.FINISHED
            }
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Indicator(szam = current, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(30.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items((3..17).toList()) { szam ->

                        val aktiv = kivalasztott == szam

                        Button(

                            onClick = {
                                if (!didchose) {
                                    kivalasztott = szam
                                    if (kivalasztott == prev + current) {
                                        score++
                                    }
                                    didchose = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.3f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (aktiv) {
                                    MaterialTheme.colorScheme.primary
                                } else
                                    MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (aktiv)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(szam.toString(), fontSize = 30.sp)
                        }
                    }
                }
            }
        }

        PVASATPhase.FINISHED -> {
            LaunchedEffect(Unit) {
                onFinished(score)
            }
            PVASAT_End(num = score, clickFun = onExit)

        }
    }


}