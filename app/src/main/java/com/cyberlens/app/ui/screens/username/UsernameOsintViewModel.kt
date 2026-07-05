package com.cyberlens.app.ui.screens.username

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.repository.HistoryRepository
import com.cyberlens.app.data.repository.UsernameOsintResult
import com.cyberlens.app.data.repository.UsernameRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UsernameUiState(
    val usernameInput: String = "",
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: UsernameOsintResult? = null,
    val error: String? = null
)

@HiltViewModel
class UsernameOsintViewModel @Inject constructor(
    private val usernameRepository: UsernameRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UsernameUiState())
    val state: StateFlow<UsernameUiState> = _state.asStateFlow()

    fun onUsernameChange(value: String) {
        _state.value = _state.value.copy(usernameInput = value)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun search() {
        val username = _state.value.usernameInput.trim()
        if (username.isEmpty() || !_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            usernameRepository.search(username).onSuccess { result ->
                _state.value = _state.value.copy(loading = false, result = result, error = null)
                historyRepository.record(
                    scanType = "Username OSINT",
                    target = result.username,
                    summary = "Found on ${result.foundCount}/${result.platforms.size} platforms",
                    resultJson = Gson().toJson(result),
                    riskLevel = "UNKNOWN"
                )
            }.onFailure { e ->
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Search failed")
            }
        }
    }
}
