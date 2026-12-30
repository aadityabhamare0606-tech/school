package com.shikhar.scholarship.data

import android.content.Context
import java.io.InputStream

/** Loads all 30 practice papers (500 questions) from assets/questions.json.
   Offline-first: every question is inside the app, no internet needed. */
object QuestionsRepository {
    var papers: Map<String, Paper> = emptyMap()
        private set
    var loaded: Boolean = false
        private set

    fun load(ctx: Context): Map<String, Paper> {
        if (loaded) return papers
        val json = readAsset(ctx, "questions.json")
        val raw = com.shikhar.scholarship.util.Json.toMap(com.shikhar.scholarship.util.Json.parse(json))
        val out = mutableMapOf<String, Paper>()
        for ((dayStr, rawPaper) in raw) {
            val p = rawPaper as? Map<*, *> ?: continue
            val id = (p["id"] as? Int ?: p["id"]?.toString()?.toIntOrNull() ?: 0)
            val qsRaw = (p["qs"] as? List<*>) ?: emptyList()
            val questions = qsRaw.mapIndexed { i, q ->
                val qMap = q as? Map<*, *> ?: continue
                Question.fromJson("sample-$dayStr-q${i + 1}", qMap as Map<String, Any>)
            }.filterIsInstance<Question>()
            out[dayStr] = Paper(id = id, day = id.toInt(), questions = questions)
        }
        papers = out
        loaded = true
        return papers
    }

    fun paperForDay(day: Int): Paper? = papers["$day"]

    private fun readAsset(ctx: Context, name: String): String {
        val is: InputStream = ctx.assets.open(name)
        return is.bufferedReader().use { it.readText() }
    }
}
