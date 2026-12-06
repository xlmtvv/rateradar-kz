package kz.edu.kbtu.rateradar.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

private val DefaultTypography = Typography()

/** The default Material 3 type scale with slightly bolder screen titles. */
val AppTypography = DefaultTypography.copy(
    titleLarge = DefaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
)

/** Rates on office cards. "tnum" makes all digits the same width, so numbers line up. */
val RateTextStyle: TextStyle = AppTypography.titleLarge.copy(fontFeatureSettings = "tnum")

/** Rates in the table on the details screen. */
val RateTextStyleSmall: TextStyle = AppTypography.titleMedium.copy(fontFeatureSettings = "tnum")
