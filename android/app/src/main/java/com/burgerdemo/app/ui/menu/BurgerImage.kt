package com.burgerdemo.app.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import com.burgerdemo.app.ui.theme.BurgerColors
import com.burgerdemo.app.ui.theme.Sizes

const val IMAGE_PLACEHOLDER_TAG = "image-placeholder"

@Composable
fun BurgerImage(url: String?, name: String, modifier: Modifier = Modifier) {
    val box = Modifier
        .widthIn(max = Sizes.imageMaxSize)
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(Sizes.imageShape)
        .background(BurgerColors.placeholder)
        .testTag(IMAGE_PLACEHOLDER_TAG)
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        if (url == null) {
            Box(box.semantics { contentDescription = name })
        } else {
            Box(box) {
                AsyncImage(
                    model = url,
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}
