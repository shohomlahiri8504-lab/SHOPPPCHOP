package com.example.shopppchop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopppchop.R
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.example.shopppchop.viewmodel.AuthTab
import com.example.shopppchop.viewmodel.AuthViewModel
import com.example.shopppchop.viewmodel.OtpState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val FlipkartBlue = Color(0xFF2874F0)
val FlipkartOrange = Color(0xFFFB641B)
val FlipkartYellow = Color(0xFFFF9F00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel()
) {
    val selectedTab by authViewModel.selectedTab.collectAsStateWithLifecycle()
    val otpState by authViewModel.otpState.collectAsStateWithLifecycle()
    val enteredPhone by authViewModel.enteredPhone.collectAsStateWithLifecycle()
    val enteredEmail by authViewModel.enteredEmail.collectAsStateWithLifecycle()
    val enteredOtp by authViewModel.enteredOtp.collectAsStateWithLifecycle()
    val enteredPassword by authViewModel.enteredPassword.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "SHOPPPCHOP Logo",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("SHOPPPCHOP Login")
                    }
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
                    containerColor = FlipkartBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Flipkart Branding Header Banner
            FlipkartHeaderBanner()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tab Selector: Toggle between "Phone Number" and "Email ID"
                AuthTabSelector(
                    selectedTab = selectedTab,
                    onTabSelected = { authViewModel.setSelectedTab(it) }
                )

                // Render main flow or OTP state
                if (otpState is OtpState.Sent || (otpState is OtpState.Error && enteredOtp.isNotBlank())) {
                    // OTP Verification Overlay / Section
                    OtpVerificationSection(
                        target = if (selectedTab == AuthTab.PHONE) "+91 $enteredPhone" else enteredEmail,
                        otpValue = enteredOtp,
                        otpState = otpState,
                        onOtpChange = { authViewModel.onOtpChanged(it) },
                        onVerifyClick = {
                            val success = authViewModel.verifyOtp(enteredOtp)
                            if (success) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Logged in successfully!")
                                }
                                onLoginSuccess()
                            }
                        },
                        onResendOtp = {
                            authViewModel.sendOtp()
                            scope.launch {
                                snackbarHostState.showSnackbar("OTP Resent (Default test OTP: 123456)")
                            }
                        },
                        onEditTarget = {
                            authViewModel.resetOtpState()
                        }
                    )
                } else {
                    when (selectedTab) {
                        AuthTab.PHONE -> {
                            PhoneLoginSection(
                                phoneValue = enteredPhone,
                                otpState = otpState,
                                onPhoneChange = { authViewModel.onPhoneChanged(it) },
                                onRequestOtp = { authViewModel.sendOtp() }
                            )
                        }
                        AuthTab.EMAIL -> {
                            EmailLoginSection(
                                emailValue = enteredEmail,
                                passwordValue = enteredPassword,
                                otpState = otpState,
                                onEmailChange = { authViewModel.onEmailChanged(it) },
                                onPasswordChange = { authViewModel.onPasswordChanged(it) },
                                onLoginClick = {
                                    val success = authViewModel.loginWithEmail(enteredEmail, enteredPassword)
                                    if (success) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Logged in successfully!")
                                        }
                                        onLoginSuccess()
                                    }
                                },
                                onRequestOtpClick = {
                                    authViewModel.sendOtp()
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Skip / Continue as Guest
                OutlinedButton(
                    onClick = {
                        authViewModel.loginAsGuest()
                        onLoginSuccess()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(
                        text = "Skip / Continue as Guest",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }

                // Footer with Terms of Use & Privacy Policy
                LoginFooterText()
            }
        }
    }
}

@Composable
private fun FlipkartHeaderBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FlipkartBlue
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "SHOPPPCHOP Logo",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SHOPPPCHOP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Login",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Get access to your Orders, Wishlist and Recommendations",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.size(70.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "SHOPPPCHOP Official App Logo",
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthTabSelector(
    selectedTab: AuthTab,
    onTabSelected: (AuthTab) -> Unit
) {
    TabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = FlipkartBlue,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                color = FlipkartBlue,
                height = 3.dp
            )
        }
    ) {
        Tab(
            selected = selectedTab == AuthTab.PHONE,
            onClick = { onTabSelected(AuthTab.PHONE) },
            text = {
                Text(
                    text = "Phone Number",
                    fontWeight = if (selectedTab == AuthTab.PHONE) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
        )
        Tab(
            selected = selectedTab == AuthTab.EMAIL,
            onClick = { onTabSelected(AuthTab.EMAIL) },
            text = {
                Text(
                    text = "Email ID",
                    fontWeight = if (selectedTab == AuthTab.EMAIL) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
        )
    }
}

@Composable
private fun PhoneLoginSection(
    phoneValue: String,
    otpState: OtpState,
    onPhoneChange: (String) -> Unit,
    onRequestOtp: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter 10-digit mobile number to proceed",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Country Code +91 Box
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.height(56.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+91",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Phone Number Input Field
            OutlinedTextField(
                value = phoneValue,
                onValueChange = onPhoneChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Enter Mobile Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(8.dp)
            )
        }

        if (otpState is OtpState.Error) {
            Text(
                text = otpState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // REQUEST OTP Button
        Button(
            onClick = onRequestOtp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FlipkartOrange,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "REQUEST OTP",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun EmailLoginSection(
    emailValue: String,
    passwordValue: String,
    otpState: OtpState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRequestOtpClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter Email ID and password",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = emailValue,
            onValueChange = onEmailChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter Email Address (e.g. user@gmail.com)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(8.dp)
        )

        OutlinedTextField(
            value = passwordValue,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(8.dp)
        )

        if (otpState is OtpState.Error) {
            Text(
                text = otpState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FlipkartOrange,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "LOGIN",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.5.sp
            )
        }

        TextButton(
            onClick = onRequestOtpClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "Or Request OTP with Email",
                color = FlipkartBlue,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OtpVerificationSection(
    target: String,
    otpValue: String,
    otpState: OtpState,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendOtp: () -> Unit,
    onEditTarget: () -> Unit
) {
    var timerSeconds by remember { mutableIntStateOf(30) }

    LaunchedEffect(key1 = target) {
        timerSeconds = 30
        while (timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Verify 6-digit OTP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "OTP sent to $target",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(onClick = onEditTarget) {
                    Text("Change", color = FlipkartBlue, fontSize = 13.sp)
                }
            }

            // OTP Input Field
            OutlinedTextField(
                value = otpValue,
                onValueChange = onOtpChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter 6-digit OTP") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.VpnKey,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(8.dp)
            )

            // Test OTP hint badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = FlipkartYellow.copy(alpha = 0.15f),
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = FlipkartOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Default test OTP code is 123456",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (otpState is OtpState.Error) {
                Text(
                    text = otpState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Resend Timer Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (timerSeconds > 0) {
                    Text(
                        text = "Resend OTP in ${timerSeconds}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    TextButton(onClick = {
                        timerSeconds = 30
                        onResendOtp()
                    }) {
                        Text(
                            text = "Resend OTP",
                            color = FlipkartBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // VERIFY & CONTINUE Button
            Button(
                onClick = onVerifyClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FlipkartOrange,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "VERIFY & CONTINUE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun LoginFooterText() {
    Text(
        text = "By continuing, you agree to SHOPPPCHOP's Terms of Use and Privacy Policy.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        lineHeight = 16.sp
    )
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    SHOPPPCHOPTheme {
        LoginScreen(onLoginSuccess = {}, onBackClick = {})
    }
}
