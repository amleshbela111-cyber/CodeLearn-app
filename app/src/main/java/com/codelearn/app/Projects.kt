package com.codelearn.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Checkpoint(val title: String, val task: String, val code: String, val explain: String)
data class Project(val id: String, val name: String, val emoji: String, val blurb: String, val steps: List<Checkpoint>)

private const val RPS_WIN = "(me == \"pathar\" and computer == \"kainchi\") or (me == \"kagaz\" and computer == \"pathar\") or (me == \"kainchi\" and computer == \"kagaz\")"

val PROJECTS = listOf(
    Project("quiz", "Quiz Game", "🧠", "Sawal puchho aur score banao", listOf(
        Checkpoint("Sawal ki list", "Pehle sawalon ki list banao aur pehla sawal dikhao.",
            "questions = [\"2 + 3 kitna hai?\", \"Python ka extension?\"]\nprint(questions[0])",
            "List mein kai values rakh sakte hain. Index 0 se shuru hota hai."),
        Checkpoint("Jawab check karo", "User se jawab lo aur sahi ya galat batao.",
            "questions = [\"2 + 3 kitna hai?\", \"Python ka extension?\"]\nanswers = [\"5\", \"py\"]\nuser = input(questions[0] + \" \")\nif user == answers[0]:\n    print(\"Sahi!\")\nelse:\n    print(\"Galat, sahi jawab:\", answers[0])",
            "input() jawab leta hai. == se dono ko compare karte hain."),
        Checkpoint("Sab sawal", "Loop chalao taki sab sawal puchhe jayen.",
            "questions = [\"2 + 3 kitna hai?\", \"Python ka extension?\"]\nanswers = [\"5\", \"py\"]\nfor i in range(len(questions)):\n    user = input(questions[i] + \" \")\n    if user == answers[i]:\n        print(\"Sahi!\")\n    else:\n        print(\"Galat, sahi jawab:\", answers[i])",
            "for loop range(len(list)) se har index par chalta hai."),
        Checkpoint("Score", "Sahi jawab par score badhao.",
            "questions = [\"2 + 3 kitna hai?\", \"Python ka extension?\"]\nanswers = [\"5\", \"py\"]\nscore = 0\nfor i in range(len(questions)):\n    user = input(questions[i] + \" \")\n    if user == answers[i]:\n        score += 1\n        print(\"Sahi!\")\n    else:\n        print(\"Galat, sahi jawab:\", answers[i])",
            "score += 1 ka matlab score = score + 1."),
        Checkpoint("Final result", "Aakhir mein total score dikhao.",
            "questions = [\"2 + 3 kitna hai?\", \"Python ka extension?\"]\nanswers = [\"5\", \"py\"]\nscore = 0\nfor i in range(len(questions)):\n    user = input(questions[i] + \" \")\n    if user == answers[i]:\n        score += 1\n        print(\"Sahi!\")\n    else:\n        print(\"Galat, sahi jawab:\", answers[i])\nprint(\"Score:\", score, \"/\", len(questions))",
            "len(list) total sawal batata hai. Ab Quiz Game poora hua!")
    )),
    Project("todo", "To-Do List", "✅", "Tasks jodo, dekho aur hatao", listOf(
        Checkpoint("Khali list", "Tasks ki khali list banao.",
            "tasks = []\nprint(\"Abhi koi task nahi:\", tasks)",
            "[] ek khali list hai."),
        Checkpoint("Task jodo", "User se task lo aur list mein jodo.",
            "tasks = []\nnaya = input(\"Task likho: \")\ntasks.append(naya)\nprint(\"Added:\", naya)",
            "append() list ke end mein naya item jodta hai."),
        Checkpoint("List dikhao", "Tasks ko number ke saath dikhao.",
            "tasks = [\"Chai banao\", \"Code likho\"]\nfor i, t in enumerate(tasks, 1):\n    print(i, t)",
            "enumerate(list, 1) number aur item dono deta hai."),
        Checkpoint("Task hatao", "Number se task hatao.",
            "tasks = [\"Chai banao\", \"Code likho\"]\nnum = int(input(\"Kaun sa task hatana hai (number): \"))\ndel tasks[num - 1]\nprint(tasks)",
            "del list[index] item hata deta hai. Index 0 se shuru hota hai, isliye num - 1."),
        Checkpoint("Menu", "Menu banao: jodo, dikhao, hatao, band karo.",
            "tasks = []\nwhile True:\n    print(\"1. Add  2. Dikhao  3. Hatao  4. Band\")\n    choice = input(\"Chuno: \")\n    if choice == \"1\":\n        tasks.append(input(\"Task: \"))\n    elif choice == \"2\":\n        for i, t in enumerate(tasks, 1):\n            print(i, t)\n    elif choice == \"3\":\n        num = int(input(\"Number: \"))\n        del tasks[num - 1]\n    elif choice == \"4\":\n        break",
            "while True tab tak chalta hai jab tak break na ho. Ab To-Do App poora hai!")
    )),
    Project("guess", "Number Guess", "🎯", "Computer ka number dhundo", listOf(
        Checkpoint("Secret number", "Computer ek random number chune.",
            "import random\nsecret = random.randint(1, 10)\nprint(\"Secret number ban gaya\")",
            "random.randint(1, 10) 1 se 10 ke beech number deta hai."),
        Checkpoint("Ek guess", "User ek guess de aur check karo.",
            "import random\nsecret = random.randint(1, 10)\nguess = int(input(\"1 se 10 ke beech guess karo: \"))\nif guess == secret:\n    print(\"Sahi!\")\nelse:\n    print(\"Galat\")",
            "int() text ko number mein badalta hai."),
        Checkpoint("Hint do", "Bada ya chhota batao.",
            "import random\nsecret = random.randint(1, 10)\nguess = int(input(\"Guess: \"))\nif guess < secret:\n    print(\"Bada karo\")\nelif guess > secret:\n    print(\"Chhota karo\")\nelse:\n    print(\"Sahi!\")",
            "elif ek aur condition check karta hai."),
        Checkpoint("Jab tak sahi na ho", "Sahi guess tak loop chalao.",
            "import random\nsecret = random.randint(1, 10)\nguess = 0\nwhile guess != secret:\n    guess = int(input(\"Guess: \"))\n    if guess < secret:\n        print(\"Bada karo\")\n    elif guess > secret:\n        print(\"Chhota karo\")\nprint(\"Jeet gaye!\")",
            "while tab tak chalta hai jab condition sach ho."),
        Checkpoint("Koshishein aur phir se khelo", "Koshish ginne aur dobara khelne ka option do.",
            "import random\nwhile True:\n    secret = random.randint(1, 10)\n    tries = 0\n    guess = 0\n    while guess != secret:\n        guess = int(input(\"Guess: \"))\n        tries += 1\n        if guess < secret:\n            print(\"Bada karo\")\n        elif guess > secret:\n            print(\"Chhota karo\")\n    print(\"Jeet gaye in\", tries, \"tries\")\n    if input(\"Phir khelna? (y/n): \") != \"y\":\n        break",
            "Bahar wala while game ko dobara shuru karta hai. Game poora hai!")
    )),
    Project("rps", "Pathar Kagaz Kainchi", "✊", "Computer se khelo", listOf(
        Checkpoint("Choices", "Teen choices ki list banao.",
            "choices = [\"pathar\", \"kagaz\", \"kainchi\"]\nprint(choices)",
            "List mein teen options hain."),
        Checkpoint("Computer ka chunav", "Computer random choice kare.",
            "import random\nchoices = [\"pathar\", \"kagaz\", \"kainchi\"]\ncomputer = random.choice(choices)\nprint(\"Computer ne chuna:\", computer)",
            "random.choice(list) list se ek item chunta hai."),
        Checkpoint("Winner", "Batao kaun jeeta.",
            "import random\nchoices = [\"pathar\", \"kagaz\", \"kainchi\"]\nme = input(\"pathar, kagaz ya kainchi: \")\ncomputer = random.choice(choices)\nprint(\"Computer:\", computer)\nif me == computer:\n    print(\"Barabar\")\nelif " + RPS_WIN + ":\n    print(\"Tum jeete\")\nelse:\n    print(\"Computer jeeta\")",
            "Pathar kainchi ko, kagaz pathar ko, aur kainchi kagaz ko harata hai."),
        Checkpoint("Score ke saath 3 round", "Teen round khelo aur score rakho.",
            "import random\nchoices = [\"pathar\", \"kagaz\", \"kainchi\"]\nme_score = 0\nfor round_no in range(3):\n    me = input(\"pathar, kagaz ya kainchi: \")\n    computer = random.choice(choices)\n    print(\"Computer:\", computer)\n    if me == computer:\n        print(\"Barabar\")\n    elif " + RPS_WIN + ":\n        me_score += 1\n        print(\"Tum jeete\")\n    else:\n        print(\"Computer jeeta\")\nprint(\"Tumhara score:\", me_score)",
            "range(3) teen baar chalta hai."),
        Checkpoint("Final winner", "Aakhir mein batao ki tum jeete ya computer.",
            "import random\nchoices = [\"pathar\", \"kagaz\", \"kainchi\"]\nme_score = 0\nfor round_no in range(3):\n    me = input(\"pathar, kagaz ya kainchi: \")\n    computer = random.choice(choices)\n    print(\"Computer:\", computer)\n    if me == computer:\n        print(\"Barabar\")\n    elif " + RPS_WIN + ":\n        me_score += 1\n        print(\"Tum jeete\")\n    else:\n        print(\"Computer jeeta\")\nprint(\"Tumhara score:\", me_score)\nif me_score >= 2:\n    print(\"Tum jeet gaye!\")\nelse:\n    print(\"Computer jeet gaya!\")",
            "Jisne 3 mein se 2 round jeete, wahi jeeta. Game poora hai!")
    ))
)

