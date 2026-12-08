package com.burgerdemo.app.ui.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import com.burgerdemo.app.api.model.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MenuScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val items = listOf(
        MenuItem(id = "a1", name = "Classic Burger", description = "Beef, lettuce", price = 4200),
        MenuItem(id = "b2", name = "Cheese Burger", description = "Beef and cheddar", price = 4800),
    )

    @Test
    fun loadedShowsNameDescriptionAndPriceInOrder() {
        rule.setContent { MenuScreen(MenuUiState.Loaded(items), onRetry = {}) }
        listOf("Classic Burger", "Beef, lettuce", "₪42", "Cheese Burger", "Beef and cheddar", "₪48")
            .forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        val classicTop = rule.onNodeWithText("Classic Burger").fetchSemanticsNode().boundsInRoot.top
        val cheeseTop = rule.onNodeWithText("Cheese Burger").fetchSemanticsNode().boundsInRoot.top
        assert(classicTop < cheeseTop)
    }

    @Test
    fun loadingShowsIndicator() {
        rule.setContent { MenuScreen(MenuUiState.Loading, onRetry = {}) }
        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()
    }

    @Test
    fun errorShowsMessageAndRetryCallsBack() {
        var retries = 0
        rule.setContent { MenuScreen(MenuUiState.Error, onRetry = { retries++ }) }
        rule.onNodeWithText("Something went wrong").assertIsDisplayed()
        rule.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun emptyShowsUnavailableTextWithoutCallToAction() {
        rule.setContent { MenuScreen(MenuUiState.Empty, onRetry = {}) }
        rule.onNodeWithText("Menu is unavailable").assertIsDisplayed()
        rule.onNodeWithText("Retry").assertDoesNotExist()
        rule.onAllNodesWithContentDescription("Loading").assertCountEquals(0)
    }
}
