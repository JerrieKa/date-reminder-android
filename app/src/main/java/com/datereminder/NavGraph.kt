package com.datereminder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.datereminder.data.ai.AiService
import com.datereminder.ui.addedit.AddEditScreen
import com.datereminder.ui.addedit.AddEditViewModel
import com.datereminder.ui.ai.AiChatScreen
import com.datereminder.ui.ai.AiChatViewModel
import com.datereminder.ui.home.HomeScreen
import com.datereminder.ui.home.HomeViewModel
import com.datereminder.ui.login.LoginScreen
import com.datereminder.ui.login.LoginViewModel
import com.datereminder.ui.settings.SettingsScreen
import com.datereminder.ui.settings.SettingsViewModel
import com.datereminder.ui.theme.AppThemeDef
import com.datereminder.ui.theme.DateReminderTheme
import kotlinx.coroutines.launch

@Composable
fun DateReminderNavHost(app: DateReminderApp) {
    val navController = rememberNavController()
    var currentTheme by remember { mutableStateOf(AppThemeDef.LIGHT) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoggedIn by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val themeKey = app.preferences.getTheme()
        currentTheme = AppThemeDef.fromKey(themeKey)
        val token = app.preferences.getToken()
        isLoggedIn = !token.isNullOrEmpty()
        isLoading = false
    }

    DateReminderTheme(theme = currentTheme) {
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = if (isLoggedIn) "home" else "login"
            ) {
                composable("login") {
                    val vm = remember { LoginViewModel(app.authRepository) }
                    LoginScreen(
                        viewModel = vm,
                        onLoginSuccess = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("home") {
                    val vm = remember { HomeViewModel(app.dateRepository, app.authRepository, app.preferences) }
                    HomeScreen(
                        viewModel = vm,
                        onNavigateToAdd = { navController.navigate("addEdit/-1") },
                        onNavigateToEdit = { id -> navController.navigate("addEdit/$id") },
                        onNavigateToSettings = { navController.navigate("settings") },
                        onNavigateToAi = { navController.navigate("ai") },
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = "addEdit/{dateId}",
                    arguments = listOf(navArgument("dateId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val dateId = backStackEntry.arguments?.getString("dateId")
                    val vm = remember {
                        AddEditViewModel(app.dateRepository, app.database, app.preferences)
                    }
                    AddEditScreen(
                        dateId = if (dateId == "-1") null else dateId,
                        viewModel = vm,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("settings") {
                    val vm = remember { SettingsViewModel(app.preferences) }
                    SettingsScreen(
                        viewModel = vm,
                        onThemeChanged = {
                            scope.launch {
                                val key = app.preferences.getTheme()
                                currentTheme = AppThemeDef.fromKey(key)
                            }
                        }
                    )
                }

                composable("ai") {
                    val aiService = remember { AiService(app.preferences) }
                    val vm = remember {
                        AiChatViewModel(aiService, app.dateRepository, app.database, app.preferences)
                    }
                    AiChatScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
