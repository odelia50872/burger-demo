package com.burgerdemo.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private fun TextStyle.token(size: TextUnit, weight: FontWeight) =
    copy(fontFamily = FontFamily.Default, fontSize = size, fontWeight = weight)

private val defaults = Typography()

val BurgerTypography = defaults.copy(
    titleLarge = defaults.titleLarge.token(20.sp, FontWeight.Bold),
    titleMedium = defaults.titleMedium.token(18.sp, FontWeight.SemiBold),
    titleSmall = defaults.titleSmall.token(16.sp, FontWeight.SemiBold),
    bodyLarge = defaults.bodyLarge.token(16.sp, FontWeight.Normal),
    bodyMedium = defaults.bodyMedium.token(14.sp, FontWeight.Normal),
    labelLarge = defaults.labelLarge.token(16.sp, FontWeight.SemiBold),
    labelMedium = defaults.labelMedium.token(12.sp, FontWeight.Medium),
)

val Typography.headerTitle get() = titleLarge
val Typography.itemTitle get() = titleMedium
val Typography.body get() = bodyLarge
val Typography.bodySecondary get() = bodyMedium
val Typography.price get() = titleSmall
val Typography.label get() = labelLarge
val Typography.tabLabel get() = labelMedium
