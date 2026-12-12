package com.codelearn.app

import android.content.Context
import org.json.JSONObject

/**
 * Progress SharedPreferences mein save hota hai: XP, streak, hearts, completed lessons,
 * aur review queue (spaced repetition: 1, 2, 4, 8... din ke baad dobara).
 */
class Store(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("codelearn", Context.MODE_PRIVATE)

    companion object {
        const val MAX_HEARTS = 5
        const val HEART_REGEN_MS = 30L * 60L * 1000L
        private const val DAY_MS = 24L * 60L * 60L * 1000L
        fun today(): Long = System.currentTimeMillis() / DAY_MS
    }

    var theme: String
        get() = try { prefs.getString("theme", "warm") ?: "warm" } catch (e: Exception) { "warm" }
        set(v) { try { prefs.edit().putString("theme", v).apply() } catch (e: Exception) { } }
    var userName: String
        get() = try { prefs.getString("name", "Coder") ?: "Coder" } catch (e: Exception) { "Coder" }
        set(v) { try { prefs.edit().putString("name", v.take(20)).apply() } catch (e: Exception) { } }

    fun projDone(key: String): Boolean =
        try { prefs.getStringSet("proj", emptySet())?.contains(key) == true } catch (e: Exception) { false }
    fun markProj(key: String) {
        try {
            val set = HashSet(prefs.getStringSet("proj", emptySet()) ?: emptySet())
            set.add(key)
            prefs.edit().putStringSet("proj", set).apply()
        } catch (e: Exception) { }
    }

    var xp: Int
        get() = prefs.getInt("xp", 0)
        set(v) = prefs.edit().putInt("xp", v).apply()

    var streak: Int
        get() = prefs.getInt("streak", 0)
        private set(v) = prefs.edit().putInt("streak", v).apply()

    private var lastStudyDay: Long
        get() = prefs.getLong("lastDay", -1L)
        set(v) = prefs.edit().putLong("lastDay", v).apply()

    fun completed(): Set<String> = prefs.getStringSet("done", emptySet()) ?: emptySet()

    fun markLessonDone(lessonId: String) {
        val s = completed().toMutableSet()
        s.add(lessonId)
        prefs.edit().putStringSet("done", s).apply()
    }

    /** Har study session ke baad streak update. */
    fun touchStreak() {
        val t = today()
        val last = lastStudyDay
        if (last == t) return
        streak = if (last == t - 1) streak + 1 else 1
        lastStudyDay = t
    }

    /** Hearts time ke saath wapas aate hain. */
    fun hearts(): Int {
        var h = prefs.getInt("hearts", MAX_HEARTS)
        var ts = prefs.getLong("heartsTs", System.currentTimeMillis())
        val now = System.currentTimeMillis()
        if (h < MAX_HEARTS) {
            val gained = ((now - ts) / HEART_REGEN_MS).toInt()
            if (gained > 0) {
                h = minOf(MAX_HEARTS, h + gained)
                ts = if (h == MAX_HEARTS) now else ts + gained * HEART_REGEN_MS
            }
        } else {
            ts = now
        }
        prefs.edit().putInt("hearts", h).putLong("heartsTs", ts).apply()
        return h
    }

    /** Minutes jab agla heart milega (UI ke liye). */
    fun minutesToNextHeart(): Long {
        if (hearts() >= MAX_HEARTS) return 0
        val ts = prefs.getLong("heartsTs", System.currentTimeMillis())
        val left = HEART_REGEN_MS - (System.currentTimeMillis() - ts)
        return maxOf(1L, left / 60000L)
    }

    fun loseHeart() {
        val h = hearts()
        val ts = if (h == MAX_HEARTS) System.currentTimeMillis()
                 else prefs.getLong("heartsTs", System.currentTimeMillis())
        prefs.edit().putInt("hearts", maxOf(0, h - 1)).putLong("heartsTs", ts).apply()
    }

    fun addXp(n: Int) {
        xp = xp + n
    }

    /** Lesson unlock: pehla hamesha khula, baaki tab jab pichhla complete ho. */
    fun isUnlocked(course: Course, index: Int): Boolean {
        if (index == 0) return true
        val lessons = course.lessons
        return completed().contains(lessons[index - 1].id)
    }

    // ---- Review queue ----

    private fun srs(): JSONObject =
        try { JSONObject(prefs.getString("srs", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }

    private fun saveSrs(o: JSONObject) = prefs.edit().putString("srs", o.toString()).apply()

    /** correct=false ya peek karne par 1 din baad review; correct par interval double. */
    fun recordAnswer(exerciseId: String, correct: Boolean) {
        val o = srs()
        val t = today()
        val oldInterval = o.optJSONObject(exerciseId)?.optInt("interval", 0) ?: 0
        val newInterval = if (!correct) 1 else if (oldInterval == 0) 1 else minOf(oldInterval * 2, 64)
        if (!correct || oldInterval > 0) {
            val item = JSONObject()
            item.put("interval", newInterval)
            item.put("due", t + newInterval)
            o.put(exerciseId, item)
            saveSrs(o)
        }
    }

    fun dueIds(): List<String> {
        val o = srs()
        val t = today()
        val out = mutableListOf<String>()
        val keys = o.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            if (o.getJSONObject(k).optLong("due", Long.MAX_VALUE) <= t) out.add(k)
        }
        return out
    }

    fun dueCount(): Int = dueIds().size

    fun resetAll() = prefs.edit().clear().apply()
}
