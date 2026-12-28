package dev.interviewcoach.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.R

@Composable
fun WelcomeScreen(name: String?) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0B1930), Color(0xFF123B70)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(painterResource(R.drawable.coach_logo), "Interview Coach logo",
                Modifier.size(112.dp).clip(RoundedCornerShape(28.dp)))
            Text("Interview Coach", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(name?.takeIf { it.isNotBlank() }?.let { "Welcome, $it" } ?: "Welcome back",
                color = Color(0xFFCFDFF4), fontSize = 17.sp)
        }
    }
}
