package com.shikhar.scholarship.data

/** Pure logic, free of Android so it can be unit tested. */
object Logic {
    /** Percent correct for a paper result. */
    fun percent(result: PaperResult): Int = (result.score * 100 / result.total.coerceAtLeast(1))

    /** Stars 0-3 based on percent. */
    fun stars(percent: Int): Int = when {
        percent >= 80 -> 3
        percent >= 60 -> 2
        percent >= 40 -> 1
        else -> 0
    }

    /** Weak topics from last 3 papers: subjects with lowest correct %. */
    fun weakTopics(results: List<PaperResult>, allPapers: Map<String, Paper>): List<String> {
        if (results.isEmpty()) return emptyList()
        val perSubject = mutableMapOf<String, MutablePair<Int, Int>>() // subject -> (correct, total)
        for (r in results) {
            val paper = allPapers["${r.paperId}"] ?: continue
            for ((idx, q) in paper.questions.withIndex()) {
                val userAns = r.answers[idx] ?: -1
                val correct = if (userAns == q.answer) 1 else 0
                val entry = perSubject.getOrPut(q.subject) { MutablePair(0, 0) }
                entry.first += correct
                entry.second += 1
            }
        }
        return perSubject.entries
            .map { it.key to (it.value.first / it.value.second.toFloat()) }
            .sortedBy { it.second }
            .take(2)
            .map { it.first }
    }

    /** Improvement across last 2 papers: better / same / worse.
        Compares newest paper against the previous one. */
    fun trend(results: List<PaperResult>): String {
        if (results.size < 2) return "same"
        val newest = results.first().percent()   // most recent paper
        val previous = results.get(1).percent()  // paper before that
        return when {
            newest > previous -> "better"
            newest < previous -> "worse"
            else -> "same"
        }
    }
}
