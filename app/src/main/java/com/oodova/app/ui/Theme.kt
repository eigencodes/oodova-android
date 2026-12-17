package com.oodova.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Oodova palette: bright, playful, Duolingo-like. */
object Oo {
    val Green = Color(0xFF58CC02)
    val GreenDark = Color(0xFF46A302)
    val GreenLight = Color(0xFFD7FFB8)

    val Blue = Color(0xFF1CB0F6)
    val BlueDark = Color(0xFF1899D6)
    val BlueLight = Color(0xFFDDF4FF)

    val Yellow = Color(0xFFFFC800)
    val YellowDark = Color(0xFFE0AB00)
    val YellowLight = Color(0xFFFFF4CC)

    val Orange = Color(0xFFFF9600)
    val OrangeDark = Color(0xFFE07F00)
    val OrangeLight = Color(0xFFFFE7C2)

    val Red = Color(0xFFFF4B4B)
    val RedDark = Color(0xFFEA2B2B)
    val RedLight = Color(0xFFFFDFE0)

    val Purple = Color(0xFFCE82FF)
    val PurpleDark = Color(0xFFA568CC)
    val PurpleLight = Color(0xFFF0DCFF)

    val Ink = Color(0xFF3C3C3C)
    val Muted = Color(0xFF777777)
    val Line = Color(0xFFE5E5E5)
    val Surface = Color(0xFFF7F7F7)
    val Disabled = Color(0xFFE5E5E5)
    val DisabledDark = Color(0xFFCFCFCF)
    val White = Color(0xFFFFFFFF)
    val CodeBg = Color(0xFF2B2D42)
    val CodeText = Color(0xFFF8F8F2)
}

private val OoColors = lightColorScheme(
    primary = Oo.Green,
    onPrimary = Oo.White,
    secondary = Oo.Blue,
    onSecondary = Oo.White,
    background = Oo.White,
    onBackground = Oo.Ink,
    surface = Oo.White,
    onSurface = Oo.Ink,
)

private val OoTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp),
)

private val OoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun OodovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OoColors,
        typography = OoTypography,
        shapes = OoShapes,
        content = content,
    )
}
