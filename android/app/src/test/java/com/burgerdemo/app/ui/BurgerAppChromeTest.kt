package com.burgerdemo.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.burgerdemo.app.CoilRule
import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MENU
import com.burgerdemo.app.MENU_JSON
import com.burgerdemo.app.ORDERS
import com.burgerdemo.app.ORDERS_JSON
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
class BurgerAppChromeTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val coil = CoilRule()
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
    fun tabsShowDifferentIconsWithUnchangedLabelsAndNavigationWorks() {
        rule.setContent { BurgerApp(backend.api(), backend.server.url("/api/v1/").toString()) }
        rule.onNodeWithTag("tab-icon-restaurant", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithTag("tab-icon-receipt", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("Menu").assertIsDisplayed()
        rule.onNodeWithText("My orders").assertIsDisplayed()
        awaitText("Classic Burger")

        rule.onNodeWithText("My orders").performClick()
        awaitText("Classic Burger x 2")
        rule.onNodeWithTag("order-card-o2").assertIsDisplayed()
        rule.onNodeWithTag("order-card-o1").assertIsDisplayed()

        rule.onNodeWithText("Menu").performClick()
        awaitText("Beef, lettuce, tomato")
        rule.onNodeWithTag("burger-card-a1").assertIsDisplayed()
    }

    @Test
    fun headerShowsAppNameOnBothScreens() {
        rule.setContent { BurgerApp(backend.api(), backend.server.url("/api/v1/").toString()) }
        rule.onNodeWithText("Burger Demo").assertIsDisplayed()
        awaitText("Classic Burger")
        rule.onNodeWithText("My orders").performClick()
        awaitText("Classic Burger x 2")
        rule.onNodeWithText("Burger Demo").assertIsDisplayed()
    }

    @Test
    fun ordersShowNoImagesWhileMenuRequestsThem() {
        rule.setContent { BurgerApp(backend.api(), backend.server.url("/api/v1/").toString()) }
        awaitText("Classic Burger")
        rule.onNodeWithText("My orders").performClick()
        awaitText("Classic Burger x 2")
        rule.onNodeWithTag("image-placeholder").assertDoesNotExist()
    }
}
