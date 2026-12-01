package com.example.shopppchop.seller.viewmodel

import androidx.lifecycle.ViewModel
import com.example.shopppchop.seller.data.SellerUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SellerAuthTab {
    LOGIN, REGISTER
}

sealed interface SellerOtpState {
    data object NotSent : SellerOtpState
    data object Sent : SellerOtpState
    data object Verified : SellerOtpState
    data class Error(val message: String) : SellerOtpState
}

class SellerAuthViewModel : ViewModel() {

    private val _selectedTab = MutableStateFlow(SellerAuthTab.LOGIN)
    val selectedTab: StateFlow<SellerAuthTab> = _selectedTab.asStateFlow()

    // Login Form State
    private val _loginCredential = MutableStateFlow("")
    val loginCredential: StateFlow<String> = _loginCredential.asStateFlow()

    private val _loginPassword = MutableStateFlow("")
    val loginPassword: StateFlow<String> = _loginPassword.asStateFlow()

    // Register Form State
    private val _businessName = MutableStateFlow("")
    val businessName: StateFlow<String> = _businessName.asStateFlow()

    private val _gstin = MutableStateFlow("")
    val gstin: StateFlow<String> = _gstin.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _registerPassword = MutableStateFlow("")
    val registerPassword: StateFlow<String> = _registerPassword.asStateFlow()

    // OTP State
    private val _otpState = MutableStateFlow<SellerOtpState>(SellerOtpState.NotSent)
    val otpState: StateFlow<SellerOtpState> = _otpState.asStateFlow()

    private val _enteredOtp = MutableStateFlow("")
    val enteredOtp: StateFlow<String> = _enteredOtp.asStateFlow()

    // Auth State
    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentSeller = MutableStateFlow<SellerUser?>(
        SellerUser(
            id = "seller_1",
            businessName = "Apex Retailers Ltd.",
            email = "vendor@shopppchop.com",
            phone = "9876543210",
            gstin = "27AAAAA0000A1Z5",
            storeRating = 4.8f,
            totalSales = 142,
            isVerified = true
        )
    )
    val currentSeller: StateFlow<SellerUser?> = _currentSeller.asStateFlow()

    fun setSelectedTab(tab: SellerAuthTab) {
        _selectedTab.value = tab
    }

    fun updateLoginCredential(value: String) { _loginCredential.value = value }
    fun updateLoginPassword(value: String) { _loginPassword.value = value }
    fun updateBusinessName(value: String) { _businessName.value = value }
    fun updateGstin(value: String) { _gstin.value = value }
    fun updateEmail(value: String) { _email.value = value }
    fun updatePhone(value: String) { _phone.value = value }
    fun updateRegisterPassword(value: String) { _registerPassword.value = value }
    fun updateEnteredOtp(value: String) { _enteredOtp.value = value }

    fun sendOtp() {
        val num = if (_selectedTab.value == SellerAuthTab.REGISTER) _phone.value else _loginCredential.value
        if (num.length < 10) {
            _otpState.value = SellerOtpState.Error("Please enter a valid 10-digit mobile number.")
            return
        }
        _otpState.value = SellerOtpState.Sent
        _enteredOtp.value = "654321"
    }

    fun verifyOtp(otp: String): Boolean {
        return if (otp == "654321" || otp == _enteredOtp.value) {
            _otpState.value = SellerOtpState.Verified
            _isLoggedIn.value = true
            true
        } else {
            _otpState.value = SellerOtpState.Error("Invalid OTP. Try 654321.")
            false
        }
    }

    fun loginWithEmail(): Boolean {
        if (_loginCredential.value.isBlank() || _loginPassword.value.isBlank()) return false
        _isLoggedIn.value = true
        _currentSeller.value = SellerUser(
            id = "seller_1",
            businessName = "Apex Retailers Ltd.",
            email = _loginCredential.value,
            phone = "9876543210",
            gstin = "27AAAAA0000A1Z5",
            storeRating = 4.8f,
            totalSales = 142,
            isVerified = true
        )
        return true
    }

    fun registerVendor(): Boolean {
        if (_businessName.value.isBlank() || _gstin.value.isBlank() || _email.value.isBlank() || _phone.value.isBlank()) {
            return false
        }
        val newSeller = SellerUser(
            id = "seller_" + System.currentTimeMillis(),
            businessName = _businessName.value,
            email = _email.value,
            phone = _phone.value,
            gstin = _gstin.value.uppercase(),
            storeRating = 5.0f,
            totalSales = 0,
            isVerified = true
        )
        _currentSeller.value = newSeller
        _isLoggedIn.value = true
        return true
    }

    fun logout() {
        _isLoggedIn.value = false
        _currentSeller.value = null
        _otpState.value = SellerOtpState.NotSent
        _enteredOtp.value = ""
    }
}
