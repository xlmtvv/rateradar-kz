package kz.edu.kbtu.rateradar.presentation.favorites

import androidx.annotation.StringRes
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus

data class FavoritesUiState(
    val status: ScreenStatus = ScreenStatus.LOADING,
    val favorites: List<Favorite> = emptyList(),
    val removedFavorite: Favorite? = null,
    @StringRes val message: Int? = null,
)
