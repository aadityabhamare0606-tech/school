package com.shikhar.scholarship.data

/** One multiple-choice question. Text is bilingual: Marathi + English. */
data class Question(
    val key: String,            // unique id like "sample-1-q3"
    val topic: String,          // topic id like "mat2", "iq4"
    val subject: String,        // "mat" | "iq" | "mar" | "eng"
    val questionMr: String,     // Marathi text
    val questionEn: String,     // English text
    val options: List<String>,  // 4 options
    val answer: Int,            // 0..3 index of correct option
    val explanationMr: String,  // Marathi explanation
    val explanationEn: String,  // English explanation
) {
    val subjectName: String
        get() = when (subject) {
            "mat" -> "Maths"
            "iq" -> "Reasoning"
            "mar" -> "Marathi"
            "eng" -> "English"
            else -> subject
        }
    val subjectNameMr: String
        get() = when (subject) {
            "mat" -> "गणित"
            "iq" -> "बुद्धिमत्ता"
            "mar" -> "मराठी"
            "eng" -> "इंग्रजी"
            else -> subject
        }
    companion object {
        fun fromJson(key: String, o: Map<String, Any>): Question {
            val opts = (o["o"] as List<*>).map { it.toString() }
            return Question(
                key = key,
                topic = o["t"].toString(),
                subject = o["s"].toString(),
                questionMr = o["q_mr"].toString(),
                questionEn = o["q_en"].toString(),
                options = opts,
                answer = (o["a"] as? Int ?: o["a"]?.toString()?.toIntOrNull() ?: 0).coerceIn(0, 3),
                explanationMr = o["e_mr"].toString(),
                explanationEn = o["e_en"].toString(),
            )
        }
    }
}

/** One practice paper (Day 1-30). */
data class Paper(
    val id: Int,
    val day: Int,
    val questions: List<Question>,
    val titleMr: String = "",
    val titleEn: String = "",
) {
    val questionCount: Int get() = questions.size
    val totalMarks: Int get() = questions.size * 2
}

/** User's result for one paper. */
data class PaperResult(
    val paperId: Int,
    val day: Int,
    val score: Int,        // correct answers
    val total: Int,        // total questions
    val completedAt: Long, // epoch millis
    val answers: Map<Int, Int>, // question index -> user's chosen option
)
