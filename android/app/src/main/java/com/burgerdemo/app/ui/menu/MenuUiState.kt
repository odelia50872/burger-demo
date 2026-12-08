package com.burgerdemo.app.ui.menu

import com.burgerdemo.app.api.model.MenuItem

sealed interface MenuUiState {
    data object Loading : MenuUiState
    data object Error : MenuUiState
    data object Empty : MenuUiState
    data class Loaded(val items: List<MenuItem>) : MenuUiState
}
