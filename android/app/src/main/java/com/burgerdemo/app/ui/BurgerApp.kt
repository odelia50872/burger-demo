package com.burgerdemo.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.burgerdemo.app.R
import com.burgerdemo.app.api.DefaultApi
import com.burgerdemo.app.ui.menu.MenuRoute
import com.burgerdemo.app.ui.menu.MenuViewModel
import com.burgerdemo.app.ui.orders.OrdersRoute
import com.burgerdemo.app.ui.orders.OrdersViewModel

enum class Tab(@StringRes val label: Int) {
    Menu(R.string.tab_menu),
    Orders(R.string.tab_orders),
}

@Composable
fun BurgerApp(api: DefaultApi) {
    var selected by rememberSaveable { mutableStateOf(Tab.Menu) }
    val menuViewModel = viewModel { MenuViewModel(api) }
    val ordersViewModel = viewModel { OrdersViewModel(api) }
    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == selected,
                            onClick = { selected = tab },
                            icon = {},
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            },
        ) { padding ->
            when (selected) {
                Tab.Menu -> MenuRoute(menuViewModel, Modifier.padding(padding))
                Tab.Orders -> OrdersRoute(ordersViewModel, Modifier.padding(padding))
            }
        }
    }
}
