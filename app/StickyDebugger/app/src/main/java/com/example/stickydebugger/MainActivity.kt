package com.example.stickydebugger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stickydebugger.ui.DashboardScreen
import com.example.stickydebugger.ui.NewScannerScreen
import com.example.stickydebugger.ui.theme.StickyDebuggerTheme
import com.example.stickydebugger.viewmodel.CharacterizationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StickyDebuggerTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Share the ViewModel across screens so BleRepository persists
    val viewModel: CharacterizationViewModel = viewModel()

    NavHost(navController = navController, startDestination = "scanner") {
        composable("scanner") {
            NewScannerScreen(navController = navController, viewModel = viewModel)
        }
        composable("dashboard") {
            DashboardScreen(viewModel = viewModel)
        }
    }
}
