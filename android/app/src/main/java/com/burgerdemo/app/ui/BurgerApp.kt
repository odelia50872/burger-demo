package com.burgerdemo.app.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.burgerdemo.app.R
import com.burgerdemo.app.api.DefaultApi
import com.burgerdemo.app.api.ImageUrls
import com.burgerdemo.app.ui.menu.MenuRoute
import com.burgerdemo.app.ui.menu.MenuViewModel
import com.burgerdemo.app.ui.orders.OrdersRoute
import com.burgerdemo.app.ui.orders.OrdersViewModel
import com.burgerdemo.app.ui.theme.BurgerColors
import com.burgerdemo.app.ui.theme.BurgerNavigation
import com.burgerdemo.app.ui.theme.BurgerTheme
import com.burgerdemo.app.ui.theme.Sizes
import com.burgerdemo.app.ui.theme.tabLabel

enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int, val iconTag: String) {
    Menu(R.string.tab_menu, R.drawable.ic_restaurant, "tab-icon-restaurant"),
    Orders(R.string.tab_orders, R.drawable.ic_receipt, "tab-icon-receipt"),
}

@Composable
fun BurgerApp(api: DefaultApi, baseUrl: String? = null) {
    var selected by rememberSaveable { mutableStateOf(Tab.Menu) }
    val menuViewModel = viewModel { MenuViewModel(api) }
    val ordersViewModel = viewModel { OrdersViewModel(api) }
    val imageUrl = remember(baseUrl) { { path: String -> baseUrl?.let { ImageUrls.resolve(it, path) } ?: path } }
    BurgerTheme {
        Scaffold(
            topBar = { BurgerHeader() },
            bottomBar = {
                NavigationBar(containerColor = BurgerColors.surface) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == selected,
                            onClick = { selected = tab },
                            icon = {
                                Icon(
                                    painterResource(tab.icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(Sizes.iconSize).testTag(tab.iconTag),
                                )
                            },
                            label = { Text(stringResource(tab.label), style = MaterialTheme.typography.tabLabel) },
                            colors = BurgerNavigation.itemColors(),
                        )
                    }
                }
            },
        ) { padding ->
            when (selected) {
                Tab.Menu -> MenuRoute(menuViewModel, imageUrl, Modifier.padding(padding))
                Tab.Orders -> OrdersRoute(ordersViewModel, Modifier.padding(padding))
            }
        }
    }
}
