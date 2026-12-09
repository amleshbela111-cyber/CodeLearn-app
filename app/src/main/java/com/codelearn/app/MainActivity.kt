package com.codelearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = GREEN,
                    onPrimary = Color.White,
                    surface = Color.White,
                    background = Color.White
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = Color.White) {
                    App()
                }
            }
        }
    }
}

private sealed class Screen {
    object Home : Screen()
    data class Concept(val lessonIdx: Int) : Screen()
    object Exercises : Screen()
    data class Done(val title: String, val xp: Int, val correct: Int, val total: Int) : Screen()
}

/** Ek lesson (ya review) ka chalu state. */
private class RunState(val title: String, val lessonId: String?, val items: List<Exercise>) {
    var idx by mutableStateOf(0)
    var correct by mutableStateOf(0)
    var xp by mutableStateOf(0)
}

@Composable
private fun App() {
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    val langs = remember { Content.languages(ctx) }
    var langId by remember { mutableStateOf(langs.firstOrNull { it.available }?.id ?: "python") }
    val course = remember(langId) { Content.course(ctx, langId) }

    var tick by remember { mutableStateOf(0) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var run by remember { mutableStateOf<RunState?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    // Store badalne par tick badhta hai, taaki stats dobara bane.
    val stats = remember(tick, screen) {
        Stats(
            xp = store.xp,
            streak = store.streak,
            hearts = store.hearts(),
            minsToHeart = store.minutesToNextHeart(),
            due = store.dueCount(),
            done = store.completed()
        )
    }

    fun beginRun(title: String, lessonId: String?, items: List<Exercise>) {
        run = RunState(title, lessonId, items)
        screen = Screen.Exercises
    }

    fun startLesson(i: Int) {
        val c = course ?: return
        if (!store.isUnlocked(c, i)) return
        if (store.hearts() <= 0) {
            message = "Hearts khatam! ${store.minutesToNextHeart()} min mein agla heart milega. " +
                "Tab tak Review karte raho (review mein hearts nahi kategi)."
            return
        }
        screen = Screen.Concept(i)
    }

    fun onAnswer(ex: Exercise, correct: Boolean, peeked: Boolean) {
        val r = run ?: return
        // Dekh lene par ya galat hone par exercise kal dobara aayega.
        store.recordAnswer(ex.id, correct && !peeked)
        if (correct) {
            r.correct++
            r.xp += 10
        } else if (!peeked) {
            store.loseHeart()
        }
        tick++
    }

    fun finishRun(r: RunState) {
        store.addXp(r.xp)
        store.touchStreak()
        if (r.lessonId != null) store.markLessonDone(r.lessonId)
        run = null
        screen = Screen.Done(r.title, r.xp, r.correct, r.items.size)
        tick++
    }

    fun nextItem() {
        val r = run ?: return
        r.idx++
        if (r.idx >= r.items.size) finishRun(r)
    }

    when (val s = screen) {
        is Screen.Home -> HomeScreen(
            langs = langs,
            langId = langId,
            course = course,
            stats = stats,
            onPickLang = { l ->
                if (l.available) langId = l.id
            },
            onOpenLesson = { startLesson(it) },
            onReview = {
                val c = course
                if (c != null) {
                    val dueSet = store.dueIds().toSet()
                    val items = c.lessons.flatMap { it.exercises }.filter { dueSet.contains(it.id) }
                    if (items.isEmpty()) message = "Abhi koi review due nahi hai."
                    else beginRun("Review complete!", null, items)
                }
            },
            onReset = {
                store.resetAll()
                tick++
            }
        )

        is Screen.Concept -> {
            val lesson = course?.lessons?.getOrNull(s.lessonIdx)
            if (lesson != null) {
                ConceptScreen(
                    lesson = lesson,
                    onStart = { beginRun(lesson.title, lesson.id, lesson.exercises) },
                    onBack = { screen = Screen.Home }
                )
            } else {
                TextButton(onClick = { screen = Screen.Home }) { Text("Wapas") }
            }
        }

        is Screen.Exercises -> {
            val r = run
            if (r != null && r.idx < r.items.size) {
                val ex = r.items[r.idx]
                key(r.idx) {
                    ExerciseScreen(
                        exercise = ex,
                        index = r.idx,
                        total = r.items.size,
                        hearts = stats.hearts,
                        onClose = {
                            run = null
                            screen = Screen.Home
                        },
                        onResult = { ok, peeked -> onAnswer(ex, ok, peeked) },
                        onNext = { nextItem() }
                    )
                }
            } else {
                TextButton(onClick = { screen = Screen.Home }) { Text("Wapas") }
            }
        }

        is Screen.Done -> ResultScreen(
            title = s.title,
            xp = s.xp,
            correct = s.correct,
            total = s.total,
            onDone = { screen = Screen.Home }
        )
    }

    message?.let { msg ->
        AlertDialog(
            onDismissRequest = { message = null },
            confirmButton = { TextButton(onClick = { message = null }) { Text("Theek hai") } },
            text = { Text(msg) }
        )
    }
}