@Composable
fun PracticeArea(store: Store, speaker: Speaker) {
    var sub by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = sub == 0, onClick = { sub = 0 }, label = { Text("Editor") })
            FilterChip(selected = sub == 1, onClick = { sub = 1 }, label = { Text("Projects 🧩") })
        }
        Box(Modifier.weight(1f)) {
            if (sub == 0) PracticeScreen() else ProjectsScreen(store, speaker)
        }
    }
}

@Composable
fun ProjectsScreen(store: Store, speaker: Speaker) {
    var openId by remember { mutableStateOf<String?>(null) }
    var version by remember { mutableStateOf(0) }
    val project = PROJECTS.firstOrNull { it.id == openId }
    if (project == null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Projects", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Chhote checkpoints mein bada project banao", fontSize = 14.sp)
            PROJECTS.forEach { p ->
                val done = p.steps.indices.count { store.projDone(p.id + ":" + it) }
                Surface(onClick = { openId = p.id }, shape = RoundedCornerShape(20.dp), color = Color.White,
                    modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(p.emoji, fontSize = 32.sp)
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(p.blurb, fontSize = 13.sp)
                        }
                        Text("$done/${p.steps.size}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        ProjectDetail(project, store, speaker, version, onBack = { openId = null }, onChange = { version++ })
    }
}

@Composable
fun ProjectDetail(project: Project, store: Store, speaker: Speaker, version: Int,
                  onBack: () -> Unit, onChange: () -> Unit) {
    var reveal by remember(project.id, version) { mutableStateOf(setOf<Int>()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("← Wapas") }
        Text(project.emoji + " " + project.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        project.steps.forEachIndexed { i, step ->
            val done = store.projDone(project.id + ":" + i)
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Step " + (i + 1) + ": " + step.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(step.task, fontSize = 15.sp)
                    if (i in reveal) {
                        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF1E1B18), modifier = Modifier.fillMaxWidth()) {
                            Text(step.code, color = Color(0xFFF5F0EE), fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp))
                        }
                        Text(step.explain, fontSize = 14.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { speaker.speakNow(step.title + ". " + step.task) }) { Text("🔊 Suno") }
                        OutlinedButton(onClick = {
                            reveal = reveal + i
                            speaker.speakNow(step.code + ". " + step.explain)
                        }) { Text("Dekh lo") }
                        Button(onClick = { store.markProj(project.id + ":" + i); onChange() }) {
                            Text(if (done) "✓ Complete" else "Complete")
                        }
                    }
                }
            }
        }
    }
}
