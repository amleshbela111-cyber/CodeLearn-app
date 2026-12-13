package com.codelearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = VIOLET,
                    onPrimary = Color.White,
                    secondary = PINK,
                    tertiary = CYAN,
                    surface = CARD,
                    onSurface = INK,
                    background = BG_TOP,
                    onBackground = INK
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = BG_TOP) {
                    App()
                }
            }
        }
    }
}

private val HOME_TIPS = listOf(
    "Main Fox hoon! Aaj ka lesson shuru karo aur streak banao 🔥",
    "Galat jawab se darna mat, wahi sabse zyada sikhata hai.",
    "Review button se purane sawal dobara karo, yaad pakka hota hai."
)
private val CONCEPT_TIPS = listOf(
    "Pehle SAMJHO padho, phir example ko dhyan se dekho.",
    "Example ki har line ka kaam samajhne ki koshish karo."
)
private val EXERCISE_TIPS = listOf(
    "Pehle code ka structure dekho, phir blank bharo.",
    "Blank ke aas-paas ka code hi hint hai.",
    "Last wala sawal bina example ke hai, khud se likhne ki koshish karo!"
)
private val DONE_TIPS = listOf("Kamaal kar diya! Kal phir aana, streak tootni nahi chahiye.")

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
    remember(store) { applyTheme(store.theme); Unit }
    CONCEPT_SPEAK = { speaker.speakNow(it) }
    CONCEPT_LANG = langId
    val langs = remember { Content.languages(ctx) }
    var langId by remember { mutableStateOf(langs.firstOrNull { it.available }?.id ?: "python") }
    // Course JSON background thread par load hota hai, taaki UI hang na ho.
    val loaded by produceState<Course?>(initialValue = null, langId) {
        value = withContext(Dispatchers.IO) { Content.course(ctx, langId) }
    }
    val course: Course = loaded ?: Course(langId, emptyList())
    val speaker = remember { Speaker(ctx) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    var tick by remember { mutableStateOf(0) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var run by remember { mutableStateOf<RunState?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf(0) }
    var mood by remember { mutableStateOf(Mood.IDLE) }
    var tipIdx by remember { mutableStateOf(0) }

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
        speaker.speak((if (correct && !peeked) "Sahi jawab! " else "Galat. Sahi jawab suno. ") + ex.explain)
        store.recordAnswer(ex.id, correct && !peeked)
        if (correct) {
            r.correct++
            r.xp += 10
        } else if (!peeked) {
            store.loseHeart()
        }
        mood = if (correct) Mood.HAPPY else if (peeked) Mood.THINK else Mood.SAD
        tick++
    }

    fun finishRun(r: RunState) {
        store.addXp(r.xp)
        store.touchStreak()
        if (r.lessonId != null) store.markLessonDone(r.lessonId)
        run = null
        mood = Mood.LAUGH
        screen = Screen.Done(r.title, r.xp, r.correct, r.items.size)
        tick++
    }

    fun nextItem() {
        val r = run ?: return
        mood = Mood.IDLE
        r.idx++
        if (r.idx >= r.items.size) finishRun(r)
    }

    val baseTips = when (screen) {
        is Screen.Home -> HOME_TIPS
        is Screen.Concept -> CONCEPT_TIPS
        is Screen.Exercises -> EXERCISE_TIPS
        is Screen.Done -> DONE_TIPS
    }
    val tipText = when (mood) {
        Mood.HAPPY -> "Shabash! Sahi jawab. 🎉"
        Mood.SAD -> "Koi baat nahi! Sahi code dekho aur dobara soch ke likho."
        Mood.THINK -> "Dekh liya? Theek hai, kal yeh sawal dobara aayega."
        Mood.LAUGH -> "Haha! Lesson mast nikla! 😂"
        Mood.CURIOUS -> "Hmm, achha option hai! Ab Check dabao."
        Mood.IDLE -> baseTips[tipIdx % baseTips.size]
    }

    Box(Modifier.fillMaxSize()) {
    LaunchedEffect(tipText) { if (screen is Screen.Home) speaker.speak(tipText) }
    LaunchedEffect(screen, run?.idx) {
        when (val s = screen) {
            is Screen.Concept -> course.lessons.getOrNull(s.lessonIdx)?.let {
                speaker.speakNow(it.title)
            }
            is Screen.Exercises -> run?.let { r -> r.items.getOrNull(r.idx)?.let { ex ->
                val body = when (ex) {
                    is Exercise.Choice -> ex.options.mapIndexed { i, o -> "Option ${i + 1}: $o" }.joinToString(". ")
                    is Exercise.Fill -> "Khaali jagah bharo: " + ex.parts.joinToString(" khaali jagah ")
                    is Exercise.Order -> "Lines ko sahi order mein lagao: " + ex.lines.joinToString(". ")
                    else -> ""
                }
                val hint = if (ex.hint.isNotBlank()) ". Hint: " + ex.hint else ""
                speaker.speakNow(ex.prompt + ". " + body + hint)
            } }
            is Screen.Done -> speaker.speakNow("Shabash! " + s.xp + " XP mile.")
            else -> {}
        }
    }
    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            (fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 6 }) togetherWith fadeOut(tween(200))
        },
        label = "screen"
    ) { s ->
        when (s) {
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
                            mood = Mood.IDLE
                            run = null
                            screen = Screen.Home
                        },
                        onResult = { ok, peeked -> onAnswer(ex, ok, peeked) },
                        onNext = { nextItem() },
                        onSelectionChange = { done -> mood = if (done) Mood.CURIOUS else Mood.IDLE }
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
            onDone = {
                mood = Mood.IDLE
                screen = Screen.Home
            }
        )
        }
    }

    // Padhte waqt Fox side mein khisak jaata hai, taaki lesson ka text na dhake.
    val readingNow = screen is Screen.Concept || screen is Screen.Exercises
    val foxX by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (readingNow) (-150).dp else 12.dp,
        animationSpec = androidx.compose.animation.core.tween(450),
        label = "foxSlide"
    )
    // Sawal aur lesson padhte waqt Fox poori tarah chhup jaata hai, jaise Duolingo mein.
    if (!readingNow) FoxTutorOverlay(
        mood = mood,
        tip = tipText,
        onTap = { tipIdx++ },
        modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 84.dp).offset(x = foxX)
    )
        if (screen == Screen.Home && tab == 2) {
            Box(Modifier.fillMaxSize().padding(bottom = 72.dp)) { RanksScreen(xp = stats.xp, streak = stats.streak) }
        }
        if (screen == Screen.Home && tab == 3) {
            Box(Modifier.fillMaxSize().padding(bottom = 72.dp)) {
                ProfileScreen(xp = stats.xp, streak = stats.streak, lessonsDone = stats.done.size, store = store)
            }
        }
        if (screen == Screen.Home && tab == 1) {
            Box(Modifier.fillMaxSize().padding(bottom = 72.dp)) { PracticeArea(store, speaker) }
        }
        if (screen == Screen.Home) {
            Box(Modifier.align(Alignment.BottomCenter)) {
                CodeBottomNav(selected = tab, onSelect = { tab = it })
            }
        }
    }

    message?.let { msg ->
        AlertDialog(
            onDismissRequest = { message = null },
            confirmButton = { TextButton(onClick = { message = null }) { Text("Theek hai") } },
            text = { Text(msg) }
        )
    }
}
