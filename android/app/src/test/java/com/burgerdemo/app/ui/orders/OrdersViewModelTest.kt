package com.burgerdemo.app.ui.orders

import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MainDispatcherRule
import com.burgerdemo.app.ORDERS
import com.burgerdemo.app.ORDERS_JSON
import com.burgerdemo.app.awaitSettled
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OrdersViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()
    private lateinit var backend: FakeBackend

    @Before
    fun setUp() {
        backend = FakeBackend().start()
    }

    @After
    fun tearDown() = backend.shutdown()

    private fun OrdersViewModel.settled() = state.awaitSettled { it is OrdersUiState.Loading }

    @Test
    fun doesNotRequestUntilLoadIsCalled() {
        OrdersViewModel(backend.api())
        assertEquals(0, backend.count(ORDERS))
    }

    @Test
    fun loadShowsOrdersInServerOrder() {
        backend.enqueue(ORDERS, ORDERS_JSON)
        val viewModel = OrdersViewModel(backend.api())
        viewModel.load()
        val loaded = viewModel.settled() as OrdersUiState.Loaded
        assertEquals(listOf("o2", "o1"), loaded.orders.map { it.id })
    }

    @Test
    fun emptyListGivesEmptyState() {
        backend.enqueue(ORDERS, "[]")
        val viewModel = OrdersViewModel(backend.api())
        viewModel.load()
        assertEquals(OrdersUiState.Empty, viewModel.settled())
    }

    @Test
    fun errorStatusGivesErrorState() {
        backend.enqueue(ORDERS, "{}", 500)
        val viewModel = OrdersViewModel(backend.api())
        viewModel.load()
        assertEquals(OrdersUiState.Error, viewModel.settled())
    }

    @Test
    fun unreachableServerGivesErrorState() {
        val api = backend.api()
        backend.shutdown()
        val viewModel = OrdersViewModel(api)
        viewModel.load()
        assertEquals(OrdersUiState.Error, viewModel.settled())
    }

    @Test
    fun everyLoadRequestsAgainAndRetryRecovers() {
        backend.enqueue(ORDERS, "{}", 500)
        backend.enqueue(ORDERS, ORDERS_JSON)
        backend.enqueue(ORDERS, "[]")
        val viewModel = OrdersViewModel(backend.api())
        viewModel.load()
        assertEquals(OrdersUiState.Error, viewModel.settled())
        viewModel.load()
        assertTrue(viewModel.settled() is OrdersUiState.Loaded)
        viewModel.load()
        assertEquals(OrdersUiState.Empty, viewModel.settled())
        assertEquals(3, backend.count(ORDERS))
    }
}
