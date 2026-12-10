package com.codelearn.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Ek exercise dikhata hai. Parent key(index) se wrap karta hai, taaki har exercise ka
 * state alag rahe. onResult Check / Dekh lo par, onNext "Aage" par call hota hai.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(
    exercise: Exercise,
    index: Int,
    total: Int,
    hearts: Int,
    onClose: () -> Unit,
    onResult: (correct: Boolean, peeked: Boolean) -> Unit,
    onNext: () -> Unit,
    onSelectionChange: (Boolean) -> Unit = {}
) {
    var answer by remember { mutableStateOf<Any?>(initialAnswer(exercise)) }
    var checked by remember { mutableStateOf(false) }
    var ok by remember { mutableStateOf(false) }
    var peeked by remember { mutableStateOf(false) }
    // Jab user jawab chunta/likhta hai, Pixo curious ho jaata hai
    LaunchedEffect(answer, checked) {
        if (!checked) onSelectionChange(complete(exercise, answer))
    }
    val bank = remember {
        if (exercise is Exercise.Fill) (exercise.answers + exercise.distractors).shuffled() else emptyList()
    }
    val order = remember {
        if (exercise is Exercise.Order) exercise.lines.indices.shuffled() else emptyList()
    }

    Column(Modifier.fillMaxSize().background(BG_BRUSH)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 80.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(E_SURFACE_HIGH)
                    .border(1.dp, E_OUTLINE, CircleShape)
                    .tappable { onClose() },
                contentAlignment = Alignment.Center
            ) { Text("✕", fontSize = 16.sp, color = E_INK, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
            LinearProgressIndicator(
                progress = index.toFloat() / total.toFloat(),
                modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(50)),
                color = E_SECONDARY,
                trackColor = E_SURFACE_HIGH
            )
            Spacer(Modifier.width(12.dp))
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(E_ERROR_CONTAINER)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("❤️", fontSize = 13.sp)
                Spacer(Modifier.width(4.dp))
                Text("$hearts", color = E_ON_ERROR_CONTAINER, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Text(exercise.prompt, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, color = E_INK)
            var showHint by remember(exercise.id) { mutableStateOf(false) }
            if (exercise.hint.isNotBlank() && !checked) {
                if (!showHint) {
                    Text("💡 Hint dikhao", color = E_PRIMARY, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.tappable { showHint = true }.padding(vertical = 4.dp))
                } else {
                    Surface(shape = RoundedCornerShape(16.dp), color = E_PRIMARY_CONTAINER_SOFT,
                        modifier = Modifier.fillMaxWidth()) {
                        Text("💡 " + exercise.hint, modifier = Modifier.padding(14.dp), color = E_INK, fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            when (exercise) {
                is Exercise.Choice -> {
                    exercise.options.forEachIndexed { i, opt ->
                        val sel = answer == i
                        val borderColor = when {
                            checked && i == exercise.answer -> GREEN
                            checked && sel -> RED
                            sel -> E_PRIMARY
                            else -> E_OUTLINE
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                                .tappable(enabled = !checked) { answer = i },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(2.dp, borderColor),
                            color = if (sel) E_PRIMARY_CONTAINER_SOFT else Color.White
                        ) {
                            Text(opt, modifier = Modifier.padding(16.dp),
                                fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = E_INK)
                        }
                    }
                }

                is Exercise.Fill -> {
                    @Suppress("UNCHECKED_CAST")
                    val filled = (answer as? List<String>) ?: List(exercise.parts.size - 1) { "" }
                    val blanks = exercise.parts.size - 1
                    val shown = buildString {
                        exercise.parts.forEachIndexed { i, p ->
                            append(p)
                            if (i < blanks) append(if (filled[i].isEmpty()) "[ ____ ]" else "[ ${filled[i]} ]")
                        }
                    }
                    CodeBlock(shown)
                    Spacer(Modifier.height(12.dp))
                    Text("Neeche se chip chuno. Khaali slot mein jayega. Slot par tap karke hatao.",
                        color = MUTED, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bank.forEach { w ->
                            Chip(text = w, color = E_SECONDARY, enabled = !checked) {
                                val idx = filled.indexOf("")
                                if (idx >= 0) answer = filled.toMutableList().also { it[idx] = w }.toList()
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filled.forEachIndexed { i, v ->
                            if (v.isNotEmpty()) {
                                Chip(text = "✕ $v", color = E_PRIMARY, enabled = !checked) {
                                    answer = filled.toMutableList().also { it[i] = "" }.toList()
                                }
                            }
                        }
                    }
                }

                is Exercise.Order -> {
                    val chosen = (answer as? List<Int>) ?: emptyList()
                    Text("Tumhara code (tap karke hatao):", color = MUTED, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    if (chosen.isEmpty()) {
                        CodeBlock("(abhi kuch nahi chuna)")
                    }
                    chosen.forEach { li ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .tappable(enabled = !checked) { answer = chosen - li },
                            shape = RoundedCornerShape(12.dp),
                            color = E_CODE_SURFACE,
                            border = BorderStroke(1.dp, E_PRIMARY.copy(alpha = 0.4f))
                        ) {
                            Text(exercise.lines[li], modifier = Modifier.padding(12.dp),
                                fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = E_CODE_TEXT)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Lines (tap karke chuno):", color = MUTED, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    order.filter { !chosen.contains(it) }.forEach { li ->
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp)).background(Color.White)
                                .border(1.dp, E_OUTLINE, RoundedCornerShape(16.dp))
                                .tappable(enabled = !checked) { answer = chosen + li }
                                .padding(12.dp)
                        ) {
                            Text(exercise.lines[li], fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = INK)
                        }
                    }
                }

                is Exercise.Type -> {
                    Text("Example ab nahi dikhega. Khud se likho.", color = MUTED, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = answer as String,
                        onValueChange = { answer = it },
                        readOnly = checked,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp),
                        placeholder = { Text("Yahan code likho...") }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Bottom panel: check / feedback / next
        val panelColor = when {
            !checked -> E_SURFACE_LOW
            ok -> GREEN_BG
            peeked -> ORANGE_BG
            else -> RED_BG
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = panelColor, shadowElevation = 4.dp) {
            Column(Modifier.padding(16.dp)) {
                if (checked) {
                    val header = when {
                        ok -> "Sahi! +10 XP 🎉"
                        peeked -> "Dekh liya. Kal dobara khud se likhna."
                        else -> "Galat."
                    }
                    val headColor = when {
                        ok -> GREEN
                        peeked -> ORANGE
                        else -> RED
                    }
                    val pop = remember { androidx.compose.animation.core.Animatable(0.6f) }
                    LaunchedEffect(Unit) {
                        pop.animateTo(1.15f, androidx.compose.animation.core.tween(180))
                        pop.animateTo(1f, androidx.compose.animation.core.tween(120))
                    }
                    Text(header, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = headColor,
                        modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
                    if (!ok) {
                        Spacer(Modifier.height(8.dp))
                        Text("Sahi code:", color = MUTED, fontSize = 13.sp)
                        CodeBlock(correctText(exercise))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(exercise.explain, color = INK, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    BounceButton("Aage ▶", E_PRIMARY, Modifier.fillMaxWidth().height(52.dp), onClick = onNext)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (exercise is Exercise.Type) {
                            BounceButton("Dekh lo", E_GOLD, Modifier.height(52.dp)) {
                                checked = true
                                ok = false
                                peeked = true
                                onResult(false, true)
                            }
                        }
                        BounceButton(
                            "Check ✓", E_PRIMARY,
                            Modifier.weight(1f).height(52.dp),
                            enabled = complete(exercise, answer)
                        ) {
                            val r = correct(exercise, answer)
                            checked = true
                            ok = r
                            peeked = false
                            onResult(r, false)
                        }
                    }
                }
            }
        }
    }
}

/** Fill-blank ke chips: dabane par bounce, aur border ka rang alag. */
@Composable
private fun Chip(text: String, color: Color, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color, RoundedCornerShape(12.dp))
            .tappable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = INK)
    }
}

private fun initialAnswer(ex: Exercise): Any? = when (ex) {
    is Exercise.Choice -> -1
    is Exercise.Fill -> List(ex.parts.size - 1) { "" }
    is Exercise.Order -> emptyList<Int>()
    is Exercise.Type -> ""
}

private fun complete(ex: Exercise, a: Any?): Boolean = when (ex) {
    is Exercise.Choice -> ((a as? Int) ?: -1) >= 0
    is Exercise.Fill -> (a as? List<*>)?.let { l -> l.size == ex.parts.size - 1 && l.all { it is String && it.isNotEmpty() } } == true
    is Exercise.Order -> (a as? List<*>)?.size == ex.lines.size
    is Exercise.Type -> (a as? String)?.isNotBlank() == true
}

private fun correct(ex: Exercise, a: Any?): Boolean = when (ex) {
    is Exercise.Choice -> a == ex.answer
    is Exercise.Fill -> a == ex.answers
    is Exercise.Order -> a == ex.lines.indices.toList()
    is Exercise.Type -> {
        val typed = squash(a as String)
        (ex.accepted + ex.expected).any { squash(it) == typed }
    }
}

/** Spaces, tabs, newlines hata kar compare: formatting ki wajah se galat na ho. */
private fun squash(s: String): String = s.filterNot { it.isWhitespace() }

private fun correctText(ex: Exercise): String = when (ex) {
    is Exercise.Choice -> ex.options[ex.answer]
    is Exercise.Fill -> buildString {
        ex.parts.forEachIndexed { i, p ->
            append(p)
            if (i < ex.answers.size) append(ex.answers[i])
        }
    }
    is Exercise.Order -> ex.lines.joinToString("\n")
    is Exercise.Type -> ex.expected
}

// Design ke exact rang (light, Stitch design se) — exercise screen ke liye
private val E_PRIMARY = Color(0xFF932C17)
private val E_PRIMARY_CONTAINER_SOFT = Color(0xFFFFE2DC)
private val E_SECONDARY = Color(0xFF006A63)
private val E_INK = Color(0xFF241916)
private val E_OUTLINE = Color(0xFFDFC0B9)
private val E_SURFACE_LOW = Color(0xFFFFF0EE)
private val E_SURFACE_HIGH = Color(0xFFFCE9E5)
private val E_CODE_SURFACE = Color(0xFF1E1B18)
private val E_CODE_TEXT = Color(0xFFF4EDE6)
private val E_GOLD = Color(0xFFB45309)
private val E_ERROR_CONTAINER = Color(0xFFFFDAD6)
private val E_ON_ERROR_CONTAINER = Color(0xFF93000A)
