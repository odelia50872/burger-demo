package com.burgerdemo.app.ui.menu

import com.burgerdemo.app.api.model.MenuItem

const val MAX_QUANTITY = 10

sealed interface MenuUiState {
    data object Loading : MenuUiState
    data object Error : MenuUiState
    data object Empty : MenuUiState
    data class Loaded(
        val items: List<MenuItem>,
        val quantities: Map<String, Int> = emptyMap(),
        val placing: Boolean = false,
        val placeError: Boolean = false,
        val confirmationTotal: Int? = null,
    ) : MenuUiState {
        fun quantityOf(id: String): Int = quantities[id] ?: 0
        val canPlace: Boolean get() = !placing && quantities.values.any { it > 0 }
    }
}
