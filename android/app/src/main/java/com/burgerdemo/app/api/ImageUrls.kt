package com.burgerdemo.app.api

import okhttp3.HttpUrl.Companion.toHttpUrl

object ImageUrls {
    fun resolve(baseUrl: String, imagePath: String): String =
        requireNotNull(baseUrl.toHttpUrl().resolve(imagePath)) { "Cannot resolve $imagePath against $baseUrl" }.toString()
}
