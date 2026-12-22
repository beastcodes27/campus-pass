package com.example.campuspass.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.Role
import com.example.campuspass.ui.common.MainTab
import com.example.campuspass.ui.events.EventDetailsScreen
import com.example.campuspass.ui.events.EventsScreen
import com.example.campuspass.ui.home.PlaceholderScreen
import com.example.campuspass.ui.login.LoginScreen
import com.example.campuspass.ui.register.RegisterScreen
import com.example.campuspass.ui.tickets.MyTicketsScreen
import com.example.campuspass.ui.tickets.TicketScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object EventsRoute
@Serializable object MyTicketsRoute
@Serializable data class EventDetailsRoute(val eventId: Int)
@Serializable data class TicketRoute(val code: String)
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

/** Switches bottom-bar tabs without stacking them up. */
private fun NavController.navigateToTab(tab: MainTab) {
    val destination: Any = when (tab) {
        MainTab.Events -> EventsRoute
        MainTab.MyTickets -> MyTicketsRoute
    }
    navigate(destination) {
        popUpTo<EventsRoute> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val sessionStore = (LocalContext.current.applicationContext as CampusPassApp).container.sessionStore

    // Whenever the session disappears (Log out, or a 401 cleared the token), go to Login
    // and drop everything behind it.
    LaunchedEffect(navController, sessionStore) {
        sessionStore.session
            .map { it != null }
            .distinctUntilChanged()
            .collect { loggedIn ->
                val current = navController.currentDestination
                val onAuthScreen = current == null ||
                    current.hasRoute<LoginRoute>() || current.hasRoute<RegisterRoute>()
                if (!loggedIn && !onAuthScreen) {
                    navController.navigate(LoginRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
    }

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
        composable<EventsRoute> {
            EventsScreen(
                onEventClick = { id -> navController.navigate(EventDetailsRoute(id)) },
                onTabSelected = { tab -> navController.navigateToTab(tab) },
            )
        }
        composable<MyTicketsRoute> {
            MyTicketsScreen(
                onTicketClick = { code -> navController.navigate(TicketRoute(code)) },
                onTabSelected = { tab -> navController.navigateToTab(tab) },
            )
        }
        composable<EventDetailsRoute> {
            // The id travels in the route; EventDetailsViewModel reads it from SavedStateHandle.
            EventDetailsScreen(
                onBack = { navController.popBackStack() },
                // Replace details with the ticket, so Back from the ticket returns to the events list.
                onTicketBooked = { code ->
                    navController.navigate(TicketRoute(code)) {
                        popUpTo<EventDetailsRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<TicketRoute> {
            TicketScreen(onBack = { navController.popBackStack() })
        }
        composable<OrganiserHomeRoute> { PlaceholderScreen(R.string.organiser_home_title) }
    }
}
