package com.shikhar.scholarship.ui

import android.Manifest
import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.graphics.StrokeCap
import com.shikhar.scholarship.ShikharApp
import com.shikhar.scholarship.R
import com.shikhar.scholarship.data.Paper
import com.shikhar.scholarship.data.NotificationHelper
import com.shikhar.scholarship.data.NotificationScheduler
import com.shikhar.scholarship.data.QuestionsRepository
import com.shikhar.scholarship.data.Store

class MainActivity : ComponentActivity() {
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scheduleDailyReminder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Initialize notification channel
        NotificationHelper.init(applicationContext)
        // Request notification permission on Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                scheduleDailyReminder()
            } else {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleDailyReminder()
        }
        // Load all questions from assets (offline, instant).
        QuestionsRepository.load(applicationContext)
        setContent {
            ShikharTheme(store = ShikharApp.store) {
                Root(store = ShikharApp.store)
            }
        }
    }

    private fun scheduleDailyReminder() {
        NotificationScheduler.schedule(applicationContext)
    }
}

/** Root navigation: 4 tabs. Tab 0 (Home) can drill into Practice → Report. */
@Composable
private fun Root(store: Store) {
    val lang by store.lang.collectAsState()

    // Bottom bar tab
    var tab by remember { mutableIntStateOf(0) }

    // Within tab 0: "home" | "practice" | "report"
    var homeScreen by remember { mutableStateOf<String>("home") }
    var activePaper by remember { mutableStateOf<Paper?>(null) }
    var paperAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var showPayDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = tab != 0 || homeScreen != "home" || showPayDialog) {
        if (showPayDialog) {
            showPayDialog = false
        } else if (homeScreen != "home") {
            homeScreen = "home"
            activePaper = null
            paperAnswers = emptyMap()
        } else {
            tab = 0
        }
    }

    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.foundation.layout.Modifier.fillMaxSize()
            .background(C.bg),
    ) {
        when (tab) {
            0 -> {
                when (homeScreen) {
                    "home" -> HomeScreen(
                        store = store,
                        onPractice = { paperId, day ->
                            if (!store.premium.value && day > 1) {
                                showPayDialog = true
                            } else {
                                activePaper = QuestionsRepository.papers["$paperId"]
                                homeScreen = "practice"
                            }
                        },
                        onReport = { homeScreen = "report" },
                        onMe = { tab = 3 },
                        onPay = { showPayDialog = true },
                    )
                    "practice" -> activePaper?.let { paper ->
                        PracticeScreen(
                            paper = paper,
                            store = store,
                            onFinish = { p, ans ->
                                paperAnswers = ans
                                homeScreen = "report"
                            },
                            onBack = {
                                homeScreen = "home"
                                activePaper = null
                            },
                        )
                    } ?: HomeScreen(
                        store = store,
                        onPractice = {},
                        onReport = {},
                        onMe = { tab = 3 },
                    )
                    "report" -> activePaper?.let { paper ->
                        ReportScreen(
                            store = store,
                            paper = paper,
                            answers = paperAnswers,
                            onBack = {
                                homeScreen = "home"
                                activePaper = null
                                paperAnswers = emptyMap()
                            },
                        )
                    } ?: HomeScreen(
                        store = store,
                        onPractice = {},
                        onReport = {},
                        onMe = { tab = 3 },
                    )
                    else -> HomeScreen(
                        store = store,
                        onPractice = {},
                        onReport = {},
                        onMe = { tab = 3 },
                    )
                }
            }
            1 -> DataScreen(store = store)
            2 -> ReportHistoryScreen(store = store, onBack = { tab = 0 })
            else -> MeScreen(store = store, onBack = { tab = 0 })
        }

        // Premium pay dialog overlay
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

        BottomBar(
            tab = tab,
            onTab = { tab = it; if (it == 0) homeScreen = "home" },
        )
    }
}

