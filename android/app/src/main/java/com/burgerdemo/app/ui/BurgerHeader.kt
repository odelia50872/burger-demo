package com.burgerdemo.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.burgerdemo.app.R
import com.burgerdemo.app.ui.theme.BurgerColors
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.Spacing
import com.burgerdemo.app.ui.theme.headerTitle

@Composable
fun BurgerHeader(modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), color = BurgerColors.brand, contentColor = BurgerColors.onBrand) {
        Box(
            Modifier.statusBarsPadding().height(Sizes.headerHeight).padding(horizontal = Spacing.l),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headerTitle)
        }
    }
}
