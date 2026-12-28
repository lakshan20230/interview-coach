package dev.interviewcoach.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.interviewcoach.app.core.CareerCatalog
import dev.interviewcoach.app.core.PreparationCatalog
import dev.interviewcoach.app.core.PreparationDomain

private data class CareerChoice(val domain: PreparationDomain, val role: String)

@Composable
fun CareerPicker(domain: PreparationDomain, role: String, onSelect: (PreparationDomain, String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("custom_careers", 0) }
    var custom by remember { mutableStateOf(prefs.getStringSet("roles", emptySet()).orEmpty().toSet()) }
    var open by remember { mutableStateOf(false) }
    var add by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val choices = remember(custom) {
        PreparationCatalog.domains.flatMap { item ->
            val extra = custom.mapNotNull { entry ->
                if (entry.substringBefore("|") == item.name) entry.substringAfter("|") else null
            }
            (item.roles + extra).distinct().map { CareerChoice(item, it) }
        }.sortedWith(compareBy({ it.domain.name }, { it.role }))
    }
    val filtered = choices.filter { choice ->
        CareerCatalog.matches(choice.domain.name, choice.role, query)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Eyebrow("Selected career")
        Text(role, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(domain.name, color = Muted)
        OutlinedButton(onClick = { query = ""; open = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Search domains and roles")
        }
    }
    if (open) Dialog(onDismissRequest = { open = false }) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = White) {
            Column(Modifier.fillMaxWidth().height(540.dp).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Find your role", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = query, onValueChange = { query = it.take(70) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Search domain or role") })
                Text("${filtered.size} roles", color = Muted, fontSize = 13.sp)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filtered, key = { "${it.domain.name}|${it.role}" }) { item ->
                        Column(Modifier.fillMaxWidth().clickable {
                            onSelect(item.domain, item.role); open = false
                        }.padding(vertical = 10.dp, horizontal = 6.dp)) {
                            Text(item.role, color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(item.domain.name, color = Muted, fontSize = 13.sp)
                        }
                        HorizontalDivider(color = Line)
                    }
                    if (filtered.isEmpty()) item { Text("No matching roles.", color = Muted) }
                }
                Row {
                    TextButton(onClick = { open = false }) { Text("Close") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { open = false; add = true }) { Text("Add custom role") }
                }
            }
        }
    }
    if (add) {
        var customName by remember { mutableStateOf(query.trim()) }
        var customDomain by remember { mutableStateOf(domain) }
        AlertDialog(onDismissRequest = { add = false }, title = { Text("Add a role") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(customName, { customName = it.replace("|", "").take(70) },
                        label = { Text("Role name") }, singleLine = true)
                    SelectionMenu("Closest domain", customDomain.name, PreparationCatalog.domains.map { it.name }) { name ->
                        customDomain = PreparationCatalog.domains.first { it.name == name }
                    }
                    Text("Choose Other Careers if no domain fits.", color = Muted, fontSize = 13.sp)
                }
            },
            confirmButton = { TextButton(enabled = customName.isNotBlank(), onClick = {
                val name = customName.trim()
                custom = custom + "${customDomain.name}|$name"
                prefs.edit().putStringSet("roles", custom).apply()
                onSelect(customDomain, name)
                add = false
            }) { Text("Save role") } },
            dismissButton = { TextButton(onClick = { add = false }) { Text("Cancel") } })
    }
}
