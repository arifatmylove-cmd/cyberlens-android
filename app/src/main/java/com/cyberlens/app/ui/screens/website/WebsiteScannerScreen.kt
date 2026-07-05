package com.cyberlens.app.ui.screens.website

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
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
import com.cyberlens.app.ui.theme.NeonAmber
import com.cyberlens.app.ui.theme.NeonGreen
import com.cyberlens.app.ui.theme.NeonRed

@Composable
fun WebsiteScannerScreen(onBack: () -> Unit, viewModel: WebsiteScannerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = "Website Security Scanner", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.urlInput,
                onValueChange = viewModel::onUrlChange,
                label = { Text("Website URL (e.g. example.com)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ConsentCheckbox(checked = state.consentGiven, onCheckedChange = viewModel::onConsentChange)

            Button(
                onClick = viewModel::scan,
                enabled = state.urlInput.isNotBlank() && state.consentGiven && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.loading) "Scanning..." else "Scan Website")
            }

            if (state.loading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            state.result?.let { result ->
                val scoreColor = when {
                    result.securityScore >= 70 -> NeonGreen
                    result.securityScore >= 40 -> NeonAmber
                    else -> NeonRed
                }
                SectionCard(title = "Security Score") {
                    LinearProgressIndicator(
                        progress = result.securityScore / 100f,
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = scoreColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${result.securityScore}/100", style = MaterialTheme.typography.titleLarge, color = scoreColor)
                }
                SectionCard(title = "Headers & TLS") {
                    InfoRow("HTTPS", if (result.httpsEnabled) "Enabled" else "Missing")
                    InfoRow("HSTS", if (result.hasHsts) "Present" else "Missing")
                    InfoRow("Content-Security-Policy", if (result.hasCsp) "Present" else "Missing")
                    InfoRow("X-Frame-Options", if (result.hasXFrameOptions) "Present" else "Missing")
                    InfoRow("X-Content-Type-Options", if (result.hasXContentTypeOptions) "Present" else "Missing")
                    InfoRow("Server", result.server ?: "Hidden")
                    InfoRow("Cert Issuer", result.certIssuer ?: "N/A")
                    InfoRow("Cert Expiry", result.certExpiry ?: "N/A")
                }
                if (!result.hasCsp || !result.hasHsts || !result.httpsEnabled) {
                    SectionCard(title = "Recommendations") {
                        if (!result.httpsEnabled) Text("- Enable HTTPS across the entire site")
                        if (!result.hasHsts) Text("- Add a Strict-Transport-Security header")
                        if (!result.hasCsp) Text("- Add a Content-Security-Policy header")
                        if (!result.hasXFrameOptions) Text("- Add X-Frame-Options to prevent clickjacking")
                    }
                }
            }
        }
    }
}
