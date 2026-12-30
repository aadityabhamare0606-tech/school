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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.data.Paper
import com.shikhar.scholarship.data.QuestionsRepository
import com.shikhar.scholarship.data.Store

@Composable
fun HomeScreen(
    store: Store,
    onPractice: (Int, Int) -> Unit,   // paperId, day
    onReport: () -> Unit,
    onMe: () -> Unit,
    onPay: () -> Unit = {},
) {
    val lang by store.lang.collectAsState()
    val premium by store.premium.collectAsState()
    val currentDay by store.currentDay.collectAsState()
    val papers = QuestionsRepository.papers
    val results = store.allResults()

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

        // Greeting header
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
            Text(
                tx("नमस्ते विद्यार्थ्य!", "Hello Student!"),
                color = C.OnSurface,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                tx("आजचे सराव आजची ताकत.", "Today's practice, today's strength."),
                color = C.OnSurfaceVariant,
                fontSize = 15.sp,
                textAlign = TextAlign.Start,
            )
        }

        Spacer(Modifier.height(20.dp))

        // Quick stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatTile("$completedCount", tx("पेपर", "Papers"), C.Brand, Modifier.weight(1f),
                subtext = tx("संपलेले", "completed"))
            StatTile("$avgScore%", tx("सरासरी गुण", "Avg Score"), C.Success, Modifier.weight(1f),
                subtext = tx("शेवटचे ३", "last 3"))
            StatTile("$bestScore", tx("सर्वोच्च गुण", "Best Score"), C.Warning, Modifier.weight(1f),
                subtext = tx("एकाच पेपरात", "in one paper"))
        }

        Spacer(Modifier.height(20.dp))

        // Day indicator card
        Box(
            Modifier
                .glass(RoundedCornerShape(16.dp), elevation = 2)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📅", fontSize = 20.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    tx("पेपर $currentDay / ३०", "Paper $currentDay of 30"),
                    color = C.OnSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Practice mode selector header
        Text(
            tx("सरावची पद्धत निवडा", "Choose how to practise"),
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )

        // Button 1: Sample Paper (brand green)
        BigButton(
            text = tx("नमुना पेपर — दिवस $currentDay", "Sample Paper — Day $currentDay"),
            accent = C.Success,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (!premium && currentDay > 1) {
                    onPay()
                } else {
                    onPractice(currentDay, currentDay)
                }
            },
        )

        Spacer(Modifier.height(12.dp))

        // Button 2: Topicwise (brand blue)
        BigButton(
            text = tx("घटकवार सराव", "Topicwise Practice"),
            accent = C.subjectColor("iq"),
            modifier = Modifier.fillMaxWidth(),
            filled = false,
            onClick = {
                val paper = papers["1"] ?: return@Composable
                val firstSubj = paper.questions.firstOrNull()?.subject ?: "mat"
                onPractice(1, 1)
            },
        )

        Spacer(Modifier.height(12.dp))

        // Button 3: Previous Year (only if premium, else show locked)
        if (premium) {
            BigButton(
                text = tx("मागील वर्षाचे पेपर", "Previous Year Paper"),
                accent = C.subjectColor("mat"),
                modifier = Modifier.fillMaxWidth(),
                filled = false,
                onClick = {
                    onPractice(0, 0)
                },
            )
        } else {
            BigButton(
                text = tx("मागील वर्षाचे पेपर (प्रीमियम)", "Previous Year Paper (Premium)"),
                accent = C.OnSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                filled = false,
                enabled = false,
                onClick = {},
            )
        }

        Spacer(Modifier.height(24.dp))

        // Progress strip: show completed papers with stars
        if (results.isNotEmpty()) {
            SectionHeader(tx("संपलेले पेपर", "Completed Papers"), accent = C.Brand)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                results.take(10).forEach { r ->
                    val paper = papers["${r.paperId}"]
                    val subj = paper?.questions?.firstOrNull()?.subject ?: "mat"
                    val pct = Logic.percent(r)
                    val stars = Logic.stars(pct)
                    Box(
                        Modifier
                            .size(60.dp)
                            .background(C.subjectColor(subj), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "★".repeat(stars) + "☆".repeat(3 - stars),
                                color = Color.White,
                                fontSize = 16.sp,
                            )
                            Text(
                                "${r.score}/${r.total}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Bottom action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlineButton(
                tx("अहवाल", "Report"),
                accent = C.Brand,
                Modifier.weight(1f),
            ) { onReport() }
            OutlineButton(
                tx("मी", "Me"),
                accent = C.Brand,
                Modifier.weight(1f),
            ) { onMe() }
        }

        Spacer(Modifier.height(24.dp))

        // Offline badge
        Box(
            Modifier
                .glass(RoundedCornerShape(12.dp), elevation = 1)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📴", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    tx("ऑफलाइन उपलब्ध", "Works offline — no internet needed"),
                    color = C.OnSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}