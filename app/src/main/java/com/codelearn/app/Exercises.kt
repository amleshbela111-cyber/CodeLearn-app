package com.codelearn.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Ek exercise dikhata hai. Parent key(index) se wrap karta hai, taaki har exercise ka
 * state alag rahe. onResult Check/Dekh lo par call hota hai; onNext "Aage" par.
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
    onNext: () -> Unit
) {
    var answer by remember { mutableStateOf<Any?>(initialAnswer(exercise)) }
    var checked by remember { mutableStateOf(false) }
    var ok by remember { mutableStateOf(false) }
    var peeked by remember { mutableStateOf(false) }
    val bank = remember {
        if (exercise is Exercise.Fill) (exercise.answers + exercise.distractors).shuffled() else emptyList()
    }
    val order = remember {
        if (exercise is Exercise.Order) exercise.lines.indices.shuffled() else emptyList()
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onClose) { Text("✕", fontSize = 18.sp) }
            LinearProgressIndicator(
                progress = index.toFloat() / total.toFloat(),
                modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = GREEN,
                trackColor = GRAY
            )
            Spacer(Modifier.width(12.dp))
            Text("❤️ $hearts", color = RED, fontWeight = FontWeight.Bold)
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Text(exercise.prompt, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = INK)
            Spacer(Modifier.height(16.dp))

            when (exercise) {
                is Exercise.Choice -> {
                    exercise.options.forEachIndexed { i, opt ->
                        val sel = answer == i
                        val border = when {
                            checked && i == exercise.answer -> GREEN
                            checked && sel -> RED
                            sel -> BLUE
                            else -> GRAY
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                                .clickable(enabled = !checked) { answer = i },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, border),
                            color = Color.White
                        ) {
                            Text(opt, modifier = Modifier.padding(14.dp),
                                fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = INK)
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
                            OutlinedButton(
                                enabled = !checked,
                                onClick = {
                                    val idx = filled.indexOf("")
                                    if (idx >= 0) answer = filled.toMutableList().also { it[idx] = w }.toList()
                                }
                            ) { Text(w, fontFamily = FontFamily.Monospace) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        filled.forEachIndexed { i, v ->
                            if (v.isNotEmpty()) {
                                TextButton(
                                    enabled = !checked,
                                    onClick = { answer = filled.toMutableList().also { it[i] = "" }.toList() }
                                ) { Text("✕ $v", fontFamily = FontFamily.Monospace) }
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
                                .clickable(enabled = !checked) { answer = chosen - li },
                            shape = RoundedCornerShape(10.dp),
                            color = CODE_BG
                        ) {
                            Text(exercise.lines[li], modifier = Modifier.padding(12.dp),
                                fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = INK)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Lines (tap karke chuno):", color = MUTED, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    order.filter { !chosen.contains(it) }.forEach { li ->
                        OutlinedButton(
                            enabled = !checked,
                            onClick = { answer = chosen + li },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Text(exercise.lines[li], fontFamily = FontFamily.Monospace, fontSize = 15.sp)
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
            !checked -> Color.White
            ok -> GREEN_BG
            peeked -> ORANGE_BG
            else -> RED_BG
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = panelColor, shadowElevation = 4.dp) {
            Column(Modifier.padding(16.dp)) {
                if (checked) {
                    val header = when {
                        ok -> "Sahi! +10 XP"
                        peeked -> "Dekh liya. Kal dobara khud se likhna."
                        else -> "Galat."
                    }
                    val headColor = when {
                        ok -> GREEN
                        peeked -> ORANGE
                        else -> RED
                    }
                    Text(header, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = headColor)
                    if (!ok) {
                        Spacer(Modifier.height(8.dp))
                        Text("Sahi code:", color = MUTED, fontSize = 13.sp)
                        CodeBlock(correctText(exercise))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(exercise.explain, color = INK, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = GREEN),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Aage", fontWeight = FontWeight.Bold) }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (exercise is Exercise.Type) {
                            OutlinedButton(onClick = {
                                checked = true
                                ok = false
                                peeked = true
                                onResult(false, true)
                            }) { Text("Dekh lo") }
                        }
                        Button(
                            enabled = complete(exercise, answer),
                            colors = ButtonDefaults.buttonColors(containerColor = GREEN),
                            modifier = Modifier.weight(1f).height(50.dp),
                            onClick = {
                                val r = correct(exercise, answer)
                                checked = true
                                ok = r
                                peeked = false
                                onResult(r, false)
                            }
                        ) { Text("Check", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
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
