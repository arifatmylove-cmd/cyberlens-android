package com.cyberlens.app.ui.screens.username

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cyberlens.app.ui.components.ConsentCheckbox
import com.cyberlens.app.ui.components.ScreenScaffold
import com.cyberlens.app.ui.theme.NeonGreen
import com.cyberlens.app.ui.theme.CyberTextSecondary

@Composable
fun UsernameOsintScreen(onBack: () -> Unit, viewModel: UsernameOsintViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = "Username OSINT", onBack = onBack) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            OutlinedTextField(
                value = state.usernameInput,
                onValueChange = viewModel::onUsernameChange,
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            ConsentCheckbox(checked = state.consentGiven, onCheckedChange = viewModel::onConsentChange)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = viewModel::search,
                enabled = state.usernameInput.isNotBlank() && state.consentGiven && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.loading) "Searching..." else "Search Platforms")
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (state.loading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            state.result?.let { result ->
                Text(
                    "Found on ${result.foundCount} of ${result.platforms.size} platforms · Avg confidence ${result.overallConfidence}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(result.platforms) { platform ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(platform.platform, style = MaterialTheme.typography.titleMedium)
                                Text(platform.url, style = MaterialTheme.typography.bodyMedium, color = CyberTextSecondary)
                            }
                            Icon(
                                imageVector = if (platform.found) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (platform.found) NeonGreen else CyberTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

