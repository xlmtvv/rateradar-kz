package kz.edu.kbtu.rateradar.presentation.details

import androidx.annotation.StringRes
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.Office

sealed interface OfficeDetailsUiState {
    data object Loading : OfficeDetailsUiState

    /** The office is not saved on the device and could not be downloaded. */
    data object Error : OfficeDetailsUiState

    /** The backend no longer has this office. */
    data object NotFound : OfficeDetailsUiState

    data class Content(
        val office: Office,
        val selectedCurrency: Currency,
        val isFavorite: Boolean,
        val note: String,
        @StringRes val message: Int? = null,
    ) : OfficeDetailsUiState
}
