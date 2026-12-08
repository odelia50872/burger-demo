package com.burgerdemo.app.ui.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burgerdemo.app.R
import com.burgerdemo.app.api.model.Order
import com.burgerdemo.app.ui.BurgerCard
import com.burgerdemo.app.ui.ErrorContent
import com.burgerdemo.app.ui.LoadingContent
import com.burgerdemo.app.ui.MessageContent
import com.burgerdemo.app.ui.format.formatPrice
import com.burgerdemo.app.ui.theme.Spacing
import com.burgerdemo.app.ui.theme.body
import com.burgerdemo.app.ui.theme.price

@Composable
fun OrdersRoute(viewModel: OrdersViewModel, modifier: Modifier = Modifier) {
    LaunchedEffect(viewModel) { viewModel.load() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrdersScreen(state = state, onRetry = viewModel::load, modifier = modifier)
}

@Composable
fun OrdersScreen(state: OrdersUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (state) {
        OrdersUiState.Loading -> LoadingContent(modifier)
        OrdersUiState.Error -> ErrorContent(onRetry, modifier)
        OrdersUiState.Empty -> MessageContent(R.string.orders_empty, modifier)
        is OrdersUiState.Loaded -> LazyColumn(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.l),
        ) {
            items(state.orders, key = { it.id }) { OrderCard(it) }
        }
    }
}

fun orderCardTag(id: String) = "order-card-$id"

@Composable
private fun OrderCard(order: Order) {
    BurgerCard(Modifier.testTag(orderCardTag(order.id))) {
        order.items.forEach {
            Text(stringResource(R.string.order_item_line, it.name, it.quantity), style = MaterialTheme.typography.body)
        }
        Text(stringResource(R.string.order_total, formatPrice(order.total)), style = MaterialTheme.typography.price)
        Text(stringResource(R.string.order_status, order.status.value), style = MaterialTheme.typography.body)
    }
}
