package com.example.cognitio

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.sp
import com.example.cognitio.data.SupabaseProvider
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

enum class GameDestination {
    PVASAT,
    PVT,
    SDMT,
    WORDPLAY,
    WORDREQUEST,
    ENDSCREEN
}

@Composable
fun NightTest(modifier: Modifier = Modifier, onFinished: () -> Unit) {


    val rotategame = rememberSaveable {
        listOf(GameDestination.PVASAT, GameDestination.SDMT).random()
    }
    var selectedWords by rememberSaveable { mutableStateOf(words.shuffled().take(6)) }

    var currentGame by rememberSaveable { mutableStateOf(GameDestination.WORDPLAY) }

    var pvtscore by rememberSaveable { mutableLongStateOf(0) }
    var pvasatscore by rememberSaveable { mutableIntStateOf(0) }
    var wordscore by rememberSaveable { mutableIntStateOf(0) }
    var sdmtscore by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(currentGame) {
        if (currentGame == GameDestination.WORDPLAY) {
            delay(10_000.milliseconds) // 10 másodperc
            currentGame = GameDestination.PVT
        }
    }

    when (currentGame) {


        GameDestination.WORDPLAY -> Word_Play(selectedWords)

        GameDestination.PVT -> PVT({ pvtscore = it }) {
            currentGame = rotategame

        }

        GameDestination.PVASAT -> PVASAT(modifier, { pvasatscore = it }) {
            currentGame = GameDestination.WORDREQUEST
        }

        GameDestination.SDMT -> SDMT({ sdmtscore = it }) {
            currentGame = GameDestination.WORDREQUEST
        }

        GameDestination.WORDREQUEST -> Word_Play_Request(selectedWords, { wordscore = it }) {
            currentGame =
                GameDestination.ENDSCREEN
        }


        GameDestination.ENDSCREEN -> EndScreen(
            modifier,
            rotategame,
            pvtscore,
            pvasatscore,
            sdmtscore,
            wordscore,
            onFinished
        )
    }
}


@Composable
fun EndScreen(
    modifier: Modifier,
    Rotating_Game: GameDestination,
    PVT_Score: Long,
    PVASAT_Score: Int,
    SDMT_Score: Int,
    Correct_Words: Int,
    onExit: () -> Unit
) {
    LaunchedEffect(Unit) {
        try {
            SupabaseProvider.addTestResult(
                "PVT",
                PVT_Score.toDouble(),
                java.time.LocalDate.now().toString()
            )
            when (Rotating_Game) {
                GameDestination.PVASAT -> SupabaseProvider.addTestResult(
                    "PVASAT",
                    PVASAT_Score.toDouble(),
                    java.time.LocalDate.now().toString()
                )

                GameDestination.SDMT -> SupabaseProvider.addTestResult(
                    "SDMT",
                    SDMT_Score.toDouble(),
                    java.time.LocalDate.now().toString()
                )

                else -> {}
            }
            SupabaseProvider.addTestResult(
                "WORDPLAY",
                Correct_Words.toDouble(),
                java.time.LocalDate.now().toString()
            )
        } catch (e: Exception) {
            Log.e("Supa", "Mentés hiba: ${e.message}", e)
        }
    }
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("PVT Reakcioido: $PVT_Score ms", fontSize = 30.sp)
        when (Rotating_Game) {
            GameDestination.PVASAT -> Text("PVASAT Pontszam: $PVASAT_Score", fontSize = 30.sp)

            GameDestination.SDMT -> Text("SDMT Pontszam: $SDMT_Score", fontSize = 30.sp)
            else -> {}
        }

        Text("Szavak: $Correct_Words", fontSize = 30.sp)
        Button(onClick = onExit) {
            Text("EXIT")
        }
    }
}