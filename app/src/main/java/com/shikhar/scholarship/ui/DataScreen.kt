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
import com.shikhar.scholarship.data.Logic
import com.shikhar.scholarship.data.QuestionsRepository
import com.shikhar.scholarship.data.Store

@Composable
fun DataScreen(store: Store) {
    val lang by store.lang.collectAsState()
    val results = store.allResults()
    val papers = QuestionsRepository.papers
    val streak = store.streak.value
    val dailyGoal = store.dailyGoal.value
    val todayCount = store.todayPracticeCount()
    val totalPracticed = store.totalPapersPracticed()

    val avgScore = if (results.isNotEmpty()) results.map { Logic.percent(it) }.average().toInt() else 0
    val bestScore = results.map { it.score }.maxOrNull() ?: 0
    val last3 = store.last3Results()
    val trend = Logic.trend(last3)

    // Subject-wise performance
    val subjectStats = mutableMapOf<String, MutablePair<Int, Int>>() // subject -> (correct, total)
    for (r in results) {
        val paper = papers["${r.paperId}"] ?: continue
        for ((idx, q) in paper.questions.withIndex()) {
            val userAns = r.answers[idx] ?: -1
            val correct = if (userAns == q.answer) 1 else 0
            val entry = subjectStats.getOrPut(q.subject) { MutablePair(0, 0) }
            entry.first += correct
            entry.second += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))

        // Header
        Text(
            tx("डेटा अहवाल", "Data & Analytics"),
            color = C.OnSurface,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            tx("तुमची संपूर्ण प्रगती पाहा", "See your complete progress"),
            color = C.OnSurfaceVariant,
            fontSize = 15.sp,
        )

        Spacer(Modifier.height(20.dp))

        // Top stat cards row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatTile("$totalPracticed", tx("पेपर", "Papers"), C.Brand, Modifier.weight(1f),
                subtext = tx("सर्वात वेळा", "lifetime"))
            StatTile("$streak", tx("स्ट्रीक", "Streak"), C.Success, Modifier.weight(1f),
                subtext = tx("लगातार दिवस", "consecutive days"))
            StatTile("$todayCount / $dailyGoal", tx("आजचे लक्ष्य", "Today's Goal"), C.Warning, Modifier.weight(1f),
                subtext = tx("पेपर आज", "papers today"))
            StatTile("$avgScore%", tx("सरासरी गुण", "Avg Score"), C.Ok, Modifier.weight(1f),
                subtext = tx("सर्व पेपरांवर", "all papers"))
        }

        Spacer(Modifier.height(20.dp))

        // Trend indicator
        Box(
            Modifier
                .glass(RoundedCornerShape(16.dp), elevation = 2)
                .padding(20.dp)
                .fillMaxWidth(),
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    tx("सुधारणेचा प्रवाह", "Improvement Trend"),
                    color = C.OnSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val trendText = when (trend) {
                        "better" -> tx("सुधार झाला", "Improving")
                        "worse" -> tx("सुधार गरजेचे", "Needs Work")
                        else -> tx("समान", "Same")
                    }
                    val trendColor = when (trend) {
                        "better" -> C.Ok
                        "worse" -> C.Error
                        else -> C.OnSurfaceVariant
                    }
                    val trendIcon = when (trend) {
                        "better" -> "📈"
                        "worse" -> "📉"
                        else -> "➡️"
                    }
                    Text(trendIcon, fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        trendText,
                        color = trendColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (last3.size >= 2) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${last3.map { it.score } / last3.map { it.total }}",
                        color = C.OnSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Subject-wise performance
        if (subjectStats.isNotEmpty()) {
            SectionHeader(tx("विषयवार कामगिरी", "Subject-wise Performance"), accent = C.Brand)
            Spacer(Modifier.height(8.dp))

            subjectStats.entries.sortedByDescending { it.value.first / it.value.second.toFloat() }.forEach { (subject, pair) ->
                val pct = if (pair.second > 0) pair.first * 100 / pair.second else 0
                val subjectAccent = C.subjectColor(subject)
                val subjectName = if (lang == "mr") {
                    when (subject) {
                        "mat" -> "गणित"
                        "iq" -> "बुद्धिमत्ता"
                        "mar" -> "मराठी"
                        "eng" -> "इंग्रजी"
                        else -> subject
                    }
                } else {
                    when (subject) {
                        "mat" -> "Maths"
                        "iq" -> "Reasoning"
                        "mar" -> "Marathi"
                        "eng" -> "English"
                        else -> subject
                    }
                }

                Box(
                    Modifier
                        .glass(RoundedCornerShape(14.dp), elevation = 1)
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                subjectName,
                                color = C.OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "$pct%",
                                color = subjectAccent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        // Mini progress bar
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(C.Outline.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                        ) {
                            Box(
                                Modifier
                                    .width((pct.coerceAtMost(100) / 100f) * 200.dp)
                                    .height(8.dp)
                                    .background(subjectAccent, RoundedCornerShape(4.dp)),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${pair.first} / ${pair.second} ${tx("योग्य", "correct")}",
                            color = C.OnSurfaceVariant,
                            fontSize = 12.sp,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        // Recent results table
        if (results.isNotEmpty()) {
            SectionHeader(tx("शेवटचे अहवाल", "Recent Reports"), accent = C.Brand)
            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                results.take(10).forEachIndexed { index, r ->
                    val pct = Logic.percent(r)
                    val stars = Logic.stars(pct)
                    Box(
                        Modifier
                            .glass(RoundedCornerShape(14.dp), elevation = 1)
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    tx("पेपर ${r.day}", "Paper ${r.day}"),
                                    color = C.OnSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    java.time.LocalDate.ofEpochDay(r.completedAt / 86400000).toString(),
                                    color = C.OnSurfaceVariant,
                                    fontSize = 12.sp,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${"★".repeat(stars)}${"☆".repeat(3 - stars)}",
                                    color = C.Warning,
                                    fontSize = 18.sp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "$pct%",
                                    color = if (pct >= 80) C.Ok else if (pct >= 60) C.Warning else C.Error,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    if (index < 9) Spacer(Modifier.height(8.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Badges / Achievements
        SectionHeader(tx("बॅजेस व achievements", "Badges & Achievements"), accent = C.Warning)
        Spacer(Modifier.height(8.dp))

        val badges = buildBadges(results, streak, avgScore)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            badges.forEachIndexed { index, badge ->
                Box(
                    Modifier
                        .size(70.dp)
                        .background(if (badge.unlocked) badge.color else C.SurfaceVariant, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (badge.unlocked) badge.emoji else "🔒",
                            fontSize = 28.sp,
                        )
                        Text(
                            if (lang == "mr") badge.nameMr else badge.name,
                            color = if (badge.unlocked) C.OnSurface else C.OnSurfaceVariant.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
                if (index < badges.size - 1) Spacer(Modifier.width(8.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        // Daily goal setter
        Box(
            Modifier
                .glass(RoundedCornerShape(16.dp), elevation = 1)
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    tx("दैनिक ध्येय", "Daily Practice Goal"),
                    color = C.OnSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    tx("दिवसाला $dailyGoal पेपर", "$dailyGoal paper(s) per day"),
                    color = C.OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (1..5).forEach { goal ->
                        BigButton(
                            text = "$goal",
                            accent = if (dailyGoal == goal) C.Brand else C.OnSurfaceVariant,
                            modifier = Modifier.weight(1f).height(44.dp),
                            filled = dailyGoal == goal,
                            enabled = true,
                        ) { store.setDailyGoal(goal) }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

/** Build badge list based on user progress. */
private fun buildBadges(results: List<PaperResult>, streak: Int, avgScore: Int): List<Badge> {
    return listOf(
        Badge("First Steps", "पहिले पाऊल", "🏁", "Complete 1 paper", results.isNotEmpty(), C.Brand),
        Badge("Starter", "प्रारंभ", "🥉", "Complete 5 papers", results.size >= 5, C.Warning),
        Badge("Achiever", "साध्य करने वाला", "🥈", "Complete 10 papers", results.size >= 10, C.Success),
        Badge("Master", "पंडित", "🥇", "Complete 20 papers", results.size >= 20, C.Ok),
        Badge("Streak 3", "३ दिवस स्ट्रीक", "🔥", "3-day streak", streak >= 3, C.Warning),
        Badge("Streak 7", "७ दिवस स्ट्रीक", "🔥", "7-day streak", streak >= 7, C.Ok),
        Badge("Perfect 80", "८०% यश", "💎", "80%+ average", avgScore >= 80, C.Success),
        Badge("Legend", "दंतकथा", "👑", "Complete all 30 papers", results.size >= 30, C.Brand),
    )
}

private data class Badge(
    val name: String,
    val nameMr: String,
    val emoji: String,
    val desc: String,
    val unlocked: Boolean,
    val color: Color
)