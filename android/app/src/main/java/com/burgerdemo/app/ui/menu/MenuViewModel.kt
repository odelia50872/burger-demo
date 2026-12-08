package com.burgerdemo.app.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burgerdemo.app.api.DefaultApi
import com.burgerdemo.app.api.callOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MenuViewModel(private val api: DefaultApi) : ViewModel() {
    private val mutableState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val state: StateFlow<MenuUiState> = mutableState

    init {
        load()
    }

    fun load() {
        mutableState.value = MenuUiState.Loading
        viewModelScope.launch {
            val items = callOrNull { api.listMenu() }
            mutableState.value = when {
                items == null -> MenuUiState.Error
                items.isEmpty() -> MenuUiState.Empty
                else -> MenuUiState.Loaded(items)
            }
        }
    }
}
