package com.example.shopppchop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shopppchop.ui.theme.SHOPPPCHOPTheme

val ORDER_TIMELINE_STEPS = listOf(
    "Ordered",
    "Processing",
    "Shipped",
    "Out for Delivery",
    "Delivered"
)

fun getTimelineStepIndex(status: String): Int {
    return when (status.lowercase()) {
        "placed", "ordered" -> 0
        "processing" -> 1
        "shipped" -> 2
        "out for delivery" -> 3
        "delivered" -> 4
        else -> 0
    }
}

@Composable
fun OrderTrackingTimeline(
    currentStatus: String,
    modifier: Modifier = Modifier
) {
    val activeIndex = getTimelineStepIndex(currentStatus)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Order Tracking Timeline",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF2E7D32).copy(alpha = 0.15f),
                    contentColor = Color(0xFF2E7D32)
                ) {
                    Text(
                        text = ORDER_TIMELINE_STEPS.getOrElse(activeIndex) { "Ordered" }.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stepper Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ORDER_TIMELINE_STEPS.forEachIndexed { index, step ->
                    val isPassedOrCurrent = index <= activeIndex
                    val isCurrent = index == activeIndex

                    // Circle Icon Container
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Left Connector Line
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .background(
                                            if (index <= activeIndex) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            // Step Circle Icon
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isCurrent -> Color(0xFF2E7D32)
                                    isPassedOrCurrent -> Color(0xFF4CAF50)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                contentColor = if (isPassedOrCurrent) Color.White else MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .size(28.dp)
                                    .then(
                                        if (!isPassedOrCurrent) Modifier.border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        else Modifier
                                    )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isPassedOrCurrent) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            // Right Connector Line
                            if (index < ORDER_TIMELINE_STEPS.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .background(
                                            if (index < activeIndex) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Step Label
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 9.sp,
                            color = if (isPassedOrCurrent) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderTrackingTimelinePreview() {
    SHOPPPCHOPTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            OrderTrackingTimeline(currentStatus = "Shipped")
        }
    }
}
