package com.burgerdemo.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BurgerColorScheme = lightColorScheme(
    primary = BurgerColors.brandDark,
    onPrimary = BurgerColors.onBrand,
    background = BurgerColors.background,
    onBackground = BurgerColors.textPrimary,
    surface = BurgerColors.surface,
    onSurface = BurgerColors.textPrimary,
    onSurfaceVariant = BurgerColors.textSecondary,
    outline = BurgerColors.border,
    error = BurgerColors.error,
    secondaryContainer = BurgerColors.brandSubtle,
)

@Composable
fun BurgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BurgerColorScheme, typography = BurgerTypography, content = content)
}

object BurgerButtons {
    @Composable
    fun filledColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BurgerColors.brandDark,
        contentColor = BurgerColors.onBrand,
        disabledContainerColor = BurgerColors.disabledContainer,
        disabledContentColor = BurgerColors.disabledContent,
    )

    @Composable
    fun quantityColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = BurgerColors.surface,
        contentColor = BurgerColors.brandDark,
        disabledContainerColor = BurgerColors.disabledContainer,
        disabledContentColor = BurgerColors.disabledContent,
    )

    fun quantityBorder(enabled: Boolean) = BorderStroke(
        Sizes.borderWidth,
        if (enabled) BurgerColors.brandDark else BurgerColors.disabledContainer,
    )
}

object BurgerCards {
    @Composable
    fun colors(): CardColors = CardDefaults.outlinedCardColors(containerColor = BurgerColors.surface)

    fun border() = BorderStroke(Sizes.borderWidth, BurgerColors.border)
}

object BurgerNavigation {
    @Composable
    fun itemColors(): NavigationBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = BurgerColors.brand,
        selectedTextColor = BurgerColors.brand,
        unselectedIconColor = BurgerColors.textSecondary,
        unselectedTextColor = BurgerColors.textSecondary,
        indicatorColor = BurgerColors.brandSubtle,
    )
}
