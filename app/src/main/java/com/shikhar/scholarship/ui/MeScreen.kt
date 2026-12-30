package com.shikhar.scholarship.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.data.Store

@Composable
fun MeScreen(
    store: Store,
    onBack: () -> Unit,
) {
    val lang by store.lang.collectAsState()
    val premium by store.premium.collectAsState()
    val upiId by store.upiId.collectAsState()
    val whatsapp by store.whatsapp.collectAsState()
    val results = store.allResults()

    var newUpi by remember { mutableStateOf(upiId) }
    var newWhats by remember { mutableStateOf(whatsapp) }
    var showPayDialog by remember { mutableStateOf(false) }
    var showPremiumInfo by remember { mutableStateOf(false) }

    val completedCount = results.size
    val avgScore = if (results.isNotEmpty()) results.map { Logic.percent(it) }.average().toInt() else 0
    val bestScore = results.map { it.score }.maxOrNull() ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))

        // Profile header
        Text(
            tx("मी / Me", "Me"),
            color = C.OnSurface,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            tx("वर्ग ४ शिष्यवृत्ती परीक्षा", "Scholarship — Class 4"),
            color = C.OnSurfaceVariant,
            fontSize = 15.sp,
        )

        Spacer(Modifier.height(20.dp))

        // Language selector
        Text(
            tx("भाषा / Language", "Language"),
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LangChip(lang, "mr", "मराठी") { store.setLang("mr") }
            LangChip(lang, "en", "English") { store.setLang("en") }
        }

        Spacer(Modifier.height(20.dp))

        // Premium status card
        Box(
            Modifier
                .glass(RoundedCornerShape(20.dp), elevation = 2)
                .padding(20.dp)
                .fillMaxWidth(),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (premium) "🔓" else "🔒",
                        fontSize = 28.sp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (premium) tx("सर्व ३० पेपर अनलॉक आहेत", "All 30 papers unlocked") else tx("पेपर १ मोफत, बाकी सशुल्क", "Paper 1 free · Rest paid"),
                        color = C.OnSurface,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    tx("किंमत : ₹${store.price} / वर्ष", "Price: ₹${store.price} / year"),
                    color = C.Warning,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(16.dp))
                if (!premium) {
                    BigButton(
                        tx("अद्यक्षेसाठी पेमेंट करा", "Pay via UPI & Unlock"),
                        accent = C.Success,
                        Modifier.fillMaxWidth(),
                    ) {
                        showPayDialog = true
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlineButton(
                        tx("प्रीमियमची माहिती", "What you get"),
                        accent = C.Brand,
                        Modifier.fillMaxWidth(),
                    ) {
                        showPremiumInfo = true
                    }
                } else {
                    Text(
                        tx("धन्यवाद! तुमचं सबस्क्रिप्शन सक्रिय आहे.", "Thank you! Your subscription is active."),
                        color = C.Success,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // UPI setup (for parents/teachers)
        Text(
            tx("पालकांसाठी / सुटांसाठी", "For Parents / Teachers"),
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        Box(
            Modifier
                .glass(RoundedCornerShape(18.dp), elevation = 1)
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            Column {
                Text(
                    tx("UPI आयडी", "UPI ID (for receiving payments)"),
                    color = C.OnSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                )
                BasicTextField(
                    value = newUpi,
                    onValueChange = { newUpi = it },
                    singleLine = true,
                    textStyle = TextStyle(color = C.OnSurface, fontSize = 15.sp, fontFamily = Jakarta),
                    cursorBrush = SolidColor(C.Brand),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    tx("व्हॉट्सअप क्रमांक", "WhatsApp Number (with 91)"),
                    color = C.OnSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                )
                BasicTextField(
                    value = newWhats,
                    onValueChange = { newWhats = it },
                    singleLine = true,
                    textStyle = TextStyle(color = C.OnSurface, fontSize = 15.sp, fontFamily = Jakarta),
                    cursorBrush = SolidColor(C.Brand),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BigButton(
                        tx("जतन करा", "Save"),
                        accent = C.Brand,
                        Modifier.weight(1f),
                    ) {
                        store.setUpiId(newUpi.trim())
                        store.setWhatsapp(newWhats.trim())
                    }
                    TextButton(onClick = { newUpi = upiId; newWhats = whatsapp }) {
                        Text(tx("रद्द करा", "Cancel"), color = C.OnSurfaceVariant, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Progress summary
        Text(
            tx("तुमची प्रगती", "Your Progress"),
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatTile("${completedCount}", tx("पेपर", "Papers"), C.Brand, Modifier.weight(1f),
                subtext = tx("संपलेले", "completed"))
            StatTile("$avgScore%", tx("सरासरी गुण", "Avg Score"), C.Success, Modifier.weight(1f),
                subtext = tx("शेवटचे ३", "last 3"))
            StatTile("$bestScore", tx("सर्वोच्च गुण", "Best Score"), C.Warning, Modifier.weight(1f),
                subtext = tx("एकाच पेपरात", "in one paper"))
        }

        Spacer(Modifier.height(20.dp))

        // App actions
        Text(
            tx("अधिक", "More"),
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlineButton(
                tx("मित्राला सांगा", "Share App"),
                accent = C.Brand,
                Modifier.weight(1f),
            ) { /* share app */ }
            OutlineButton(
                tx("रेटिंग द्या", "Rate App"),
                accent = C.Brand,
                Modifier.weight(1f),
            ) { /* rate app */ }
        }

        Spacer(Modifier.height(24.dp))

        // Version
        Text(
            "Shikhar 1.0 · ${tx("ऑफलाइन काम करते", "Works offline")}",
            color = C.OnSurfaceVariant.copy(alpha = 0.7f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(24.dp))

        // Pay dialog
        if (showPayDialog) {
            PayDialog(
                store = store,
                onDismiss = { showPayDialog = false },
                onSuccess = {
                    store.setPremium(true)
                    showPayDialog = false
                },
            )
        }

        // Premium info dialog
        if (showPremiumInfo) {
            PremiumInfoDialog(
                onDismiss = { showPremiumInfo = false },
            )
        }
    }
}

