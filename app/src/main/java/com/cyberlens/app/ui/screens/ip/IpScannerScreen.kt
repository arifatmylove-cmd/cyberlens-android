package com.cyberlens.app.ui.screens.ip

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
fun IpScannerScreen(onBack: () -> Unit, viewModel: IpScannerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = "IP Intelligence", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.ipInput,
                onValueChange = viewModel::onIpChange,
                label = { Text("IP address (e.g. 8.8.8.8)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ConsentCheckbox(checked = state.consentGiven, onCheckedChange = viewModel::onConsentChange)

            Button(
                onClick = viewModel::scan,
                enabled = state.ipInput.isNotBlank() && state.consentGiven && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.loading) "Scanning..." else "Analyze IP")
            }

            if (state.loading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            state.result?.let { result ->
                SectionCard(title = "Risk Assessment") {
                    RiskBadge(level = result.riskLevel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(result.riskReason, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Source: ${result.threatSource}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                SectionCard(title = "Location") {
                    InfoRow("Country", result.country)
                    InfoRow("Region", result.region)
                    InfoRow("City", result.city)
                    InfoRow("Timezone", result.timezone)
                }
                SectionCard(title = "Network") {
                    InfoRow("ISP", result.isp)
                    InfoRow("Organization", result.org)
                    InfoRow("ASN", result.asn)
                    InfoRow("Proxy/VPN", if (result.isProxy) "Yes" else "No")
                }
            }
        }
    }
}
