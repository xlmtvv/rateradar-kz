package kz.edu.kbtu.rateradar.presentation.details

import androidx.annotation.StringRes
import kz.edu.kbtu.rateradar.domain.model.Currency
import kz.edu.kbtu.rateradar.domain.model.Office

sealed interface OfficeDetailsUiState {
    data object Loading : OfficeDetailsUiState

    data object Error : OfficeDetailsUiState

    data object NotFound : OfficeDetailsUiState

    data class Content(
        val office: Office,
        val selectedCurrency: Currency,
        val isFavorite: Boolean,
        val note: String,
        @StringRes val message: Int? = null,
    ) : OfficeDetailsUiState
}
