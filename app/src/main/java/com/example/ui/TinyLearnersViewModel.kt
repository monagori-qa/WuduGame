package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TinyLearnersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TinyLearnersRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TinyLearnersRepository(database.dao())
        
        // Initialize default stats if missing
        viewModelScope.launch {
            repository.getOrInitializeStats()
        }
    }

    // Expose flows from database
    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserStats(stars = 12, streakDays = 1, completedRoutines = 0)
        )

    val unlockedStickers: StateFlow<List<UnlockedSticker>> = repository.unlockedStickers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active course state variables
    private val _currentStepIndex = MutableStateFlow(1) // 1 to 7
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _currentAttemptCount = MutableStateFlow(0) // 0 to totalTimes
    val currentAttemptCount: StateFlow<Int> = _currentAttemptCount.asStateFlow()

    // Screen state states: "WELCOME", "ROUTINE", "SUCCESS"
    private val _routineState = MutableStateFlow("WELCOME")
    val routineState: StateFlow<String> = _routineState.asStateFlow()

    // Temporary variables for splash effects and feedback
    private val _showFeedbackDialog = MutableStateFlow<String?>(null)
    val showFeedbackDialog: StateFlow<String?> = _showFeedbackDialog.asStateFlow()

    // Selected routine info (default/only routine: Morning Hero Routine)
    val routineTitle = "Hero Routine"
    val routineStepsCount = HERO_ROUTINE_STEPS.size

    val activeStep: StateFlow<RoutineStep> = _currentStepIndex
        .map { index -> HERO_ROUTINE_STEPS.firstOrNull { it.stepIndex == index } ?: HERO_ROUTINE_STEPS[0] }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HERO_ROUTINE_STEPS[0]
        )

    fun startHeroRoutine() {
        PlayroomSoundManager.playButtonPop()
        _currentStepIndex.value = 1
        _currentAttemptCount.value = 0
        _routineState.value = "ROUTINE"
    }

    fun goBackToWelcome() {
        PlayroomSoundManager.playButtonPop()
        _routineState.value = "WELCOME"
    }

    // Swipe interaction handler
    fun performSwipeSuccess() {
        viewModelScope.launch {
            val step = activeStep.value
            val nextAttempt = _currentAttemptCount.value + 1
            
            if (nextAttempt <= step.totalTimes) {
                _currentAttemptCount.value = nextAttempt
                
                // Award 1 star for each completed swipe!
                repository.addStars(1)

                if (nextAttempt == step.totalTimes) {
                    // Step is complete celebration
                    PlayroomSoundManager.playBubblePop()
                    delay(800) // Let the celebration checkmark animation sit a bit
                    advanceStep()
                } else {
                    // Tactile interactive splash
                    PlayroomSoundManager.playWaterSplash()
                }
            }
        }
    }

    private suspend fun advanceStep() {
        val current = _currentStepIndex.value
        if (current < routineStepsCount) {
            _currentStepIndex.value = current + 1
            _currentAttemptCount.value = 0
        } else {
            // Done with everything! Complete Routine and go to Success screen.
            repository.completeRoutine()
            
            // Unlock reward sticker! Let's write the reward
            repository.unlockNewSticker(
                stickerId = "hero_badge_${System.currentTimeMillis()}",
                name = "Golden Star Medal",
                imageUrl = "https://lh3.googleusercontent.com/aida/AP1WRLsgUPAnzKBt5gM170aCBh7r8NR-zUWlWYeZ_bNdEeRnmUO6vKGKsKBRN3R8XuzuHz-Q9EhorQ-hwArm4HUEsYiPFqfQvUgLVBPkZTQsuSvGblZLhG7s9Ewh9mDRkdMjK7EkQ7PYfVC1KUF0kO6gY9fyS5IXdupOja6GICK0ybvrCWH8lf0aqKXQfj3nXfq864z_oylct4qSb9pglDM-CDC74A0b58g9plBfpQYChGEmgxTPVpS1pDUwvPo",
                description = "Earned for executing the complete kid hero hygiene course! Squeaky clean, yay!"
            )
            repository.incrementStreak()
            PlayroomSoundManager.playSuccessChime()
            _routineState.value = "SUCCESS"
        }
    }

    fun claimCelebrationReward() {
        viewModelScope.launch {
            // Give extra 5 rewards!
            repository.addStars(5)
            PlayroomSoundManager.playSuccessChime()
            _routineState.value = "WELCOME"
            _showFeedbackDialog.value = "Yay! Unlocked the Golden Star Medal in your Sticker Book!"
        }
    }

    fun dismissFeedback() {
        PlayroomSoundManager.playButtonPop()
        _showFeedbackDialog.value = null
    }

    fun claimCustomCode(code: String) {
        viewModelScope.launch {
            if (code.lowercase() == "magic") {
                repository.addStars(50)
                PlayroomSoundManager.playSuccessChime()
                _showFeedbackDialog.value = "Hooray! 50 Magic Stars added to your backpack!"
            } else {
                PlayroomSoundManager.playButtonPop()
                _showFeedbackDialog.value = "Try 'magic' for a surprise!"
            }
        }
    }

    fun resetStickers() {
        viewModelScope.launch {
            repository.clearStickers()
            _showFeedbackDialog.value = "Sticker book cleared! Let's complete the course to earn prizes."
        }
    }
}
