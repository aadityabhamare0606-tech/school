package com.shikhar.scholarship.util

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/** Tiny JSON helper so we don't depend on kotlinx.serialization. */
object Json {
    fun parse(text: String): Any = JSONTokener(text).nextValue()
    fun toMap(o: Any): Map<String, Any> {
        val j = o as JSONObject
        val out = mutableMapOf<String, Any>()
        val keys = j.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            out[k] = j.get(k)
        }
        return out
    }
    fun toList(o: Any): List<Any> {
        val j = o as JSONArray
        return (0 until j.length()).map { j.get(it) }
    }
}
