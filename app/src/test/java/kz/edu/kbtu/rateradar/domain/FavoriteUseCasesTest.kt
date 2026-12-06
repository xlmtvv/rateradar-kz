package kz.edu.kbtu.rateradar.domain

import kotlinx.coroutines.test.runTest
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.usecase.ToggleFavoriteUseCase
import kz.edu.kbtu.rateradar.domain.usecase.UpdateFavoriteNoteUseCase
import kz.edu.kbtu.rateradar.fake.FakeFavoriteRepository
import kz.edu.kbtu.rateradar.fake.testOffice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteUseCasesTest {

    private val repository = FakeFavoriteRepository()
    private val toggleFavorite = ToggleFavoriteUseCase(repository)
    private val updateNote = UpdateFavoriteNoteUseCase(repository)
    private val office = testOffice("7", name = "Abay Exchange")

    @Test
    fun toggleAddsOfficeThatIsNotSaved() = runTest {
        toggleFavorite(office, isFavorite = false)

        assertEquals(listOf(Favorite("7", "Abay Exchange", office.address)), repository.favorites.value)
    }

    @Test
    fun toggleRemovesSavedOffice() = runTest {
        toggleFavorite(office, isFavorite = false)

        toggleFavorite(office, isFavorite = true)

        assertTrue(repository.favorites.value.isEmpty())
    }

    @Test
    fun noteIsSavedWithoutSpaces() = runTest {
        toggleFavorite(office, isFavorite = false)

        val result = updateNote("7", "  near home  ")

        assertTrue(result.isSuccess)
        assertEquals("near home", repository.favorites.value.single().note)
    }

    @Test
    fun tooLongNoteIsRejected() = runTest {
        toggleFavorite(office, isFavorite = false)

        val result = updateNote("7", "a".repeat(UpdateFavoriteNoteUseCase.MAX_LENGTH + 1))

        assertTrue(result.isFailure)
        assertEquals("", repository.favorites.value.single().note)
    }
}
