package com.example.cognitio

import android.os.SystemClock
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds


enum class SDMTPhase {
    TUTORIAL,
    PLAYING,
    FINISHED
}

enum class Sym(@param:DrawableRes val icon: Int) {
    TRIANGLE(R.drawable.triangle),
    SQUARE(R.drawable.square),
    CIRCLE(R.drawable.circle),
    STAR(R.drawable.star),
    DIAMOND(R.drawable.diamond),
    PLUS(R.drawable.plus),
    CROSS(R.drawable.cross),
    LEFT(R.drawable.left),
    RIGHT(R.drawable.right)
}

fun newKey(): Map<Sym, Int> =
    Sym.entries.zip((1..9).shuffled()).toMap()


const val TEST_DURATION_MS = 60_000L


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
fun SDMT(onFinished: (finalScore: Int) -> Unit, onExit: () -> Unit) {


    var remaining by rememberSaveable { mutableLongStateOf(TEST_DURATION_MS / 1000L) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    var turn by rememberSaveable { mutableIntStateOf(0) }

    val timebetween = rememberSaveable { mutableListOf<Long>() }
    var currentphase by rememberSaveable { mutableStateOf(SDMTPhase.TUTORIAL) }

    when (currentphase) {
        SDMTPhase.TUTORIAL -> {
            Tutorial { currentphase = SDMTPhase.PLAYING }
        }

        SDMTPhase.PLAYING -> {
            val startTime = rememberSaveable { SystemClock.elapsedRealtime() }
            var shownAt by rememberSaveable { mutableLongStateOf(SystemClock.elapsedRealtime()) }
            LaunchedEffect(Unit) {
                while (true) {
                    val left = TEST_DURATION_MS - (SystemClock.elapsedRealtime() - startTime)
                    if (left <= 0) break
                    remaining = (left + 999) / 1000
                    delay(200.milliseconds)
                }
                remaining = 0
            }


            val key = rememberSaveable { newKey() }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(remaining.toString() + "s", fontSize = 40.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    key.entries.sortedBy { it.value }.forEach { (sym, i) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painterResource(sym.icon),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(i.toString(), fontSize = 30.sp)
                        }
                    }
                }
                Text("SELECTED: ")
                var selectedelement by rememberSaveable {
                    mutableIntStateOf(
                        Random.nextInt(
                            0,
                            9
                        )
                    )
                }
                var prevelement: Int

                Icon(
                    painterResource(key.keys.elementAt(selectedelement).icon),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items((1..9).toList()) { szam ->


                        Button(

                            onClick = {
                                val now = SystemClock.elapsedRealtime()
                                timebetween.add(now - shownAt)
                                shownAt = now
                                if (szam == key.values.elementAt(selectedelement)) {
                                    correct++
                                }

                                prevelement = selectedelement
                                while (selectedelement == prevelement) {
                                    selectedelement = Random.nextInt(0, 9)
                                }
                                turn++
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.3f),

                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(szam.toString(), fontSize = 30.sp)
                        }
                    }

                }

            }
        }

        SDMTPhase.FINISHED -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (turn == 0) {
                    Text("nem adtal meg semmit")
                    LaunchedEffect(Unit) {
                        onFinished(0)
                    }
                } else {
                    Text("Átlagos reakcióidő: ${"%.1f".format(timebetween.average() / 1000)} mp")
                    Text("Helyes válaszok: $correct")
                    val accuracyf: Float = correct.toFloat() / turn.toFloat() * 100f
                    val accuracy: Int = accuracyf.roundToInt()
                    val netscore = correct - (turn - correct)
                    Text("Pontosság: $accuracy%")
                    Text("Netto Pontszam (Hibazasok pontlevonassal jarnak): $netscore")
                    LaunchedEffect(Unit) {
                        onFinished(netscore)
                    }


                }

                Button(onClick = { onExit() }, modifier = Modifier.size(200.dp)) {
                    Text("SHOW", fontSize = 25.sp)
                }
            }
        }
    }

    if (remaining == 0L) {
        currentphase = SDMTPhase.FINISHED
    }
}