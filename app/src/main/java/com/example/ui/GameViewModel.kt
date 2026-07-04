package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Score
import com.example.data.ScoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigInteger

enum class GameState {
    MENU,
    PLAYING,
    GAMEOVER,
    LEADERBOARD
}

class GameViewModel(private val repository: ScoreRepository) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState.MENU)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _currentLevel = MutableStateFlow(1)
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    private val _startLevel = MutableStateFlow(1)
    val startLevel: StateFlow<Int> = _startLevel.asStateFlow()

    private val _maxUnlockedLevel = MutableStateFlow(1)
    val maxUnlockedLevel: StateFlow<Int> = _maxUnlockedLevel.asStateFlow()

    private val _currentNumber = MutableStateFlow(BigInteger.ONE)
    val currentNumber: StateFlow<BigInteger> = _currentNumber.asStateFlow()

    private val _targetAnswer = MutableStateFlow(BigInteger.valueOf(2))
    val targetAnswer: StateFlow<BigInteger> = _targetAnswer.asStateFlow()

    private val _userInput = MutableStateFlow("")
    val userInput: StateFlow<String> = _userInput.asStateFlow()

    private val _timeRemaining = MutableStateFlow(5.0f)
    val timeRemaining: StateFlow<Float> = _timeRemaining.asStateFlow()

    private val _score = MutableStateFlow(0L)
    val score: StateFlow<Long> = _score.asStateFlow()

    private val _gameOverReason = MutableStateFlow("")
    val gameOverReason: StateFlow<String> = _gameOverReason.asStateFlow()

    private val _playerName = MutableStateFlow("nasrinaktermukta56")
    val playerName: StateFlow<String> = _playerName.asStateFlow()

    private val _lastWrongAnswer = MutableStateFlow("")
    val lastWrongAnswer: StateFlow<String> = _lastWrongAnswer.asStateFlow()

    private val _lastCorrectAnswer = MutableStateFlow("")
    val lastCorrectAnswer: StateFlow<String> = _lastCorrectAnswer.asStateFlow()

    private val _lastQuestion = MutableStateFlow("")
    val lastQuestion: StateFlow<String> = _lastQuestion.asStateFlow()

    private val _isAnswerCorrectFlash = MutableStateFlow<Boolean?>(null) // null = none, true = correct, false = wrong
    val isAnswerCorrectFlash: StateFlow<Boolean?> = _isAnswerCorrectFlash.asStateFlow()

    // Top scores stream from database
    val leaderboardScores: StateFlow<List<Score>> = repository.topScores
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var timerJob: Job? = null

    init {
        // Load initial player stats to find maximum unlocked level from top achievements
        viewModelScope.launch {
            leaderboardScores.collect { scores ->
                val maxPastLevel = scores.maxOfOrNull { it.level } ?: 1
                _maxUnlockedLevel.value = maxPastLevel.coerceAtLeast(1)
                if (_startLevel.value > _maxUnlockedLevel.value) {
                    _startLevel.value = _maxUnlockedLevel.value
                }
            }
        }
    }

    fun setPlayerName(name: String) {
        if (name.length <= 15) {
            _playerName.value = name
        }
    }

    fun setStartLevel(level: Int) {
        _startLevel.value = level.coerceIn(1, _maxUnlockedLevel.value)
    }

    fun startGame() {
        timerJob?.cancel()
        val level = _startLevel.value
        _currentLevel.value = level
        
        // Calculate starting numbers: number_start = 2^(level - 1)
        val startingNum = BigInteger.valueOf(2).pow(level - 1)
        _currentNumber.value = startingNum
        _targetAnswer.value = startingNum.multiply(BigInteger.valueOf(2))
        _userInput.value = ""
        _score.value = if (level > 1) (level - 1) * 300L else 0L // give base score buffer for starting higher
        _gameState.value = GameState.PLAYING
        _isAnswerCorrectFlash.value = null
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        _timeRemaining.value = 5.0f
        val startTime = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (_timeRemaining.value > 0f) {
                delay(16) // tick every ~16ms for 60fps smooth rendering
                val elapsed = System.currentTimeMillis() - startTime
                val remaining = 5.0f - (elapsed / 1000.0f)
                _timeRemaining.value = remaining.coerceAtLeast(0f)
                if (_timeRemaining.value <= 0f) {
                    onTimeExpired()
                    break
                }
            }
        }
    }

    fun handleInput(char: String) {
        if (_gameState.value != GameState.PLAYING) return
        val current = _userInput.value
        if (char == "⌫") {
            if (current.isNotEmpty()) {
                _userInput.value = current.dropLast(1)
            }
        } else if (char == "✓") {
            submitAnswer()
        } else {
            // limit typing to fit BigInteger input constraints gracefully
            if (current.length < 100) {
                _userInput.value = current + char
            }
        }
    }

    fun submitAnswer() {
        val userVal = _userInput.value.trim()
        if (userVal.isEmpty()) return

        val correctStr = _targetAnswer.value.toString()
        if (userVal == correctStr) {
            // Correct!
            viewModelScope.launch {
                _isAnswerCorrectFlash.value = true
                timerJob?.cancel()
                
                // Add Score
                val base = _currentLevel.value * 100L
                val speedBonus = (_timeRemaining.value * 80L).toLong().coerceAtLeast(0L)
                _score.value += (base + speedBonus)

                delay(150) // brief flash duration
                
                // Advance to next level
                _currentLevel.value += 1
                
                // Set max unlocked level if we advanced beyond what we registered
                if (_currentLevel.value > _maxUnlockedLevel.value) {
                    _maxUnlockedLevel.value = _currentLevel.value
                }
                
                _currentNumber.value = _targetAnswer.value
                _targetAnswer.value = _targetAnswer.value.multiply(BigInteger.valueOf(2))
                _userInput.value = ""
                _isAnswerCorrectFlash.value = null
                startTimer()
            }
        } else {
            // Game Over: Wrong Calculation
            triggerGameOver("WRONG CALCULATION!")
        }
    }

    private fun onTimeExpired() {
        triggerGameOver("TIME OUT!")
    }

    private fun triggerGameOver(reason: String) {
        timerJob?.cancel()
        _gameOverReason.value = reason
        _lastWrongAnswer.value = if (_userInput.value.isEmpty()) "Nothing" else _userInput.value
        _lastCorrectAnswer.value = _targetAnswer.value.toString()
        _lastQuestion.value = _currentNumber.value.toString()
        _gameState.value = GameState.GAMEOVER
        
        // Auto-save temporary score to DB first using playerName
        saveCurrentScoreToLeaderboard()
    }

    fun saveCurrentScoreToLeaderboard() {
        viewModelScope.launch {
            val score = Score(
                playerName = _playerName.value.ifBlank { "Player" },
                level = _currentLevel.value,
                finalNumber = _currentNumber.value.toString(),
                scoreValue = _score.value
            )
            repository.saveScore(score)
        }
    }

    fun navigateToMenu() {
        timerJob?.cancel()
        _gameState.value = GameState.MENU
    }

    fun navigateToLeaderboard() {
        timerJob?.cancel()
        _gameState.value = GameState.LEADERBOARD
    }

    fun clearLeaderboard() {
        viewModelScope.launch {
            repository.clearAll()
            _maxUnlockedLevel.value = 1
            _startLevel.value = 1
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

class GameViewModelFactory(private val repository: ScoreRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
