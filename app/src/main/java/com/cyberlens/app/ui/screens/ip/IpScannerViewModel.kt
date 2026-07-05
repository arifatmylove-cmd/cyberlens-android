package com.cyberlens.app.ui.screens.ip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.repository.HistoryRepository
import com.cyberlens.app.data.repository.IpIntelResult
import com.cyberlens.app.data.repository.IpRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IpScannerUiState(
    val ipInput: String = "",
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: IpIntelResult? = null,
    val error: String? = null
)

@HiltViewModel
class IpScannerViewModel @Inject constructor(
    private val ipRepository: IpRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(IpScannerUiState())
    val state: StateFlow<IpScannerUiState> = _state.asStateFlow()

    fun onIpChange(value: String) {
        _state.value = _state.value.copy(ipInput = value)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun scan() {
        val ip = _state.value.ipInput.trim()
        if (ip.isEmpty() || !_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val result = ipRepository.lookup(ip)
            result.onSuccess { intel ->
                _state.value = _state.value.copy(loading = false, result = intel, error = null)
                historyRepository.record(
                    scanType = "IP Intelligence",
                    target = intel.ip,
                    summary = "${intel.city}, ${intel.country} · ${intel.isp}",
                    resultJson = Gson().toJson(intel),
                    riskLevel = intel.riskLevel.name
                )
            }.onFailure { e ->
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Lookup failed")
            }
        }
    }
}
