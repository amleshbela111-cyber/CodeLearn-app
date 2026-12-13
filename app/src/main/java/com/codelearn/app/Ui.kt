package com.codelearn.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Colorful light palette ----
var BG_TOP by mutableStateOf(Color(0xFFFFF8F6))
var BG_BOTTOM by mutableStateOf(Color(0xFFFFF0EE))
var CARD by mutableStateOf(Color(0xFFFFFFFF))
var CARD_EDGE by mutableStateOf(Color(0xFFDFC0B9))
var INK by mutableStateOf(Color(0xFF241916))
var MUTED by mutableStateOf(Color(0xFF58423D))
var CYAN by mutableStateOf(Color(0xFF006A63))
var VIOLET by mutableStateOf(Color(0xFF932C17))
var PINK by mutableStateOf(Color(0xFFB4432C))
var GOLD by mutableStateOf(Color(0xFFB45309))
var GREEN by mutableStateOf(Color(0xFF16A34A))
var RED by mutableStateOf(Color(0xFFBA1A1A))
var ORANGE by mutableStateOf(Color(0xFFB45309))
var BLUE by mutableStateOf(Color(0xFF005869))
var LOCK by mutableStateOf(Color(0xFFDFC0B9))
var CODE_BG by mutableStateOf(Color(0xFFFFF0EE))
var GREEN_BG by mutableStateOf(Color(0xFFDCFCE7))
var RED_BG by mutableStateOf(Color(0xFFFFDAD6))
var ORANGE_BG by mutableStateOf(Color(0xFFFEF3C7))

val BG_BRUSH: Brush get() = Brush.verticalGradient(listOf(BG_TOP, BG_BOTTOM))
val ACCENT_BRUSH: Brush get() = Brush.horizontalGradient(listOf(CYAN, VIOLET))

/** Level ka rang (Beginner / Intermediate / Advanced). */
fun levelColor(level: String): Color = when (level) {
    "Intermediate" -> GOLD
    "Advanced" -> PINK
    else -> GREEN
}

/** Home screen ke liye progress ka snapshot. */
data class Stats(
    val xp: Int,
    val streak: Int,
    val hearts: Int,
    val minsToHeart: Long,
    val due: Int,
    val done: Set<String>
)

