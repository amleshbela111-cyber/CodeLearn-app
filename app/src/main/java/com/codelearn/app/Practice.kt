package com.codelearn.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Design ke exact rang (light theme, Stitch design se)
private val P_SURFACE = Color(0xFFFFF8F6)
private val P_SURFACE_LOW = Color(0xFFFFF0EE)
private val P_OUTLINE = Color(0xFFDFC0B9)
private val P_PRIMARY = Color(0xFF932C17)
private val P_PRIMARY_LIP = Color(0xFF640D00)
private val P_SECONDARY = Color(0xFF006A63)
private val P_SECONDARY_LIP = Color(0xFF003733)
private val P_INK = Color(0xFF241916)
private val P_MUTED_INK = Color(0xFF58423D)
private val P_CODE = Color(0xFF1E1B18)
private val P_CODE_TEXT = Color(0xFFF4EDE6)
private val P_CODE_MUTED = Color(0xFFA89F96)
private val P_GOLD = Color(0xFFB45309)
private val P_ERROR = Color(0xFFBA1A1A)

private data class Preset(val name: String, val code: String, val output: String)

private val PRESETS = listOf(
    Preset("Hello World", "naam = \"Ravi\"\nprint(\"Namaste, \" + naam)", "> Namaste, Ravi"),
    Preset("For Loop", "for i in range(3):\n    print(i)", "> 0\n> 1\n> 2"),
    Preset("If / Else", "age = 18\nif age >= 18:\n    print(\"Adult\")\nelse:\n    print(\"Minor\")", "> Adult")
)

private fun runCode(c: String): String = when {
    c.contains("range(3)") -> "> 0\n> 1\n> 2"
    c.contains("Adult") -> "> Adult"
    c.contains("Namaste") -> "> Namaste, Ravi"
    else -> "> Executed successfully (0 errors)"
}

@Composable
fun PracticeScreen(modifier: Modifier = Modifier) {
    var idx by remember { mutableStateOf(0) }
    var code by remember(idx) { mutableStateOf(PRESETS[idx].code) }
    var output by remember(idx) { mutableStateOf(PRESETS[idx].output) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(P_SURFACE)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Practice Studio", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = P_INK)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PRESETS.forEachIndexed { i, p ->
                val sel = i == idx
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (sel) P_PRIMARY else P_SURFACE_LOW)
                        .border(1.dp, if (sel) P_PRIMARY else P_OUTLINE, RoundedCornerShape(50))
                        .clickable { idx = i }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(p.name, color = if (sel) Color.White else P_MUTED_INK, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, P_OUTLINE, RoundedCornerShape(20.dp))
                .background(P_CODE)
                .padding(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(P_PRIMARY))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(P_GOLD))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(P_SECONDARY))
                    Spacer(Modifier.width(8.dp))
                    Text("sandbox.py", color = P_CODE_MUTED, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                }
                Text(
                    "Reset",
                    color = P_CODE_MUTED, fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        code = PRESETS[idx].code
                        output = PRESETS[idx].output
                    }
                )
            }
            BasicTextField(
                value = code,
                onValueChange = { code = it },
                textStyle = TextStyle(color = P_CODE_TEXT, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                cursorBrush = SolidColor(P_CODE_TEXT),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        Button(
            onClick = { output = runCode(code) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = P_SECONDARY, contentColor = Color.White)
        ) {
            Text("▶  Run Code", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(P_SURFACE_LOW)
                .border(1.dp, P_OUTLINE, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TERMINAL OUTPUT", color = P_SECONDARY, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("0.02s", color = P_MUTED_INK, fontSize = 12.sp)
            }
            Text(output, color = P_INK, fontFamily = FontFamily.Monospace, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

// Neeche ka nav: Learn, Practice, Ranks, Profile
@Composable
fun CodeBottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val labels = listOf("Learn", "Practice", "Ranks", "Profile")
    val icons = listOf("🛤", "💻", "🏆", "👤")
    NavigationBar(containerColor = Color.White) {
        labels.forEachIndexed { i, label ->
            NavigationBarItem(
                selected = i == selected,
                onClick = { onSelect(i) },
                icon = { Text(icons[i]) },
                label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = P_PRIMARY,
                    selectedTextColor = P_PRIMARY,
                    indicatorColor = P_SURFACE_HIGH,
                    unselectedIconColor = P_MUTED_INK,
                    unselectedTextColor = P_MUTED_INK
                )
            )
        }
    }
}

@Composable
fun RanksScreen(xp: Int, streak: Int, modifier: Modifier = Modifier) {
    val ranks = listOf("Beginner" to 0, "Coder" to 500, "Builder" to 1500, "Engineer" to 3000, "Architect" to 6000)
    val current = ranks.lastOrNull { xp >= it.second }?.first ?: "Beginner"
    Column(
        modifier.fillMaxSize().background(P_SURFACE).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ranks", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = P_INK)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(P_SURFACE_LOW).border(1.dp, P_OUTLINE, RoundedCornerShape(20.dp)).padding(18.dp)
        ) {
            Text("Aapka rank", color = P_MUTED_INK, fontSize = 13.sp)
            Text(current, color = P_PRIMARY, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP · $streak din ki streak", color = P_MUTED_INK, fontSize = 13.sp)
        }
        ranks.forEach { (name, need) ->
            val done = xp >= need
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(if (done) P_SURFACE_HIGH else Color.White)
                    .border(1.dp, P_OUTLINE, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(name, color = P_INK, fontWeight = FontWeight.SemiBold)
                Text(if (done) "✓ Mila" else "$need XP", color = if (done) P_SECONDARY else P_MUTED_INK, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ProfileScreen(xp: Int, streak: Int, lessonsDone: Int, store: Store, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(P_SURFACE).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profile", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = P_INK)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(P_SURFACE_LOW).border(1.dp, P_OUTLINE, RoundedCornerShape(20.dp)).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(P_PRIMARY),
                contentAlignment = Alignment.Center
            ) { Text("👤", fontSize = 32.sp) }
            Spacer(Modifier.height(10.dp))
            Text(store.userName, color = P_INK, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("CodeLearn learner", color = P_MUTED_INK, fontSize = 13.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("$xp" to "XP", "$streak" to "Streak", "$lessonsDone" to "Lessons").forEach { (v, l) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.White)
                        .border(1.dp, P_OUTLINE, RoundedCornerShape(16.dp)).padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(v, color = P_PRIMARY, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(l, color = P_MUTED_INK, fontSize = 12.sp)
                }
            }
        }
        ProfileSettings(store)
    }
}
