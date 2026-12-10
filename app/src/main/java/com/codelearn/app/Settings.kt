package com.codelearn.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Profile ki settings: theme badlna aur naam edit karna. */
@Composable
fun ProfileSettings(store: Store, modifier: Modifier = Modifier) {
    var theme by remember { mutableStateOf(store.theme) }
    var name by remember { mutableStateOf(store.userName) }
    Column(modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Theme", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            THEMES.forEach { (id, label) ->
                FilterChip(
                    selected = theme == id,
                    onClick = { theme = id; store.theme = id; applyTheme(id) },
                    label = { Text(label) }
                )
            }
        }
        Text("Naam", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(20) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { store.userName = name.ifBlank { "Coder" }; name = store.userName },
            modifier = Modifier.align(Alignment.End)
        ) { Text("Save") }
    }
}
