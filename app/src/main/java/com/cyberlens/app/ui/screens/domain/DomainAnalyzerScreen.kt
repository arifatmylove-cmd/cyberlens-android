package com.cyberlens.app.ui.screens.domain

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
import com.cyberlens.app.ui.components.ScreenScaffold
import com.cyberlens.app.ui.components.SectionCard

@Composable
fun DomainAnalyzerScreen(onBack: () -> Unit, viewModel: DomainAnalyzerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = "Domain Analyzer", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.domainInput,
                onValueChange = viewModel::onDomainChange,
                label = { Text("Domain (e.g. example.com)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ConsentCheckbox(checked = state.consentGiven, onCheckedChange = viewModel::onConsentChange)

            Button(
                onClick = viewModel::analyze,
                enabled = state.domainInput.isNotBlank() && state.consentGiven && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.loading) "Analyzing..." else "Analyze Domain")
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
                SectionCard(title = "Domain Info") {
                    InfoRow("Domain", result.domain)
                    InfoRow("Registrar", result.registrar ?: "Not available")
                    InfoRow("Created", result.createdDate ?: "Not available")
                    InfoRow("Expires", result.expiryDate ?: "Not available")
                    if (result.status.isNotEmpty()) {
                        InfoRow("Status", result.status.joinToString(", "))
                    }
                }
                SectionCard(title = "DNS Records") {
                    InfoRow("A Records", result.dns.aRecords.joinToString().ifBlank { "None" })
                    InfoRow("MX Records", result.dns.mxRecords.joinToString().ifBlank { "None" })
                    InfoRow("NS Records", result.dns.nsRecords.joinToString().ifBlank { "None" })
                }
                result.security?.let { sec ->
                    SectionCard(title = "Security Status — Score ${sec.securityScore}/100") {
                        InfoRow("HTTPS", if (sec.httpsEnabled) "Enabled" else "Missing")
                        InfoRow("HSTS Header", if (sec.hasHsts) "Present" else "Missing")
                        InfoRow("CSP Header", if (sec.hasCsp) "Present" else "Missing")
                        InfoRow("X-Frame-Options", if (sec.hasXFrameOptions) "Present" else "Missing")
                        InfoRow("Server", sec.server ?: "Hidden")
                        InfoRow("Cert Issuer", sec.certIssuer ?: "Unknown")
                    }
                }
            }
        }
    }
}
