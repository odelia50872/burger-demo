package com.burgerdemo.app.ui.orders

import com.burgerdemo.app.api.model.Order

sealed interface OrdersUiState {
    data object Loading : OrdersUiState
    data object Error : OrdersUiState
    data object Empty : OrdersUiState
    data class Loaded(val orders: List<Order>) : OrdersUiState
}
