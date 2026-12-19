package com.example.miniproject.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.miniproject.data.AppContainer
import com.example.miniproject.ui.screens.billing.BillingScreen
import com.example.miniproject.ui.screens.dashboard.HomeDashboardScreen
import com.example.miniproject.ui.screens.guest.GuestPortalScreen
import com.example.miniproject.ui.screens.guests.GuestsScreen
import com.example.miniproject.ui.screens.login.GuestLoginScreen
import com.example.miniproject.ui.screens.login.GuestRegisterScreen
import com.example.miniproject.ui.screens.login.StaffLoginScreen
import com.example.miniproject.ui.screens.more.MoreWorkspaceScreen
import com.example.miniproject.ui.screens.reservations.ReservationsScreen
import com.example.miniproject.ui.screens.reviews.ReviewTrackerScreen
import com.example.miniproject.ui.screens.rooms.RoomsScreen
import com.example.miniproject.ui.screens.stays.StaysScreen
import com.example.miniproject.ui.screens.tasks.TasksScreen
import com.example.miniproject.ui.theme.RoyalBlue

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object GuestLogin : Screen("guest_login", "Guest Sign In")
    object GuestRegister : Screen("guest_register", "Create Account")
    object StaffLogin : Screen("staff_login", "Staff Sign In")
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Rooms : Screen("rooms", "Rooms", Icons.Default.MeetingRoom)
    object Stays : Screen("stays", "Stays", Icons.Default.Hotel)
    object Tasks : Screen("tasks", "Tasks", Icons.AutoMirrored.Filled.Assignment)
    object More : Screen("more", "More", Icons.Default.MoreHoriz)
    object Reservations : Screen("reservations", "Reservations")
    object Guests : Screen("guests", "Guests")
    object Billing : Screen("billing", "Billing")
    object ReviewTracker : Screen("review_tracker", "Review Tracker")
    object GuestPortal : Screen("guest_portal", "Guest Portal")
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Rooms,
    Screen.Stays,
    Screen.Tasks,
    Screen.More
)

@Composable
fun SunnyBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        bottomNavItems.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    screen.icon?.let {
                        Icon(imageVector = it, contentDescription = screen.title)
                    }
                },
                label = { Text(screen.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoyalBlue,
                    selectedTextColor = RoyalBlue,
                    indicatorColor = Color(0xFFEFF6FF),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun SunnyNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    currentRole: String,
    onRoleChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.GuestLogin.route,
        modifier = modifier
    ) {
        composable(Screen.GuestLogin.route) {
            GuestLoginScreen(
                appContainer = appContainer,
                onLoginSuccess = {
                    onRoleChange("Guest")
                    navController.navigate(Screen.GuestPortal.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.GuestRegister.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToStaffLogin = {
                    navController.navigate(Screen.StaffLogin.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.GuestRegister.route) {
            GuestRegisterScreen(
                appContainer = appContainer,
                onRegisterSuccess = {
                    onRoleChange("Guest")
                    navController.navigate(Screen.GuestPortal.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.StaffLogin.route) {
            StaffLoginScreen(
                appContainer = appContainer,
                onLoginSuccess = { role ->
                    onRoleChange(role)
                    val destination = if (role == "Housekeeping") Screen.Tasks.route else Screen.Home.route
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToGuestLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeDashboardScreen(
                appContainer = appContainer,
                currentRole = currentRole,
                onNavigateToRooms = { navController.navigate(Screen.Rooms.route) },
                onNavigateToGuests = { navController.navigate(Screen.Guests.route) },
                onNavigateToReservations = { navController.navigate(Screen.Reservations.route) },
                onNavigateToStays = { navController.navigate(Screen.Stays.route) },
                onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateToReviewTracker = { navController.navigate(Screen.ReviewTracker.route) },
                onNavigateToBilling = { navController.navigate(Screen.Billing.route) }
            )
        }

        composable(Screen.Rooms.route) {
            RoomsScreen(appContainer = appContainer)
        }

        composable(Screen.Stays.route) {
            StaysScreen(
                appContainer = appContainer,
                onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                onNavigateToReviewTracker = { navController.navigate(Screen.ReviewTracker.route) }
            )
        }

        composable(Screen.Tasks.route) {
            TasksScreen(
                appContainer = appContainer,
                onNavigateToReviewTracker = { navController.navigate(Screen.ReviewTracker.route) }
            )
        }

        composable(Screen.More.route) {
            MoreWorkspaceScreen(
                currentRole = currentRole,
                onNavigateToReservations = { navController.navigate(Screen.Reservations.route) },
                onNavigateToGuests = { navController.navigate(Screen.Guests.route) },
                onNavigateToBilling = { navController.navigate(Screen.Billing.route) },
                onNavigateToReviewTracker = { navController.navigate(Screen.ReviewTracker.route) },
                onLogout = {
                    appContainer.authRepository.logout()
                    navController.navigate(Screen.GuestLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Reservations.route) {
            ReservationsScreen(appContainer = appContainer)
        }

        composable(Screen.Guests.route) {
            GuestsScreen(appContainer = appContainer)
        }

        composable(Screen.Billing.route) {
            BillingScreen(appContainer = appContainer)
        }

        composable(Screen.ReviewTracker.route) {
            ReviewTrackerScreen(appContainer = appContainer)
        }

        composable(Screen.GuestPortal.route) {
            GuestPortalScreen(
                appContainer = appContainer,
                onSignOut = {
                    appContainer.authRepository.logout()
                    navController.navigate(Screen.GuestLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
