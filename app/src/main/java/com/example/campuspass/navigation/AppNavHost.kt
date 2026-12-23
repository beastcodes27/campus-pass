package com.example.campuspass.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.campuspass.CampusPassApp
import com.example.campuspass.data.Role
import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.ui.common.MainTab
import com.example.campuspass.ui.events.EventDetailsScreen
import com.example.campuspass.ui.events.EventsScreen
import com.example.campuspass.ui.login.AuthColors
import com.example.campuspass.ui.login.LoginScreen
import com.example.campuspass.ui.organiser.OrganiserHomeScreen
import com.example.campuspass.ui.organiser.ScannerScreen
import com.example.campuspass.ui.register.RegisterScreen
import com.example.campuspass.ui.tickets.MyTicketsScreen
import com.example.campuspass.ui.tickets.TicketScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object EventsRoute
@Serializable object MyTicketsRoute
@Serializable data class EventDetailsRoute(val eventId: Int)
@Serializable data class TicketRoute(val code: String)
@Serializable object OrganiserHomeRoute
@Serializable data class ScannerRoute(val eventId: Int)

private fun homeFor(role: Role): Any = when (role) {
    Role.Student -> EventsRoute
    Role.Organiser -> OrganiserHomeRoute
}

/** Opens the role's home and clears Login/Register, so Back leaves the app. */
private fun NavController.navigateToHome(role: Role) {
    navigate(homeFor(role)) {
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
    val sessionStore = (LocalContext.current.applicationContext as CampusPassApp).container.sessionStore

    // Read the saved session ONCE at launch to pick the first screen: Events for students,
    // Organiser home for organisers, Login otherwise. Later changes (logout, 401) are handled
    // by navigation below, not by changing the start destination.
    val startDestination by produceState<Any?>(initialValue = null, sessionStore) {
        value = sessionStore.session.first()?.let { homeFor(it.role) } ?: LoginRoute
    }

    val start = startDestination
    if (start == null) {
        // A frame or two while DataStore reads the file; same blue as Login, so no flash.
        Box(modifier.fillMaxSize().background(AuthColors.Blue))
        return
    }
    AppNavGraph(start, sessionStore, modifier)
}

@Composable
private fun AppNavGraph(startDestination: Any, sessionStore: SessionStore, modifier: Modifier) {
    val navController = rememberNavController()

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

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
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
                // Events → My tickets → Ticket: the Ticket screen's "‹ My tickets" really goes there,
                // and Back never returns to the Book button.
                onTicketBooked = { code ->
                    navController.navigateToTab(MainTab.MyTickets)
                    navController.navigate(TicketRoute(code))
                },
            )
        }
        composable<TicketRoute> {
            TicketScreen(onBack = { navController.popBackStack() })
        }
        composable<OrganiserHomeRoute> {
            OrganiserHomeScreen(onScan = { eventId -> navController.navigate(ScannerRoute(eventId)) })
        }
        composable<ScannerRoute> { entry ->
            ScannerScreen(
                eventId = entry.toRoute<ScannerRoute>().eventId,
                // Popping back resumes Organiser home, which reloads the counts.
                onBack = { navController.popBackStack() },
            )
        }
    }
}
