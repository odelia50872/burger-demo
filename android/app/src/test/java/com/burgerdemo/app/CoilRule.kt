package com.burgerdemo.app

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult
import coil3.request.SuccessResult
import coil3.test.FakeImage
import coil3.test.FakeImageLoaderEngine
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.awaitCancellation
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.robolectric.RuntimeEnvironment

class CoilRule : TestWatcher() {
    enum class Behavior { Success, Error, Never }

    val requestedUrls = CopyOnWriteArrayList<String>()
    @Volatile
    var behavior = Behavior.Success

    override fun starting(description: Description) {
        val recording = object : Interceptor {
            override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
                requestedUrls += chain.request.data.toString()
                return when (behavior) {
                    Behavior.Success -> SuccessResult(FakeImage(), chain.request)
                    Behavior.Error -> ErrorResult(null, chain.request, IllegalStateException("image failed"))
                    Behavior.Never -> awaitCancellation()
                }
            }
        }
        val engine = FakeImageLoaderEngine.Builder().default(recording).build()
        val loader = ImageLoader.Builder(RuntimeEnvironment.getApplication()).components { add(engine) }.build()
        SingletonImageLoader.setUnsafe(loader)
    }

    override fun finished(description: Description) = SingletonImageLoader.reset()
}
