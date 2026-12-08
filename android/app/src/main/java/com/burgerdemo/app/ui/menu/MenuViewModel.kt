package com.burgerdemo.app.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burgerdemo.app.api.DefaultApi
import com.burgerdemo.app.api.callOrNull
import com.burgerdemo.app.api.model.CreateOrderItem
import com.burgerdemo.app.api.model.CreateOrderRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(private val api: DefaultApi) : ViewModel() {
    private val mutableState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val state: StateFlow<MenuUiState> = mutableState
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        loadJob?.cancel()
        mutableState.value = MenuUiState.Loading
        loadJob = viewModelScope.launch {
            val items = callOrNull { api.listMenu() }
            mutableState.value = when {
                items == null -> MenuUiState.Error
                items.isEmpty() -> MenuUiState.Empty
                else -> MenuUiState.Loaded(items)
            }
        }
    }

    fun increment(id: String) = changeQuantity(id, 1)

    fun decrement(id: String) = changeQuantity(id, -1)

    private fun changeQuantity(id: String, delta: Int) = updateLoaded { loaded ->
        if (loaded.placing) return@updateLoaded loaded
        val quantity = (loaded.quantityOf(id) + delta).coerceIn(0, MAX_QUANTITY)
        loaded.copy(
            quantities = loaded.quantities + (id to quantity),
            placeError = false,
            confirmationTotal = null,
        )
    }

    fun placeOrder() {
        val loaded = mutableState.value as? MenuUiState.Loaded ?: return
        if (!loaded.canPlace) return
        val items = loaded.quantities.filterValues { it > 0 }.map { CreateOrderItem(it.key, it.value) }
        mutableState.value = loaded.copy(placing = true, placeError = false, confirmationTotal = null)
        viewModelScope.launch {
            val order = callOrNull { api.createOrder(CreateOrderRequest(items)) }
            updateLoaded {
                if (order == null) it.copy(placing = false, placeError = true)
                else it.copy(placing = false, quantities = emptyMap(), confirmationTotal = order.total)
            }
        }
    }

    private fun updateLoaded(transform: (MenuUiState.Loaded) -> MenuUiState.Loaded) =
        mutableState.update { if (it is MenuUiState.Loaded) transform(it) else it }
}
