package dev.interviewcoach.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.R

data class CoachPalette(
    val paper: Color, val surface: Color, val ink: Color, val muted: Color,
    val line: Color, val primary: Color, val primaryText: Color, val sky: Color,
    val lavender: Color, val skyContainer: Color
)

private val LightPalette = CoachPalette(
    Color(0xFFF5F7FA), Color.White, Color(0xFF111827), Color(0xFF667085),
    Color(0xFFE4E7EC), Color(0xFF1769E0), Color.White, Color(0xFF087EA4),
    Color(0xFFEAF2FF), Color(0xFFE6F7FC)
)
private val DarkPalette = CoachPalette(
    Color(0xFF0B1220), Color(0xFF141E2D), Color(0xFFF2F4F7), Color(0xFFAFBAC8),
    Color(0xFF273548), Color(0xFF55A2FF), Color(0xFF07182F), Color(0xFF55C7E8),
    Color(0xFF1B304B), Color(0xFF123444)
)
private val LocalCoachPalette = staticCompositionLocalOf { LightPalette }

val Forest = Color(0xFF0B1930)
val Mint = Color(0xFF1685F8)
val Paper: Color @Composable get() = LocalCoachPalette.current.paper
val White: Color @Composable get() = LocalCoachPalette.current.surface
val Ink: Color @Composable get() = LocalCoachPalette.current.ink
val Muted: Color @Composable get() = LocalCoachPalette.current.muted
val Line: Color @Composable get() = LocalCoachPalette.current.line
val Teal: Color @Composable get() = LocalCoachPalette.current.primary
val SkyBlue: Color @Composable get() = LocalCoachPalette.current.sky
val Lavender: Color @Composable get() = LocalCoachPalette.current.lavender
val SkyContainer: Color @Composable get() = LocalCoachPalette.current.skyContainer

@Composable
fun CoachTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) darkColorScheme(
        primary = p.primary, onPrimary = p.primaryText, secondary = p.sky,
        background = p.paper, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        secondaryContainer = p.lavender, onSecondaryContainer = p.ink,
        surfaceVariant = p.lavender, onSurfaceVariant = p.muted
    ) else lightColorScheme(
        primary = p.primary, onPrimary = p.primaryText, secondary = p.sky,
        background = p.paper, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        secondaryContainer = p.lavender, onSecondaryContainer = p.ink,
        surfaceVariant = p.lavender, onSurfaceVariant = p.muted
    )
    CompositionLocalProvider(LocalCoachPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Ink, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
    }
}

@Composable
fun CoachCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = White,
        shadowElevation = 3.dp, border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun CoachButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal,
            contentColor = MaterialTheme.colorScheme.onPrimary)) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Eyebrow(text: String, color: Color = Teal) {
    Text(text.uppercase(), color = color, fontSize = 11.sp, letterSpacing = 1.5.sp,
        fontWeight = FontWeight.Bold)
}

@Composable
fun ScreenBody(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Paper), content = content)
}

@Composable
fun ThemeToggleButton(darkMode: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onToggle,
        modifier = modifier.size(38.dp),
        shape = CircleShape,
        color = White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Line),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            Icon(
                painter = painterResource(if (darkMode) R.drawable.ic_sun else R.drawable.ic_moon),
                contentDescription = if (darkMode) "Switch to light theme" else "Switch to dark theme",
                tint = if (darkMode) Color(0xFFFFC857) else Teal,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
