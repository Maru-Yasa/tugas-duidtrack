package com.example.duidtrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.duidtrack.data.database.dao.AchievementDao
import com.example.duidtrack.data.database.dao.CategoryDao
import com.example.duidtrack.data.database.dao.ExpenseDao
import com.example.duidtrack.data.database.dao.PlayerStateDao
import com.example.duidtrack.data.database.dao.QuestDao
import com.example.duidtrack.data.repository.AuthRepository
import com.example.duidtrack.data.repository.ExpenseRepository
import com.example.duidtrack.ui.screens.addexpense.AddExpenseScreen
import com.example.duidtrack.ui.screens.addexpense.AddExpenseViewModel
import com.example.duidtrack.ui.screens.auth.LoginScreen
import com.example.duidtrack.ui.screens.auth.LoginViewModel
import com.example.duidtrack.ui.screens.auth.RegisterScreen
import com.example.duidtrack.ui.screens.auth.RegisterViewModel
import com.example.duidtrack.ui.screens.auth.SplashDestination
import com.example.duidtrack.ui.screens.auth.SplashScreen
import com.example.duidtrack.ui.screens.auth.SplashViewModel
import com.example.duidtrack.ui.screens.history.HistoryScreen
import com.example.duidtrack.ui.screens.history.HistoryViewModel
import com.example.duidtrack.ui.screens.home.HomeScreen
import com.example.duidtrack.ui.screens.home.HomeViewModel
import com.example.duidtrack.ui.screens.profile.ProfileScreen
import com.example.duidtrack.ui.screens.profile.ProfileViewModel
import com.example.duidtrack.ui.screens.settings.SettingsScreen
import com.example.duidtrack.ui.screens.settings.SettingsViewModel

@Composable
fun DuitTrackNavHost(
    navController: NavHostController,
    authRepository: AuthRepository,
    expenseDao: ExpenseDao,
    categoryDao: CategoryDao,
    playerStateDao: PlayerStateDao,
    achievementDao: AchievementDao,
    questDao: QuestDao,
    modifier: Modifier = Modifier
) {
    val repository = ExpenseRepository(
        expenseDao = expenseDao,
        categoryDao = categoryDao,
        playerStateDao = playerStateDao,
        achievementDao = achievementDao,
        questDao = questDao
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            val viewModel: SplashViewModel = viewModel {
                SplashViewModel(authRepository)
            }
            val destination by viewModel.destination.collectAsStateWithLifecycle()

            LaunchedEffect(destination) {
                when (destination) {
                    SplashDestination.Home -> navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    SplashDestination.Login -> navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    null -> Unit
                }
            }

            SplashScreen()
        }

        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel {
                LoginViewModel(authRepository)
            }
            LoginScreen(
                viewModel = viewModel,
                onAuthenticated = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            val viewModel: RegisterViewModel = viewModel {
                RegisterViewModel(authRepository)
            }
            RegisterScreen(
                viewModel = viewModel,
                onAuthenticated = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel {
                HomeViewModel(repository)
            }
            HomeScreen(
                viewModel = viewModel,
                onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                onViewHistory = { navController.navigate(Screen.History.route) },
                onViewProfile = { navController.navigate(Screen.Profile.route) },
                onSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.AddExpense.route) {
            val viewModel: AddExpenseViewModel = viewModel {
                AddExpenseViewModel(repository)
            }
            AddExpenseScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditExpense.route,
            arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId") ?: 0L
            val viewModel: AddExpenseViewModel = viewModel {
                AddExpenseViewModel(repository, expenseId)
            }
            AddExpenseScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            val viewModel: HistoryViewModel = viewModel {
                HistoryViewModel(repository)
            }
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            val viewModel: ProfileViewModel = viewModel {
                ProfileViewModel(repository)
            }
            ProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = viewModel {
                SettingsViewModel(repository)
            }
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
