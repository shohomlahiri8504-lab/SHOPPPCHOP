package com.example.shopppchop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shopppchop.ui.components.CategoryChipRow
import com.example.shopppchop.ui.components.ProductCard
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

data class CategoryItemInfo(
    val name: String,
    val icon: ImageVector,
    val imageUrl: String,
    val itemCount: String,
    val gradientColors: List<Color>
)

val CATEGORY_ITEMS = listOf(
    CategoryItemInfo(
        name = "Fashion",
        icon = Icons.Rounded.Checkroom,
        imageUrl = "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&q=80",
        itemCount = "150+ Products",
        gradientColors = listOf(Color(0xFF8E24AA), Color(0xFFD81B60))
    ),
    CategoryItemInfo(
        name = "Footwear",
        icon = Icons.AutoMirrored.Rounded.DirectionsRun,
        imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80",
        itemCount = "60+ Products",
        gradientColors = listOf(Color(0xFF795548), Color(0xFF4E342E))
    ),
    CategoryItemInfo(
        name = "Electronics",
        icon = Icons.Rounded.Devices,
        imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&q=80",
        itemCount = "220+ Products",
        gradientColors = listOf(Color(0xFF1E88E5), Color(0xFF00ACC1))
    ),
    CategoryItemInfo(
        name = "Home",
        icon = Icons.Rounded.HomeWork,
        imageUrl = "https://images.unsplash.com/photo-1580481072645-022f9a6d8310?w=600&q=80",
        itemCount = "90+ Products",
        gradientColors = listOf(Color(0xFF43A047), Color(0xFF00897B))
    ),
    CategoryItemInfo(
        name = "Kitchen",
        icon = Icons.Rounded.Kitchen,
        imageUrl = "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600&q=80",
        itemCount = "80+ Products",
        gradientColors = listOf(Color(0xFFFB8C00), Color(0xFFF4511E))
    ),
    CategoryItemInfo(
        name = "Beauty",
        icon = Icons.Rounded.Face,
        imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&q=80",
        itemCount = "110+ Products",
        gradientColors = listOf(Color(0xFFE91E63), Color(0xFF9C27B0))
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onProductClick: (String) -> Unit,
    onCategorySelectedAndNavigateToHome: (String) -> Unit,
    modifier: Modifier = Modifier,
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel()
) {
    val selectedCategory by productViewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by productViewModel.searchQuery.collectAsStateWithLifecycle()
    val categories by productViewModel.categories.collectAsStateWithLifecycle()
    val filteredProducts by productViewModel.filteredProducts.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Explore Categories",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Section: Search Input + Category Chips
            item(span = { GridItemSpan(2) }) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { productViewModel.onSearchQueryChange(it) },
                        placeholder = { Text("Search products in categories...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Popular Categories",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Grid of 5 Category Cards
            items(
                items = CATEGORY_ITEMS,
                key = { it.name }
            ) { catInfo ->
                val isSelected = selectedCategory.equals(catInfo.name, ignoreCase = true)
                CategoryGridCard(
                    categoryInfo = catInfo,
                    isSelected = isSelected,
                    onCardClick = {
                        productViewModel.onCategorySelect(catInfo.name)
                    },
                    onViewInHomeClick = {
                        productViewModel.onCategorySelect(catInfo.name)
                        onCategorySelectedAndNavigateToHome(catInfo.name)
                    }
                )
            }

            // Section Header for Filtered Products
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = if (selectedCategory.equals("All", ignoreCase = true)) "All Products (${filteredProducts.size})" else "${selectedCategory} Collection (${filteredProducts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CategoryChipRow(
                        categories = categories,
                        selectedCategory = selectedCategory,
                        onCategorySelected = { productViewModel.onCategorySelect(it) }
                    )
                }
            }

            // Product Items matching category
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

@Composable
private fun CategoryGridCard(
    categoryInfo: CategoryItemInfo,
    isSelected: Boolean,
    onCardClick: () -> Unit,
    onViewInHomeClick: () -> Unit
) {
    val context = LocalContext.current

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = if (isSelected) 6.dp else 2.dp
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Image
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(categoryInfo.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = categoryInfo.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Gradient Overlay for Readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Selected Badge
            if (isSelected) {
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp)
                    )
                }
            }

            // Content Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryInfo.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = categoryInfo.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = categoryInfo.itemCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onViewInHomeClick() }
                ) {
                    Text(
                        text = "View in Home",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CategoriesScreenPreview() {
    SHOPPPCHOPTheme {
        CategoriesScreen(
            onProductClick = {},
            onCategorySelectedAndNavigateToHome = {}
        )
    }
}
