package com.burgerdemo.app.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burgerdemo.app.R
import com.burgerdemo.app.api.model.MenuItem
import com.burgerdemo.app.ui.BurgerButton
import com.burgerdemo.app.ui.BurgerCard
import com.burgerdemo.app.ui.ErrorContent
import com.burgerdemo.app.ui.ErrorText
import com.burgerdemo.app.ui.LoadingContent
import com.burgerdemo.app.ui.MessageContent
import com.burgerdemo.app.ui.format.formatPrice
import com.burgerdemo.app.ui.theme.BurgerButtons
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.Spacing
import com.burgerdemo.app.ui.theme.body
import com.burgerdemo.app.ui.theme.bodySecondary
import com.burgerdemo.app.ui.theme.itemTitle
import com.burgerdemo.app.ui.theme.label
import com.burgerdemo.app.ui.theme.price

class MenuActions(
    val onRetry: () -> Unit,
    val onIncrement: (String) -> Unit = {},
    val onDecrement: (String) -> Unit = {},
    val onPlaceOrder: () -> Unit = {},
)

fun quantityTag(id: String) = "quantity-$id"

fun burgerCardTag(id: String) = "burger-card-$id"

@Composable
fun MenuRoute(
    viewModel: MenuViewModel,
    imageUrl: (String) -> String,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        actions = MenuActions(viewModel::load, viewModel::increment, viewModel::decrement, viewModel::placeOrder),
        imageUrl = imageUrl,
        modifier = modifier,
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    actions: MenuActions,
    modifier: Modifier = Modifier,
    imageUrl: (String) -> String = { it },
) {
    when (state) {
        MenuUiState.Loading -> LoadingContent(modifier)
        MenuUiState.Error -> ErrorContent(actions.onRetry, modifier)
        MenuUiState.Empty -> MessageContent(R.string.menu_empty, modifier)
        is MenuUiState.Loaded -> Column(modifier.fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.l),
            ) {
                items(state.items, key = { it.id }) {
                    MenuItemCard(it, state.quantityOf(it.id), state.placing, imageUrl, actions)
                }
            }
            OrderFooter(state, actions)
        }
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    quantity: Int,
    placing: Boolean,
    imageUrl: (String) -> String,
    actions: MenuActions,
) {
    BurgerCard(Modifier.testTag(burgerCardTag(item.id))) {
        BurgerImage(item.imagePath?.let(imageUrl), item.name, Modifier.padding(bottom = Spacing.m))
        Text(item.name, style = MaterialTheme.typography.itemTitle)
        Text(
            item.description,
            style = MaterialTheme.typography.bodySecondary,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(formatPrice(item.price), style = MaterialTheme.typography.price)
        QuantityStepper(item, quantity, placing, actions)
    }
}

@Composable
private fun QuantityStepper(item: MenuItem, quantity: Int, placing: Boolean, actions: MenuActions) {
    val decrease = stringResource(R.string.decrease_quantity, item.name)
    val increase = stringResource(R.string.increase_quantity, item.name)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        QuantityButton(R.string.decrease_symbol, decrease, !placing && quantity > 0) { actions.onDecrement(item.id) }
        Text(quantity.toString(), Modifier.testTag(quantityTag(item.id)), style = MaterialTheme.typography.body)
        QuantityButton(R.string.increase_symbol, increase, !placing && quantity < MAX_QUANTITY) {
            actions.onIncrement(item.id)
        }
    }
}

@Composable
private fun QuantityButton(symbol: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(Sizes.quantityButton).semantics { contentDescription = description },
        shape = Sizes.controlShape,
        colors = BurgerButtons.quantityColors(),
        border = BurgerButtons.quantityBorder(enabled),
        contentPadding = PaddingValues(),
    ) { Text(stringResource(symbol), style = MaterialTheme.typography.label) }
}

@Composable
private fun OrderFooter(state: MenuUiState.Loaded, actions: MenuActions) {
    Column(
        Modifier.fillMaxWidth().padding(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        state.confirmationTotal?.let {
            Text(stringResource(R.string.order_placed, formatPrice(it)), style = MaterialTheme.typography.body)
        }
        if (state.placeError) {
            ErrorText()
            BurgerButton(stringResource(R.string.retry), actions.onPlaceOrder, enabled = !state.placing)
        }
        val placeLabel = if (state.placing) R.string.placing_order else R.string.place_order
        BurgerButton(
            stringResource(placeLabel),
            actions.onPlaceOrder,
            Modifier.fillMaxWidth(),
            enabled = state.canPlace,
        )
    }
}
