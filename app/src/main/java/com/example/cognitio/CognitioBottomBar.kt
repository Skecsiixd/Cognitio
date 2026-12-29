package com.example.cognitio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun CognitioBottomBar(
    current: AppDestinations,
    onSelect: (AppDestinations) -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(26.dp)
    val shadowTint = Color(0xAF685432)

    Row(
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)
            .fillMaxWidth()
            .shadow(4.dp, barShape, ambientColor = shadowTint, spotColor = shadowTint)
            .clip(barShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppDestinations.entries.forEach { dest ->
            val selected = dest == current
            val tint = if (selected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.secondaryContainer
                        else Color.Transparent
                    )
                    .clickable(role = Role.Tab) { onSelect(dest) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    painterResource(dest.icon),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(40.dp)
                )

            }
        }
    }
}