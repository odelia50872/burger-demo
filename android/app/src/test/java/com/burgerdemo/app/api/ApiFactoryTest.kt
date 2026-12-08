package com.burgerdemo.app.api

import com.burgerdemo.app.FakeBackend
import com.burgerdemo.app.MENU
import com.burgerdemo.app.MENU_JSON
import com.burgerdemo.app.ORDERS
import com.burgerdemo.app.ORDERS_JSON
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ApiFactoryTest {
    private lateinit var backend: FakeBackend

    @Before
    fun setUp() {
        backend = FakeBackend().start()
    }

    @After
    fun tearDown() = backend.shutdown()

    @Test
    fun listMenuHitsApiV1MenuAndIgnoresUnknownKeys() {
        backend.enqueue(MENU, MENU_JSON)
        val items = runBlocking { backend.api().listMenu().body() }
        assertEquals(listOf(MENU), backend.requests.toList())
        assertEquals(listOf("Classic Burger", "Cheese Burger"), items?.map { it.name })
    }

    @Test
    fun listOrdersHitsApiV1Orders() {
        backend.enqueue(ORDERS, ORDERS_JSON)
        val orders = runBlocking { backend.api().listOrders().body() }
        assertEquals(listOf(ORDERS), backend.requests.toList())
        assertEquals(listOf("o2", "o1"), orders?.map { it.id })
    }
}
