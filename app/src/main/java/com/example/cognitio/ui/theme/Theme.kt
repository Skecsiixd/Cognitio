package com.example.cognitio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Világos séma: a világos tervtábla színei
private val LightColorScheme = lightColorScheme(
    background = Color(0xFFF7F1E5),             // Cream
    surface = Color(0xFFFFFBF4),               // kártyák
    onBackground = Color(0xFF38352C),          // fő szöveg
    onSurface = Color(0xFF38352C),
    onSurfaceVariant = Color(0xFF766F60),      // másodlagos szöveg
    primary = Color(0xFFA95B42),               // terrakotta (főgomb)
    onPrimary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFA95B42),              // kiemelő szöveg/ikon
    primaryContainer = Color(0xFFFBE3D3),      // barack kártya
    onPrimaryContainer = Color(0xFFA95B42),
    secondary = Color(0xFF5F6F4B),             // zsálya
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE5D0),    // halvány zöld
    onSecondaryContainer = Color(0xFF5F6F4B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFDF9),
    surfaceContainer = Color(0xFFFFFBF4),      // alsó sáv, a terv kártyaszíne
    surfaceContainerHigh = Color(0xFFF3EDE2),
    surfaceContainerHighest = Color(0xFFEDE8DC),
    surfaceVariant = Color(0xFFE9E2D0),
    outline = Color(0xFF7C7768),
    outlineVariant = Color(0xFFCDC6B4),
)

// Sötét séma: a sötét tervtábla színei
private val DarkColorScheme = darkColorScheme(
    background = Color(0xFF18120D),
    surface = Color(0xFF251E19),
    onBackground = Color(0xFFEDE0D8),
    onSurface = Color(0xFFEDE0D8),
    onSurfaceVariant = Color(0xFFC9B5A7),
    primary = Color(0xFFE0876A),
    onPrimary = Color(0xFF3A0B00),
    tertiary = Color(0xFFFFB59E),
    primaryContainer = Color(0xFF672812),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Color(0xFFBBCDA3),
    onSecondary = Color(0xFF273417),
    secondaryContainer = Color(0xFF3D4B2B),
    onSecondaryContainer = Color(0xFFD7E9BD),
    surfaceContainerLowest = Color(0xFF130D09),
    surfaceContainerLow = Color(0xFF211A15),
    surfaceContainer = Color(0xFF251E19),      // alsó sáv
    surfaceContainerHigh = Color(0xFF302923),
    surfaceContainerHighest = Color(0xFF3B332E),
    surfaceVariant = Color(0xFF524439),
    outline = Color(0xFFA08D80),
    outlineVariant = Color(0xFF524439),
)

@Composable
fun CognitioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}