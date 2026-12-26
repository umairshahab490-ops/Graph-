package com.academicgraphlab.presentation.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF0F2A43)
private val Paper = Color(0xFFF7F9FB)
private val Signal = Color(0xFF1565C0)
private val Trace = Color(0xFF4FC3F7)

private val LightColors = lightColorScheme(
    primary = Signal,
    onPrimary = Color.White,
    secondary = Ink,
    background = Paper,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink,
)

private val DarkColors = darkColorScheme(
    primary = Trace,
    onPrimary = Ink,
    secondary = Trace,
    background = Color(0xFF0B1B2B),
    surface = Color(0xFF10263C),
    onBackground = Color(0xFFE3ECF4),
    onSurface = Color(0xFFE3ECF4),
)

/** Restrained scientific-instrument palette; no dynamic color (blueprint §9). */
@Composable
fun AcademicGraphLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
