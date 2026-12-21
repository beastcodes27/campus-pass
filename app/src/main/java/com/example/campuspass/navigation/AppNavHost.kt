package com.example.campuspass.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campuspass.R
import com.example.campuspass.data.Role
import com.example.campuspass.ui.home.PlaceholderScreen
import com.example.campuspass.ui.login.LoginScreen
import com.example.campuspass.ui.register.RegisterScreen
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object EventsRoute
@Serializable object OrganiserHomeRoute

/** Opens the role's home and clears Login/Register, so Back leaves the app. */
private fun NavController.navigateToHome(role: Role) {
    val destination: Any = when (role) {
        Role.Student -> EventsRoute
        Role.Organiser -> OrganiserHomeRoute
    }
    navigate(destination) {
        popUpTo<LoginRoute> { inclusive = true }
    }
}

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = LoginRoute, modifier = modifier) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = { role -> navController.navigateToHome(role) },
                onCreateAccount = { navController.navigate(RegisterRoute) { launchSingleTop = true } },
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onRegistered = { role -> navController.navigateToHome(role) },
                onBackToLogin = { navController.popBackStack() },
            )
        }
        composable<EventsRoute> { PlaceholderScreen(R.string.events_title) }
        composable<OrganiserHomeRoute> { PlaceholderScreen(R.string.organiser_home_title) }
    }
}
