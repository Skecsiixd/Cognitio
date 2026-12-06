package com.example.cognitio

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import kotlin.random.nextInt

enum class Sym(@DrawableRes val icon: Int) {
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

@Composable
fun SDMT() {

    val key = rememberSaveable { newKey() }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            key.entries.sortedBy { it.value }.forEach { (sym, i) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painterResource(sym.icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(i.toString())
                }
            }
        }
        Text("SELECTED: ")
        var selectedelement by rememberSaveable { mutableStateOf(Random.nextInt(0, 9)) }
        var prevelement = 0
        var correct by rememberSaveable { mutableStateOf(0) }
        Icon(
            painterResource(key.keys.elementAt(selectedelement).icon),
            contentDescription = null,
            modifier = Modifier.size(70.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items((1..9).toList()) { szam ->


                Button(

                    onClick = {
                        if (szam == key.values.elementAt(selectedelement)) {
                            correct++
                        }

                        prevelement = selectedelement
                        while (selectedelement == prevelement) {
                            selectedelement = Random.nextInt(0, 9)
                        }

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
        Text(correct.toString())
    }
}