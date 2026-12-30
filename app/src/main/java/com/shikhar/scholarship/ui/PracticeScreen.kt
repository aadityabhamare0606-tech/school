package com.shikhar.scholarship.ui

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.data.Paper
import com.shikhar.scholarship.data.Question
import com.shikhar.scholarship.data.Store

@Composable
fun PracticeScreen(
    paper: Paper,
    store: Store,
    onFinish: (Paper, Map<Int, Int>) -> Unit,   // called when paper is complete
    onBack: () -> Unit,
) {
    val lang by store.lang.collectAsState()

    val total = paper.questions.size
    var currentQ by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    val answers by remember { mutableStateOf(mutableMapOf<Int, Int>()) }
    var showCelebration by remember { mutableStateOf(false) }

    val q = paper.questions[currentQ]
    val accent = C.subjectColor(q.subject)

    // Progress
    val progress = (currentQ + 1).toFloat() / total

    // Animate celebration scale
    val celebrationScale by animateFloatAsState(
        targetValue = if (showCelebration) 1.2f else 1f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 300),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
    ) {
        // Header: subject chip + progress
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    q.subject.subjectNameMr,
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .background(accent.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                )
                Text(
                    "${currentQ + 1} / $total",
                    color = C.OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(total) { i ->
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(
                                if (i < currentQ) accent
                                else if (i == currentQ) accent.copy(alpha = 0.5f)
                                else C.Outline.copy(alpha = 0.4f),
                                CircleShape,
                            ),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Question card
        Box(
            Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(20.dp), elevation = 2)
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
            ) {
                Text(
                    if (lang == "mr") q.questionMr else q.questionEn,
                    color = C.OnSurface,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(24.dp))

                // Options
                q.options.forEachIndexed { i, opt ->
                    val isSelected = selectedOption == i
                    val isCorrect = i == q.answer
                    val isWrong = isSelected && !isCorrect && answered
                    OptionButton(
                        letter = "ABCD"[i].toString(),
                        text = opt,
                        selected = isSelected,
                        correct = if (answered) isCorrect else false,
                        wrong = if (answered) isWrong else false,
                        accent = accent,
                        onClick = {
                            if (!answered) {
                                selectedOption = i
                                answered = true
                                answers[currentQ] = i
                                if (isCorrect) {
                                    showCelebration = true
                                }
                            }
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Explanation (shown after answering)
        if (answered) {
            val isCorrect = selectedOption == q.answer
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(if (isCorrect) C.SuccessContainer else C.ErrorContainer, RoundedCornerShape(16.dp))
                    .border(1.dp, if (isCorrect) C.Success else C.Error, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isCorrect) "✅" else "❌", fontSize = 24.sp, scaleX = celebrationScale, scaleY = celebrationScale)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isCorrect) tx("बरोबर उत्तर!", "Correct!") else tx("चुकीचे उत्तर.", "Wrong answer."),
                            color = if (isCorrect) C.Success else C.Error,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (lang == "mr") q.explanationMr else q.explanationEn,
                            color = C.OnSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Celebration burst (auto-dismissed by parent state change)
        if (showCelebration) {
            Celebration(visible = true, onFinished = { showCelebration = false })
            Spacer(Modifier.height(8.dp))
        }

        // Bottom buttons
        if (answered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val next = currentQ + 1 < total
                BigButton(
                    if (next) tx("पुढचा प्रश्न", "Next Question") else tx("संपूर्ण करा", "Finish"),
                    accent = accent,
                    Modifier.weight(1f),
                ) {
                    showCelebration = false
                    if (next) {
                        currentQ++
                        selectedOption = -1
                        answered = false
                    } else {
                        onFinish(paper, answers.toMap())
                    }
                }
                OutlineButton(
                    tx("मागे", "Back"),
                    accent = C.OnSurfaceVariant,
                    Modifier.weight(1f),
                ) { onBack() }
            }
        } else {
            BigButton(
                tx("उत्तर निवडा", "Select an answer"),
                accent = accent,
                Modifier.fillMaxWidth(),
                enabled = false,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

/** Celebration burst — shows when user gets answer right. */
@Composable
private fun Celebration(
    visible: Boolean,
    onFinished: () -> Unit,
) {
    if (!visible) return
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎉", fontSize = 64.sp)
            Spacer(Modifier.height(8.dp))
            Text(tx("शाबास!", "Well done!"), color = C.OnSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}