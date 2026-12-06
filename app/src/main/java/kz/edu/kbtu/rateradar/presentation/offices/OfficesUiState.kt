package kz.edu.kbtu.rateradar.presentation.offices

import androidx.annotation.StringRes
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.OfficeWithRate
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus

data class OfficesUiState(
    val city: City = City.ALMATY,
    val currency: Currency = Currency.USD,
    val sortOrder: SortOrder = SortOrder.BEST_SELL,
    val offices: List<OfficeWithRate> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val status: ScreenStatus = ScreenStatus.LOADING,
    val isRefreshing: Boolean = false,
    /** The update failed, but saved offices are shown. The screen offers Retry in a Snackbar. */
    val showOfflineMessage: Boolean = false,
    /** Location permission was denied, so the screen explains why it is needed. */
    val showLocationRationale: Boolean = false,
    @StringRes val message: Int? = null,
)
