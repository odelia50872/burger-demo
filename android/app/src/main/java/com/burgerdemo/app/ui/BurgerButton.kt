package com.burgerdemo.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.burgerdemo.app.ui.theme.BurgerButtons
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.Spacing

@Composable
fun BurgerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = Sizes.buttonHeight),
        enabled = enabled,
        shape = Sizes.controlShape,
        colors = BurgerButtons.filledColors(),
        contentPadding = PaddingValues(horizontal = Spacing.xl),
    ) { Text(text) }
}
