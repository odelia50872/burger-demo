package com.burgerdemo.app.ui.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.burgerdemo.app.CoilRule
import com.burgerdemo.app.api.ImageUrls
import com.burgerdemo.app.api.model.MenuItem
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
class MenuImageTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val coil = CoilRule()

    private val baseUrl = "http://10.0.2.2:3000/api/v1/"
    private val withImages = listOf(
        MenuItem(id = "a1", name = "Classic Burger", description = "Beef, lettuce", price = 4200, imagePath = "/images/a1.jpg"),
        MenuItem(id = "b2", name = "Cheese Burger", description = "Beef and cheddar", price = 4800, imagePath = "/images/b2.jpg"),
    )
    private val withoutImage = listOf(
        MenuItem(id = "c3", name = "Plain Burger", description = "Just beef", price = 3900),
    )

    private fun show(items: List<MenuItem>, actions: MenuActions = MenuActions(onRetry = {}), onResolve: () -> Unit = {}) =
        rule.setContent {
            MenuScreen(
                state = MenuUiState.Loaded(items),
                actions = actions,
                imageUrl = { onResolve(); ImageUrls.resolve(baseUrl, it) },
            )
        }

    private fun assertDetailsAndStepperWork(item: MenuItem, expectedIncrements: MutableList<String>) {
        rule.onNodeWithText(item.name).assertIsDisplayed()
        rule.onNodeWithText(item.description).assertIsDisplayed()
        rule.onNodeWithText("₪${item.price / 100}").assertIsDisplayed()
        rule.onNodeWithContentDescription("Increase ${item.name}").performClick()
        assertEquals(listOf(item.id), expectedIncrements)
    }

    @Test
    fun eachBurgerShowsPlaceholderAndImageNodeDescribedByNameAndRequestsResolvedUrl() {
        show(withImages)
        rule.onAllNodesWithTag(IMAGE_PLACEHOLDER_TAG).assertCountEquals(2)
        rule.onNodeWithContentDescription("Classic Burger").assertExists()
        rule.onNodeWithContentDescription("Cheese Burger").assertExists()
        rule.waitUntil(10_000) { coil.requestedUrls.size >= 2 }
        assertEquals(
            setOf("http://10.0.2.2:3000/images/a1.jpg", "http://10.0.2.2:3000/images/b2.jpg"),
            coil.requestedUrls.toSet(),
        )
        assertTrue(coil.requestedUrls.all { it.startsWith("http://10.0.2.2:3000/images/") })
    }

    @Test
    fun placeholderAndControlsRemainWhileImageLoads() {
        coil.behavior = CoilRule.Behavior.Never
        val clicks = mutableListOf<String>()
        show(withImages.take(1), MenuActions(onRetry = {}, onIncrement = { clicks += it }))
        rule.waitUntil(10_000) { coil.requestedUrls.isNotEmpty() }
        rule.onNodeWithTag(IMAGE_PLACEHOLDER_TAG).assertIsDisplayed()
        assertDetailsAndStepperWork(withImages[0], clicks)
    }

    @Test
    fun placeholderAndControlsRemainWhenImageFailsToLoad() {
        coil.behavior = CoilRule.Behavior.Error
        val clicks = mutableListOf<String>()
        show(withImages.take(1), MenuActions(onRetry = {}, onIncrement = { clicks += it }))
        rule.waitUntil(10_000) { coil.requestedUrls.isNotEmpty() }
        rule.waitForIdle()
        rule.onNodeWithTag(IMAGE_PLACEHOLDER_TAG).assertIsDisplayed()
        assertDetailsAndStepperWork(withImages[0], clicks)
    }

    @Test
    fun missingImagePathShowsNamedPlaceholderMakesNoRequestAndKeepsControls() {
        var resolved = 0
        val clicks = mutableListOf<String>()
        show(withoutImage, MenuActions(onRetry = {}, onIncrement = { clicks += it }), onResolve = { resolved++ })
        rule.waitForIdle()
        rule.onNodeWithTag(IMAGE_PLACEHOLDER_TAG).assertIsDisplayed()
        rule.onNodeWithContentDescription("Plain Burger").assertExists()
        assertEquals(0, resolved)
        assertTrue(coil.requestedUrls.isEmpty())
        rule.onNodeWithText("Plain Burger").assertIsDisplayed()
        rule.onNodeWithText("Just beef").assertIsDisplayed()
        rule.onNodeWithText("₪39").assertIsDisplayed()
        rule.onNodeWithContentDescription("Increase Plain Burger").performClick()
        assertEquals(listOf("c3"), clicks)
    }

    @Test
    fun burgersAreRenderedAsCardsContainingTheImage() {
        show(withImages)
        rule.onNodeWithTag(burgerCardTag("a1")).assertIsDisplayed()
        rule.onNodeWithTag(burgerCardTag("b2")).assertIsDisplayed()
    }

    private fun assertImageBoxIsSquare(expectedDp: Float? = null, fillsCardContent: Boolean = false) {
        show(withImages.take(1))
        rule.waitForIdle()
        val bounds = rule.onNodeWithTag(IMAGE_PLACEHOLDER_TAG).getUnclippedBoundsInRoot()
        assertEquals(bounds.width.value, bounds.height.value, 0.01f)
        assertTrue(bounds.width <= Sizes.imageMaxSize)
        expectedDp?.let { assertEquals(it, bounds.width.value, 0.5f) }
        if (fillsCardContent) {
            val card = rule.onNodeWithTag(burgerCardTag("a1")).getUnclippedBoundsInRoot()
            assertEquals((card.width - Spacing.l * 2).value, bounds.width.value, 0.5f)
        }
    }

    @Test
    fun imageBoxIsSquareAndCappedAtMaxSizeOnWideScreen() = assertImageBoxIsSquare(expectedDp = 320f)

    @Test
    @Config(qualifiers = "w320dp-h2400dp")
    fun imageBoxIsSquareAndFillsCardOnNarrowScreen() = assertImageBoxIsSquare(expectedDp = 256f, fillsCardContent = true)
}
