package com.example.shopppchop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.data.model.User
import com.example.shopppchop.data.repository.RepositoryProvider
import com.example.shopppchop.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Locale

enum class AuthTab {
    PHONE, EMAIL
}

sealed interface OtpState {
    object NotSent : OtpState
    object Sent : OtpState
    object Verified : OtpState
    data class Error(val message: String) : OtpState
}

val GuestUser = User(
    id = "guest_user",
    name = "Guest User",
    email = "",
    phone = "",
    isAdmin = false
)

class AuthViewModel(
    private val userRepository: UserRepository = RepositoryProvider.userRepository
) : ViewModel() {

    private val authorizedAdminGmails = setOf(
        "shopppchop.admin@gmail.com",
        "admin@gmail.com",
        "shopppchop@gmail.com",
        "admin.shopppchop@gmail.com"
    )

    val currentUser: StateFlow<User> = userRepository.currentUser

    private val _isLoggedIn = MutableStateFlow(true) // Initialized to true as Rahul Sharma is default user
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _selectedTab = MutableStateFlow(AuthTab.PHONE)
    val selectedTab: StateFlow<AuthTab> = _selectedTab.asStateFlow()

    private val _otpState = MutableStateFlow<OtpState>(OtpState.NotSent)
    val otpState: StateFlow<OtpState> = _otpState.asStateFlow()

    private val _enteredPhone = MutableStateFlow("")
    val enteredPhone: StateFlow<String> = _enteredPhone.asStateFlow()

    private val _enteredEmail = MutableStateFlow("")
    val enteredEmail: StateFlow<String> = _enteredEmail.asStateFlow()

    private val _enteredOtp = MutableStateFlow("")
    val enteredOtp: StateFlow<String> = _enteredOtp.asStateFlow()

    private val _enteredPassword = MutableStateFlow("")
    val enteredPassword: StateFlow<String> = _enteredPassword.asStateFlow()

    val isAdmin: StateFlow<Boolean> = userRepository.currentUser
        .map { user ->
            user.isAdmin || (user.email.isNotBlank() && isAdminUser(user.email))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = userRepository.currentUser.value.isAdmin || isAdminUser(userRepository.currentUser.value.email)
        )

    fun setSelectedTab(tab: AuthTab) {
        _selectedTab.value = tab
        _otpState.value = OtpState.NotSent
    }

    fun onPhoneChanged(phone: String) {
        // Keep digits only, max 10 digits for Indian phone number format
        _enteredPhone.value = phone.filter { it.isDigit() }.take(10)
        if (_otpState.value is OtpState.Error) {
            _otpState.value = OtpState.NotSent
        }
    }

    fun onEmailChanged(email: String) {
        _enteredEmail.value = email.trim()
        if (_otpState.value is OtpState.Error) {
            _otpState.value = OtpState.NotSent
        }
    }

    fun onOtpChanged(otp: String) {
        _enteredOtp.value = otp.filter { it.isDigit() }.take(6)
        if (_otpState.value is OtpState.Error) {
            _otpState.value = OtpState.Sent
        }
    }

    fun onPasswordChanged(password: String) {
        _enteredPassword.value = password
        if (_otpState.value is OtpState.Error) {
            _otpState.value = OtpState.NotSent
        }
    }

    fun sendOtp() {
        when (_selectedTab.value) {
            AuthTab.PHONE -> {
                val phone = _enteredPhone.value.filter { it.isDigit() }
                if (phone.length == 10) {
                    _enteredOtp.value = "123456"
                    _otpState.value = OtpState.Sent
                } else {
                    _otpState.value = OtpState.Error("Please enter a valid 10-digit phone number.")
                }
            }
            AuthTab.EMAIL -> {
                val email = _enteredEmail.value
                if (email.contains("@") && email.contains(".")) {
                    _enteredOtp.value = "123456"
                    _otpState.value = OtpState.Sent
                } else {
                    _otpState.value = OtpState.Error("Please enter a valid email address.")
                }
            }
        }
    }

    fun verifyOtp(otpCode: String = _enteredOtp.value): Boolean {
        val codeToVerify = otpCode.ifBlank { _enteredOtp.value }
        if (codeToVerify == "123456" || (codeToVerify.length == 6 && codeToVerify == _enteredOtp.value)) {
            _otpState.value = OtpState.Verified
            _isLoggedIn.value = true

            val phoneStr = if (_enteredPhone.value.isNotBlank()) "+91 ${_enteredPhone.value}" else "+91 9876543210"
            val emailStr = if (_enteredEmail.value.isNotBlank()) _enteredEmail.value else "user_${_enteredPhone.value}@shopppchop.com"
            val nameStr = if (_enteredEmail.value.isNotBlank()) {
                _enteredEmail.value.substringBefore("@").replace(".", " ")
                    .split(" ")
                    .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase(Locale.ROOT) } }
            } else {
                "Flipkart Customer"
            }

            val isUserAdmin = isAdminUser(emailStr)
            val updatedUser = User(
                id = "usr_${System.currentTimeMillis().toString().takeLast(6)}",
                name = nameStr,
                email = emailStr,
                phone = phoneStr,
                isAdmin = isUserAdmin
            )
            userRepository.setCurrentUser(updatedUser)
            return true
        } else {
            _otpState.value = OtpState.Error("Invalid OTP. Please enter test OTP: 123456")
            return false
        }
    }

    fun loginWithEmail(
        email: String = _enteredEmail.value,
        password: String = _enteredPassword.value
    ): Boolean {
        val cleanEmail = email.trim()
        if (cleanEmail.contains("@") && cleanEmail.contains(".") && password.isNotBlank()) {
            _isLoggedIn.value = true
            _otpState.value = OtpState.Verified

            val isUserAdmin = isAdminUser(cleanEmail)
            val nameStr = cleanEmail.substringBefore("@").replace(".", " ")
                .split(" ")
                .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase(Locale.ROOT) } }

            val updatedUser = User(
                id = "usr_${System.currentTimeMillis().toString().takeLast(6)}",
                name = nameStr.ifBlank { "Flipkart Customer" },
                email = cleanEmail,
                phone = _enteredPhone.value.ifEmpty { "+91 9876543210" },
                isAdmin = isUserAdmin
            )
            userRepository.setCurrentUser(updatedUser)
            return true
        } else {
            _otpState.value = OtpState.Error("Please enter valid email address and password.")
            return false
        }
    }

    fun loginAsGuest() {
        _isLoggedIn.value = false
        _otpState.value = OtpState.NotSent
        _enteredPhone.value = ""
        _enteredEmail.value = ""
        _enteredOtp.value = ""
        _enteredPassword.value = ""
        userRepository.setCurrentUser(GuestUser)
    }

    fun logout() {
        _isLoggedIn.value = false
        _otpState.value = OtpState.NotSent
        _enteredPhone.value = ""
        _enteredEmail.value = ""
        _enteredOtp.value = ""
        _enteredPassword.value = ""
        userRepository.setCurrentUser(GuestUser)
    }

    fun isAdminUser(email: String): Boolean {
        val clean = email.trim().lowercase(Locale.ROOT)
        if (!clean.endsWith("@gmail.com")) return false
        val username = clean.substringBefore("@")
        return authorizedAdminGmails.contains(clean) || username == "admin" || username.contains("admin")
    }

    fun resetOtpState() {
        _otpState.value = OtpState.NotSent
    }
}
