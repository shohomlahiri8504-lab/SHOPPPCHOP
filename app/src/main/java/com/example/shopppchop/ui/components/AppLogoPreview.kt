package com.example.shopppchop.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shopppchop.R

@Composable
fun AppIconDisplay(
    modifier: Modifier = Modifier,
    sizeDp: Int = 120
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background layer
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        // Foreground layer
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "SHOPPPCHOP App Icon",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AppLogoShowcase() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0A0F1D)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SHOPPPCHOP",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Official App Icon & Logo Showcase",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161F33)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Adaptive Icon Views",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF8800),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Squircle Adaptive Icon
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AppIconDisplay(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(26.dp)),
                                sizeDp = 96
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Squircle", fontSize = 12.sp, color = Color.White)
                        }

                        // 2. Circle Adaptive Icon
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AppIconDisplay(
                                modifier = Modifier
                                    .clip(CircleShape),
                                sizeDp = 96
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Circle", fontSize = 12.sp, color = Color.White)
                        }

                        // 3. Full 108dp Viewport
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AppIconDisplay(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp)),
                                sizeDp = 96
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Full Viewport", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Branding details chip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0D3B8E), Color(0xFFFF5500))
                        ),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Vibrant Blue & Orange Theme • Letter S + Shopping Bag",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 500)
@Composable
fun AppLogoPreview() {
    AppLogoShowcase()
}
