package com.shikhar.scholarship.ui

import android.content.Intent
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.data.Paper
import com.shikhar.scholarship.data.PaperResult
import com.shikhar.scholarship.data.QuestionsRepository
import com.shikhar.scholarship.data.Store

@Composable
fun ReportScreen(
    store: Store,
    paper: Paper?,
    answers: Map<Int, Int>,
    onBack: () -> Unit,
) {
    val lang by store.lang.collectAsState()
    val results = store.allResults()
    val papers = QuestionsRepository.papers
    val context = LocalContext.current

    // Calculate score from answers
    var score = 0
    paper?.questions?.forEachIndexed { i, q ->
        if (answers[i] == q.answer) score++
    }
    val total = paper?.questions.size ?: 0
    val percent = if (total > 0) score * 100 / total else 0
    val stars = Logic.stars(percent)
    val subject = paper?.questions?.firstOrNull()?.subject ?: "mat"
    val subjectAccent = C.subjectColor(subject)

    // Persist the result once (offline, SharedPreferences).
    var saved by remember { mutableStateOf(false) }
    LaunchedEffect(paper, answers, store) {
        if (!saved && paper != null && paper.questions.isNotEmpty()) {
            store.saveResult(PaperResult(
                paperId = paper.id,
                day = paper.day,
                score = score,
                total = total,
                completedAt = System.currentTimeMillis(),
                answers = answers,
            ))
            saved = true
        }
    }

    val isThirdPaper = (paper?.day ?: 0) % 3 == 0
    val last3 = store.last3Results()
    val weakTopics = if (isThirdPaper) Logic.weakTopics(last3, papers) else emptyList()
    val trend = Logic.trend(last3)

    val isGreat = percent >= 80

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))

        // Result header — big score + stars
        Box(
            Modifier
                .glass(RoundedCornerShape(24.dp), elevation = 3)
                .padding(24.dp)
                .fillMaxWidth(),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Stars
                Row(horizontalArrangement = Arrangement.Center) {
                    repeat(3) { i ->
                        Text(
                            if (i < stars) "★" else "☆",
                            color = C.Warning,
                            fontSize = 36.sp,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                CircularProgress(
                    progress = percent / 100f,
                    accent = subjectAccent,
                    size = 100.dp,
                    strokeWidth = 10.dp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "$score / $total",
                    color = C.OnSurface,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    tx("गुण", "marks"),
                    color = C.OnSurfaceVariant,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    tx("यश : $percent%", "Score: $percent%"),
                    color = subjectAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (isGreat) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tx("उत्कृष्ट काम!", "Excellent work!"),
                        color = C.Success,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Clear answers section
        SectionHeader(tx("स्पष्ट उत्तरे", "Review Answers"), accent = C.Brand)

        paper?.questions?.forEachIndexed { i, q ->
            val userAns = answers[i] ?: -1
            val isCorrect = userAns == q.answer
            Box(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(16.dp), elevation = 1)
                    .padding(16.dp)
                    .padding(bottom = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp)
                            .background(if (isCorrect) C.SuccessContainer else C.ErrorContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (isCorrect) "✅" else "❌",
                            fontSize = 16.sp,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Q${i + 1}. ${if (lang == "mr") q.questionMr else q.questionEn}",
                            color = C.OnSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tx("आपले उत्तर: ", "Your answer: "),
                                color = C.OnSurfaceVariant,
                                fontSize = 13.sp,
                            )
                            Text(
                                if (userAns >= 0) q.options[userAns] else "—",
                                color = if (isCorrect) C.Success else C.Error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (!isCorrect) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    tx("बऱ्याकडील उत्तर: ", "Correct answer: "),
                                    color = C.OnSurfaceVariant,
                                    fontSize = 13.sp,
                                )
                                Text(
                                    q.options[q.answer],
                                    color = C.Success,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tx("स्पष्टीकरण: ", "Explanation: ") +
                                (if (lang == "mr") q.explanationMr else q.explanationEn),
                            color = C.OnSurfaceVariant.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }
        }

        // Weak topics (every 3rd paper)
        if (isThirdPaper && weakTopics.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(C.WarningContainer, RoundedCornerShape(20.dp))
                    .border(1.dp, C.Warning.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(20.dp),
            ) {
                Column {
                    SectionHeader(tx("गेल्या ३ पेपरांचे कच्चे घटक", "Weak Topics — Last 3 Papers"), accent = C.Warning)
                    Spacer(Modifier.height(8.dp))
                    weakTopics.forEach { topic ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("•", color = C.Warning, fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                topic,
                                color = C.OnSurface,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }
        }

        // Improvement trend
        if (last3.size >= 2) {
            Spacer(Modifier.height(20.dp))
            Text(
                tx("सुधारणा: ${when (trend) {
                    "better" -> tx("सुधार झाला", "Improved")
                    "worse" -> tx("सुधार गरजेचे", "Needs Work")
                    else -> tx("समान", "Same")
                }}", "Improvement: ${when (trend) {
                    "better" -> "Improved"
                    "worse" -> "Needs Work"
                    else -> "Same"
                }}"),
                color = if (trend == "better") C.Success else if (trend == "worse") C.Error else C.OnSurfaceVariant,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            )
        }

        // Share via WhatsApp
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .glass(RoundedCornerShape(16.dp), elevation = 1)
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            Column {
                SectionHeader(tx("शेअर करा", "Share Report"), accent = C.Brand)
                Spacer(Modifier.height(12.dp))
                BigButton(
                    tx("व्हॉट्सअपवर शेअर करा", "Share on WhatsApp"),
                    accent = C.Success,
                    Modifier.fillMaxWidth(),
                ) {
                    val shareText = buildString {
                        if (lang == "mr") {
                            append("शिखर परीक्षा अहवाल\n")
                            append("पेपर: ${paper?.day ?: 0}\n")
                            append("गुण: $score / $total\n")
                            append("यश: $percent%\n")
                            append("रेटिंग: ${"★".repeat(stars)}${"☆".repeat(3 - stars)}\n")
                            append("\nशिखर ऍपची सराव करा!")
                        } else {
                            append("Shikhar Scholarship Exam Report\n")
                            append("Paper: ${paper?.day ?: 0}\n")
                            append("Score: $score / $total\n")
                            append("Percent: $percent%\n")
                            append("Rating: ${"★".repeat(stars)}${"☆".repeat(3 - stars)}\n")
                            append("\nPractice with Shikhar app!")
                        }
                    }
                    val whatsappNumber = store.whatsapp.value
                    val waUrl = if (whatsappNumber.isNotEmpty()) {
                        "https://wa.me/$whatsappNumber?text=${java.net.URLEncoder.encode(shareText, "UTF-8")}"
                    } else {
                        "https://wa.me/?text=${java.net.URLEncoder.encode(shareText, "UTF-8")}"
                    }
                    val shareIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = android.net.Uri.parse(waUrl)
                        package = "com.whatsapp"
                    }
                    if (shareIntent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(shareIntent)
                    } else {
                        // Fallback: generic share
                        val genericIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(genericIntent, tx("शेअर करा", "Share via")))
                    }
                }
            }
        }

        // Bottom buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BigButton(
                tx("पुढचा पेपर", "Next Paper"),
                accent = C.Brand,
                Modifier.weight(1f),
            ) { onBack() }
            OutlineButton(
                tx("घटक सराव", "Practise Topic"),
                accent = subjectAccent,
                Modifier.weight(1f),
            ) { onBack() }
        }

        Spacer(Modifier.height(24.dp))
    }
}