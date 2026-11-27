package git.artdeell.mojo.bc

import android.widget.TextView
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.google.android.material.color.MaterialColors
import com.google.android.material.R as M

/**
 * BlockComet's Compose theme. It does not invent colours: it reads the same Material 3 roles from the
 * activity theme that Color Studio, the light/dark mode and the surface style already write to, so
 * every Compose screen follows what the user chose. The font comes from the theme too.
 */
@Composable
fun BlockCometTheme(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val scheme = remember(ctx) {
        fun c(attr: Int, fallback: Int): Color = Color(MaterialColors.getColor(ctx, attr, fallback))
        val surface = c(M.attr.colorSurface, android.graphics.Color.WHITE)
        val base: ColorScheme = if (surface.luminance() < 0.5f) darkColorScheme() else lightColorScheme()
        base.copy(
            primary = c(M.attr.colorPrimary, base.primary.toArgb()),
            onPrimary = c(M.attr.colorOnPrimary, base.onPrimary.toArgb()),
            primaryContainer = c(M.attr.colorPrimaryContainer, base.primaryContainer.toArgb()),
            onPrimaryContainer = c(M.attr.colorOnPrimaryContainer, base.onPrimaryContainer.toArgb()),
            secondaryContainer = c(M.attr.colorSecondaryContainer, base.secondaryContainer.toArgb()),
            onSecondaryContainer = c(M.attr.colorOnSecondaryContainer, base.onSecondaryContainer.toArgb()),
            background = surface,
            onBackground = c(M.attr.colorOnSurface, base.onBackground.toArgb()),
            surface = surface,
            onSurface = c(M.attr.colorOnSurface, base.onSurface.toArgb()),
            surfaceVariant = c(M.attr.colorSurfaceVariant, base.surfaceVariant.toArgb()),
            onSurfaceVariant = c(M.attr.colorOnSurfaceVariant, base.onSurfaceVariant.toArgb()),
            surfaceContainer = c(M.attr.colorSurfaceContainer, base.surfaceContainer.toArgb()),
            surfaceContainerHigh = c(M.attr.colorSurfaceContainerHigh, base.surfaceContainerHigh.toArgb()),
            outline = c(M.attr.colorOutline, base.outline.toArgb()),
            outlineVariant = c(M.attr.colorOutlineVariant, base.outlineVariant.toArgb()),
            error = c(M.attr.colorError, base.error.toArgb()),
            onError = c(M.attr.colorOnError, base.onError.toArgb()),
        )
    }
    val typography = remember(ctx) {
        // A plain TextView created in the themed context carries the theme's font
        val face = TextView(ctx).typeface
        val family = if (face != null) FontFamily(face) else FontFamily.Default
        Typography().withFamily(family)
    }
    val shapes = remember {
        Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp),
        )
    }
    MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes, content = content)
}

private fun Color.toArgb(): Int = androidx.compose.ui.graphics.toArgb(this)

private fun Typography.withFamily(f: FontFamily) = copy(
    displayLarge = displayLarge.copy(fontFamily = f),
    displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f),
    headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f),
    titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f),
    bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f),
    labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)
