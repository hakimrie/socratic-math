package id.gurusobat.socraticmath.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object GuruSobatColors {
    // Colors matching Google Stitch 'Guru-Sobat Math Tutor UI' design tokens
    val KertasBuku = Color(0xFFFAF8FF)           // Stitch surface & background
    val Surface = Color(0xFFFAF8FF)              // Stitch surface alias
    val SurfaceCard = Color(0xFFFFFFFF)          // Stitch surface-container-lowest
    val SurfaceLow = Color(0xFFF2F3FF)           // Stitch surface-container-low
    val SurfaceContainerLow = Color(0xFFF2F3FF)  // Stitch surface-container-low alias
    val SurfaceContainer = Color(0xFFEAEDFF)     // Stitch surface-container
    val SurfaceHigh = Color(0xFFE2E7FF)          // Stitch surface-container-high
    val SurfaceContainerHigh = Color(0xFFE2E7FF) // Stitch surface-container-high alias
    val SurfaceContainerHighest = Color(0xFFDAE2FD) // Stitch surface-container-highest
    val GridLine = Color(0xFFDAE2FD)             // Stitch subtle major grid outline
    val GridSubLine = Color(0xFFE2E7FF)          // Stitch millimeter sub-grid outline
    val Outline = Color(0xFF757682)              // Stitch outline
    val OutlineVariant = Color(0xFFC5C5D3)       // Stitch outline-variant

    val TintaSamudra = Color(0xFF131B2E)         // Stitch on-surface
    val SlateMuted = Color(0xFF444651)           // Stitch on-surface-variant

    val BiruIndigo = Color(0xFF00236F)           // Stitch primary
    val BiruContainer = Color(0xFF1E3A8A)        // Stitch primary-container
    val BiruIndigoContainer = Color(0xFF1E3A8A)  // Stitch primary-container alias
    val LangitFrontier = Color(0xFF2563EB)       // Cloud fallback accent
    val LangitSoft = Color(0xFFDCE1FF)           // Stitch primary-fixed

    val ZamrudNano = Color(0xFF004A32)           // Stitch tertiary-container
    val ZamrudFixedDim = Color(0xFF68DBA9)       // Stitch tertiary-fixed-dim (Nano pulse dot)
    val ZamrudSoft = Color(0xFF85F8C4)           // Stitch tertiary-fixed
    val OnTertiaryFixed = Color(0xFF002114)      // Stitch on-tertiary-fixed
    val ZamrudOnContainer = Color(0xFF4AC08F)

    val KunyitNusantara = Color(0xFF904D00)      // Stitch secondary
    val KunyitSoft = Color(0xFFFFDCC3)           // Stitch secondary-fixed
    val OnSecondaryFixed = Color(0xFF2F1500)     // Stitch on-secondary-fixed
    val KunyitBadge = Color(0xFFFE932C)          // Stitch secondary-container

    val MerahIntervensi = Color(0xFFBA1A1A)      // Stitch error
    val MerahSoft = Color(0xFFFFDAD6)            // Stitch error-container
}

private val LightPalette = lightColorScheme(
    primary = GuruSobatColors.BiruIndigo,
    onPrimary = Color.White,
    primaryContainer = GuruSobatColors.BiruContainer,
    onPrimaryContainer = Color.White,
    secondary = GuruSobatColors.KunyitNusantara,
    onSecondary = Color.White,
    secondaryContainer = GuruSobatColors.KunyitSoft,
    onSecondaryContainer = GuruSobatColors.OnSecondaryFixed,
    tertiary = GuruSobatColors.ZamrudNano,
    tertiaryContainer = GuruSobatColors.ZamrudSoft,
    background = GuruSobatColors.KertasBuku,
    onBackground = GuruSobatColors.TintaSamudra,
    surface = GuruSobatColors.SurfaceCard,
    onSurface = GuruSobatColors.TintaSamudra,
    surfaceVariant = GuruSobatColors.SurfaceLow,
    onSurfaceVariant = GuruSobatColors.SlateMuted,
    outline = GuruSobatColors.OutlineVariant
)

private val GuruSobatTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 13.sp
    )
)

@Composable
fun GuruSobatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        typography = GuruSobatTypography,
        content = content
    )
}
