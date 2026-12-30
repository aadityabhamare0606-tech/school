package com.shikhar.scholarship.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Everything the app saves: progress, language, premium status, answers.
   One place, same pattern as Lakshya's Store. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("shikhar", Context.MODE_PRIVATE)
    var onChange: () -> Unit = {}

    // ---- Language: "mr" (Marathi) or "en" (English) ----
    private val _lang = MutableStateFlow(prefs.getString("lang", "mr") ?: "mr")
    val lang: StateFlow<String> = _lang
    fun setLang(v: String) { _lang.value = v; prefs.edit().putString("lang", v).apply(); onChange() }

    // ---- Premium: true if user paid (unlocks all 30 papers) ----
    private val _premium = MutableStateFlow(prefs.getBoolean("premium", false))
    val premium: StateFlow<Boolean> = _premium
    fun setPremium(v: Boolean) { _premium.value = v; prefs.edit().putBoolean("premium", v).apply(); onChange() }

    // ---- Current day (1-30) ----
    private val _currentDay = MutableStateFlow(prefs.getInt("current_day", 1).coerceIn(1, 30))
    val currentDay: StateFlow<Int> = _currentDay
    fun setCurrentDay(d: Int) { _currentDay.value = d.coerceIn(1, 30); prefs.edit().putInt("current_day", _currentDay.value).apply(); onChange() }

    // ---- Streak: consecutive days practiced ----
    private val _streak = MutableStateFlow(prefs.getInt("streak", 0))
    val streak: StateFlow<Int> = _streak
    fun setStreak(s: Int) { _streak.value = s.coerceAtLeast(0); prefs.edit().putInt("streak", _streak.value).apply(); onChange() }

    /** Last practice date as YYYY-MM-DD string. Used to compute streak. */
    fun getLastPracticeDate(): String? = prefs.getString("last_practice_date", null)
    fun setLastPracticeDate(d: String) { prefs.edit().putString("last_practice_date", d).apply() }

    /** Daily goal: how many papers per day user wants. Default 1. */
    private val _dailyGoal = MutableStateFlow(prefs.getInt("daily_goal", 1).coerceIn(1, 5))
    val dailyGoal: StateFlow<Int> = _dailyGoal
    fun setDailyGoal(d: Int) { _dailyGoal.value = d.coerceIn(1, 5); prefs.edit().putInt("daily_goal", _dailyGoal.value).apply(); onChange() }

    /** Total papers practiced (lifetime). */
    fun totalPapersPracticed(): Int = allResults().size

    /** Today's practice count. */
    fun todayPracticeCount(): Int {
        val today = java.time.LocalDate.now().toString()
        return allResults().count { r ->
            java.time.Instant.ofEpochMilli(r.completedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() == today
        }
    }

    /** Current streak based on last practice date. Call after saving a result. */
    fun computeStreak(): Int {
        val today = java.time.LocalDate.now().toString()
        val last = getLastPracticeDate()
        var current = _streak.value
        when {
            last == null -> current = 1
            last == today -> { /* already counted today, keep current */ }
            else -> {
                val lastDate = java.time.LocalDate.parse(last)
                val diff = java.time.temporal.ChronoUnit.DAYS.between(lastDate, java.time.LocalDate.now())
                if (diff == 1) current++ else current = 1
            }
        }
        setStreak(current)
        setLastPracticeDate(today)
        return current
    }

    // ---- Results per paper: "paper_N" -> JSON ----
    fun saveResult(result: PaperResult) {
        val key = "result_${result.paperId}"
        val o = JSONObject()
        o.put("paperId", result.paperId)
        o.put("day", result.day)
        o.put("score", result.score)
        o.put("total", result.total)
        o.put("completedAt", result.completedAt)
        val answers = JSONObject()
        result.answers.forEach { (k, v) -> answers.put(k.toString(), v) }
        o.put("answers", answers)
        prefs.edit().putString(key, o.toString()).apply()
        // Update streak after saving result
        computeStreak()
        onChange()
    }

    fun getResult(paperId: Int): PaperResult? {
        val s = prefs.getString("result_$paperId", null) ?: return null
        return runCatching {
            val o = JSONObject(s)
            val answers = mutableMapOf<Int, Int>()
            val a = o.getJSONObject("answers")
            val keys = a.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                answers[k.toInt()] = a.getInt(k)
            }
            PaperResult(
                paperId = o.getInt("paperId"),
                day = o.getInt("day"),
                score = o.getInt("score"),
                total = o.getInt("total"),
                completedAt = o.getLong("completedAt"),
                answers = answers,
            )
        }.getOrNull()
    }

    /** All saved results, newest first. */
    fun allResults(): List<PaperResult> {
        val out = mutableListOf<PaperResult>()
        var n = 1
        while (true) {
            val r = getResult(n)
            if (r == null) break
            out += r
            n++
        }
        return out.sortedByDescending { it.completedAt }
    }

    /** Score for a paper (0 if not attempted). */
    fun scoreFor(paperId: Int): Int? = getResult(paperId)?.score

    /** Best score across last 3 papers. */
    fun last3Results(): List<PaperResult> = allResults().take(3)

    /** UPI payment ID shown to parents. Set your own UPI ID in config. */
    private val _upiId = MutableStateFlow(prefs.getString("upi_id", "") ?: "")
    val upiId: StateFlow<String> = _upiId
    fun setUpiId(v: String) { _upiId.value = v; prefs.edit().putString("upi_id", v).apply() }

    /** Parent's WhatsApp number (with 91 prefix). */
    private val _whatsapp = MutableStateFlow(prefs.getString("whatsapp", "") ?: "")
    val whatsapp: StateFlow<String> = _whatsapp
    fun setWhatsapp(v: String) { _whatsapp.value = v; prefs.edit().putString("whatsapp", v).apply() }

    /** Price in rupees for premium unlock. */
    val price: Int = 499
}