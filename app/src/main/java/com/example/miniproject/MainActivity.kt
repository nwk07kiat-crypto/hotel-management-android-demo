package com.example.miniproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.miniproject.ui.components.SunnyTopBar
import com.example.miniproject.ui.navigation.Screen
import com.example.miniproject.ui.navigation.SunnyBottomBar
import com.example.miniproject.ui.navigation.SunnyNavHost
import com.example.miniproject.ui.navigation.bottomNavItems
import com.example.miniproject.ui.theme.SunnyHotelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as SunnyHotelApp).container

        setContent {
            SunnyHotelTheme {
                SunnyHotelMainApp(appContainer = appContainer)
            }
        }
    }
}

@Composable
fun SunnyHotelMainApp(appContainer: com.example.miniproject.data.AppContainer) {
    val navController = rememberNavController()
    var currentRole by rememberSaveable { mutableStateOf("Front-Desk") }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isLoginScreen = currentRoute == Screen.Login.route
    val isBottomNavScreen = bottomNavItems.any { it.route == currentRoute }

    val pageTitle = when (currentRoute) {
        Screen.Home.route -> "Sunny Hotel Dashboard"
        Screen.Rooms.route -> "Room Availability Matrix"
        Screen.Stays.route -> "Check-In / Out Watch"
        Screen.Tasks.route -> "Housekeeping Tasks"
        Screen.More.route -> "Staff Workspaces"
        Screen.Reservations.route -> "Reservations & Add-Ons"
        Screen.Guests.route -> "Guest Directory"
        Screen.Billing.route -> "Billing & Payments"
        Screen.ReviewTracker.route -> "Problem Resolution Tracker"
        Screen.GuestPortal.route -> "Sunny Hotel Guest Portal"
        else -> "Sunny Hotel"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!isLoginScreen) {
                SunnyTopBar(
                    title = pageTitle,
                    currentRole = currentRole,
                    backAction = if (!isBottomNavScreen && currentRoute != Screen.GuestPortal.route) {
                        { navController.popBackStack() }
                    } else null,
                    onSwitchRole = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isLoginScreen && (isBottomNavScreen || currentRoute == Screen.GuestPortal.route)) {
                if (currentRole != "Guest" || currentRoute != Screen.GuestPortal.route) {
                    SunnyBottomBar(
                        navController = navController,
                        currentRoute = currentRoute
                    )
                }
            }
        }
    ) { innerPadding ->
        SunnyNavHost(
            navController = navController,
            appContainer = appContainer,
            currentRole = currentRole,
            onRoleChange = { role -> currentRole = role },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
