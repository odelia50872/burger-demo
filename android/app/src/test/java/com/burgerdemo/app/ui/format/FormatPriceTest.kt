package com.burgerdemo.app.ui.format

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatPriceTest {
    @Test
    fun formatsAgorotAsWholeShekelsWithSymbolBefore() {
        assertEquals("₪42", formatPrice(4200))
        assertEquals("₪142", formatPrice(14200))
    }
}
