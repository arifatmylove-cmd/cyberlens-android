package com.cyberlens.app.ui.screens.threat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cyberlens.app.ui.components.ConsentCheckbox
import com.cyberlens.app.ui.components.InfoRow
import com.cyberlens.app.ui.components.RiskBadge
import com.cyberlens.app.ui.components.ScreenScaffold
import com.cyberlens.app.ui.components.SectionCard

@Composable
fun ThreatIntelScreen(onBack: () -> Unit, viewModel: ThreatIntelViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = "Threat Intelligence", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.isIp, onClick = { viewModel.onTypeChange(true) }, label = { Text("IP Address") })
                FilterChip(selected = !state.isIp, onClick = { viewModel.onTypeChange(false) }, label = { Text("Domain") })
            }

            OutlinedTextField(
                value = state.targetInput,
                onValueChange = viewModel::onTargetChange,
                label = { Text(if (state.isIp) "IP address" else "Domain") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ConsentCheckbox(checked = state.consentGiven, onCheckedChange = viewModel::onConsentChange)

            Button(
                onClick = viewModel::check,
                enabled = state.targetInput.isNotBlank() && state.consentGiven && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.loading) "Checking..." else "Check Reputation")
            }

            if (state.loading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            state.result?.let { result ->
                SectionCard(title = "Reputation") {
                    RiskBadge(level = result.riskLevel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(result.summary)
                    if (result.apiKeyConfigured) {
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow("Malicious votes", result.maliciousVotes.toString())
                        InfoRow("Suspicious votes", result.suspiciousVotes.toString())
                        InfoRow("Harmless votes", result.harmlessVotes.toString())
                        result.reputation?.let { InfoRow("Reputation score", it.toString()) }
                    }
                }
            }
        }
    }
}
