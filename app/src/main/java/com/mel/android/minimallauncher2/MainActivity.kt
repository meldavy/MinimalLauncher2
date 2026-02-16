package com.mel.android.minimallauncher2

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mel.android.minimallauncher2.data.repository.AppRepositoryImpl
import com.mel.android.minimallauncher2.data.repository.SettingsRepositoryImpl
import com.mel.android.minimallauncher2.data.service.NotificationServiceImpl
import com.mel.android.minimallauncher2.ui.applist.AppListScreen
import com.mel.android.minimallauncher2.ui.applist.AppListViewModel
import com.mel.android.minimallauncher2.ui.home.HomeScreen
import com.mel.android.minimallauncher2.ui.home.HomeViewModel
import com.mel.android.minimallauncher2.ui.settings.SettingsScreen
import com.mel.android.minimallauncher2.ui.settings.SettingsViewModel
import com.mel.android.minimallauncher2.ui.theme.MinimalLauncher2Theme
import com.mel.android.minimallauncher2.ui.theme.getFontFamily
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var homeViewModel: HomeViewModel? = null
    private var appListViewModel: AppListViewModel? = null
    private var repository: AppRepositoryImpl? = null
    private var navController: NavHostController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repo = remember { AppRepositoryImpl(context) }
            val settingsRepo = remember { SettingsRepositoryImpl(context) }
            val selectedFont by settingsRepo.getSelectedFont().collectAsState(initial = "Default")
            val alignment by settingsRepo.getAlignment().collectAsState(initial = "Right")
            
            MinimalLauncher2Theme(fontFamily = getFontFamily(selectedFont)) {
                val nav = rememberNavController()
                navController = nav
                
                repository = repo
                val notificationService = remember { NotificationServiceImpl(context) }
                
                val hvm = remember { HomeViewModel(repo, notificationService) }
                homeViewModel = hvm
                val avm = remember { AppListViewModel(repo) }
                appListViewModel = avm

                val svm = remember { SettingsViewModel(settingsRepo) }

                MainNavigation(nav, hvm, avm, svm, alignment)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        navController?.let { nav ->
            if (nav.currentDestination?.route != "home") {
                nav.popBackStack("home", inclusive = false)
            }
        }
    }

}

@Composable
fun MainNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    appListViewModel: AppListViewModel,
    settingsViewModel: SettingsViewModel,
    alignment: String
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("home") {
            HomeScreen(
                viewModel = homeViewModel,
                alignment = alignment,
                onNavigateToAppList = {
                    // Reset the app list page index to first page when navigating to app list
                    appListViewModel?.resetPage()
                    navController.navigate("app_list") {
                        launchSingleTop = true
                    }
                },
                onNavigateToSettings = {
                    navController.navigate("settings") {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("app_list") {
            AppListScreen(
                viewModel = appListViewModel,
                alignment = alignment,
                onBackToHome = {
                    navController.popBackStack()
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}