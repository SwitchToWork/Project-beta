package com.pebblify.tg.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pebble's palette: a wash for the page, flat card slabs with a wide radius and no shadow, and the
 * accent used only as a fill. The same sage numbers PebbleTube draws with.
 */
@Immutable
data class PebbleColors(
    val dark: Boolean,
    val bg: Color,
    val bgTop: Color,
    val card: Color,
    val panel: Color,
    val ink: Color,
    val muted: Color,
    val hair: Color,
    val accent: Color,
    val accentDeep: Color,
    val onAccent: Color,
    val soft: Color,
    val danger: Color,
)

private val LightColors =
    PebbleColors(
        dark = false,
        bg = Color(0xFFE9EDE2),
        bgTop = Color(0xFFEFF2E8),
        card = Color(0xFFFFFFFF),
        panel = Color(0xFFF2F5EA),
        ink = Color(0xFF1D2A17),
        muted = Color(0xFF5C6B55),
        hair = Color(0xFFE2E7D8),
        accent = Color(0xFF4C6B2F),
        accentDeep = Color(0xFF3F5A22),
        onAccent = Color(0xFFFFFFFF),
        soft = Color(0xFFE3EAD6),
        danger = Color(0xFFB4402C),
    )

private val DarkColors =
    PebbleColors(
        dark = true,
        bg = Color(0xFF191C17),
        bgTop = Color(0xFF1E221B),
        card = Color(0xFF272B23),
        panel = Color(0xFF31352B),
        ink = Color(0xFFF1F3EC),
        muted = Color(0xFFAAB3A1),
        hair = Color(0xFF3A3F34),
        accent = Color(0xFFA8C97D),
        accentDeep = Color(0xFFC0DC97),
        onAccent = Color(0xFF151515),
        soft = Color(0xFF37402C),
        danger = Color(0xFFE58469),
    )

val LocalPebbleColors = staticCompositionLocalOf { LightColors }

/** Pebble's colour roles, for a screen that needs more than Material's slots carry. */
val pebble: PebbleColors
    @Composable get() = LocalPebbleColors.current

private val PebbleShapes =
    Shapes(
        extraSmall = RoundedCornerShape(14.dp),
        small = RoundedCornerShape(18.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(26.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

private fun text(size: Int, weight: FontWeight, tracking: Float, lineHeight: Int) =
    TextStyle(
        fontSize = size.sp,
        fontWeight = weight,
        letterSpacing = tracking.sp,
        lineHeight = lineHeight.sp,
    )

private val PebbleTypography =
    Typography(
        displayLarge = text(32, FontWeight.Bold, -0.7f, 36),
        displayMedium = text(28, FontWeight.Bold, -0.5f, 33),
        displaySmall = text(24, FontWeight.Bold, -0.4f, 28),
        headlineLarge = text(30, FontWeight.Bold, -0.7f, 35),
        headlineMedium = text(24, FontWeight.Bold, -0.4f, 28),
        headlineSmall = text(20, FontWeight.Bold, -0.3f, 25),
        titleLarge = text(18, FontWeight.SemiBold, -0.2f, 23),
        titleMedium = text(16, FontWeight.SemiBold, -0.1f, 20),
        titleSmall = text(15, FontWeight.SemiBold, 0.1f, 19),
        bodyLarge = text(15, FontWeight.Normal, 0f, 20),
        bodyMedium = text(14, FontWeight.Normal, 0f, 19),
        bodySmall = text(13, FontWeight.Normal, 0f, 18),
        labelLarge = text(14, FontWeight.Bold, 0f, 18),
        labelMedium = text(13, FontWeight.SemiBold, 0.2f, 17),
        labelSmall = text(11, FontWeight.SemiBold, 0.1f, 14),
    )

@Composable
fun PebbleTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val scheme =
        if (darkTheme) {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.soft,
                onPrimaryContainer = colors.ink,
                background = colors.bg,
                onBackground = colors.ink,
                surface = colors.card,
                onSurface = colors.ink,
                surfaceVariant = colors.panel,
                onSurfaceVariant = colors.muted,
                outline = colors.hair,
                outlineVariant = colors.hair,
                surfaceContainer = colors.card,
                surfaceContainerHigh = colors.panel,
                surfaceContainerHighest = colors.panel,
            )
        } else {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.soft,
                onPrimaryContainer = colors.ink,
                background = colors.bg,
                onBackground = colors.ink,
                surface = colors.card,
                onSurface = colors.ink,
                surfaceVariant = colors.panel,
                onSurfaceVariant = colors.muted,
                outline = colors.hair,
                outlineVariant = colors.hair,
                surfaceContainer = colors.card,
                surfaceContainerHigh = colors.panel,
                surfaceContainerHighest = colors.panel,
            )
        }
    CompositionLocalProvider(LocalPebbleColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = PebbleTypography,
            shapes = PebbleShapes,
            content = content,
        )
    }
}
