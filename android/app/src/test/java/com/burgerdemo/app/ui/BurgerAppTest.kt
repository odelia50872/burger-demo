package com.burgerdemo.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.burgerdemo.app.CREATED_ORDER_JSON
import com.burgerdemo.app.CREATE_ORDER
import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MENU
import com.burgerdemo.app.MENU_JSON
import com.burgerdemo.app.ORDERS
import com.burgerdemo.app.ORDERS_JSON
import com.burgerdemo.app.ui.menu.quantityTag
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class BurgerAppTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var backend: FakeBackend

    @Before
    fun setUp() {
        backend = FakeBackend().start()
        backend.enqueue(MENU, MENU_JSON)
        backend.enqueue(ORDERS, ORDERS_JSON)
    }

    @After
    fun tearDown() = backend.shutdown()

    private fun awaitText(text: String) = rule.waitUntil(10_000) {
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun startsOnMenuWithTwoLabelledTabsAndSwitchesBetweenThem() {
        rule.setContent { BurgerApp(backend.api()) }
        rule.onNodeWithText("Menu").assertIsDisplayed()
        rule.onNodeWithText("My orders").assertIsDisplayed()
        awaitText("Classic Burger")

        rule.onNodeWithText("My orders").performClick()
        awaitText("Classic Burger x 2")
        rule.onAllNodesWithText("Beef, lettuce, tomato").fetchSemanticsNodes().let { assertEquals(0, it.size) }

        rule.onNodeWithText("Menu").performClick()
        awaitText("Beef, lettuce, tomato")
    }

    @Test
    fun ordersReloadEachTimeTabOpensButMenuLoadsOnce() {
        rule.setContent { BurgerApp(backend.api()) }
        awaitText("Classic Burger")
        repeat(2) {
            rule.onNodeWithText("My orders").performClick()
            awaitText("Classic Burger x 2")
            rule.onNodeWithText("Menu").performClick()
            awaitText("Beef, lettuce, tomato")
        }
        assertEquals(1, backend.count(MENU))
        assertEquals(2, backend.count(ORDERS))
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp")
    fun compositionSurvivesTabSwitchAndPlacedOrderAppearsAtTopOfMyOrders() {
        backend.enqueue(CREATE_ORDER, CREATED_ORDER_JSON, 201)
        backend.enqueue(ORDERS, "[$CREATED_ORDER_JSON,${ORDERS_JSON.trim().removePrefix("[")}")
        rule.setContent { BurgerApp(backend.api()) }
        awaitText("Classic Burger")
        rule.onNodeWithContentDescription("Increase Classic Burger").performClick()
        rule.onNodeWithContentDescription("Increase Classic Burger").performClick()
        rule.onNodeWithContentDescription("Increase Cheese Burger").performClick()

        rule.onNodeWithText("My orders").performClick()
        awaitText("Classic Burger x 2")
        rule.onNodeWithText("Menu").performClick()
        awaitText("Beef, lettuce, tomato")
        rule.onNodeWithTag(quantityTag("a1")).assertTextEquals("2")
        rule.onNodeWithTag(quantityTag("b2")).assertTextEquals("1")

        rule.onNodeWithText("Place order").performClick()
        awaitText("Order placed. Total: ₪142")
        rule.onNodeWithTag(quantityTag("a1")).assertTextEquals("0")
        assertEquals("""{"items":[{"burgerId":"a1","quantity":2},{"burgerId":"b2","quantity":1}]}""", backend.bodies[backend.requests.indexOf(CREATE_ORDER)])

        rule.onNodeWithText("My orders").performClick()
        awaitText("Total: ₪142")
        assertEquals(2, backend.count(ORDERS))
        assertTrue(rule.onAllNodesWithText("Total: ₪", substring = true).fetchSemanticsNodes().size == 3)
    }
}
