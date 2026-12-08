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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MenuViewModelSendingTest {
    @get:Rule
    val mainRule = MainDispatcherRule()
    private lateinit var backend: FakeBackend

    @Before
    fun setUp() {
        backend = FakeBackend().start()
    }

    @After
    fun tearDown() = backend.shutdown()

    private fun composedViewModel(): MenuViewModel {
        backend.enqueue(MENU, MENU_JSON)
        val viewModel = MenuViewModel(backend.api())
        viewModel.state.awaitSettled { it is MenuUiState.Loading }
        repeat(2) { viewModel.increment("a1") }
        viewModel.increment("b2")
        return viewModel
    }

    private fun MenuViewModel.loaded() = state.value as MenuUiState.Loaded

    private fun MenuViewModel.finished() = state.awaitSettled { (it as MenuUiState.Loaded).placing } as MenuUiState.Loaded

    private fun MenuViewModel.tryChangesWhileSending() {
        increment("a1")
        increment("b2")
        decrement("a1")
        decrement("b2")
        increment("zz")
    }

    @Test
    fun quantitiesDoNotChangeWhileSendingAndWorkAgainAfterSuccess() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201, delayMs = 500)
        val viewModel = composedViewModel()
        viewModel.placeOrder()
        assertTrue(viewModel.loaded().placing)
        val before = viewModel.loaded().quantities
        viewModel.tryChangesWhileSending()
        assertEquals(before, viewModel.loaded().quantities)
        assertTrue(viewModel.loaded().placing)

        val done = viewModel.finished()
        assertTrue(done.quantities.values.all { it == 0 })
        assertEquals(14200, done.confirmationTotal)
        viewModel.increment("a1")
        assertEquals(1, viewModel.loaded().quantityOf("a1"))
        assertEquals(1, backend.count(CREATE_ORDER))
    }

    @Test
    fun quantitiesAreKeptAfterFailureAndChangesWorkAgain() {
        backend.enqueue(CREATE_ORDER, """{"statusCode":500,"error":"Internal Server Error","message":"x"}""", 500, delayMs = 500)
        val viewModel = composedViewModel()
        viewModel.placeOrder()
        val before = viewModel.loaded().quantities
        viewModel.tryChangesWhileSending()
        assertEquals(before, viewModel.loaded().quantities)

        val done = viewModel.finished()
        assertTrue(done.placeError)
        assertEquals(mapOf("a1" to 2, "b2" to 1), done.quantities)
        viewModel.increment("a1")
        viewModel.decrement("b2")
        assertEquals(3, viewModel.loaded().quantityOf("a1"))
        assertEquals(0, viewModel.loaded().quantityOf("b2"))
        assertEquals(1, backend.count(CREATE_ORDER))
    }
}
