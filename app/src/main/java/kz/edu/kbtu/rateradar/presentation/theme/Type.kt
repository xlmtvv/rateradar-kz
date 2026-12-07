package kz.edu.kbtu.rateradar.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

private val DefaultTypography = Typography()

val AppTypography = DefaultTypography.copy(
    titleLarge = DefaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
)

val RateTextStyle: TextStyle = AppTypography.titleLarge.copy(fontFeatureSettings = "tnum")

val RateTextStyleSmall: TextStyle = AppTypography.titleMedium.copy(fontFeatureSettings = "tnum")
