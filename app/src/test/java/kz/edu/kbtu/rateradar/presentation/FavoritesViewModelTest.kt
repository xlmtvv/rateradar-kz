package kz.edu.kbtu.rateradar.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.edu.kbtu.rateradar.MainDispatcherRule
import kz.edu.kbtu.rateradar.R
import kz.edu.kbtu.rateradar.domain.model.Favorite
import kz.edu.kbtu.rateradar.domain.usecase.UpdateFavoriteNoteUseCase
import kz.edu.kbtu.rateradar.fake.FakeFavoriteRepository
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus
import kz.edu.kbtu.rateradar.presentation.favorites.FavoritesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val favorite = Favorite("1", "Abay Exchange", "Abay Ave 52", note = "near home")
    private val repository = FakeFavoriteRepository(listOf(favorite))

    // Created inside each test, after MainDispatcherRule has replaced Dispatchers.Main.
    private fun createViewModel() = FavoritesViewModel(repository, UpdateFavoriteNoteUseCase(repository))

    @Test
    fun showsSavedFavorites() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(ScreenStatus.CONTENT, viewModel.uiState.value.status)
        assertEquals(listOf(favorite), viewModel.uiState.value.favorites)
    }

    @Test
    fun removeThenUndoRestoresFavorite() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onRemove(favorite)
        assertEquals(ScreenStatus.EMPTY, viewModel.uiState.value.status)
        assertEquals(favorite, viewModel.uiState.value.removedFavorite)

        viewModel.onUndoRemove()
        assertEquals(listOf(favorite), viewModel.uiState.value.favorites)
        assertNull(viewModel.uiState.value.removedFavorite)
    }

    @Test
    fun savingNoteUpdatesItAndShowsMessage() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onSaveNote("1", "best EUR rate")

        assertEquals("best EUR rate", viewModel.uiState.value.favorites.single().note)
        assertEquals(R.string.note_saved, viewModel.uiState.value.message)
    }
}
