package kz.edu.kbtu.rateradar.domain.usecase

import kz.edu.kbtu.rateradar.domain.repository.FavoriteRepository

/** Saves a trimmed note. An empty note clears it, a note longer than [MAX_LENGTH] is rejected. */
class UpdateFavoriteNoteUseCase(private val favoriteRepository: FavoriteRepository) {

    suspend operator fun invoke(officeId: String, note: String): Result<Unit> {
        val cleanNote = note.trim()
        if (cleanNote.length > MAX_LENGTH) {
            return Result.failure(IllegalArgumentException("The note is longer than $MAX_LENGTH characters"))
        }
        return favoriteRepository.updateNote(officeId, cleanNote)
    }

    companion object {
        const val MAX_LENGTH = 120
    }
}
