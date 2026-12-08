package com.burgerdemo.app

import com.burgerdemo.app.api.ApiFactory
import com.burgerdemo.app.api.DefaultApi
import java.util.concurrent.CopyOnWriteArrayList
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest

class FakeBackend : Dispatcher() {
    val server = MockWebServer()
    val requests = CopyOnWriteArrayList<String>()
    private val responses = mutableMapOf<String, MutableList<MockResponse>>()

    fun start(): FakeBackend {
        server.dispatcher = this
        server.start()
        return this
    }

    fun api(): DefaultApi = ApiFactory.create(server.url("/api/v1/").toString())

    fun enqueue(path: String, body: String, code: Int = 200) {
        val response = MockResponse.Builder()
            .code(code)
            .addHeader("Content-Type", "application/json")
            .body(body)
            .build()
        synchronized(responses) { responses.getOrPut(path) { mutableListOf() }.add(response) }
    }

    fun count(path: String): Int = requests.count { it == path }

    override fun dispatch(request: RecordedRequest): MockResponse {
        val key = "${request.method} ${request.url.encodedPath}"
        requests.add(key)
        val queue = synchronized(responses) { responses[key] }
        return synchronized(responses) { queue?.let { if (it.size > 1) it.removeAt(0) else it.firstOrNull() } }
            ?: MockResponse.Builder().code(404).build()
    }

    fun shutdown() = server.close()
}

const val MENU = "GET /api/v1/menu"
const val ORDERS = "GET /api/v1/orders"

val MENU_JSON = """[
  {"id":"a1","name":"Classic Burger","description":"Beef, lettuce, tomato","price":4200,"extra":"ignored"},
  {"id":"b2","name":"Cheese Burger","description":"Beef and cheddar","price":4800}
]"""

val ORDERS_JSON = """[
  {"id":"o2","items":[{"burgerId":"a1","name":"Classic Burger","quantity":2,"unitPrice":4200},{"burgerId":"b2","name":"Cheese Burger","quantity":1,"unitPrice":4800}],"total":13200,"status":"received","createdAt":"2026-12-07T12:00:00.000Z"},
  {"id":"o1","items":[{"burgerId":"b2","name":"Cheese Burger","quantity":3,"unitPrice":4800}],"total":14400,"status":"received","createdAt":"2026-12-06T12:00:00.000Z"}
]"""
