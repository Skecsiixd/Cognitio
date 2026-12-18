package com.example.cognitio

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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


private enum class PVTPhase {
    TUTORIAL,
    PLAYING,
    FINISHED
}

@Composable
private fun PVT_End(
    scorelist: MutableList<Long>,
    score: Long,
    fails: Int,
    clickFun: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "reakcioideid kulon: $scorelist",
            fontSize = 20.sp
        )
        Text(
            "reakcioideid atlaga: $score",
            fontSize = 30.sp
        )
        Text("hibak szama: $fails", fontSize = 30.sp)
        Button(onClick = { clickFun() }, modifier = Modifier.size(200.dp)) {
            Text("SHOW", fontSize = 25.sp)
        }

    }
}

@Composable
fun PVT(onFinished: (finalScore: Long) -> Unit, onExit: () -> Unit) {
    var greenReflex by rememberSaveable { mutableStateOf(false) }
    var greentime by rememberSaveable { mutableLongStateOf(0) }
    var presstime by rememberSaveable { mutableLongStateOf(0) }
    var fails by rememberSaveable { mutableIntStateOf(0) }
    var currentphase by rememberSaveable { mutableStateOf(PVTPhase.TUTORIAL) }
    val finaltimes = rememberSaveable { mutableListOf<Long>() }
    var rounds by rememberSaveable { mutableIntStateOf(1) }
    when (currentphase) {
        PVTPhase.TUTORIAL -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Keszen allsz a REAKCIOTESZTRE?", fontSize = 20.sp
                )
                Button(
                    onClick = { currentphase = PVTPhase.PLAYING },
                    modifier = Modifier.size(200.dp)
                ) {
                    Text("SHOW", fontSize = 25.sp)
                }
            }
        }

        PVTPhase.PLAYING -> {
            LaunchedEffect(rounds) {
                val time = Random.nextInt(1000, 4500)
                delay(time.milliseconds)
                greenReflex = true
                greentime = SystemClock.elapsedRealtime()
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(rounds.toString())
                Button(
                    onClick = {
                        if (greenReflex) {
                            if (rounds == 4) currentphase = PVTPhase.FINISHED
                            else {
                                currentphase = PVTPhase.PLAYING
                                rounds++
                            }
                            greenReflex = false
                            presstime = SystemClock.elapsedRealtime()
                            finaltimes.add(presstime - greentime)
                        } else {
                            if (rounds == 4) currentphase = PVTPhase.FINISHED
                            else {
                                rounds++
                                fails++
                            }
                        }
                    },
                    modifier = Modifier.size(200.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (greenReflex) {
                            Color.Green
                        } else {
                            Color.Red
                        }

                    )
                ) {

                }
            }
        }

        PVTPhase.FINISHED -> {
            LaunchedEffect(Unit) {
                onFinished(finaltimes.average().toLong())
            }

            PVT_End(finaltimes, finaltimes.average().toLong(), fails, onExit)

        }
    }
}