package kz.edu.kbtu.rateradar.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kz.edu.kbtu.rateradar.domain.model.ExchangeOffice
import kz.edu.kbtu.rateradar.domain.model.FavoriteOffice
import kz.edu.kbtu.rateradar.domain.repository.AnalyticsRepository
import kz.edu.kbtu.rateradar.domain.repository.FavoritesRepository
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeFavorites()
    private val analytics = object : AnalyticsRepository {
        override fun screen(name: String) {}
        override fun favoriteAdded(city: String) {}
        override fun favoritePinned(pinned: Boolean) {}
    }

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun heartAndPinFollowTheCurrentSnapshot() = runTest(dispatcher) {
        val model = FavoritesViewModel("student", repository, analytics)
        backgroundScope.launch { model.uiState.collect {} }
        runCurrent()
        val office = ExchangeOffice(1, "Test office", "Almaty", "", "", 500.0, 510.0, "")
        model.toggle(office)
        runCurrent()
        val item = model.uiState.value.items.single()
        assertEquals("1", item.id)
        model.pin(item)
        runCurrent()
        assertTrue(model.uiState.value.items.single().pinned)
        model.toggle(office)
        runCurrent()
        assertTrue(model.uiState.value.items.isEmpty())
    }

    @Test
    fun retryStartsANewListenerAfterAnError() = runTest(dispatcher) {
        repository.failRead = true
        val model = FavoritesViewModel("student", repository, analytics)
        backgroundScope.launch { model.uiState.collect {} }
        runCurrent()
        assertTrue(model.uiState.value.failed)
        repository.failRead = false
        model.retry()
        runCurrent()
        assertFalse(model.uiState.value.failed)
        repository.items.value = listOf(FavoriteOffice("7", "Changed in console"))
        runCurrent()
        assertEquals("Changed in console", model.uiState.value.items.single().name)
    }
}

private class FakeFavorites : FavoritesRepository {
    val items = MutableStateFlow(emptyList<FavoriteOffice>())
    var failRead = false

    override fun observe(uid: String) = flow {
        if (failRead) error("Read failed")
        emitAll(items)
    }

    override suspend fun add(uid: String, office: ExchangeOffice) {
        items.value += FavoriteOffice(office.id.toString(), office.name, office.city)
    }

    override suspend fun setPinned(uid: String, id: String, pinned: Boolean) {
        items.value = items.value.map { if (it.id == id) it.copy(pinned = pinned) else it }
    }

    override suspend fun remove(uid: String, id: String) {
        items.value = items.value.filter { it.id != id }
    }
}
