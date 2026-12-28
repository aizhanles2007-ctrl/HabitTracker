package com.example.habittracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.habittracker.R

// Onest бір айнымалы файлдан тұрады: әр қалыңдық сол файлдан алынады.
@OptIn(ExperimentalTextApi::class)
private fun onest(weight: FontWeight) = Font(
    resId = R.font.onest,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

private val Onest = FontFamily(
    onest(FontWeight.Normal),
    onest(FontWeight.Medium),
    onest(FontWeight.SemiBold),
    onest(FontWeight.Bold)
)

private val Literata = FontFamily(Font(R.font.literata_italic, style = FontStyle.Italic))

/** Тек цитатаға арналған мәнер. */
val QuoteTextStyle = TextStyle(
    fontFamily = Literata,
    fontStyle = FontStyle.Italic,
    fontSize = 20.sp,
    lineHeight = 27.sp
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = Onest,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em
)

val AppTypography = Typography(
    displayLarge = style(64, 66, FontWeight.Bold, -0.04),
    displayMedium = style(48, 50, FontWeight.Bold, -0.03),
    displaySmall = style(38, 43, FontWeight.Bold, -0.02),
    headlineLarge = style(30, 34, FontWeight.Bold, -0.02),
    headlineMedium = style(28, 32, FontWeight.Bold, -0.02),
    headlineSmall = style(24, 29, FontWeight.Bold, -0.02),
    titleLarge = style(19, 25, FontWeight.SemiBold, -0.01),
    titleMedium = style(17, 22, FontWeight.SemiBold),
    titleSmall = style(15, 20, FontWeight.Medium),
    bodyLarge = style(16, 23, FontWeight.Normal),
    bodyMedium = style(14, 19, FontWeight.Normal),
    bodySmall = style(13, 17, FontWeight.Normal),
    labelLarge = style(16, 20, FontWeight.SemiBold),
    labelMedium = style(14, 18, FontWeight.Medium),
    labelSmall = style(12, 15, FontWeight.Medium)
)
