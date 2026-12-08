package com.burgerdemo.app.ui.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.burgerdemo.app.api.model.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
class MenuSendingScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val items = listOf(
        MenuItem(id = "a1", name = "Classic Burger", description = "Beef, lettuce", price = 4200),
        MenuItem(id = "b2", name = "Cheese Burger", description = "Beef and cheddar", price = 4800),
    )
    private val sendingLabel = "Sending…"

    private fun loaded(placing: Boolean, placeError: Boolean = false) =
        MenuUiState.Loaded(items, mapOf("a1" to 1, "b2" to MAX_QUANTITY), placing, placeError)

    @Test
    fun whileSendingEveryStepperButtonAndPlaceOrderAreDisabledAndLabelIsSending() {
        var calls = 0
        val actions = MenuActions({}, { calls++ }, { calls++ }, { calls++ })
        rule.setContent { MenuScreen(loaded(placing = true), actions) }
        items.forEach {
            rule.onNodeWithContentDescription("Increase ${it.name}").assertIsNotEnabled().performClick()
            rule.onNodeWithContentDescription("Decrease ${it.name}").assertIsNotEnabled().performClick()
        }
        rule.onNodeWithText(sendingLabel).assertIsNotEnabled().performClick()
        rule.onNodeWithText("Place order").assertDoesNotExist()
        assertEquals(0, calls)
    }

    @Test
    fun sendingLabelIsExactlyOneEllipsisCharacter() {
        rule.setContent { MenuScreen(loaded(placing = true), MenuActions(onRetry = {})) }
        rule.onNodeWithText("Sending…").assertExists()
        rule.onNodeWithText("Sending...").assertDoesNotExist()
        assertEquals(8, sendingLabel.length)
    }

    @Test
    fun retryIsDisabledWhileSending() {
        rule.setContent { MenuScreen(loaded(placing = true, placeError = true), MenuActions(onRetry = {})) }
        rule.onNodeWithText("Retry").assertIsNotEnabled()
    }

    @Test
    fun afterSendingLabelAndNormalBoundsReturn() {
        rule.setContent { MenuScreen(loaded(placing = false), MenuActions(onRetry = {})) }
        rule.onNodeWithText("Place order").assertIsEnabled()
        rule.onNodeWithText(sendingLabel).assertDoesNotExist()
        rule.onNodeWithContentDescription("Increase Classic Burger").assertIsEnabled()
        rule.onNodeWithContentDescription("Decrease Classic Burger").assertIsEnabled()
        rule.onNodeWithContentDescription("Increase Cheese Burger").assertIsNotEnabled()
        rule.onNodeWithContentDescription("Decrease Cheese Burger").assertIsEnabled()
    }
}
