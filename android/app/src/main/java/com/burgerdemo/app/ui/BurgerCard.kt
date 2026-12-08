package com.burgerdemo.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.burgerdemo.app.ui.theme.BurgerCards
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.Spacing

@Composable
fun BurgerCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = Sizes.cardShape,
        colors = BurgerCards.colors(),
        border = BurgerCards.border(),
    ) {
        Column(Modifier.padding(Spacing.l), content = content)
    }
}
