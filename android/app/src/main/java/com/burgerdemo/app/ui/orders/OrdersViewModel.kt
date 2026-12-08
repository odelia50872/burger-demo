package com.burgerdemo.app.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burgerdemo.app.api.DefaultApi
import com.burgerdemo.app.api.callOrNull
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrdersViewModel(private val api: DefaultApi) : ViewModel() {
    private val mutableState = MutableStateFlow<OrdersUiState>(OrdersUiState.Loading)
    val state: StateFlow<OrdersUiState> = mutableState
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        mutableState.value = OrdersUiState.Loading
        loadJob = viewModelScope.launch {
            val orders = callOrNull { api.listOrders() }
            mutableState.value = when {
                orders == null -> OrdersUiState.Error
                orders.isEmpty() -> OrdersUiState.Empty
                else -> OrdersUiState.Loaded(orders)
            }
        }
    }
}
