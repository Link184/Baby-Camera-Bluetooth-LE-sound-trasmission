package com.link184.babycamera.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.link184.babycamera.resources.Res
import com.link184.babycamera.resources.jetbrains_mono_semibold
import com.link184.babycamera.resources.nunito_black
import com.link184.babycamera.resources.nunito_bold
import com.link184.babycamera.resources.nunito_extrabold
import com.link184.babycamera.resources.nunito_regular
import com.link184.babycamera.resources.nunito_semibold
import org.jetbrains.compose.resources.Font

/** The design tokens from design/README.md. The design is dark only. */
internal object BabyColors {
    val Background = Color(0xFF110F2C)

    /** Behind the baby unit while it listens: darker, since it sits in a dark room. */
    val BabyBackground = Color(0xFF0D0B24)
    val Surface = Color(0xFF1B1842)
    val SurfaceRaised = Color(0xFF231F55)
    val SurfaceVariant = Color(0xFF2D2866)
    val OnSurface = Color(0xFFFFF1E0)
    val OnSurfaceVariant = Color(0xFFB8B2DA)

    /** Placeholder text, such as a free listener slot. */
    val OnSurfaceMuted = Color(0xFF8F89B8)
    val Primary = Color(0xFFFFD27A)
    val OnPrimary = Color(0xFF1E1A4A)

    /** Connected. */
    val Secondary = Color(0xFF9D96FF)
    val Alert = Color(0xFFFF8F87)
    val OnAlert = Color(0xFF2A0F25)
    val Indigo = Color(0xFF5048C8)

    /** Outlines are [OnSurface] at 8-22% alpha: this is the usual one, see also [outline]. */
    val Outline = outline(0.10f)

    fun outline(alpha: Float) = OnSurface.copy(alpha = alpha)
}

private val colorScheme = darkColorScheme(
    primary = BabyColors.Primary,
    onPrimary = BabyColors.OnPrimary,
    primaryContainer = BabyColors.SurfaceVariant,
    onPrimaryContainer = BabyColors.Primary,
    secondary = BabyColors.Secondary,
    onSecondary = BabyColors.OnPrimary,
    secondaryContainer = BabyColors.SurfaceVariant,
    onSecondaryContainer = BabyColors.OnSurface,
    tertiary = BabyColors.Indigo,
    onTertiary = BabyColors.OnSurface,
    background = BabyColors.Background,
    onBackground = BabyColors.OnSurface,
    surface = BabyColors.Background,
    onSurface = BabyColors.OnSurface,
    surfaceVariant = BabyColors.SurfaceVariant,
    onSurfaceVariant = BabyColors.OnSurfaceVariant,
    surfaceContainerLowest = BabyColors.BabyBackground,
    surfaceContainerLow = BabyColors.Surface,
    surfaceContainer = BabyColors.Surface,
    surfaceContainerHigh = BabyColors.SurfaceRaised,
    surfaceContainerHighest = BabyColors.SurfaceVariant,
    inverseSurface = BabyColors.OnSurface,
    inverseOnSurface = BabyColors.OnPrimary,
    error = BabyColors.Alert,
    onError = BabyColors.OnAlert,
    errorContainer = BabyColors.Alert,
    onErrorContainer = BabyColors.OnAlert,
    outline = BabyColors.outline(0.22f),
    outlineVariant = BabyColors.Outline,
    scrim = Color(0xCC0D0B24),
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** For unit codes like 7F3A-C21D. */
@Composable
internal fun monoFamily() = FontFamily(Font(Res.font.jetbrains_mono_semibold, FontWeight.SemiBold))

@Composable
private fun nunitoFamily() = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
    Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(Res.font.nunito_black, FontWeight.Black),
)

@Composable
private fun typography(): Typography {
    val nunito = nunitoFamily()
    fun style(size: Int, weight: FontWeight, lineHeight: Double = 1.3, letterSpacing: Double = 0.0) = TextStyle(
        fontFamily = nunito,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.em,
        letterSpacing = letterSpacing.sp,
    )
    return Typography(
        displayLarge = style(48, FontWeight.Black, 1.05, -1.0),
        displayMedium = style(40, FontWeight.Black, 1.05, -0.8),
        // "Which phone is this?"
        displaySmall = style(34, FontWeight.Black, 1.08, -0.6),
        headlineLarge = style(32, FontWeight.Black, 1.1, -0.5),
        // "All quiet", "The baby is crying"
        headlineMedium = style(30, FontWeight.Black, 1.1, -0.4),
        headlineSmall = style(24, FontWeight.ExtraBold, 1.15, -0.3),
        // Role card titles
        titleLarge = style(22, FontWeight.ExtraBold, 1.2),
        titleMedium = style(17, FontWeight.ExtraBold, 1.25),
        titleSmall = style(16, FontWeight.ExtraBold, 1.25),
        bodyLarge = style(16, FontWeight.Bold, 1.35),
        bodyMedium = style(15, FontWeight.Normal, 1.45),
        bodySmall = style(13, FontWeight.Normal, 1.4),
        // Button text
        labelLarge = style(15, FontWeight.Bold, 1.2),
        // "LISTENS TO"
        labelMedium = style(12, FontWeight.Bold, 1.3, 0.6),
        labelSmall = style(12, FontWeight.Bold, 1.3),
    )
}

/** BabyCamera's look: dark whatever the system setting, Nunito, 20-24dp cards and pill buttons. */
@Composable
fun BabyCameraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme, typography = typography(), shapes = shapes, content = content)
}
