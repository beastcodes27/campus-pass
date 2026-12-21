package com.example.campuspass.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campuspass.R
import com.example.campuspass.data.Role
import com.example.campuspass.ui.home.PlaceholderScreen
import com.example.campuspass.ui.login.LoginScreen
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object EventsRoute
@Serializable object OrganiserHomeRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = LoginRoute, modifier = modifier) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = { role ->
                    val destination: Any = when (role) {
                        Role.Student -> EventsRoute
                        Role.Organiser -> OrganiserHomeRoute
                    }
                    navController.navigate(destination) {
                        // Back from home should leave the app, not return to Login.
                        popUpTo<LoginRoute> { inclusive = true }
                    }
                },
                onCreateAccount = { navController.navigate(RegisterRoute) },
            )
        }
        composable<RegisterRoute> { PlaceholderScreen(R.string.register_title) }
        composable<EventsRoute> { PlaceholderScreen(R.string.events_title) }
        composable<OrganiserHomeRoute> { PlaceholderScreen(R.string.organiser_home_title) }
    }
}
