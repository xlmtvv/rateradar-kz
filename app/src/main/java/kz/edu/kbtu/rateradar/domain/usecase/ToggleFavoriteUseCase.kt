package kz.edu.kbtu.rateradar.domain.usecase

import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.model.Office
import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository

class ToggleFavoriteUseCase(private val favoriteRepository: FavoriteRepository) {

    suspend operator fun invoke(office: Office, isFavorite: Boolean): Result<Unit> =
        if (isFavorite) {
            favoriteRepository.removeFavorite(office.id)
        } else {
            favoriteRepository.addFavorite(
                Favorite(officeId = office.id, name = office.name, address = office.address),
            )
        }
}
