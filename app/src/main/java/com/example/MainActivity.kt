package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CastViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CastViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InfinityCastApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun InfinityCastApp(viewModel: CastViewModel) {
    val navController = rememberNavController()
    
    // Check if onboarding was already completed to skip splash on return launches
    val startDest = if (viewModel.prefs.termsAccepted) "Home" else "Onboarding"

    NavHost(
        navController = navController,
        startDestination = startDest
    ) {
        composable("Onboarding") {
            SplashOnboardingScreen(
                viewModel = viewModel,
                onOnboardingComplete = {
                    navController.navigate("Home") {
                        popUpTo("Onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("Home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToSection = { section ->
                    navController.navigate(section)
                }
            )
        }

        composable("Mirror") {
            MirrorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("CastVideo") {
            MediaCastScreen(
                viewModel = viewModel,
                categoryType = "video",
                onBack = { navController.popBackStack() }
            )
        }

        composable("CastPhoto") {
            MediaCastScreen(
                viewModel = viewModel,
                categoryType = "photo",
                onBack = { navController.popBackStack() }
            )
        }

        composable("CastMusic") {
            MediaCastScreen(
                viewModel = viewModel,
                categoryType = "music",
                onBack = { navController.popBackStack() }
            )
        }

        composable("WebBrowser") {
            BrowserCastScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("LocalFiles") {
            LocalFilesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("TvRemote") {
            TvRemoteScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("Settings") {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("Premium") {
            PremiumScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

