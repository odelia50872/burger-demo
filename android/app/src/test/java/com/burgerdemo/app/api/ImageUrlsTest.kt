package com.burgerdemo.app.api

import com.burgerdemo.app.FakeBackend
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageUrlsTest {
    @Test
    fun resolvesOriginAbsolutePathAgainstEmulatorBaseUrl() {
        assertEquals(
            "http://10.0.2.2:3000/images/classic.jpg",
            ImageUrls.resolve("http://10.0.2.2:3000/api/v1/", "/images/classic.jpg"),
        )
    }

    @Test
    fun resolvesAgainstMockWebServerBaseUrl() {
        val backend = FakeBackend().start()
        try {
            val base = backend.server.url("/api/v1/")
            assertEquals(
                "http://${base.host}:${base.port}/images/cheese.jpg",
                ImageUrls.resolve(base.toString(), "/images/cheese.jpg"),
            )
        } finally {
            backend.shutdown()
        }
    }
}
