package com.example.shopppchop.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.rememberNavBackStack
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.example.shopppchop.viewmodel.AuthViewModel
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.ProductViewModel

data class TopLevelNavItem(
    val route: NavRoute,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val TOP_LEVEL_NAV_ITEMS = listOf(
    TopLevelNavItem(HomeRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TopLevelNavItem(CategoriesRoute, "Categories", Icons.Rounded.GridView, Icons.Outlined.GridView),
    TopLevelNavItem(CartRoute, "Cart", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    TopLevelNavItem(ProfileRoute, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
fun MainScreen(
    onOpenSellerMode: () -> Unit = {},
    modifier: Modifier = Modifier,
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val backStack = rememberNavBackStack(SplashRoute)
    val cartItemCount by cartViewModel.totalItemCount.collectAsStateWithLifecycle()

    val currentRoute = backStack.lastOrNull()
    val showBottomBar = currentRoute in listOf(HomeRoute, CategoriesRoute, CartRoute, ProfileRoute)

    fun selectTopLevel(targetRoute: NavRoute) {
        if (currentRoute == targetRoute) return

        // Clear sub-screens if any
        while (backStack.size > 1 && backStack.lastOrNull() !in listOf(HomeRoute, CategoriesRoute, CartRoute, ProfileRoute)) {
            backStack.removeAt(backStack.size - 1)
        }
        // Replace current top level if active
        if (backStack.lastOrNull() in listOf(HomeRoute, CategoriesRoute, CartRoute, ProfileRoute)) {
            backStack.removeAt(backStack.size - 1)
        }
        backStack.add(targetRoute)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    TOP_LEVEL_NAV_ITEMS.forEach { item ->
                        val isSelected = currentRoute == item.route

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectTopLevel(item.route) },
                            icon = {
                                if (item.route == CartRoute && cartItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError
                                            ) {
                                                Text(text = if (cartItemCount > 99) "99+" else cartItemCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavDisplay(
            backStack = backStack,
            onSelectTopLevel = { selectTopLevel(it) },
            productViewModel = productViewModel,
            cartViewModel = cartViewModel,
            authViewModel = authViewModel,
            onOpenSellerMode = onOpenSellerMode,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    SHOPPPCHOPTheme {
        MainScreen()
    }
}
