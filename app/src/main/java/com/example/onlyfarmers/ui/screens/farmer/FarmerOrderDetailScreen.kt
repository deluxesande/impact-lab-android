package com.example.onlyfarmers.ui.screens.farmer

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.onlyfarmers.ui.components.MicRecordButton
import com.example.onlyfarmers.ui.theme.BoardInk
import com.example.onlyfarmers.ui.theme.Cream
import com.example.onlyfarmers.ui.theme.FarmLime
import com.example.onlyfarmers.ui.theme.TextOnDarkMuted

private data class OrderLineItem(val nameEN: String, val nameSW: String, val qty: String, val payout: Int)

private val orderLines = listOf(
    OrderLineItem("Tomatoes", "Nyanya", "20 kg", 900),
    OrderLineItem("Sukuma wiki", "Sukuma wiki", "8 bunches", 200),
)

@Composable
fun FarmerOrderDetailScreen(navController: NavController, ref: String, lang: String, onLangChange: (String) -> Unit) {
    val total = orderLines.sumOf { it.payout }
    var calling by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BoardInk)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(bottom = 32.dp),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Cream.copy(alpha = 0.12f))
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.ArrowBack, "Back", tint = Cream, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ORD-${ref.take(6).uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.10.em,
                            fontSize = 10.sp,
                        ),
                        color = TextOnDarkMuted,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (lang == "EN") "Order detail" else "Maelezo ya oda",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Cream,
                    )
                }
                // Status chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(FarmLime.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = FarmLime, modifier = Modifier.size(12.dp))
                        Text(
                            text = if (lang == "EN") "Completed" else "Imekamilika",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                            ),
                            color = FarmLime,
                        )
                    }
                }
                MicRecordButton(
                    idleBackground = Cream.copy(alpha = 0.12f),
                    idleTint = Cream,
                )
            }

            // Buyer card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Cream.copy(alpha = 0.08f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (lang == "EN") "BUYER" else "MNUNUZI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.10.em,
                        fontSize = 9.5.sp,
                    ),
                    color = TextOnDarkMuted,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Cream.copy(alpha = 0.18f)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Njoki M.",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Cream,
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Place, null, tint = TextOnDarkMuted, modifier = Modifier.size(11.dp))
                            Text(
                                text = "Kilimani · 6.2 km",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = TextOnDarkMuted,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (calling) FarmLime.copy(alpha = 0.3f) else Cream.copy(alpha = 0.12f))
                            .clickable { calling = !calling },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Phone, null, tint = FarmLime, modifier = Modifier.size(16.dp))
                    }
                }
                // Pickup time row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Schedule, null, tint = TextOnDarkMuted, modifier = Modifier.size(13.dp))
                    Text(
                        text = if (lang == "EN") "Picked up Sat 19 Jul · 11:30 AM" else "Ilichukuliwa Juma 19 Jul · 11:30 AM",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = TextOnDarkMuted,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Items list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Cream.copy(alpha = 0.08f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                Text(
                    text = if (lang == "EN") "ITEMS" else "BIDHAA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.10.em,
                        fontSize = 9.5.sp,
                    ),
                    color = TextOnDarkMuted,
                )
                Spacer(Modifier.height(12.dp))
                orderLines.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (lang == "EN") item.nameEN else item.nameSW,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Cream,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = item.qty,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = TextOnDarkMuted,
                        )
                        Text(
                            text = "KES ${item.payout}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = FarmLime,
                        )
                    }
                    if (idx < orderLines.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .drawBehind {
                                    val dashLen = 8.dp.toPx()
                                    val gapLen = 6.dp.toPx()
                                    var x = 0f
                                    while (x < size.width) {
                                        drawLine(
                                            color = Cream.copy(alpha = 0.12f),
                                            start = Offset(x, 0f),
                                            end = Offset(minOf(x + dashLen, size.width), 0f),
                                            strokeWidth = 1.dp.toPx(),
                                        )
                                        x += dashLen + gapLen
                                    }
                                },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Cream.copy(alpha = 0.18f)))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (lang == "EN") "Total payout" else "Malipo yote",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Cream,
                    )
                    Text(
                        text = "KES $total",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = FarmLime,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Payment status card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FarmLime.copy(alpha = 0.12f))
                    .border(1.dp, FarmLime.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = FarmLime, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == "EN") "Payment settled" else "Malipo yamethibitishwa",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Cream,
                    )
                    Text(
                        text = if (lang == "EN") "Paid to M-Pesa · Sat 19 Jul" else "Imetumwa M-Pesa · Juma 19 Jul",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = TextOnDarkMuted,
                    )
                }
                Text(
                    text = "KES $total",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = FarmLime,
                )
            }
        }
    }
}
