package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppType {
    val DisplayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        color = AppColors.TextPrimary
    )
    val DisplayMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        color = AppColors.TextPrimary
    )
    val Heading1 = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = AppColors.TextPrimary
    )
    val Heading2 = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = AppColors.TextPrimary
    )
    val Title1 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = AppColors.TextPrimary
    )
    val Title2 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = AppColors.TextPrimary
    )
    val Title3 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = AppColors.TextPrimary
    )
    val Body1 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = AppColors.TextSecondary
    )
    val Body2 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = AppColors.TextSecondary
    )
    val Caption = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = AppColors.TextMuted
    )
    val Micro = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = AppColors.TextDim
    )
}

val CrescTypography = Typography(
    displayLarge = AppType.DisplayLarge,
    displayMedium = AppType.DisplayMedium,
    headlineLarge = AppType.Heading1,
    headlineMedium = AppType.Heading2,
    titleLarge = AppType.Title1,
    titleMedium = AppType.Title2,
    titleSmall = AppType.Title3,
    bodyLarge = AppType.Body1,
    bodyMedium = AppType.Body2,
    labelMedium = AppType.Caption,
    labelSmall = AppType.Micro
)
