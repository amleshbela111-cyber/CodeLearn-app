package com.codelearn.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GREEN = Color(0xFF58CC02)
val BLUE = Color(0xFF1CB0F6)
val RED = Color(0xFFFF4B4B)
val ORANGE = Color(0xFFFF9600)
val GOLD = Color(0xFFFFC800)
val GRAY = Color(0xFFCECECE)
val INK = Color(0xFF3C3C3C)
val MUTED = Color(0xFF777777)
val CODE_BG = Color(0xFFF2F2F2)
val GREEN_BG = Color(0xFFDFF5C8)
val RED_BG = Color(0xFFFFDEDE)
val ORANGE_BG = Color(0xFFFFEBD0)

/** Home screen ke liye ek snapshot of progress. */
data class Stats(
    val xp: Int,
    val streak: Int,
    val hearts: Int,
    val minsToHeart: Long,
    val due: Int,
    val done: Set<String>
)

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
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔥 ${stats.streak}", color = ORANGE, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("⭐ ${stats.xp} XP", color = GOLD, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            val heartsText = if (stats.hearts >= Store.MAX_HEARTS) "❤️ ${stats.hearts}"
                             else "❤️ ${stats.hearts} · ${stats.minsToHeart}m"
            Text(heartsText, color = RED, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        LazyRow(Modifier.padding(horizontal = 12.dp)) {
            items(langs) { l ->
                FilterChip(
                    selected = l.id == langId,
                    onClick = { onPickLang(l) },
                    label = { Text(l.icon + " " + l.name + if (l.available) "" else " (jald)") },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        if (course == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Is language ka content jald aayega. Abhi Python ya JavaScript chuno.",
                    textAlign = TextAlign.Center, color = MUTED)
            }
            return@Column
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            var g = 0
            val xs = listOf(0, -60, 0, 60)
            course.units.forEach { unit ->
                Text(unit.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = INK,
                    modifier = Modifier.padding(vertical = 12.dp))
                unit.lessons.forEach { lesson ->
                    val gi = g
                    val unlocked = gi == 0 || stats.done.contains(course.lessons[gi - 1].id)
                    val isDone = stats.done.contains(lesson.id)
                    val color = when {
                        isDone -> GREEN
                        unlocked -> BLUE
                        else -> GRAY
                    }
                    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Column(
                            Modifier.offset(x = xs[gi % xs.size].dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier.size(72.dp).clip(CircleShape).background(color)
                                    .clickable(enabled = unlocked) { onOpenLesson(gi) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (isDone) "✓" else if (unlocked) "${gi + 1}" else "🔒",
                                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp
                                )
                            }
                            Text(lesson.title, fontSize = 12.sp, color = MUTED, textAlign = TextAlign.Center)
                        }
                    }
                    g++
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onReview,
                enabled = stats.due > 0,
                colors = ButtonDefaults.buttonColors(containerColor = ORANGE),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Review karo (${stats.due} due)", fontWeight = FontWeight.Bold) }
            TextButton(onClick = onReset) { Text("Progress reset", color = MUTED) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun ConceptScreen(lesson: Lesson, onStart: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← Wapas") }
        Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = INK)
        Spacer(Modifier.height(12.dp))
        Text(lesson.concept, fontSize = 17.sp, color = INK)
        Spacer(Modifier.height(16.dp))
        Text("Example (dhyan se dekho):", fontWeight = FontWeight.Bold, color = MUTED)
        Spacer(Modifier.height(6.dp))
        CodeBlock(lesson.example)
        Spacer(Modifier.height(16.dp))
        Text(
            "Ab practice shuru hoga. Last ke 'Yaad se likho' exercise mein example nahi dikhega. " +
                "Yahin se asli learning hoti hai, isliye khud se try karo.",
            color = MUTED, fontSize = 14.sp
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(containerColor = GREEN),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Shuru karo", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Composable
fun ResultScreen(title: String, xp: Int, correct: Int, total: Int, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = INK, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text("+$xp XP", color = GOLD, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        Text("Sahi: $correct / $total", color = MUTED, fontSize = 16.sp)
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(containerColor = GREEN),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Aage badho", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun CodeBlock(code: String, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = CODE_BG) {
        Text(
            code,
            modifier = Modifier.padding(12.dp),
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            color = INK
        )
    }
}
