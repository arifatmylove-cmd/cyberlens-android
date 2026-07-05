package com.cyberlens.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class DashboardModule(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

private val modules = listOf(
    DashboardModule("IP Intelligence", "Geolocation, ISP, ASN, risk", Icons.Default.Public, "ip_scanner"),
    DashboardModule("Domain Analyzer", "WHOIS, DNS, SSL, headers", Icons.Default.Language, "domain_analyzer"),
    DashboardModule("Username OSINT", "Public footprint across platforms", Icons.Default.PersonSearch, "username_osint"),
    DashboardModule("Image Search", "Reverse image lookup", Icons.Default.Image, "image_search"),
    DashboardModule("Website Scanner", "Security headers & TLS posture", Icons.Default.Security, "website_scanner"),
    DashboardModule("Threat Intel", "Reputation & blacklist status", Icons.Default.GppMaybe, "threat_intel")
)

@Composable
fun DashboardScreen(onModuleClick: (String) -> Unit, onHistoryClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CyberLens", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Defensive OSINT & network intelligence",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            IconButton(onClick = onHistoryClick) {
                Icon(Icons.Default.History, contentDescription = "History", tint = MaterialTheme.colorScheme.secondary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(modules) { module ->
                ModuleCard(module = module, onClick = { onModuleClick(module.route) })
            }
        }
    }
}

@Composable
private fun ModuleCard(module: DashboardModule, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(module.icon, contentDescription = module.title, tint = MaterialTheme.colorScheme.primary)
        }
        Column {
            Text(module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                module.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }
    }
}

