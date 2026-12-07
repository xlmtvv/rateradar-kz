package kz.edu.kbtu.rateradar.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.edu.kbtu.rateradar.MainDispatcherRule
import kz.edu.kbtu.rateradar.domain.model.AppSettings
import kz.edu.kbtu.rateradar.domain.model.City
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.usecase.GetOfficesUseCase
import kz.edu.kbtu.rateradar.domain.usecase.ToggleFavoriteUseCase
import kz.edu.kbtu.rateradar.fake.FakeFavoriteRepository
import kz.edu.kbtu.rateradar.fake.FakeLocationRepository
import kz.edu.kbtu.rateradar.fake.FakeOfficeRepository
import kz.edu.kbtu.rateradar.fake.FakeSettingsRepository
import kz.edu.kbtu.rateradar.fake.testOffice
import kz.edu.kbtu.rateradar.presentation.common.ScreenStatus
import kz.edu.kbtu.rateradar.presentation.offices.OfficesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OfficesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val offices = listOf(testOffice("1"), testOffice("2"), testOffice("3", city = City.ASTANA))
    private val favoriteRepository = FakeFavoriteRepository()
    private val settingsRepository = FakeSettingsRepository(AppSettings(city = City.ALMATY))
    private val locationRepository = FakeLocationRepository()

    private fun createViewModel(officeRepository: FakeOfficeRepository) = OfficesViewModel(
        getOffices = GetOfficesUseCase(officeRepository),
        toggleFavorite = ToggleFavoriteUseCase(favoriteRepository),
        officeRepository = officeRepository,
        settingsRepository = settingsRepository,
        locationRepository = locationRepository,
        favoriteRepository = favoriteRepository,
    )

    @Test
    fun showsOfficesOfSelectedCityAfterRefresh() = runTest {
        val viewModel = createViewModel(FakeOfficeRepository(serverOffices = offices))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals(ScreenStatus.CONTENT, state.status)
        assertEquals(listOf("1", "2"), state.offices.map { it.office.id }.sorted())
    }

    @Test
    fun showsErrorWithoutCacheAndRetryLoadsOffices() = runTest {
        val repository = FakeOfficeRepository(serverOffices = offices, isOnline = false)
        val viewModel = createViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertEquals(ScreenStatus.ERROR, viewModel.uiState.value.status)

        repository.isOnline = true
        viewModel.refresh()

        assertEquals(ScreenStatus.CONTENT, viewModel.uiState.value.status)
    }

    @Test
    fun showsSavedOfficesAndOfflineMessageWhenRefreshFails() = runTest {
        val repository = FakeOfficeRepository(cachedOffices = offices, isOnline = false)
        val viewModel = createViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals(ScreenStatus.CONTENT, state.status)
        assertTrue(state.showOfflineMessage)
    }

    @Test
    fun citySelectionIsSavedInSettings() = runTest {
        val viewModel = createViewModel(FakeOfficeRepository(serverOffices = offices))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onCitySelected(City.ASTANA)

        assertEquals(City.ASTANA, settingsRepository.settings.value.city)
        assertEquals(listOf("3"), viewModel.uiState.value.offices.map { it.office.id })
    }

    @Test
    fun nearestWithoutLocationShowsExplanation() = runTest {
        val viewModel = createViewModel(FakeOfficeRepository(serverOffices = offices))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onSortOrderSelected(SortOrder.NEAREST)

        assertTrue(viewModel.uiState.value.showLocationRationale)
    }

    @Test
    fun anotherSortOrderHidesLocationExplanation() = runTest {
        val viewModel = createViewModel(FakeOfficeRepository(serverOffices = offices))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        viewModel.onSortOrderSelected(SortOrder.NEAREST)

        viewModel.onSortOrderSelected(SortOrder.BEST_BUY)

        assertFalse(viewModel.uiState.value.showLocationRationale)
    }

    @Test
    fun heartAddsOfficeToFavorites() = runTest {
        val viewModel = createViewModel(FakeOfficeRepository(serverOffices = offices))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onFavoriteClick(offices.first())

        assertEquals(setOf("1"), viewModel.uiState.value.favoriteIds)
    }
}
