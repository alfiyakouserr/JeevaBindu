package com.jeevabindu.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jeevabindu.app.ui.screens.AdminScreen
import com.jeevabindu.app.ui.screens.AlertSentScreen
import com.jeevabindu.app.ui.screens.DonorDetailScreen
import com.jeevabindu.app.ui.screens.DonorRegistrationScreen
import com.jeevabindu.app.ui.screens.DonorsListScreen
import com.jeevabindu.app.ui.screens.EmergencyRequestScreen
import com.jeevabindu.app.ui.screens.HealthScreen
import com.jeevabindu.app.ui.screens.LoginScreen
import com.jeevabindu.app.ui.screens.MainScreen
import com.jeevabindu.app.ui.screens.NearbyDonorsMapScreen
import com.jeevabindu.app.ui.screens.RegisterScreen
import com.jeevabindu.app.ui.screens.SettingsScreen
import com.jeevabindu.app.ui.screens.SplashScreen
import com.jeevabindu.app.utils.PreferencesManager

@Composable
fun JeevaBinduNavGraph(
    navController: NavHostController,
    startDestination: String,
    preferences: PreferencesManager,
    modifier: Modifier = Modifier
) {
    NavHost(navController, startDestination, modifier = modifier) {
        composable(Screen.Splash.route) {
            SplashScreen(onFinished = { loggedIn, _ ->
                val dest = if (loggedIn) Screen.Dashboard.route else Screen.Login.route
                navController.navigate(dest) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegistered = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Dashboard.route) {
            MainScreen(navController)
        }
        composable(Screen.DonorRegistration.route) {
            DonorRegistrationScreen(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }
        composable(Screen.EmergencyRequest.route) {
            EmergencyRequestScreen(
                onBack = { navController.popBackStack() },
                onAlertSent = { count ->
                    navController.navigate(Screen.AlertSent.createRoute(count)) {
                        popUpTo(Screen.EmergencyRequest.route) { inclusive = true }
                    }
                },
                onFindDonors = { 
                    navController.navigate(Screen.DonorsList.route)
                }
            )
        }
        composable(Screen.DonorsList.route) {
            DonorsListScreen(
                onBack = { navController.popBackStack() },
                onDonorClick = { phone ->
                    navController.navigate(Screen.DonorDetail.createRoute(phone))
                }
            )
        }
        composable(Screen.NearbyDonorsMap.route) {
            NearbyDonorsMapScreen(
                onBack = { navController.popBackStack() },
                onDonorClick = { phone ->
                    navController.navigate(Screen.DonorDetail.createRoute(phone))
                },
                preferences = preferences
            )
        }
        composable(
            Screen.DonorDetail.route,
            arguments = listOf(navArgument("phone") { type = NavType.StringType })
        ) { backStack ->
            DonorDetailScreen(
                phone = backStack.arguments?.getString("phone") ?: "",
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Screen.AlertSent.route,
            arguments = listOf(navArgument("count") { type = NavType.IntType })
        ) { backStack ->
            AlertSentScreen(
                donorCount = backStack.arguments?.getInt("count") ?: 12,
                onViewDonors = {
                    navController.navigate(Screen.DonorsList.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = false }
                    }
                },
                onHome = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Health.route) {
            HealthScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onQr = {},
                onCompatibility = {},
                onAdmin = { navController.navigate(Screen.Admin.route) }
            )
        }
        composable(Screen.Admin.route) {
            AdminScreen(onBack = { navController.popBackStack() })
        }
    }
}
