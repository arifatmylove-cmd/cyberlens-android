package com.cyberlens.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cyberlens.app.ui.screens.dashboard.DashboardScreen
import com.cyberlens.app.ui.screens.domain.DomainAnalyzerScreen
import com.cyberlens.app.ui.screens.history.HistoryScreen
import com.cyberlens.app.ui.screens.image.ImageSearchScreen
import com.cyberlens.app.ui.screens.ip.IpScannerScreen
import com.cyberlens.app.ui.screens.threat.ThreatIntelScreen
import com.cyberlens.app.ui.screens.username.UsernameOsintScreen
import com.cyberlens.app.ui.screens.website.WebsiteScannerScreen
import com.cyberlens.app.ui.theme.CyberLensTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CyberLensTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(
                                onModuleClick = { route -> navController.navigate(route) },
                                onHistoryClick = { navController.navigate("history") }
                            )
                        }
                        composable("ip_scanner") { IpScannerScreen(onBack = { navController.popBackStack() }) }
                        composable("domain_analyzer") { DomainAnalyzerScreen(onBack = { navController.popBackStack() }) }
                        composable("username_osint") { UsernameOsintScreen(onBack = { navController.popBackStack() }) }
                        composable("image_search") { ImageSearchScreen(onBack = { navController.popBackStack() }) }
                        composable("website_scanner") { WebsiteScannerScreen(onBack = { navController.popBackStack() }) }
                        composable("threat_intel") { ThreatIntelScreen(onBack = { navController.popBackStack() }) }
                        composable("history") { HistoryScreen(onBack = { navController.popBackStack() }) }
                    }
                }
            }
        }
    }
}
