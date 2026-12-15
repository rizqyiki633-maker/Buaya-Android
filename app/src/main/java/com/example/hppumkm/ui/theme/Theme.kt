
package com.example.hppumkm.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// BUAYA COLOR SYSTEM
private val BuayaColorScheme = lightColorScheme(

    primary = BuayaPrimary,
    onPrimary = Color.White,

    primaryContainer = ProductionBackground,
    onPrimaryContainer = BuayaDark,

    secondary = BuayaLime,
    onSecondary = BuayaDark,

    secondaryContainer = ProductionBackground,
    onSecondaryContainer = BuayaDark,

    tertiary = SupplierAccent,
    onTertiary = Color.White,

    tertiaryContainer = SupplierBackground,
    onTertiaryContainer = BuayaDark,

    background = BuayaBackground,
    onBackground = BuayaText,

    surface = BuayaSurface,
    onSurface = BuayaText,

    surfaceVariant = ProductionBackground,
    onSurfaceVariant = BuayaTextSecondary,

    outline = BuayaTextSecondary,
    outlineVariant = BuayaBorder,

    error = BuayaError,
    onError = Color.White,

    errorContainer = Color(0xFFFFEEEE),
    onErrorContainer = BuayaError
)

// BUAYA SHAPE SYSTEM
private val BuayaShapes = Shapes(

    extraSmall = RoundedCornerShape(6.dp),

    small = RoundedCornerShape(10.dp),

    medium = RoundedCornerShape(14.dp),

    large = RoundedCornerShape(20.dp),

    extraLarge = RoundedCornerShape(28.dp)
)

// MAIN APPLICATION THEME
@Composable
fun HPPUMKMTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = BuayaColorScheme,
        typography = Typography,
        shapes = BuayaShapes,
        content = content
    )
}
