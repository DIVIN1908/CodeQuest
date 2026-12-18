package com.example.codequest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codequest.domain.model.*
import com.example.codequest.domain.usecase.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// 1. HomeViewModel
class HomeViewModel(
    getTracksUseCase: GetTracksUseCase,
    repository: com.example.codequest.domain.repository.CodeQuestRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = repository.getUserProfile()
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val tracksProgress: StateFlow<List<Pair<LanguageTrack, Int>>> = getTracksUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

// 2. TracksViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class TracksViewModel(
    getTracksUseCase: GetTracksUseCase,
    private val getTopicLessonsUseCase: GetTopicLessonsUseCase
) : ViewModel() {

    private val _selectedTrack = MutableStateFlow(LanguageTrack.PYTHON)
    val selectedTrack: StateFlow<LanguageTrack> = _selectedTrack.asStateFlow()

    val tracks: StateFlow<List<Pair<LanguageTrack, Int>>> = getTracksUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topicsForSelectedTrack: StateFlow<List<Topic>> = _selectedTrack.flatMapLatest { track ->
        getTopicLessonsUseCase.getTopics(track.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTrack(track: LanguageTrack) {
        _selectedTrack.value = track
    }
}

// 3. LessonViewModel
class LessonViewModel(
    private val getTopicLessonsUseCase: GetTopicLessonsUseCase
) : ViewModel() {

    private val _currentLesson = MutableStateFlow<Lesson?>(null)
    val currentLesson: StateFlow<Lesson?> = _currentLesson.asStateFlow()

    fun loadLesson(lessonId: String) {
        viewModelScope.launch {
            _currentLesson.value = getTopicLessonsUseCase.getLesson(lessonId)
        }
    }

    fun completeLesson() {
        val lesson = _currentLesson.value ?: return
        viewModelScope.launch {
            getTopicLessonsUseCase.completeLesson(lesson.id, lesson.topicId)
            _currentLesson.value = lesson.copy(isCompleted = true)
        }
    }
}

// 4. GameViewModel
class GameViewModel(
    private val getGameChallengeUseCase: GetGameChallengeUseCase,
    private val evaluateSubmissionUseCase: EvaluateSubmissionUseCase
) : ViewModel() {

    private val _questions = MutableStateFlow<List<ChallengeQuestion>>(emptyList())
    val questions: StateFlow<List<ChallengeQuestion>> = _questions.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow(-1)
    val selectedOption: StateFlow<Int> = _selectedOption.asStateFlow()

    private val _puzzleUserOrder = MutableStateFlow<List<Int>>(emptyList())
    val puzzleUserOrder: StateFlow<List<Int>> = _puzzleUserOrder.asStateFlow()

    private val _fillBlankInput = MutableStateFlow("")
    val fillBlankInput: StateFlow<String> = _fillBlankInput.asStateFlow()

    private val _isSubmitted = MutableStateFlow(false)
    val isSubmitted: StateFlow<Boolean> = _isSubmitted.asStateFlow()

    private val _isCorrect = MutableStateFlow(false)
    val isCorrect: StateFlow<Boolean> = _isCorrect.asStateFlow()

    private val _earnedXp = MutableStateFlow(0)
    val earnedXp: StateFlow<Int> = _earnedXp.asStateFlow()

    private val _showHint = MutableStateFlow(false)
    val showHint: StateFlow<Boolean> = _showHint.asStateFlow()

    // Concept Battle Timed Challenge
    private val _timeLeftSeconds = MutableStateFlow(30)
    val timeLeftSeconds: StateFlow<Int> = _timeLeftSeconds.asStateFlow()

    private var timerJob: Job? = null
    private var startTimeMs: Long = 0

    fun loadGameMode(modeType: GameModeType, trackId: String? = null) {
        viewModelScope.launch {
            val list = getGameChallengeUseCase(modeType, trackId)
            _questions.value = list
            _currentIndex.value = 0
            resetQuestionState()
            if (modeType == GameModeType.CONCEPT_BATTLE) {
                startConceptTimer()
            }
        }
    }

    private fun resetQuestionState() {
        _selectedOption.value = -1
        _puzzleUserOrder.value = emptyList()
        _fillBlankInput.value = ""
        _isSubmitted.value = false
        _isCorrect.value = false
        _earnedXp.value = 0
        _showHint.value = false
        startTimeMs = System.currentTimeMillis()
    }

    fun selectOption(index: Int) {
        if (!_isSubmitted.value) {
            _selectedOption.value = index
        }
    }

    fun updateFillBlank(input: String) {
        if (!_isSubmitted.value) {
            _fillBlankInput.value = input
        }
    }

    fun setPuzzleOrder(order: List<Int>) {
        if (!_isSubmitted.value) {
            _puzzleUserOrder.value = order
        }
    }

    fun toggleHint() {
        _showHint.value = !_showHint.value
    }

    fun submitAnswer() {
        val current = currentQuestion() ?: return
        val responseTime = System.currentTimeMillis() - startTimeMs

        val correct = when (current.modeType) {
            GameModeType.PREDICT_OUTPUT, GameModeType.DEBUGGING, GameModeType.FIND_BUG, GameModeType.CONCEPT_BATTLE, GameModeType.DAILY_MISSION -> {
                _selectedOption.value == current.correctAnswerIndex
            }
            GameModeType.CODE_PUZZLE -> {
                _puzzleUserOrder.value == current.correctLineOrder
            }
            GameModeType.FILL_MISSING -> {
                val expected = current.missingCodeBlanks.firstOrNull() ?: ""
                _fillBlankInput.value.trim().equals(expected.trim(), ignoreCase = true) ||
                        _selectedOption.value == current.correctAnswerIndex
            }
        }

        _isCorrect.value = correct
        _isSubmitted.value = true
        timerJob?.cancel()

        viewModelScope.launch {
            val xp = evaluateSubmissionUseCase.recordResult(current, correct, responseTime)
            _earnedXp.value = xp
        }
    }

    fun nextQuestion() {
        if (_currentIndex.value < _questions.value.size - 1) {
            _currentIndex.value += 1
            resetQuestionState()
        }
    }

    private fun startConceptTimer() {
        timerJob?.cancel()
        _timeLeftSeconds.value = 30
        timerJob = viewModelScope.launch {
            while (_timeLeftSeconds.value > 0 && !_isSubmitted.value) {
                delay(1000)
                _timeLeftSeconds.value -= 1
            }
            if (!_isSubmitted.value && _timeLeftSeconds.value == 0) {
                submitAnswer()
            }
        }
    }

    fun currentQuestion(): ChallengeQuestion? {
        val list = _questions.value
        val idx = _currentIndex.value
        return if (idx in list.indices) list[idx] else null
    }
}

// 5. PlaygroundViewModel
class PlaygroundViewModel(
    private val executeCodePlaygroundUseCase: ExecuteCodePlaygroundUseCase
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow("python")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _sourceCode = MutableStateFlow("print(\"Hello CodeQuest Sandbox!\")")
    val sourceCode: StateFlow<String> = _sourceCode.asStateFlow()

    private val _stdinInput = MutableStateFlow("")
    val stdinInput: StateFlow<String> = _stdinInput.asStateFlow()

    private val _executionResult = MutableStateFlow<CodeExecutionResult?>(null)
    val executionResult: StateFlow<CodeExecutionResult?> = _executionResult.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    fun selectLanguage(lang: String) {
        _selectedLanguage.value = lang
        _sourceCode.value = sampleCodeFor(lang)
    }

    fun updateCode(newCode: String) {
        _sourceCode.value = newCode
    }

    fun updateStdin(input: String) {
        _stdinInput.value = input
    }

    fun runCode() {
        viewModelScope.launch {
            _isExecuting.value = true
            val result = executeCodePlaygroundUseCase(
                language = _selectedLanguage.value,
                sourceCode = _sourceCode.value,
                stdin = _stdinInput.value
            )
            _executionResult.value = result
            _isExecuting.value = false
        }
    }

    private fun sampleCodeFor(lang: String): String = when (lang.lowercase()) {
        "python" -> "# Python 3\ndef greet(name):\n    return f\"Hello, {name}!\"\n\nprint(greet(\"CodeQuest\"))"
        "kotlin" -> "// Kotlin\nfun main() {\n    val items = listOf(\"Compose\", \"Room\", \"Hilt\")\n    println(\"Learning Kotlin: \\\${items.joinToString()}\")\n}"
        "java" -> "// Java\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Java CodeQuest Playground\");\n    }\n}"
        "c" -> "// C\n#include <stdio.h>\n\nint main() {\n    printf(\"Hello from C!\\n\");\n    return 0;\n}"
        "cpp" -> "// C++\n#include <iostream>\nusing namespace std;\n\nint main() {\n    cout << \"Hello from C++!\" << endl;\n    return 0;\n}"
        "go" -> "// Go\npackage main\nimport \"fmt\"\n\nfunc main() {\n    fmt.Println(\"Hello from Go!\")\n}"
        "js" -> "// JavaScript\nconst quest = \"CodeQuest\";\nconsole.log(`Welcome to \\\${quest} JS Editor`);"
        "sql" -> "-- SQL Query\nSELECT name, xp, level FROM users WHERE level >= 1 ORDER BY xp DESC;"
        else -> "print(\"Hello World\")"
    }
}

// 6. GamificationViewModel
class GamificationViewModel(
    private val repository: com.example.codequest.domain.repository.CodeQuestRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = repository.getUserProfile()
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val achievements: StateFlow<List<Achievement>> = repository.getAchievements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    init {
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            _leaderboard.value = repository.getLeaderboard()
        }
    }
}

// 7. AnalyticsViewModel
class AnalyticsViewModel(
    private val repository: com.example.codequest.domain.repository.CodeQuestRepository
) : ViewModel() {

    private val _analytics = MutableStateFlow<UserAnalytics?>(null)
    val analytics: StateFlow<UserAnalytics?> = _analytics.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            _analytics.value = repository.getUserAnalytics()
        }
    }
}

