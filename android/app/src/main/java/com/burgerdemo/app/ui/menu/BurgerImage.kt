package com.burgerdemo.app.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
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
    val box = modifier
        .fillMaxWidth()
        .height(Sizes.imageHeight)
        .clip(Sizes.imageShape)
        .background(BurgerColors.placeholder)
        .testTag(IMAGE_PLACEHOLDER_TAG)
    if (url == null) {
        Box(box.semantics { contentDescription = name })
    } else {
        Box(box) {
            AsyncImage(
                model = url,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
