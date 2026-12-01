package com.example.shopppchop.ui.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.CartItem
import com.example.shopppchop.payment.RazorpayPaymentHandler
import com.example.shopppchop.ui.components.formatInrPrice
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.CheckoutViewModel
import com.example.shopppchop.viewmodel.OrderPlacementState
import kotlinx.coroutines.launch

data class PaymentOptionInfo(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badge: String? = null
)

val PAYMENT_OPTIONS = listOf(
    PaymentOptionInfo(
        id = "ONLINE",
        title = "Online Payment (Instant Pay / UPI / Cards)",
        description = "Pay securely via UPI, Credit/Debit Cards, NetBanking, or Wallets",
        icon = Icons.Rounded.AccountBalanceWallet,
        badge = "ONLINE / RECOMMENDED"
    ),
    PaymentOptionInfo(
        id = "COD",
        title = "Cash on Delivery (COD)",
        description = "Pay in cash when order arrives at your doorstep",
        icon = Icons.Rounded.Payments,
        badge = "POPULAR"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutAddressScreen(
    onBackClick: () -> Unit,
    onOrderPlacedSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    checkoutViewModel: CheckoutViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel()
) {
    val address by checkoutViewModel.address.collectAsStateWithLifecycle()
    val addressErrors by checkoutViewModel.addressErrors.collectAsStateWithLifecycle()
    val selectedPaymentMethod by checkoutViewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
    val orderPlacementState by checkoutViewModel.orderPlacementState.collectAsStateWithLifecycle()

    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()
    val subtotal by cartViewModel.subtotal.collectAsStateWithLifecycle()
    val deliveryFee by cartViewModel.deliveryFee.collectAsStateWithLifecycle()
    val discount by cartViewModel.discount.collectAsStateWithLifecycle()
    val totalAmount by cartViewModel.totalAmount.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Handle Order Placement State Side Effects
    LaunchedEffect(orderPlacementState) {
        when (orderPlacementState) {
            is OrderPlacementState.Success -> {
                val orderId = (orderPlacementState as OrderPlacementState.Success).order.id
                checkoutViewModel.resetOrderState()
                onOrderPlacedSuccess(orderId)
            }
            is OrderPlacementState.Error -> {
                val errorMsg = (orderPlacementState as OrderPlacementState.Error).message
                scope.launch {
                    snackbarHostState.showSnackbar(errorMsg)
                }
                checkoutViewModel.resetOrderState()
            }
            is OrderPlacementState.RequiresPayment -> {
                val req = orderPlacementState as OrderPlacementState.RequiresPayment
                RazorpayPaymentHandler.registerResultListener { isSuccess, successId, errorMsg ->
                    if (isSuccess) {
                        checkoutViewModel.placeOrder(isPaymentAlreadyDone = true)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Payment Failed: $errorMsg")
                        }
                        checkoutViewModel.resetOrderState()
                    }
                }
                RazorpayPaymentHandler.startPayment(
                    activity = context as Activity,
                    amountInRupees = req.amountInRupees,
                    orderId = req.orderId,
                    customerName = req.customerName,
                    customerPhone = req.customerPhone
                )
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Delivery & Checkout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            StickyPlaceOrderBottomBar(
                totalAmount = totalAmount,
                isLoading = orderPlacementState is OrderPlacementState.Loading,
                onPlaceOrderClick = {
                    checkoutViewModel.placeOrder()
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Address Collection Form
            AddressFormCard(
                address = address,
                errors = addressErrors,
                onNameChange = { checkoutViewModel.updateName(it) },
                onPhoneChange = { checkoutViewModel.updatePhone(it) },
                onPincodeChange = { checkoutViewModel.updatePincode(it) },
                onAddressLineChange = { checkoutViewModel.updateAddressLine(it) },
                onCityChange = { checkoutViewModel.updateCity(it) },
                onStateChange = { checkoutViewModel.updateState(it) }
            )

            // Section 2: Payment Method Selection
            PaymentMethodCard(
                selectedMethod = selectedPaymentMethod,
                onSelectMethod = { checkoutViewModel.selectPaymentMethod(it) }
            )

            // Section 3: Order Review & Pricing Summary
            OrderReviewCard(
                cartItems = cartItems,
                cartItemsCount = cartItems.sumOf { it.quantity },
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                discount = discount,
                totalAmount = totalAmount
            )

            // Trust guarantee banner
            TrustGuaranteeBanner()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AddressFormCard(
    address: Address,
    errors: Map<String, String>,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPincodeChange: (String) -> Unit,
    onAddressLineChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onStateChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Delivery Address",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full Name Input
            OutlinedTextField(
                value = address.name,
                onValueChange = onNameChange,
                label = { Text("Full Name *") },
                leadingIcon = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null) },
                isError = errors.containsKey("name"),
                supportingText = {
                    errors["name"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mobile Number & Pincode Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = address.phone,
                    onValueChange = onPhoneChange,
                    label = { Text("Mobile No. *") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = errors.containsKey("phone"),
                    supportingText = {
                        errors["phone"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.2f)
                )

                OutlinedTextField(
                    value = address.pincode,
                    onValueChange = onPincodeChange,
                    label = { Text("Pincode *") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.PinDrop, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errors.containsKey("pincode"),
                    supportingText = {
                        errors["pincode"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Street / House Address Input
            OutlinedTextField(
                value = address.addressLine,
                onValueChange = onAddressLineChange,
                label = { Text("Flat, House No., Building, Street *") },
                leadingIcon = { Icon(imageVector = Icons.Rounded.HomeWork, contentDescription = null) },
                isError = errors.containsKey("addressLine"),
                supportingText = {
                    errors["addressLine"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // City & State Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = address.city,
                    onValueChange = onCityChange,
                    label = { Text("City *") },
                    isError = errors.containsKey("city"),
                    supportingText = {
                        errors["city"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = address.state,
                    onValueChange = onStateChange,
                    label = { Text("State *") },
                    isError = errors.containsKey("state"),
                    supportingText = {
                        errors["state"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    selectedMethod: String,
    onSelectMethod: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PAYMENT_OPTIONS.forEach { option ->
                    val isSelected = selectedMethod == option.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMethod(option.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    option.badge?.let { bText ->
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFF2E7D32),
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = bText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = option.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderReviewCard(
    cartItems: List<CartItem>,
    cartItemsCount: Int,
    subtotal: Double,
    deliveryFee: Double,
    discount: Double,
    totalAmount: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Order Summary ($cartItemsCount items)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (cartItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.quantity}x ${item.product.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!item.selectedSize.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ) {
                                        Text(
                                            text = "Size: ${item.selectedSize}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatInrPrice(item.totalPrice),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            ReviewRow("Item Subtotal", formatInrPrice(subtotal))
            ReviewRow("Delivery Fee", if (deliveryFee == 0.0) "FREE" else formatInrPrice(deliveryFee))
            if (discount > 0) {
                ReviewRow("Promo Discount", "- ${formatInrPrice(discount)}", isGreen = true)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            ReviewRow("Total Amount", formatInrPrice(totalAmount), isBold = true)
        }
    }
}

@Composable
private fun ReviewRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    isGreen: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isGreen) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TrustGuaranteeBanner() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Safe & Secure 256-Bit Encrypted Payments. 100% Buyer Protection Guaranteed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StickyPlaceOrderBottomBar(
    totalAmount: Double,
    isLoading: Boolean,
    onPlaceOrderClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Grand Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatInrPrice(totalAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = onPlaceOrderClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Place Order", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckoutAddressScreenPreview() {
    SHOPPPCHOPTheme {
        CheckoutAddressScreen(
            onBackClick = {},
            onOrderPlacedSuccess = {}
        )
    }
}
