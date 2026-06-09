package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.*
import com.example.data.AppDatabase
import com.example.data.UserProfileRepository
import com.example.ui.AuraViewModel
import com.example.ui.AuraViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = UserProfileRepository(this)
        val database = AppDatabase.getDatabase(this)
        val viewModelFactory = AuraViewModelFactory(repository, database)
        val viewModel = ViewModelProvider(this, viewModelFactory)[AuraViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val profile by viewModel.userProfile.collectAsState()
                
                // Wait for profile to load initially
                if (profile.name.isEmpty() && profile.isConfigured) {
                    // Loading or just keeping blank
                } else {
                    MainApp(viewModel, profile.isConfigured)
                }
            }
        }
    }
}

@Composable
fun MainApp(viewModel: AuraViewModel, isConfigured: Boolean) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            if (isConfigured) {
                NavigationBar {
                    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                    NavigationBarItem(
                        selected = currentRoute == "mycard",
                        onClick = { navController.navigate("mycard") },
                        label = { Text("Mes Données") },
                        icon = { Icon(Icons.Filled.Person, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "scanner",
                        onClick = { navController.navigate("scanner") },
                        label = { Text("Scanner") },
                        icon = { Icon(Icons.Filled.CameraAlt, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "history",
                        onClick = { navController.navigate("history") },
                        label = { Text("Historique") },
                        icon = { Icon(Icons.Filled.History, contentDescription = null) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = if (isConfigured) "mycard" else "setup"
            ) {
                composable("setup") {
                    ProfileSetupScreen(viewModel) {
                        navController.navigate("mycard") {
                            popUpTo("setup") { inclusive = true }
                        }
                    }
                }
                composable("mycard") {
                    MyCardScreen(viewModel)
                }
                composable("scanner") {
                    QrScannerScreen(viewModel) {
                        navController.navigate("history")
                    }
                }
                composable("history") {
                    HistoryScreen(viewModel) { contactId ->
                        navController.navigate("detail/$contactId")
                    }
                }
                composable("detail/{id}") { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: return@composable
                    ContactDetailScreen(viewModel, contactId = id) {
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}
