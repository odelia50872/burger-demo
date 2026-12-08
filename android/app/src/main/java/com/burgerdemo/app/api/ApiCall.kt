package com.burgerdemo.app.api

import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.Response

suspend fun <T : Any> callOrNull(call: suspend () -> Response<T>): T? =
    try {
        call().takeIf { it.isSuccessful }?.body()
    } catch (e: IOException) {
        null
    } catch (e: SerializationException) {
        null
    }
