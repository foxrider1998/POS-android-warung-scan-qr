package com.example.pos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pos.presentation.ui.CategoriesScreen
import com.example.pos.presentation.ui.PosScreen
import com.example.pos.presentation.ui.ProductsScreen
import com.example.pos.presentation.ui.ReportsScreen
import com.example.pos.presentation.ui.SuppliersScreen
import com.example.pos.presentation.ui.theme.POSTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // In a real app, initialize WorkManager here or in Application class
        // val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES).build()
        // WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(...)

        setContent {
            POSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "pos") {
                        composable("pos") {
                            PosScreen(
                                onNavigateToProducts = { navController.navigate("products") },
                                onNavigateToReports = { navController.navigate("reports") }
                            )
                        }
                        composable("products") {
                            ProductsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToSuppliers = { navController.navigate("suppliers") },
                                onNavigateToCategories = { navController.navigate("categories") }
                            )
                        }
                        composable("suppliers") {
                            SuppliersScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("categories") {
                            CategoriesScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("reports") {
                            ReportsScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
