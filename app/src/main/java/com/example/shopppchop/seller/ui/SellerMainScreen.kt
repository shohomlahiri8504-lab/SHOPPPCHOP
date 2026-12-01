package com.example.shopppchop.seller.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopppchop.seller.viewmodel.SellerAddProductViewModel
import com.example.shopppchop.seller.viewmodel.SellerAuthViewModel
import com.example.shopppchop.seller.viewmodel.SellerDashboardViewModel
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme

data class SellerNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val SELLER_NAV_ITEMS = listOf(
    SellerNavItem("Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    SellerNavItem("Orders", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
    SellerNavItem("Add Product", Icons.Rounded.AddCircle, Icons.Outlined.AddCircle),
    SellerNavItem("Inventory", Icons.Rounded.Inventory, Icons.Outlined.Inventory)
)

@Composable
fun SellerMainScreen(
    onSwitchToCustomerApp: () -> Unit = {},
    modifier: Modifier = Modifier,
    authViewModel: SellerAuthViewModel = viewModel(),
    dashboardViewModel: SellerDashboardViewModel = viewModel(),
    addProductViewModel: SellerAddProductViewModel = viewModel()
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val sellerOrders by dashboardViewModel.sellerOrders.collectAsStateWithLifecycle()

    val unreadOrdersCount = remember(sellerOrders) { sellerOrders.count { !it.isRead } }

    if (!isLoggedIn) {
        SellerAuthScreen(
            onAuthSuccess = {
                selectedTabIndex = 0
            },
            modifier = modifier,
            authViewModel = authViewModel
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    SELLER_NAV_ITEMS.forEachIndexed { index, item ->
                        val isSelected = selectedTabIndex == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTabIndex = index },
                            icon = {
                                if (index == 1 && unreadOrdersCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(unreadOrdersCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title,
                                            tint = if (isSelected) Color(0xFF1565C0) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.title,
                                        tint = if (isSelected) Color(0xFF1565C0) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF1565C0) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTabIndex) {
                    0 -> SellerDashboardScreen(
                        onNavigateToAddProduct = { selectedTabIndex = 2 },
                        onNavigateToInventory = { selectedTabIndex = 3 },
                        onNavigateToProfile = { selectedTabIndex = 1 },
                        dashboardViewModel = dashboardViewModel,
                        authViewModel = authViewModel
                    )
                    1 -> SellerOrdersScreen(
                        onBackClick = { selectedTabIndex = 0 },
                        dashboardViewModel = dashboardViewModel
                    )
                    2 -> SellerAddProductScreen(
                        onBackClick = { selectedTabIndex = 0 },
                        onProductPublishedSuccess = { selectedTabIndex = 3 },
                        viewModel = addProductViewModel
                    )
                    3 -> SellerInventoryScreen(
                        onNavigateToAddProduct = { selectedTabIndex = 2 },
                        onBackClick = { selectedTabIndex = 0 },
                        dashboardViewModel = dashboardViewModel
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SellerMainScreenPreview() {
    SHOPPPCHOPTheme {
        SellerMainScreen()
    }
}
