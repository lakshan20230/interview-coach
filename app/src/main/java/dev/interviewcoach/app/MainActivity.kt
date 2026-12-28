package dev.interviewcoach.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.interviewcoach.app.core.*
import dev.interviewcoach.app.data.FirebaseAuthManager
import dev.interviewcoach.app.data.FirebaseQuestions
import dev.interviewcoach.app.data.MockReports
import dev.interviewcoach.app.data.PracticeHistory
import dev.interviewcoach.app.ui.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {
    private var darkMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appearance = getSharedPreferences("appearance", MODE_PRIVATE)
        darkMode = appearance.getBoolean("dark", false)
        setContent {
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkMode
                    isAppearanceLightNavigationBars = !darkMode
                }
            }
            CoachTheme(darkMode) { InterviewCoachApp() }
        }
    }

    @Composable
    private fun InterviewCoachApp() {
        val history = remember { PracticeHistory(applicationContext) }
        val cloud = remember { FirebaseQuestions(applicationContext) }
        val authManager = remember { FirebaseAuthManager(applicationContext) }
        val currentUser by authManager.authStateFlow.collectAsState(initial = authManager.currentUser)
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        var page by remember { mutableStateOf("account") }
        LaunchedEffect(page) {
            if (page == "welcome") {
                kotlinx.coroutines.delay(1600)
                page = "home"
            }
        }
        var records by remember { mutableStateOf(history.read()) }
        var role by rememberSaveable { mutableStateOf(OfflineQuestions.roles.first()) }
        var practiceDomainName by rememberSaveable {
            mutableStateOf(OfflineQuestions.findDomainForRole(OfflineQuestions.roles.first()).name)
        }
        val practiceDomain = PreparationCatalog.domains.firstOrNull { it.name == practiceDomainName }
            ?: PreparationCatalog.domains.first()
        var level by rememberSaveable { mutableStateOf("Beginner") }
        var type by rememberSaveable { mutableStateOf("Technical") }
        var remotePool by remember { mutableStateOf(emptyList<PracticeQuestion>()) }
        var askedTexts by remember { mutableStateOf(emptySet<String>()) }
        var currentQuestion by remember { mutableStateOf<PracticeQuestion?>(null) }
        var practiceEvaluated by remember { mutableStateOf(emptyList<EvaluatedPracticeAnswer>()) }
        var index by remember { mutableIntStateOf(0) }
        var answer by remember { mutableStateOf("") }
        var review by remember { mutableStateOf<AnswerReview?>(null) }

        val prepPrefs = remember { getSharedPreferences("preparation_progress", MODE_PRIVATE) }
        var studied by remember { mutableStateOf(prepPrefs.getStringSet("studied", emptySet()).orEmpty().toSet()) }
        var domainName by rememberSaveable { mutableStateOf(PreparationCatalog.domains.first().name) }
        val domain = PreparationCatalog.domains.first { it.name == domainName }
        var prepRole by rememberSaveable { mutableStateOf(domain.roles.first()) }
        fun selectDomain(selected: PreparationDomain) {
            domainName = selected.name
            prepRole = selected.roles.first()
        }
        val reportStore = remember { MockReports(applicationContext) }
        var reports by remember { mutableStateOf(reportStore.read()) }
        var mockQuestions by remember { mutableStateOf(emptyList<PracticeQuestion>()) }
        var mockAnswers by remember { mutableStateOf(emptyList<MockAnswer>()) }
        var mockIndex by remember { mutableIntStateOf(0) }
        var mockAnswer by remember { mutableStateOf("") }
        var mockDomainLabel by remember { mutableStateOf("") }
        var mockRoleLabel by remember { mutableStateOf("") }
        var liveAi by remember { mutableStateOf(false) }
        var selectedReport by remember { mutableStateOf<MockReport?>(null) }
        var reportFromHistory by remember { mutableStateOf(false) }

        fun toggleTheme() {
            val next = !darkMode
            darkMode = next
            getSharedPreferences("appearance", MODE_PRIVATE).edit().putBoolean("dark", next).apply()
        }

        fun studyKey(stage: PreparationStage) = "${domain.name}|$prepRole|${stage.name}"
        fun copyReport(report: MockReport) {
            val clipboard = getSystemService(android.content.ClipboardManager::class.java)
            clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("Interview report", report.asText()))
            if (clipboard != null) android.widget.Toast.makeText(this, "Report copied", android.widget.Toast.LENGTH_SHORT).show()
        }

        fun evaluateCurrentAnswer() {
            val q = currentQuestion ?: return
            if (review != null || answer.isBlank()) return
            val trimmed = answer.trim()
            val result = AnswerCoach.review(trimmed, q.text)
            review = result
            practiceEvaluated = practiceEvaluated + EvaluatedPracticeAnswer(q, trimmed, result)
            records = (listOf(
                PracticeRecord(
                    UUID.randomUUID().toString(),
                    role,
                    level,
                    q.text,
                    trimmed,
                    result.score,
                    System.currentTimeMillis()
                )
            ) + records).take(100)
            history.save(records)
        }

        fun loadNextPracticeQuestion() {
            val nextIndex = index + 1
            val nextQ = OfflineQuestions.nextQuestion(
                domain = practiceDomain,
                role = role,
                level = level,
                type = type,
                askedTexts = askedTexts,
                remotePool = remotePool,
                step = nextIndex
            )
            index = nextIndex
            currentQuestion = nextQ
            askedTexts = askedTexts + nextQ.text
            answer = ""
            review = null
        }

        val tabs = listOf(
            Triple("home", "Home", Icons.Default.Home),
            Triple("practice", "Practice", Icons.Default.Edit),
            Triple("history", "History", Icons.Default.List),
            Triple("settings", "Settings", Icons.Default.Settings)
        )
        val showDrawerButton = page != "account" && page != "welcome"

        BackHandler(enabled = drawerState.isOpen || page != "home") {
            when {
                drawerState.isOpen -> scope.launch { drawerState.close() }
                page == "report" && reportFromHistory -> page = "history"
                page == "session" || page == "loading" || page == "practiceSummary" -> page = "practice"
                else -> page = "home"
            }
        }

        LaunchedEffect(page) {
            if (page == "loading") {
                val remote = cloud.load(role, level, type)
                remotePool = remote
                practiceEvaluated = emptyList()
                val first = OfflineQuestions.nextQuestion(
                    domain = practiceDomain,
                    role = role,
                    level = level,
                    type = type,
                    askedTexts = emptySet(),
                    remotePool = remote,
                    step = 0
                )
                currentQuestion = first
                askedTexts = setOf(first.text)
                index = 0
                answer = ""
                review = null
                page = "session"
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = showDrawerButton,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = White,
                    modifier = Modifier.widthIn(max = 290.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                        ) {
                            Image(
                                painterResource(R.drawable.coach_logo),
                                "Interview Coach logo",
                                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Column {
                                Text("Interview Coach", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text("Navigation", color = Muted, fontSize = 13.sp)
                            }
                        }
                        HorizontalDivider(color = Line)
                        Spacer(Modifier.height(4.dp))
                        tabs.forEach { (key, label, icon) ->
                            val selected = page == key ||
                                (key == "practice" && page in listOf("loading", "session", "practiceSummary"))
                            NavigationDrawerItem(
                                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                selected = selected,
                                onClick = {
                                    page = key
                                    scope.launch { drawerState.close() }
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = Lavender,
                                    selectedIconColor = Teal,
                                    selectedTextColor = Ink,
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Ink
                                )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        HorizontalDivider(color = Line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (darkMode) "Dark theme" else "Light theme",
                                color = Muted,
                                fontSize = 14.sp
                            )
                            ThemeToggleButton(darkMode = darkMode, onToggle = { toggleTheme() })
                        }
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = Paper,
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showDrawerButton) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Open menu",
                                    tint = Ink
                                )
                            }
                        } else {
                            Spacer(Modifier.size(48.dp))
                        }
                        ThemeToggleButton(
                            darkMode = darkMode,
                            onToggle = { toggleTheme() },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (page) {
                        "account" -> AccountScreen(authManager) { page = "welcome" }
                        "welcome" -> WelcomeScreen(currentUser?.displayName)
                        "home" -> HomeScreen(
                            records, reports.size, { page = "practice" }, { page = "history" },
                            { page = "roadmap" }, { page = "mockSetup" }, { page = "jd" }, { page = "liveSetup" }
                        )
                        "liveSetup" -> LiveInterviewSetup(
                            domain, prepRole, { selectDomain(it) }, { prepRole = it },
                            { ai -> liveAi = ai; page = "liveSession" }, { page = "home" },
                            aiAvailable = true
                        )
                        "liveSession" -> LiveInterviewSession(domain, prepRole, liveAi, { answers, aiTurns ->
                            val report = MockReport(
                                UUID.randomUUID().toString(), domain.name, prepRole,
                                System.currentTimeMillis(), answers, aiTurns
                            )
                            reports = (listOf(report) + reports).take(30)
                            reportStore.save(reports)
                            selectedReport = report
                            reportFromHistory = false
                            page = "report"
                        }, { page = "liveSetup" })
                        "jd" -> JobDescriptionScreen({ page = "home" }, { result ->
                            mockQuestions = result.mockQuestions()
                            mockDomainLabel = "JD-based interview"
                            mockRoleLabel = result.title
                            mockAnswers = emptyList()
                            mockIndex = 0
                            mockAnswer = ""
                            page = "mockSession"
                        })
                        "mockSetup" -> MockSetup(domain, prepRole, { selectDomain(it) }, { prepRole = it }, {
                            mockQuestions = MockInterview.questions(domain, prepRole)
                            mockDomainLabel = domain.name
                            mockRoleLabel = prepRole
                            mockAnswers = emptyList()
                            mockIndex = 0
                            mockAnswer = ""
                            page = "mockSession"
                        }, { page = "home" })
                        "mockSession" -> mockQuestions.getOrNull(mockIndex)?.let { question ->
                            MockSession(question, mockIndex, mockQuestions.size, mockAnswer, { mockAnswer = it }, {
                                if (mockAnswer.isNotBlank()) {
                                    mockAnswers = mockAnswers + MockAnswer(question.text, mockAnswer.trim(), question.type)
                                    if (mockIndex + 1 < mockQuestions.size) {
                                        mockIndex++
                                        mockAnswer = ""
                                    } else {
                                        val report = MockReport(
                                            UUID.randomUUID().toString(), mockDomainLabel, mockRoleLabel,
                                            System.currentTimeMillis(), mockAnswers
                                        )
                                        reports = (listOf(report) + reports).take(30)
                                        reportStore.save(reports)
                                        selectedReport = report
                                        reportFromHistory = false
                                        page = "report"
                                    }
                                }
                            }, { page = "mockSetup" })
                        }
                        "report" -> selectedReport?.let { report ->
                            MockReportScreen(report, { page = if (reportFromHistory) "history" else "home" }, {
                                try {
                                    val share = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Interview Coach report")
                                        putExtra(android.content.Intent.EXTRA_TEXT, report.asText())
                                    }
                                    startActivity(android.content.Intent.createChooser(share, "Share interview report"))
                                } catch (_: RuntimeException) {
                                    copyReport(report)
                                }
                            }, { copyReport(report) })
                        }
                        "roadmap" -> PreparationScreen(
                            domain = domain, role = prepRole,
                            completed = PreparationStage.entries.filter { studyKey(it) in studied }.toSet(),
                            onDomain = { selectDomain(it) },
                            onRole = { prepRole = it },
                            onComplete = {
                                studied = studied + studyKey(it)
                                prepPrefs.edit().putStringSet("studied", studied).apply()
                            },
                            onPractice = { page = "mockSetup" },
                            onBack = { page = "home" }
                        )
                        "practice" -> PracticeSetup(
                            domain = practiceDomain,
                            role = role,
                            level = level,
                            type = type,
                            onDomainRole = { selectedDomain, selectedRole ->
                                practiceDomainName = selectedDomain.name
                                role = selectedRole
                            },
                            onLevel = { level = it },
                            onType = { type = it },
                            onStart = { page = "loading" }
                        )
                        "loading" -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        "session" -> currentQuestion?.let { question ->
                            PracticeSession(
                                question = question,
                                index = index,
                                answeredCount = practiceEvaluated.size,
                                answer = answer,
                                review = review,
                                onAnswer = { answer = it },
                                onSubmit = { evaluateCurrentAnswer() },
                                onNext = { loadNextPracticeQuestion() },
                                onFinish = {
                                    evaluateCurrentAnswer()
                                    page = "practiceSummary"
                                }
                            )
                        }
                        "practiceSummary" -> PracticeSummaryScreen(
                            role = role,
                            level = level,
                            evaluated = practiceEvaluated,
                            onPracticeMore = { page = "practice" },
                            onHistory = { page = "history" },
                            onHome = { page = "home" }
                        )
                        "history" -> HistoryScreen(records, reports, {
                            selectedReport = it
                            reportFromHistory = true
                            page = "report"
                        }, { page = "practice" }, advanced = true)
                        "settings" -> SettingsScreen(
                            signedIn = currentUser != null,
                            darkMode = darkMode,
                            onTheme = {
                                darkMode = it
                                getSharedPreferences("appearance", MODE_PRIVATE).edit().putBoolean("dark", it).apply()
                            },
                            onAccount = { page = "account" },
                            onSignOut = {
                                authManager.signOut()
                                page = "account"
                            }
                        )
                    }
                }
            }
        }
    }
}
