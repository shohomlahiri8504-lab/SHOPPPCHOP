package com.example.shopppchop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopppchop.ui.components.BannerCarousel
import com.example.shopppchop.ui.components.CategoryChipRow
import com.example.shopppchop.ui.components.FilterSortBottomSheet
import com.example.shopppchop.ui.components.FlashSaleSection
import com.example.shopppchop.ui.components.ProductCard
import com.example.shopppchop.ui.components.SearchBarComponent
import com.example.shopppchop.ui.components.SortOption
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onCartClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onOpenCouponWallet: () -> Unit = {},
    onOpenAddressBook: () -> Unit = {},
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel()
) {
    val searchQuery by productViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by productViewModel.selectedCategory.collectAsStateWithLifecycle()
    val categories by productViewModel.categories.collectAsStateWithLifecycle()
    val filteredProducts by productViewModel.filteredProducts.collectAsStateWithLifecycle()
    val flashSaleProducts by productViewModel.flashSaleProducts.collectAsStateWithLifecycle()
    val bannerUrls by productViewModel.bannerUrls.collectAsStateWithLifecycle()
    val cartItemCount by cartViewModel.totalItemCount.collectAsStateWithLifecycle()
    val currentSort by productViewModel.sortOption.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Bar: Search Bar with live filtering and notification / cart badges
            SearchBarComponent(
                query = searchQuery,
                onQueryChange = { productViewModel.onSearchQueryChange(it) },
                onNotificationClick = onNotificationClick,
                onCartClick = onCartClick,
                cartItemCount = cartItemCount,
                notificationCount = 2
            )

            // Quick Actions Bar (Wishlist, Coupons, Addresses, Filter)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilledTonalButton(
                        onClick = onWishlistClick,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Wishlist")
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = onOpenCouponWallet,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "Coupons")
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = onOpenAddressBook,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "Addresses")
                    }
                }
                
                item {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(imageVector = Icons.Rounded.FilterList, contentDescription = "Filter & Sort")
                    }
                }
            }

            // 2-Column Vertical Grid with Header Items
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Span Header Item 1: Auto-scrolling Promotional Banner Carousel
                item(span = { GridItemSpan(2) }) {
                    BannerCarousel(
                        bannerUrls = bannerUrls,
                        modifier = Modifier.padding(vertical = 4.dp),
                        onBannerClick = { }
                    )
                }

                // Span Header Item 2: Flash Sales & Lightning Deals Section with Live Countdown
                if (flashSaleProducts.isNotEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        FlashSaleSection(
                            flashSaleProducts = flashSaleProducts,
                            onProductClick = { onProductClick(it.id) },
                            onAddToCartClick = { clickedProd ->
                                cartViewModel.addToCart(clickedProd, 1)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar("Added ${clickedProd.title} to Cart")
                                }
                            }
                        )
                    }
                }

                // Span Header Item 3: Horizontal Category Filter Chips
                item(span = { GridItemSpan(2) }) {
                    Column {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                        CategoryChipRow(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onCategorySelected = { productViewModel.onCategorySelect(it) }
                        )
                    }
                }

                // Span Header Item 4: Section Title / Results Count
                item(span = { GridItemSpan(2) }) {
                    RowHeader(
                        title = if (selectedCategory.equals("All", ignoreCase = true)) "Featured Products" else selectedCategory,
                        count = filteredProducts.size
                    )
                }

                // Empty State Handler
                if (filteredProducts.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        EmptyProductsView(
                            onResetFilters = {
                                productViewModel.onSearchQueryChange("")
                                productViewModel.onCategorySelect("All")
                                productViewModel.setSortOption(SortOption.DEFAULT)
                            }
                        )
                    }
                } else {
                    // Product Cards
                    items(
                        items = filteredProducts,
                        key = { it.id }
                    ) { product ->
                        ProductCard(
                            product = product,
                            onProductClick = { onProductClick(it.id) },
                            onAddToCartClick = { clickedProd ->
                                cartViewModel.addToCart(clickedProd, 1)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar("Added ${clickedProd.title} to Cart")
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showFilterSheet) {
            FilterSortBottomSheet(
                sheetState = sheetState,
                currentSort = currentSort,
                selectedCategory = selectedCategory,
                categories = categories,
                onApply = { sortOption, cat ->
                    productViewModel.setSortOption(sortOption)
                    productViewModel.onCategorySelect(cat)
                },
                onDismiss = { showFilterSheet = false }
            )
        }
    }
}

@Composable
private fun RowHeader(
    title: String,
    count: Int
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "$title ($count)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyProductsView(onResetFilters: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No Products Found",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "We couldn't find any products matching your search or category filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onResetFilters) {
                Text(text = "Clear Search & Filters")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SHOPPPCHOPTheme {
        HomeScreen(onProductClick = {})
    }
}
