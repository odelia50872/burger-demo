package com.burgerdemo.app.ui.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import com.burgerdemo.app.api.model.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class MenuScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val items = listOf(
        MenuItem(id = "a1", name = "Classic Burger", description = "Beef, lettuce", price = 4200),
        MenuItem(id = "b2", name = "Cheese Burger", description = "Beef and cheddar", price = 4800),
    )

    @Test
    @Config(qualifiers = "w411dp-h2400dp")
    fun loadedShowsNameDescriptionAndPriceInOrder() {
        rule.setContent { MenuScreen(MenuUiState.Loaded(items), MenuActions(onRetry = {})) }
        listOf("Classic Burger", "Beef, lettuce", "₪42", "Cheese Burger", "Beef and cheddar", "₪48")
            .forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        val classicTop = rule.onNodeWithText("Classic Burger").fetchSemanticsNode().boundsInRoot.top
        val cheeseTop = rule.onNodeWithText("Cheese Burger").fetchSemanticsNode().boundsInRoot.top
        assertTrue(classicTop < cheeseTop)
    }

    @Test
    fun loadingShowsIndicator() {
        rule.setContent { MenuScreen(MenuUiState.Loading, MenuActions(onRetry = {})) }
        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()
    }

    @Test
    fun errorShowsMessageAndRetryCallsBack() {
        var retries = 0
        rule.setContent { MenuScreen(MenuUiState.Error, MenuActions(onRetry = { retries++ })) }
        rule.onNodeWithText("Something went wrong").assertIsDisplayed()
        rule.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun emptyShowsUnavailableTextWithoutCallToAction() {
        rule.setContent { MenuScreen(MenuUiState.Empty, MenuActions(onRetry = {})) }
        rule.onNodeWithText("Menu is unavailable").assertIsDisplayed()
        rule.onNodeWithText("Retry").assertDoesNotExist()
        rule.onAllNodesWithContentDescription("Loading").assertCountEquals(0)
    }

    private fun loaded(
        quantities: Map<String, Int> = emptyMap(),
        placing: Boolean = false,
        placeError: Boolean = false,
        confirmationTotal: Int? = null,
    ) = MenuUiState.Loaded(items, quantities, placing, placeError, confirmationTotal)

    @Test
    @Config(qualifiers = "w411dp-h2400dp")
    fun everyBurgerHasStepperWithQuantityZeroAndNoTotalWhileComposing() {
        rule.setContent { MenuScreen(loaded(mapOf("a1" to 2)), MenuActions(onRetry = {})) }
        rule.onNodeWithTag(quantityTag("a1")).assertTextEquals("2")
        rule.onNodeWithTag(quantityTag("b2")).assertTextEquals("0")
        rule.onNodeWithContentDescription("Increase Cheese Burger").assertIsDisplayed()
        rule.onNodeWithContentDescription("Decrease Cheese Burger").assertIsDisplayed()
        rule.onAllNodesWithText("Total", substring = true).assertCountEquals(0)
        rule.onNodeWithText("Order placed", substring = true).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp")
    fun stepperButtonsCallBackWithBurgerId() {
        val log = mutableListOf<String>()
        val actions = MenuActions(onRetry = {}, onIncrement = { log += "+$it" }, onDecrement = { log += "-$it" })
        rule.setContent { MenuScreen(loaded(mapOf("a1" to 1)), actions) }
        rule.onNodeWithContentDescription("Increase Classic Burger").performClick()
        rule.onNodeWithContentDescription("Decrease Classic Burger").performClick()
        assertEquals(listOf("+a1", "-a1"), log)
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp")
    fun minusDisabledAtZeroAndPlusDisabledAtTen() {
        rule.setContent { MenuScreen(loaded(mapOf("b2" to 10)), MenuActions(onRetry = {})) }
        rule.onNodeWithContentDescription("Decrease Classic Burger").assertIsNotEnabled()
        rule.onNodeWithContentDescription("Increase Classic Burger").assertIsEnabled()
        rule.onNodeWithContentDescription("Increase Cheese Burger").assertIsNotEnabled()
        rule.onNodeWithContentDescription("Decrease Cheese Burger").assertIsEnabled()
    }

    @Test
    fun placeOrderButtonDisabledWhenEmptyOrPlacingAndEnabledOtherwise() {
        var placed = 0
        val actions = MenuActions(onRetry = {}, onPlaceOrder = { placed++ })
        var state by mutableStateOf(loaded())
        rule.setContent { MenuScreen(state, actions) }
        rule.onNodeWithText("Place order").assertIsDisplayed().assertIsNotEnabled()
        state = loaded(mapOf("a1" to 1), placing = true)
        rule.onNodeWithText("Sending…").assertIsNotEnabled()
        state = loaded(mapOf("a1" to 1))
        rule.onNodeWithText("Place order").assertIsEnabled().performClick()
        assertEquals(1, placed)
    }

    @Test
    fun confirmationShowsServerTotalInWholeShekels() {
        rule.setContent { MenuScreen(loaded(confirmationTotal = 14200), MenuActions(onRetry = {})) }
        rule.onNodeWithText("Order placed. Total: ₪142").assertIsDisplayed()
    }

    @Test
    fun placeErrorShowsMessageAndRetryAndKeepsQuantities() {
        var placed = 0
        val actions = MenuActions(onRetry = {}, onPlaceOrder = { placed++ })
        rule.setContent { MenuScreen(loaded(mapOf("a1" to 3), placeError = true), actions) }
        rule.onNodeWithText("Something went wrong").assertIsDisplayed()
        rule.onNodeWithTag(quantityTag("a1")).assertTextEquals("3")
        rule.onNodeWithText("Retry").performClick()
        assertEquals(1, placed)
    }

    @Test
    fun noErrorOrRetryWhenNoPlaceError() {
        rule.setContent { MenuScreen(loaded(mapOf("a1" to 3)), MenuActions(onRetry = {})) }
        rule.onNodeWithText("Something went wrong").assertDoesNotExist()
        rule.onNodeWithText("Retry").assertDoesNotExist()
    }
}
