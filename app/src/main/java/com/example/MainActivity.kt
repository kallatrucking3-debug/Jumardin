package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.SparepartViewModel
import com.example.ui.screens.AddEditSparepartScreen
import com.example.ui.screens.SparepartCatalogScreen
import com.example.ui.screens.SheetsSettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Notification Channels for low-stock warnings
        NotificationHelper.createNotificationChannel(this)
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: SparepartViewModel = viewModel()
                    
                    NavHost(
                        navController = navController,
                        startDestination = "catalog"
                    ) {
                        composable("catalog") {
                            SparepartCatalogScreen(
                                viewModel = viewModel,
                                onNavigateToAddEdit = { itemId ->
                                    navController.navigate("add_edit/$itemId")
                                },
                                onNavigateToSettings = {
                                    navController.navigate("settings")
                                }
                            )
                        }
                        
                        composable(
                            route = "add_edit/{itemId}",
                            arguments = listOf(
                                navArgument("itemId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                            AddEditSparepartScreen(
                                viewModel = viewModel,
                                itemId = itemId,
                                onBackClick = {
                                    // Clear preloaded scanned code state when leaving
                                    viewModel.clearScannedCode()
                                    navController.popBackStack()
                                }
                            )
                        }
                        
                        composable("settings") {
                            SheetsSettingsScreen(
                                viewModel = viewModel,
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
