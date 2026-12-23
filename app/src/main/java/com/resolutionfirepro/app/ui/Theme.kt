package com.resolutionfirepro.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PureBlack = Color(0xFF000000)
val CardBackground = Color(0xFF111111)
val CardBorder = Color(0xFF2B2B2B)
val FireRed = Color(0xFFFF1E1E)
val PureWhite = Color(0xFFFFFFFF)
val SecondaryGray = Color(0xFF9A9A9A)
val SuccessGreen = Color(0xFF00C853)
val SoftGreen = Color(0xFF90EE90)

private val DarkColors = darkColorScheme(
    primary = FireRed,
    onPrimary = PureWhite,
    secondary = FireRed,
    onSecondary = PureWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = CardBackground,
    onSurface = PureWhite,
    surfaceVariant = CardBackground,
    onSurfaceVariant = SecondaryGray,
    outline = CardBorder
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        color = PureWhite
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = PureWhite
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = PureWhite
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = PureWhite
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = SecondaryGray
    )
)

@Composable
fun FireProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content
    )
}
