package com.example.castmos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Styles typographiques de la charte (Inter dans le prototype).
 * La police système sans-serif est utilisée : les tailles, graisses et interlignages
 * reprennent ceux du design system.
 */
object CastmosType {
    private val family = FontFamily.Default

    val Display = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.45).sp)
    val TitleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp)
    val Heading = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 29.sp, letterSpacing = (-0.45).sp)
    val Subtitle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 24.sp)
    val Title = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp)
    val Body = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp)
    val BodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)
    val Label = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp)
    val Caption = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 14.sp)
}

val Typography = Typography(
    displayLarge = CastmosType.Display,
    headlineLarge = CastmosType.TitleLarge,
    headlineMedium = CastmosType.Heading,
    titleLarge = CastmosType.Subtitle,
    titleMedium = CastmosType.Title,
    bodyLarge = CastmosType.Body,
    bodyMedium = CastmosType.BodySmall,
    labelMedium = CastmosType.Label,
    labelSmall = CastmosType.Caption,
)
