package com.burgerdemo.app

import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
class MainActivityTest {
    @Test
    fun windowHasNoSystemActionBar() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        assertNull(activity.actionBar)
    }
}