/** Tab 1: List of all 30 papers with scores, tap to practise. */
@Composable
private fun PracticeListScreen(
    store: Store,
    onPaperSelected: (Paper) -> Unit,
) {
    val lang by store.lang.collectAsState()
    val papers = QuestionsRepository.papers

    Column(
        modifier = androidx.compose.foundation.layout.Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(14.dp))
        Text(
            tx("सर्व ३० पेपर", "All 30 Papers"),
            color = C.Text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(16.dp))

        (1..30).forEach { day ->
            val paper = papers["$day"]
            val score = store.scoreFor(day)
            val done = score != null
            Box(
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxWidth()
                    .glass(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .padding(vertical = 8.dp)
                    .press { paper?.let { onPaperSelected(it) } },
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.foundation.layout.Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = androidx.compose.foundation.layout.Modifier
                            .size(36.dp)
                            .background(if (done) C.Ok else C.tint(0.08f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (done) "✓" else "$day",
                            color = if (done) Color.White else C.Text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.width(12.dp))
                    Column(modifier = androidx.compose.foundation.layout.Modifier.weight(1f)) {
                        Text(
                            paper?.let { tx("पेपर ${it.day}", "Paper ${it.day}") } ?: "Paper $day",
                            color = C.Text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            paper?.let { "${it.questions.size} प्रश्न · ${it.totalMarks} गुण" } ?: "",
                            color = C.Dim,
                            fontSize = 13.sp,
                        )
                    }
                    if (done) {
                        Text(
                            "$score / ${paper!!.questions.size}",
                            color = C.Ok,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text(
                            tx("सुरु करा", "Start"),
                            color = C.accents[0],
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(24.dp))
    }
}

/** Tab 2: History of past reports. */
@Composable
private fun ReportHistoryScreen(
    store: Store,
    onBack: () -> Unit,
) {
    val lang by store.lang.collectAsState()
    val results = store.allResults()
    val papers = QuestionsRepository.papers

    Column(
        modifier = androidx.compose.foundation.layout.Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.foundation.layout.Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.IconButton(
                onClick = onBack,
            ) {
                androidx.compose.foundation.Canvas(modifier = androidx.compose.foundation.layout.Modifier.size(24.dp)) {
                    val s = size.width
                    val w = 2.dp.toPx()
                    drawLine(C.Text, Offset(0.75f * s, 0.5f * s), Offset(0.25f * s, 0.5f * s), w, StrokeCap.Round)
                    drawLine(C.Text, Offset(0.75f * s, 0.5f * s), Offset(0.45f * s, 0.2f * s), w, StrokeCap.Round)
                    drawLine(C.Text, Offset(0.75f * s, 0.5f * s), Offset(0.45f * s, 0.8f * s), w, StrokeCap.Round)
                }
            }
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.width(12.dp))
            Text(
                tx("मागील अहवाल", "Past Reports"),
                color = C.Text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        if (results.isEmpty()) {
            EmptyState("📭", tx("काहीही अहवाल नाही", "No reports yet"), tx("पेपर पूर्ण करा तर येथे अहवाल दिसेल.", "Complete a paper to see reports here."))
        } else {
            results.forEach { r ->
                val paper = papers["${r.paperId}"]
                Box(
                    modifier = androidx.compose.foundation.layout.Modifier
                        .fillMaxWidth()
                        .glass(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                        .padding(vertical = 8.dp),
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = androidx.compose.foundation.layout.Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "📄",
                            fontSize = 20.sp,
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.width(12.dp))
                        Column(modifier = androidx.compose.foundation.layout.Modifier.weight(1f)) {
                            Text(
                                paper?.let { tx("पेपर ${it.day}", "Paper ${it.day}") } ?: "Paper ${r.paperId}",
                                color = C.Text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                java.time.LocalDate.ofEpochDay(r.completedAt / 86400000).toString(),
                                color = C.Dim,
                                fontSize = 13.sp,
                            )
                        }
                        Text(
                            "${r.score} / ${r.total}",
                            color = C.Ok,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.Modifier.height(24.dp))
    }
}
