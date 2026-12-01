package com.example.shopppchop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shopppchop.data.repository.RepositoryProvider
import com.example.shopppchop.data.repository.ThemeMode
import com.example.shopppchop.seller.SellerActivity
import com.example.shopppchop.ui.navigation.MainScreen
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.example.shopppchop.payment.RazorpayPaymentHandler

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RepositoryProvider.initialize(applicationContext)
        Checkout.preload(applicationContext)
        enableEdgeToEdge()
        setContent {
            val themeMode by RepositoryProvider.settingsRepository.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            SHOPPPCHOPTheme(darkTheme = darkTheme) {
                MainScreen(
                    onOpenSellerMode = {
                        val intent = Intent(this, SellerActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpayPaymentHandler.onPaymentSuccess(razorpayPaymentId, paymentData)
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        RazorpayPaymentHandler.onPaymentError(code, response, paymentData)
    }
}
