package com.example.shopppchop.seller.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopppchop.R
import com.example.shopppchop.seller.viewmodel.SellerAuthTab
import com.example.shopppchop.seller.viewmodel.SellerAuthViewModel
import com.example.shopppchop.seller.viewmodel.SellerOtpState
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import kotlinx.coroutines.launch

@Composable
fun SellerAuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: SellerAuthViewModel = viewModel()
) {
    val selectedTab by authViewModel.selectedTab.collectAsStateWithLifecycle()
    val loginCredential by authViewModel.loginCredential.collectAsStateWithLifecycle()
    val loginPassword by authViewModel.loginPassword.collectAsStateWithLifecycle()

    val businessName by authViewModel.businessName.collectAsStateWithLifecycle()
    val gstin by authViewModel.gstin.collectAsStateWithLifecycle()
    val email by authViewModel.email.collectAsStateWithLifecycle()
    val phone by authViewModel.phone.collectAsStateWithLifecycle()
    val registerPassword by authViewModel.registerPassword.collectAsStateWithLifecycle()

    val otpState by authViewModel.otpState.collectAsStateWithLifecycle()
    val enteredOtp by authViewModel.enteredOtp.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E88E5),
                                Color(0xFF1565C0)
                            )
                        )
                    )
                    .padding(vertical = 36.dp, horizontal = 24.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "SHOPPPCHOP Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "SHOPPPCHOP Seller Hub",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Partner with us & reach millions of customers nationwide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Form Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Tab Switcher
                    TabRow(
                        selectedTabIndex = if (selectedTab == SellerAuthTab.LOGIN) 0 else 1,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Tab(
                            selected = selectedTab == SellerAuthTab.LOGIN,
                            onClick = { authViewModel.setSelectedTab(SellerAuthTab.LOGIN) },
                            text = {
                                Text(
                                    "Vendor Login",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == SellerAuthTab.REGISTER,
                            onClick = { authViewModel.setSelectedTab(SellerAuthTab.REGISTER) },
                            text = {
                                Text(
                                    "New Vendor Register",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (selectedTab == SellerAuthTab.LOGIN) {
                        // Vendor Login Tab Content
                        Text(
                            text = "Welcome Back, Vendor!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = loginCredential,
                            onValueChange = { authViewModel.updateLoginCredential(it) },
                            label = { Text("Email or Phone Number") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { authViewModel.updateLoginPassword(it) },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // OTP Verification Option
                        if (otpState is SellerOtpState.Sent || otpState is SellerOtpState.Verified) {
                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { authViewModel.updateEnteredOtp(it) },
                                label = { Text("Enter OTP (Simulated: 654321)") },
                                leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (otpState !is SellerOtpState.Sent) {
                                OutlinedButton(
                                    onClick = {
                                        authViewModel.sendOtp()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("OTP sent to your number (Use 654321)")
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Send OTP")
                                }
                            }

                            Button(
                                onClick = {
                                    if (otpState is SellerOtpState.Sent) {
                                        if (authViewModel.verifyOtp(enteredOtp)) {
                                            onAuthSuccess()
                                        }
                                    } else {
                                        if (authViewModel.loginWithEmail()) {
                                            onAuthSuccess()
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Please fill credential and password.")
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                            ) {
                                Text("Login to Hub", fontWeight = FontWeight.Bold)
                            }
                        }

                    } else {
                        // Vendor Registration Tab Content
                        Text(
                            text = "Register Your Business",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enter valid business and GSTIN details to start selling",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { authViewModel.updateBusinessName(it) },
                            label = { Text("Business / Store Name") },
                            leadingIcon = { Icon(Icons.Rounded.Business, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = gstin,
                            onValueChange = { authViewModel.updateGstin(it) },
                            label = { Text("GSTIN Number (e.g. 27AAAAA0000A1Z5)") },
                            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { authViewModel.updateEmail(it) },
                            label = { Text("Official Business Email") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { authViewModel.updatePhone(it) },
                            label = { Text("Mobile Number for OTP") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = registerPassword,
                            onValueChange = { authViewModel.updateRegisterPassword(it) },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        AnimatedVisibility(visible = otpState is SellerOtpState.Sent) {
                            Column {
                                OutlinedTextField(
                                    value = enteredOtp,
                                    onValueChange = { authViewModel.updateEnteredOtp(it) },
                                    label = { Text("Enter OTP (Simulated: 654321)") },
                                    leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        Button(
                            onClick = {
                                if (authViewModel.registerVendor()) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Vendor Registered Successfully!")
                                    }
                                    onAuthSuccess()
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Please fill all business details.")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                        ) {
                            Text("Register & Verify Vendor", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SellerAuthScreenPreview() {
    SHOPPPCHOPTheme {
        SellerAuthScreen(onAuthSuccess = {})
    }
}
