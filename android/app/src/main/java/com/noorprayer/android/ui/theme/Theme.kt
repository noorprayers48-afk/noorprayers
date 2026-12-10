package com.noorprayer.android.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.noorprayer.shared.model.ThemeMode
import kotlin.math.cos
import kotlin.math.sin

val EmeraldDeep = Color(0xFF051B16)
val EmeraldSurfaceDark = Color(0xFF0B2922)
val EmeraldPrimary = Color(0xFF064E3B)
val GoldBurnished = Color(0xFFD4AF37)
val GoldLuminous = Color(0xFFF5D061)
val IvoryCanvas = Color(0xFFF7F6F2)
val AlabasterCard = Color(0xFFFFFFFF)
val SoftGoldTint = Color(0xFFFAF3DD)

private val DarkColorScheme = darkColorScheme(
    primary = GoldLuminous,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldPrimary,
    onPrimaryContainer = Color(0xFFECFDF5),
    secondary = Color(0xFF34D399),
    onSecondary = EmeraldDeep,
    background = EmeraldDeep,
    onBackground = Color(0xFFECFDF5),
    surface = EmeraldSurfaceDark,
    onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF11382E),
    onSurfaceVariant = Color(0xFFA7F3D0),
    outline = Color(0xFF1F4E42)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftGoldTint,
    onPrimaryContainer = Color(0xFF3B2C08),
    secondary = Color(0xFFB68A28),
    onSecondary = Color.White,
    background = IvoryCanvas,
    onBackground = Color(0xFF0D1F1A),
    surface = AlabasterCard,
    onSurface = Color(0xFF0D1F1A),
    surfaceVariant = Color(0xFFEFECE4),
    onSurfaceVariant = Color(0xFF3F554D),
    outline = Color(0xFFDCD8CC)
)

@Composable
fun NoorPrayerTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}

@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.055f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val cellSize = 140f
        val cols = (size.width / cellSize).toInt() + 2
        val rows = (size.height / cellSize).toInt() + 2
        val radius = cellSize * 0.34f

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * cellSize + if (r % 2 == 1) cellSize * 0.5f else 0f
                val cy = r * cellSize
                drawEightPointStar(Offset(cx, cy), radius, tint)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEightPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val angle = (i * Math.PI / 8.0)
        val r = if (i % 2 == 0) radius else radius * 0.48f
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = Stroke(width = 1.4f))
}
