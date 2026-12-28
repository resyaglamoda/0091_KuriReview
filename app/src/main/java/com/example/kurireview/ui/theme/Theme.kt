package com.example.kurireview.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KuriColorScheme = darkColorScheme(
    primary = KuriPrimary,
    onPrimary = Color(0xFF100A20),
    primaryContainer = KuriPurpleDark,
    onPrimaryContainer = Color.White,

    secondary = KuriLavender,
    onSecondary = KuriBackground,
    secondaryContainer = KuriSurfaceVariant,
    onSecondaryContainer = KuriPurpleLight,

    tertiary = KuriRating,
    onTertiary = KuriBackground,

    background = KuriBackground,
    onBackground = KuriTextPrimary,

    surface = KuriSurface,
    onSurface = KuriTextPrimary,

    surfaceVariant = KuriSurfaceVariant,
    onSurfaceVariant = KuriTextSecondary,

    outline = KuriBorder,
    outlineVariant = KuriBorder,

    error = KuriError,
    onError = KuriBackground
)

@Composable
fun KuriReviewTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KuriColorScheme,
        typography = Typography,
        shapes = KuriShapes,
        content = content
    )
}