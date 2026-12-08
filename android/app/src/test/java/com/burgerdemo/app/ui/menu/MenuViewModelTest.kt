package com.burgerdemo.app.ui.menu

import com.burgerdemo.app.CREATED_ORDER_JSON
import com.burgerdemo.app.CREATE_ORDER
import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MENU
import com.burgerdemo.app.MENU_JSON
import com.burgerdemo.app.MainDispatcherRule
import com.burgerdemo.app.awaitSettled
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    private fun loadedViewModel(): MenuViewModel {
        backend.enqueue(MENU, MENU_JSON)
        return MenuViewModel(backend.api()).also { it.settled() }
    }

    private fun MenuViewModel.loaded() = state.value as MenuUiState.Loaded

    private fun MenuViewModel.compose() {
        repeat(2) { increment("a1") }
        increment("b2")
    }

    private fun MenuViewModel.placed() = state.awaitSettled { (it as MenuUiState.Loaded).placing }

    @Test
    fun quantitiesStartAtZeroAndStayWithinZeroToTen() {
        val viewModel = loadedViewModel()
        assertEquals(0, viewModel.loaded().quantityOf("a1"))
        viewModel.decrement("a1")
        assertEquals(0, viewModel.loaded().quantityOf("a1"))
        repeat(12) { viewModel.increment("a1") }
        assertEquals(10, viewModel.loaded().quantityOf("a1"))
        viewModel.decrement("a1")
        assertEquals(9, viewModel.loaded().quantityOf("a1"))
    }

    @Test
    fun placeOrderIsRejectedWhenAllQuantitiesAreZero() {
        val viewModel = loadedViewModel()
        assertFalse(viewModel.loaded().canPlace)
        viewModel.placeOrder()
        viewModel.increment("a1")
        viewModel.decrement("a1")
        viewModel.placeOrder()
        assertEquals(0, backend.count(CREATE_ORDER))
    }

    @Test
    fun postsOnlyBurgerIdsAndQuantitiesForPositiveQuantities() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.increment("b2")
        viewModel.decrement("b2")
        viewModel.decrement("b2")
        viewModel.placeOrder()
        viewModel.placed()
        assertEquals(listOf(CREATE_ORDER), backend.requests.filter { it == CREATE_ORDER })
        assertEquals("""{"items":[{"burgerId":"a1","quantity":2}]}""", backend.bodies[backend.requests.indexOf(CREATE_ORDER)])
    }

    @Test
    fun successShowsServerTotalAndResetsQuantities() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.placeOrder()
        val loaded = viewModel.placed() as MenuUiState.Loaded
        assertEquals(14200, loaded.confirmationTotal)
        assertTrue(loaded.quantities.values.all { it == 0 })
        assertFalse(loaded.placeError)
        assertFalse(loaded.canPlace)
    }

    @Test
    fun confirmationClearsWhenCompositionChanges() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.placeOrder()
        viewModel.placed()
        viewModel.increment("a1")
        assertNull(viewModel.loaded().confirmationTotal)
    }

    @Test
    fun confirmationClearsWhenNewOrderIsPlacedAndOrdersCanFollowInARow() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        backend.enqueue(CREATE_ORDER, """{"id":"o4","items":[],"total":4200,"status":"received","createdAt":"2026-12-08T12:00:00.000Z"}""", 201)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.placeOrder()
        viewModel.placed()
        viewModel.increment("a1")
        viewModel.placeOrder()
        assertEquals(4200, (viewModel.placed() as MenuUiState.Loaded).confirmationTotal)
        assertEquals(2, backend.count(CREATE_ORDER))
    }

    @Test
    fun failureKeepsCompositionAndShowsErrorForEachFailureKind() {
        listOf(
            { backend.enqueue(CREATE_ORDER, """{"statusCode":400,"error":"Bad Request","message":"x"}""", 400) },
            { backend.enqueue(CREATE_ORDER, """{"statusCode":500,"error":"Internal Server Error","message":"x"}""", 500) },
            { backend.enqueue(CREATE_ORDER, "not json", 201) },
        ).forEach { enqueueFailure ->
            setUp()
            enqueueFailure()
            val viewModel = loadedViewModel()
            viewModel.compose()
            viewModel.placeOrder()
            val loaded = viewModel.placed() as MenuUiState.Loaded
            assertTrue(loaded.placeError)
            assertNull(loaded.confirmationTotal)
            assertEquals(mapOf("a1" to 2, "b2" to 1), loaded.quantities)
            assertEquals(1, backend.count(CREATE_ORDER))
            tearDown()
        }
    }

    @Test
    fun unreachableServerKeepsCompositionAndShowsError() {
        val viewModel = loadedViewModel()
        viewModel.compose()
        backend.shutdown()
        viewModel.placeOrder()
        val loaded = viewModel.placed() as MenuUiState.Loaded
        assertTrue(loaded.placeError)
        assertEquals(mapOf("a1" to 2, "b2" to 1), loaded.quantities)
    }

    @Test
    fun retryResendsTheSameCompositionOnceAndNothingIsAutomatic() {
        backend.enqueue(CREATE_ORDER, "{}", 500)
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.placeOrder()
        viewModel.placed()
        assertEquals(1, backend.count(CREATE_ORDER))
        viewModel.placeOrder()
        val loaded = viewModel.placed() as MenuUiState.Loaded
        assertEquals(2, backend.count(CREATE_ORDER))
        val posts = backend.requests.indices.filter { backend.requests[it] == CREATE_ORDER }.map { backend.bodies[it] }
        assertEquals(posts[0], posts[1])
        assertEquals(14200, loaded.confirmationTotal)
        assertFalse(loaded.placeError)
    }

    @Test
    fun noSecondRequestWhilePlacing() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201, delayMs = 500)
        val viewModel = loadedViewModel()
        viewModel.compose()
        viewModel.placeOrder()
        assertTrue(viewModel.loaded().placing)
        assertFalse(viewModel.loaded().canPlace)
        viewModel.placeOrder()
        viewModel.placeOrder()
        viewModel.placed()
        assertEquals(1, backend.count(CREATE_ORDER))
    }
}
