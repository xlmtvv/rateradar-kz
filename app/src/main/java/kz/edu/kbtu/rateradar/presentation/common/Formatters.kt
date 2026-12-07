package kz.edu.kbtu.rateradar.presentation.common

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kz.edu.kbtu.rateradar.R
import kotlin.math.roundToInt

@Composable
fun formatRate(value: Double): String = stringResource(R.string.rate_value, value)

@Composable
fun formatDistance(distanceKm: Double): String =
    if (distanceKm < 1) {
        stringResource(R.string.distance_meters, (distanceKm * 1000).roundToInt())
    } else {
        stringResource(R.string.distance_kilometers, distanceKm)
    }

@Composable
fun formatUpdatedAgo(updatedAtMillis: Long): String {
    val timeAgo = DateUtils.getRelativeTimeSpanString(
        updatedAtMillis,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
    )
    return stringResource(R.string.updated_ago, timeAgo)
}
