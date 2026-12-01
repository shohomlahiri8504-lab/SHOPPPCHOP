package com.example.shopppchop.seller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.shopppchop.data.repository.RepositoryProvider
import com.example.shopppchop.seller.ui.SellerMainScreen
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme

class SellerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RepositoryProvider.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            SHOPPPCHOPTheme {
                SellerMainScreen(
                    onSwitchToCustomerApp = {
                        finish()
                    }
                )
            }
        }
    }
}