@Composable
fun GlassCard(modifier: Modifier = Modifier, edge: Color = CARD_EDGE, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .shadow(8.dp, RoundedCornerShape(20.dp), clip = false)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.98f), Color.White.copy(alpha = 0.78f))))
            .border(1.dp, edge, RoundedCornerShape(20.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun HomeScreen(
    langs: List<Language>,
    langId: String,
    course: Course?,
    stats: Stats,
    onPickLang: (Language) -> Unit,
    onOpenLesson: (Int) -> Unit,
    onReview: () -> Unit,
    onReset: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(BG_BRUSH)) {
        // Header: language chip, streak/XP/hearts pills (design match)
        Column(
            Modifier.fillMaxWidth()
                .background(BG_TOP)
                .padding(start = 18.dp, end = 18.dp, top = 40.dp, bottom = 12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(P_SURFACE_HIGH)
                        .border(1.dp, CARD_EDGE, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(langs.firstOrNull { it.id == langId }?.icon ?: "💻", fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(langs.firstOrNull { it.id == langId }?.name ?: "Python", color = INK, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text("CodeLearn", color = VIOLET, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("🔥", "${stats.streak}", "streak", P_GOLD_TEXT, Modifier.weight(1f))
                StatPill("⭐", "${stats.xp}", "XP", P_TEAL_TEXT, Modifier.weight(1f))
                val heartSub = if (stats.hearts >= Store.MAX_HEARTS) "full" else "${stats.minsToHeart}m"
                StatPill("❤️", "${stats.hearts}", heartSub, P_ERROR_TEXT, Modifier.weight(1f))
            }
        }

        LazyRow(Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp)) {
            items(langs) { l ->
                val sel = l.id == langId
                Box(
                    Modifier.padding(end = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (sel) VIOLET else P_SURFACE_HIGH)
                        .border(1.dp, if (sel) VIOLET else CARD_EDGE, RoundedCornerShape(50))
                        .tappable { onPickLang(l) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        l.icon + " " + l.name + if (l.available) "" else " · soon",
                        color = if (sel) Color.White else INK,
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                    )
                }
            }
        }

        if (course == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Is language ka content jald aayega.\nAbhi Python ya JavaScript chuno.",
                    textAlign = TextAlign.Center, color = MUTED
                )
            }
            return@Column
        }

        val lessons = course.lessons
        val nextIdx = lessons.indices.firstOrNull { !stats.done.contains(lessons[it].id) }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (nextIdx != null) {
                GlassCard(edge = CYAN) {
                    Text("AGLA LESSON", color = CYAN, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(lessons[nextIdx].title, color = INK, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BounceButton("Shuru karo ▶", VIOLET, Modifier.fillMaxWidth().height(48.dp)) {
                        onOpenLesson(nextIdx)
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            var g = 0
            val xs = listOf(0, -60, 0, 60)
            course.units.forEach { unit ->
                val lc = levelColor(unit.level)
                Row(Modifier.padding(top = 12.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.clip(RoundedCornerShape(8.dp)).background(lc.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) { Text(unit.level.uppercase(), color = lc, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(10.dp))
                    Text(unit.title, color = INK, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                unit.lessons.forEach { lesson ->
                    val gi = g
                    val unlocked = gi == 0 || stats.done.contains(lessons[gi - 1].id)
                    val isDone = stats.done.contains(lesson.id)
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Column(
                            Modifier.offset(x = xs[gi % xs.size].dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val nodeBrush = if (unlocked)
                                Brush.linearGradient(listOf(if (isDone) GREEN else lc, VIOLET))
                            else Brush.linearGradient(listOf(LOCK, LOCK))
                            Box(
                                Modifier.size(70.dp)
                                    .shadow(12.dp, CircleShape, clip = false)
                                    .clip(CircleShape)
                                    .background(nodeBrush)
                                    .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                    .tappable(enabled = unlocked) { onOpenLesson(gi) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    Modifier.fillMaxSize(0.62f).align(Alignment.TopCenter).offset(y = 6.dp)
                                        .clip(CircleShape)
                                        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.05f))))
                                )
                                Text(
                                    if (isDone) "✓" else if (unlocked) "${gi + 1}" else "🔒",
                                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(lesson.title, fontSize = 12.sp, color = if (unlocked) INK else MUTED,
                                textAlign = TextAlign.Center)
                        }
                    }
                    g++
                }
            }

            Spacer(Modifier.height(18.dp))
            BounceButton(
                "Review karo · ${stats.due} due", ORANGE,
                Modifier.fillMaxWidth().height(50.dp),
                enabled = stats.due > 0,
                onClick = onReview
            )
            TextButton(onClick = onReset) { Text("Progress reset", color = MUTED) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatPill(icon: String, value: String, sub: String, color: Color, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.12f))
            .padding(vertical = 10.dp, horizontal = 12.dp)
    ) {
        Text("$icon $value", color = color, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(sub, color = MUTED, fontSize = 11.sp)
    }
}

/** Lesson ka bolne wala hissa: MainActivity se set hota hai. */
var CONCEPT_SPEAK: (String) -> Unit = {}

/** Abhi chal rahi bhasha (output dikhane ke liye). */
var CONCEPT_LANG: String = ""

/** HTML code ka browser jaisa text output: tags hatakar sirf dikhne wala text. */
fun htmlOutput(src: String): String {
    val noBlocks = src.replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), "")
    val text = noBlocks.replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
    return text.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
}

/** Lesson chhote kadamon mein: ek baar mein ek chhota vakya, phir example. */
@Composable
fun ConceptScreen(lesson: Lesson, onStart: () -> Unit, onBack: () -> Unit) {
    val chunks = remember(lesson.id) {
        lesson.concept.split(Regex("(?<=[.!?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
    }
    var step by remember(lesson.id) { mutableStateOf(0) }
    var code by remember(lesson.id) { mutableStateOf(lesson.example) }
    val total = chunks.size + 1
    val isExample = step >= chunks.size
    LaunchedEffect(step, lesson.id) {
        if (isExample) CONCEPT_SPEAK("Ab example dekho. Ek ek line dhyan se padho.")
        else CONCEPT_SPEAK(chunks[step])
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFFF8F6)).padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier.padding(vertical = 8.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFFFCE9E5)).tappable { onBack() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) { Text("← Wapas", color = Color(0xFF58423D), fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
        Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, color = Color(0xFF241916))
        Spacer(Modifier.height(6.dp))
        Text("Step ${step + 1} / $total", color = Color(0xFF58423D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(14.dp))
        Text("Input (code likho)", color = Color(0xFF58423D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF1E1B18), modifier = Modifier.fillMaxWidth()) {
            BasicTextField(
                value = code,
                onValueChange = { code = it },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color(0xFFF5F0EE)),
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("Output", color = Color(0xFF58423D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Surface(shape = RoundedCornerShape(14.dp), color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFDFC0B9)), modifier = Modifier.fillMaxWidth()) {
            val out = if (CONCEPT_LANG == "html") htmlOutput(code)
                else "Is bhasha ka output engine abhi chalu nahi hai."
            Text(if (out.isBlank()) "(khaali)" else out, fontSize = 16.sp, color = Color(0xFF241916),
                modifier = Modifier.padding(12.dp))
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(edge = Color(0xFFDFC0B9)) {
            if (!isExample) {
                Text("SAMJHO", color = Color(0xFF006A63), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(chunks[step], fontSize = 20.sp, lineHeight = 28.sp, color = Color(0xFF241916))
            } else {
                Text("DEKHO (ek ek line)", color = Color(0xFFB45309), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Upar wala editor dekho, code badal kar output dekho.", color = Color(0xFF58423D), fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) {
                OutlinedButton(onClick = { step-- }, modifier = Modifier.height(54.dp)) { Text("◀ Pichhe") }
            }
            if (!isExample) {
                BounceButton("Aage ▶", Color(0xFF932C17), Modifier.weight(1f).height(54.dp), onClick = { step++ })
            } else {
                BounceButton("Shuru karo ▶", Color(0xFF932C17), Modifier.weight(1f).height(54.dp), onClick = onStart)
            }
        }
    }
}

@Composable
fun ResultScreen(title: String, xp: Int, correct: Int, total: Int, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BG_BRUSH).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo(72.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            title,
            style = TextStyle(color = VIOLET, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text(
                "+$xp XP", color = GOLD, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            Text(
                "Sahi: $correct / $total", color = MUTED, fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(28.dp))
        BounceButton("Aage badho", VIOLET, Modifier.fillMaxWidth().height(54.dp), onClick = onDone)
    }
}

@Composable
fun CodeBlock(code: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CODE_BG)
            .border(1.dp, CARD_EDGE, RoundedCornerShape(12.dp)).padding(12.dp)
    ) {
        Text(code, fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = Color(0xFF4B2BB0))
    }
}

var P_SURFACE_HIGH by mutableStateOf(Color(0xFFFCE9E5))
var P_GOLD_TEXT by mutableStateOf(Color(0xFF78350F))
var P_TEAL_TEXT by mutableStateOf(Color(0xFF00504B))
var P_ERROR_TEXT by mutableStateOf(Color(0xFFBA1A1A))


/** Theme presets: primary, secondary aur background rang badalte hain. */
fun applyTheme(name: String) {
    when (name) {
        "ocean" -> { VIOLET = Color(0xFF0B5C8A); CYAN = Color(0xFF0E7C86); BG_TOP = Color(0xFFF2F9FC); BG_BOTTOM = Color(0xFFE4F1F8) }
        "forest" -> { VIOLET = Color(0xFF2E6B3A); CYAN = Color(0xFF3A7D44); BG_TOP = Color(0xFFF6FBF5); BG_BOTTOM = Color(0xFFEAF5EC) }
        "lavender" -> { VIOLET = Color(0xFF5B3FA0); CYAN = Color(0xFF7A4FC2); BG_TOP = Color(0xFFF9F7FD); BG_BOTTOM = Color(0xFFEFEAF8) }
        else -> { VIOLET = Color(0xFF932C17); CYAN = Color(0xFF006A63); BG_TOP = Color(0xFFFFF8F6); BG_BOTTOM = Color(0xFFFFF0EE) }
    }
}

val THEMES = listOf("warm" to "Warm", "ocean" to "Ocean", "forest" to "Forest", "lavender" to "Lavender")
