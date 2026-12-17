// viewmodel/AlarmViewModel.kt
package com.example.nightguard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlarmViewModel : ViewModel() {
    private val _timeLeft = MutableStateFlow(INITIAL_SECONDS)
    val timeLeft: StateFlow<Int> = _timeLeft.asStateFlow()

    private var countdownJob: Job? = null

    fun startCountdown() {
        countdownJob?.cancel()
        _timeLeft.value = INITIAL_SECONDS
        countdownJob = viewModelScope.launch {
            while (_timeLeft.value > 0) {
                delay(1000L)
                _timeLeft.value -= 1
            }
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _timeLeft.value = INITIAL_SECONDS
    }

    companion object {
        private const val INITIAL_SECONDS = 15
    }
}