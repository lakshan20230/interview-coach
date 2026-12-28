package dev.interviewcoach.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.core.PracticeRecord
import dev.interviewcoach.app.core.MockReport
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(records: List<PracticeRecord>, reports: List<MockReport>, onReport: (MockReport) -> Unit,
    onPractice: () -> Unit, advanced: Boolean) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)) {
        PageTitle("Practice history", "Your saved answers on this device.")
        if (advanced) CoachCard {
            Eyebrow("Progress insights")
            Text("Interview trends", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            if (reports.isEmpty()) Text("Complete an interview to see your trends.", color = Muted)
            else {
                Text("${reports.size} interviews · ${reports.map { it.average }.average().toInt()}/100 average", color = Teal)
                val recent = reports.take(5).map { it.average }
                Text("Recent scores: " + recent.joinToString(" → "), color = Muted)
                if (recent.size > 1) {
                    val change = recent.first() - recent.last()
                    Text("Change across recent sessions: ${if (change > 0) "+" else ""}$change points", color = Muted)
                }
            }
        }
        ReportHistory(reports, onReport)
        if (records.isNotEmpty()) Eyebrow("Practice answers")
        if (records.isEmpty()) {
            CoachCard {
                Text("No answers yet", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Complete a practice question to see your progress here.", color = Muted)
                CoachButton("Start practice", onPractice)
            }
        }
        records.forEach { record ->
            CoachCard {
                Eyebrow(DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(record.createdAt)))
                Text(record.question, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${record.role} · ${record.level} · ${record.score}/100", color = Teal)
                Text(record.answer, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    signedIn: Boolean,
    darkMode: Boolean,
    onTheme: (Boolean) -> Unit,
    onAccount: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageTitle("Settings", "Appearance and account.")
        CoachCard {
            Eyebrow("Appearance")
            Text("Theme", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = !darkMode, onClick = { onTheme(false) }, label = { Text("Light") })
                FilterChip(selected = darkMode, onClick = { onTheme(true) }, label = { Text("Dark") })
            }
        }
        CoachCard {
            Eyebrow("Account")
            if (signedIn) {
                Text("Signed in", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                CoachButton("Sign out", onSignOut)
            } else {
                Text("Not signed in", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                CoachButton("Log in", onAccount)
            }
        }
        CoachCard {
            Text("Interview Coach", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Version $version", color = Muted)
        }
    }
}
