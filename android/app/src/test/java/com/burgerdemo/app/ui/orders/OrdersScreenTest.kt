package com.burgerdemo.app.ui.orders

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.burgerdemo.app.api.model.Order
import com.burgerdemo.app.api.model.OrderItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OrdersScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val order = Order(
        id = "6a1b2c3d4e5f6a7b8c9d0e1f",
        items = listOf(
            OrderItem("a1", "Classic Burger", 2, 4200),
            OrderItem("b2", "Cheese Burger", 1, 4800),
        ),
        total = 13200,
        status = Order.Status.received,
        createdAt = "2026-12-07T12:00:00.000Z",
    )

    @Test
    fun loadedShowsItemLinesTotalAndStatusButNoIdOrDate() {
        rule.setContent { OrdersScreen(OrdersUiState.Loaded(listOf(order)), onRetry = {}) }
        rule.onNodeWithText("Classic Burger x 2").assertIsDisplayed()
        rule.onNodeWithText("Cheese Burger x 1").assertIsDisplayed()
        rule.onNodeWithText("Total: ₪132").assertIsDisplayed()
        rule.onNodeWithText("Status: received").assertIsDisplayed()
        rule.onAllNodesWithText(order.id, substring = true).assertCountEquals(0)
        rule.onAllNodesWithText("2026", substring = true).assertCountEquals(0)
    }

    @Test
    fun loadingShowsIndicator() {
        rule.setContent { OrdersScreen(OrdersUiState.Loading, onRetry = {}) }
        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()
    }

    @Test
    fun errorShowsMessageAndRetryCallsBack() {
        var retries = 0
        rule.setContent { OrdersScreen(OrdersUiState.Error, onRetry = { retries++ }) }
        rule.onNodeWithText("Something went wrong").assertIsDisplayed()
        rule.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun emptyShowsNoOrdersYetWithoutCallToAction() {
        rule.setContent { OrdersScreen(OrdersUiState.Empty, onRetry = {}) }
        rule.onNodeWithText("No orders yet").assertIsDisplayed()
        rule.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun hasNoRefreshControl() {
        rule.setContent { OrdersScreen(OrdersUiState.Loaded(listOf(order)), onRetry = {}) }
        rule.onAllNodesWithText("Refresh", ignoreCase = true).assertCountEquals(0)
        rule.onAllNodesWithText("Retry").assertCountEquals(0)
    }
}
