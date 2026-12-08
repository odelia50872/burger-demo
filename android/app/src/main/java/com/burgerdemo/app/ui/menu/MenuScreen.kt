package com.burgerdemo.app.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burgerdemo.app.R
import com.burgerdemo.app.api.model.MenuItem
import com.burgerdemo.app.ui.ErrorContent
import com.burgerdemo.app.ui.LoadingContent
import com.burgerdemo.app.ui.MessageContent
import com.burgerdemo.app.ui.format.formatPrice

class MenuActions(
    val onRetry: () -> Unit,
    val onIncrement: (String) -> Unit = {},
    val onDecrement: (String) -> Unit = {},
    val onPlaceOrder: () -> Unit = {},
)

fun quantityTag(id: String) = "quantity-$id"

@Composable
fun MenuRoute(viewModel: MenuViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        actions = MenuActions(viewModel::load, viewModel::increment, viewModel::decrement, viewModel::placeOrder),
        modifier = modifier,
    )
}

@Composable
fun MenuScreen(state: MenuUiState, actions: MenuActions, modifier: Modifier = Modifier) {
    when (state) {
        MenuUiState.Loading -> LoadingContent(modifier)
        MenuUiState.Error -> ErrorContent(actions.onRetry, modifier)
        MenuUiState.Empty -> MessageContent(R.string.menu_empty, modifier)
        is MenuUiState.Loaded -> Column(modifier.fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.items, key = { it.id }) { MenuItemRow(it, state.quantityOf(it.id), actions) }
            }
            OrderFooter(state, actions)
        }
    }
}

@Composable
private fun MenuItemRow(item: MenuItem, quantity: Int, actions: MenuActions) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            Text(item.description, style = MaterialTheme.typography.bodyMedium)
            Text(formatPrice(item.price), style = MaterialTheme.typography.bodyLarge)
        }
        QuantityStepper(item, quantity, actions)
    }
}

@Composable
private fun QuantityStepper(item: MenuItem, quantity: Int, actions: MenuActions) {
    val decrease = stringResource(R.string.decrease_quantity, item.name)
    val increase = stringResource(R.string.increase_quantity, item.name)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { actions.onDecrement(item.id) },
            enabled = quantity > 0,
            modifier = Modifier.semantics { contentDescription = decrease },
        ) { Text(stringResource(R.string.decrease_symbol)) }
        Text(quantity.toString(), Modifier.testTag(quantityTag(item.id)))
        OutlinedButton(
            onClick = { actions.onIncrement(item.id) },
            enabled = quantity < MAX_QUANTITY,
            modifier = Modifier.semantics { contentDescription = increase },
        ) { Text(stringResource(R.string.increase_symbol)) }
    }
}

@Composable
private fun OrderFooter(state: MenuUiState.Loaded, actions: MenuActions) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        state.confirmationTotal?.let { Text(stringResource(R.string.order_placed, formatPrice(it))) }
        if (state.placeError) {
            Text(stringResource(R.string.error_message))
            Button(onClick = actions.onPlaceOrder, enabled = !state.placing) { Text(stringResource(R.string.retry)) }
        }
        Button(onClick = actions.onPlaceOrder, enabled = state.canPlace, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.place_order))
        }
    }
}
