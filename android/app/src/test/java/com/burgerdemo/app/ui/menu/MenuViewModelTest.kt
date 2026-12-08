package com.burgerdemo.app.ui.menu

import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MENU
import com.burgerdemo.app.MENU_JSON
import com.burgerdemo.app.MainDispatcherRule
import com.burgerdemo.app.awaitSettled
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MenuViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()
    private lateinit var backend: FakeBackend

    @Before
    fun setUp() {
        backend = FakeBackend().start()
    }

    @After
    fun tearDown() = backend.shutdown()

    private fun MenuViewModel.settled() = state.awaitSettled { it is MenuUiState.Loading }

    @Test
    fun startsLoadingThenShowsItemsInServerOrder() {
        backend.enqueue(MENU, MENU_JSON)
        val viewModel = MenuViewModel(backend.api())
        val loaded = viewModel.settled() as MenuUiState.Loaded
        assertEquals(listOf("Classic Burger", "Cheese Burger"), loaded.items.map { it.name })
        assertEquals(listOf(4200, 4800), loaded.items.map { it.price })
    }

    @Test
    fun emptyMenuGivesEmptyState() {
        backend.enqueue(MENU, "[]")
        assertEquals(MenuUiState.Empty, MenuViewModel(backend.api()).settled())
    }

    @Test
    fun errorStatusGivesErrorState() {
        backend.enqueue(MENU, """{"statusCode":500,"error":"Internal Server Error","message":"x"}""", 500)
        assertEquals(MenuUiState.Error, MenuViewModel(backend.api()).settled())
    }

    @Test
    fun malformedBodyGivesErrorState() {
        backend.enqueue(MENU, "not json")
        assertEquals(MenuUiState.Error, MenuViewModel(backend.api()).settled())
    }

    @Test
    fun unreachableServerGivesErrorState() {
        val api = backend.api()
        backend.shutdown()
        assertEquals(MenuUiState.Error, MenuViewModel(api).settled())
    }

    @Test
    fun retryAfterFailureShowsMenu() {
        backend.enqueue(MENU, "{}", 500)
        backend.enqueue(MENU, MENU_JSON)
        val viewModel = MenuViewModel(backend.api())
        assertEquals(MenuUiState.Error, viewModel.settled())
        viewModel.load()
        assertTrue(viewModel.settled() is MenuUiState.Loaded)
        assertEquals(2, backend.count(MENU))
    }

    @Test
    fun loadsOnlyOnceOnCreation() {
        backend.enqueue(MENU, MENU_JSON)
        MenuViewModel(backend.api()).settled()
        assertEquals(1, backend.count(MENU))
    }
}
