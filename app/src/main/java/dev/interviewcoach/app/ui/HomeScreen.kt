package dev.interviewcoach.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.R
import dev.interviewcoach.app.core.PracticeRecord

@Composable
fun HomeScreen(
    records: List<PracticeRecord>, mockCount: Int, onPractice: () -> Unit,
    onHistory: () -> Unit, onRoadmap: () -> Unit, onMock: () -> Unit, onJd: () -> Unit,
    onLive: () -> Unit
) {
    val average = if (records.isEmpty()) null else records.map { it.score }.average().toInt()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.coach_logo), "Interview Coach logo",
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)))
            Column {
                Text("Interview Coach", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Your practice space", color = Muted, fontSize = 14.sp)
            }
        }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(
            Brush.linearGradient(listOf(Color(0xFF0B1930), Color(0xFF123B70), Color(0xFF1769E0))))) {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width * .96f, size.height * .12f)
                for (i in 1..4) {
                    drawCircle(Color(0xFF91DFFF).copy(alpha = .13f), size.width * .075f * i,
                        center, style = Stroke(width = 2.dp.toPx()))
                }
            }
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow("Practice studio", Mint)
                Text("Find your interview voice.", color = Color.White, fontSize = 32.sp,
                    lineHeight = 37.sp, fontWeight = FontWeight.Bold)
                Text("Practice a question, get clear feedback and build confidence.",
                    color = Color(0xFFE7F0FC), fontSize = 16.sp, lineHeight = 23.sp)
                Button(onClick = onRoadmap, modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Forest)) {
                    Text("Explore preparation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                TextButton(onClick = onPractice) { Text("Quick practice →", color = Color.White) }
            }
        }
        CoachCard {
            Eyebrow("Live AI interview")
            Text("Five-minute interviewer", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Hear questions and answer by voice or text. Turn on AI for personalized follow-ups and feedback.", color = Muted, fontSize = 15.sp)
            CoachButton("Set up live interview", onLive)
        }
        CoachCard {
            Eyebrow("Interview studio")
            Text("Run a mock interview", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Answer four questions and receive a session report. $mockCount sessions completed.",
                color = Muted, fontSize = 15.sp)
            CoachButton("Start mock interview", onMock)
        }
        CoachCard {
            Eyebrow("Job description studio")
            Text("Prepare for a specific role", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Upload a PDF, DOCX or text file to create a personalized study plan.", color = Muted, fontSize = 15.sp)
            CoachButton("Analyze job description", onJd)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("Your progress")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Answers", records.size.toString(), Icons.Default.Edit, Lavender, Teal, Modifier.weight(1f))
                StatCard("Avg. score", average?.let { "$it%" } ?: "—", Icons.Default.Star,
                    SkyContainer, SkyBlue, Modifier.weight(1f))
            }
            if (average != null) {
                LinearProgressIndicator(progress = { average / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                    color = Teal, trackColor = Line)
            }
        }
        CoachCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Lavender),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.List, null, tint = Teal)
                }
                Text("Practice history", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Text(if (records.isEmpty()) "Your saved answers will appear here after practice."
                else "Review your recent answers and scores.", color = Muted, fontSize = 15.sp)
            TextButton(onClick = onHistory) { Text("View history") }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: ImageVector, tint: Color, accent: Color, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = White,
        shadowElevation = 3.dp, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(tint),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(value, color = accent, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 14.sp)
        }
    }
}

