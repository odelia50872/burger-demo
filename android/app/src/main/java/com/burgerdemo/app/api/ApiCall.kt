package com.burgerdemo.app.api

import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.Response

suspend fun <T : Any> callOrNull(call: suspend () -> Response<T>): T? =
    try {
        call().takeIf { it.isSuccessful }?.body()
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }
