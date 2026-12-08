package com.burgerdemo.app.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burgerdemo.app.R
import com.burgerdemo.app.api.model.MenuItem
import com.burgerdemo.app.ui.ErrorContent
import com.burgerdemo.app.ui.LoadingContent
import com.burgerdemo.app.ui.MessageContent
import com.burgerdemo.app.ui.format.formatPrice

@Composable
fun MenuRoute(viewModel: MenuViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MenuScreen(state = state, onRetry = viewModel::load, modifier = modifier)
}

@Composable
fun MenuScreen(state: MenuUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (state) {
        MenuUiState.Loading -> LoadingContent(modifier)
        MenuUiState.Error -> ErrorContent(onRetry, modifier)
        MenuUiState.Empty -> MessageContent(R.string.menu_empty, modifier)
        is MenuUiState.Loaded -> LazyColumn(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.items, key = { it.id }) { MenuItemRow(it) }
        }
    }
}

@Composable
private fun MenuItemRow(item: MenuItem) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(item.name, style = MaterialTheme.typography.titleMedium)
        Text(item.description, style = MaterialTheme.typography.bodyMedium)
        Text(formatPrice(item.price), style = MaterialTheme.typography.bodyLarge)
    }
}
