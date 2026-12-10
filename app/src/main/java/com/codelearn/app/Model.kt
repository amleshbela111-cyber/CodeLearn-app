package com.codelearn.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Language(val id: String, val name: String, val icon: String, val available: Boolean)

/** Ek exercise. type ke hisaab se alag-alag form. */
sealed class Exercise {
    abstract val id: String
    abstract val prompt: String
    abstract val explain: String
    abstract val hint: String

    /** Sahi option chuno. */
    data class Choice(
        override val id: String,
        override val prompt: String,
        val options: List<String>,
        val answer: Int,
        override val explain: String,
        override val hint: String = ""
    ) : Exercise()

    /** Blank bharo. parts = template ko "___" par todkar bani list. */
    data class Fill(
        override val id: String,
        override val prompt: String,
        val parts: List<String>,
        val answers: List<String>,
        val distractors: List<String>,
        override val explain: String,
        override val hint: String = ""
    ) : Exercise()

    /** Lines ko sahi order mein lagao. */
    data class Order(
        override val id: String,
        override val prompt: String,
        val lines: List<String>,
        override val explain: String,
        override val hint: String = ""
    ) : Exercise()

    /** Bina example dekhe khud likho (recall). */
    data class Type(
        override val id: String,
        override val prompt: String,
        val expected: String,
        val accepted: List<String>,
        override val explain: String,
        override val hint: String = ""
    ) : Exercise()
}

data class Lesson(
    val id: String,
    val title: String,
    val concept: String,
    val example: String,
    val exercises: List<Exercise>
)

data class CourseUnit(val title: String, val level: String, val lessons: List<Lesson>)

data class Course(val id: String, val units: List<CourseUnit>) {
    val lessons: List<Lesson> get() = units.flatMap { it.lessons }
}

object Content {
    fun languages(ctx: Context): List<Language> {
        val arr = JSONArray(read(ctx, "languages.json"))
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Language(o.getString("id"), o.getString("name"), o.getString("icon"), o.optBoolean("available", false))
        }
    }

    /**
     * Course ko kai files se jodta hai:
     *  - courses/<id>_01.json, <id>_02.json ... = naye chunk (poora depth)
     *  - courses/<id>.json = purana base content
     * Agar chunk mein koi level (Beginner/Intermediate/Advanced) aata hai to base file ke
     * usi level ke units hata diye jaate hain, taaki content duplicate na ho.
     */
    fun course(ctx: Context, langId: String): Course? {
        return try {
            val names: Array<String> = ctx.assets.list("courses") ?: emptyArray<String>()
            val chunkFiles = names
                .filter { it.startsWith("${langId}_") && it.endsWith(".json") }
                .sorted()
            val chunkUnits = chunkFiles.flatMap { parseUnits(read(ctx, "courses/$it")) }
            val covered = chunkUnits.map { it.level }.toSet()
            val base: List<CourseUnit> = try {
                parseUnits(read(ctx, "courses/$langId.json"))
            } catch (e: Exception) {
                emptyList()
            }
            val baseUnits = base.filter { it.level !in covered }
            val all = (chunkUnits + baseUnits).sortedBy { levelRank(it.level) }
            if (all.isEmpty()) null else Course(langId, all)
        } catch (e: Exception) {
            null
        }
    }

    private fun levelRank(level: String): Int = when (level) {
        "Intermediate" -> 1
        "Advanced" -> 2
        else -> 0
    }

    private fun parseUnits(text: String): List<CourseUnit> {
        val units = JSONObject(text).getJSONArray("units")
        return (0 until units.length()).map { ui ->
            val u = units.getJSONObject(ui)
            val ls = u.getJSONArray("lessons")
            CourseUnit(u.getString("title"), u.optString("level", "Beginner"), (0 until ls.length()).map { li ->
                parseLesson(ls.getJSONObject(li))
            })
        }
    }

    private fun parseLesson(o: JSONObject): Lesson {
        val id = o.getString("id")
        val exs = o.getJSONArray("exercises")
        val list = (0 until exs.length()).map { i ->
            val e = exs.getJSONObject(i)
            val eid = "$id-$i"
            when (e.getString("type")) {
                "choice" -> Exercise.Choice(eid, e.getString("prompt"), strings(e.getJSONArray("options")),
                    e.getInt("answer"), e.getString("explain"), e.optString("hint", ""))
                "fill" -> {
                    val template = e.getString("template")
                    Exercise.Fill(eid, e.getString("prompt"), template.split("___"),
                        strings(e.getJSONArray("answers")), strings(e.getJSONArray("distractors")),
                        e.getString("explain"), e.optString("hint", ""))
                }
                "order" -> Exercise.Order(eid, e.getString("prompt"), strings(e.getJSONArray("lines")),
                    e.getString("explain"), e.optString("hint", ""))
                else -> Exercise.Type(eid, e.getString("prompt"), e.getString("expected"),
                    strings(e.getJSONArray("accepted")), e.getString("explain"), e.optString("hint", ""))
            }
        }
        return Lesson(id, o.getString("title"), o.getString("concept"), o.getString("example"), list)
    }

    private fun strings(a: JSONArray): List<String> = (0 until a.length()).map { a.getString(it) }

    private fun read(ctx: Context, path: String): String =
        ctx.assets.open(path).bufferedReader().use { it.readText() }
}