// 8. AdminContentViewModel
class AdminContentViewModel(
    private val adminContentUseCase: AdminContentUseCase
) : ViewModel() {

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    fun createTopic(trackId: String, title: String, desc: String, orderIndex: Int) {
        viewModelScope.launch {
            adminContentUseCase.saveTopic(
                Topic("top_${System.currentTimeMillis()}", trackId, title, desc, orderIndex, DifficultyLevel.BEGINNER)
            )
            _statusMessage.value = "Topic saved to database successfully!"
        }
    }

    fun createLesson(topicId: String, title: String, exp: String, code: String, realWorld: String, summary: String) {
        viewModelScope.launch {
            adminContentUseCase.saveLesson(
                Lesson("les_${System.currentTimeMillis()}", topicId, title, exp, code, realWorld, summary, 1)
            )
            _statusMessage.value = "Lesson created successfully!"
        }
    }

    fun createQuestion(
        trackId: String,
        topicId: String,
        mode: GameModeType,
        title: String,
        snippet: String,
        options: List<String>,
        correctIdx: Int,
        hint: String,
        explanation: String
    ) {
        viewModelScope.launch {
            adminContentUseCase.saveQuestion(
                ChallengeQuestion(
                    id = "q_${System.currentTimeMillis()}",
                    topicId = topicId,
                    trackId = trackId,
                    modeType = mode,
                    difficulty = DifficultyLevel.BEGINNER,
                    title = title,
                    codeSnippet = snippet,
                    options = options,
                    correctAnswerIndex = correctIdx,
                    hint = hint,
                    explanation = explanation
                )
            )
            _statusMessage.value = "CMS Challenge question published!"
        }
    }
}
