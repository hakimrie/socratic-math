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
    val KertasBuku = Color(0xFFF8FAFC)
    val GridLine = Color(0xFFE2E8F0)
    val TintaSamudra = Color(0xFF0F172A)
    val BiruIndigo = Color(0xFF1E3A8A)
    val LangitFrontier = Color(0xFF2563EB)
    val LangitSoft = Color(0xFFDBEAFE)
    val ZamrudNano = Color(0xFF059669)
    val ZamrudSoft = Color(0xFFD1FAE5)
    val KunyitNusantara = Color(0xFFD97706)
    val KunyitSoft = Color(0xFFFEF3C7)
    val MerahIntervensi = Color(0xFFE11D48)
    val MerahSoft = Color(0xFFFFE4E6)
    val SlateMuted = Color(0xFF64748B)
}

private val LightPalette = lightColorScheme(
    primary = GuruSobatColors.BiruIndigo,
    onPrimary = Color.White,
    primaryContainer = GuruSobatColors.LangitSoft,
    onPrimaryContainer = GuruSobatColors.BiruIndigo,
    secondary = GuruSobatColors.ZamrudNano,
    onSecondary = Color.White,
    secondaryContainer = GuruSobatColors.ZamrudSoft,
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = GuruSobatColors.KunyitNusantara,
    tertiaryContainer = GuruSobatColors.KunyitSoft,
    background = GuruSobatColors.KertasBuku,
    onBackground = GuruSobatColors.TintaSamudra,
    surface = Color.White,
    onSurface = GuruSobatColors.TintaSamudra,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFFCBD5E1)
)

private val GuruSobatTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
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
