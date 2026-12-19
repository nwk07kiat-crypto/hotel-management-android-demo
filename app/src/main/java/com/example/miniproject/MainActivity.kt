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

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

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

    override fun onResume() {
        super.onResume()
        val appContainer = (application as SunnyHotelApp).container
        lifecycleScope.launch {
            appContainer.supabaseSyncManager.pullAllFromSupabase()
        }
    }
}

@Composable
fun SunnyHotelMainApp(appContainer: com.example.miniproject.data.AppContainer) {
    val navController = rememberNavController()
    var currentRole by rememberSaveable { mutableStateOf("Guest") }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isAuthScreen = currentRoute in listOf(
        Screen.GuestLogin.route,
        Screen.GuestRegister.route,
        Screen.StaffLogin.route
    )
    val isGuestPortal = currentRoute == Screen.GuestPortal.route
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
        else -> "Sunny Hotel"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!isAuthScreen && !isGuestPortal) {
                SunnyTopBar(
                    title = pageTitle,
                    currentRole = currentRole,
                    backAction = if (!isBottomNavScreen) {
                        { navController.popBackStack() }
                    } else null,
                    onSwitchRole = {
                        appContainer.authRepository.logout()
                        navController.navigate(Screen.GuestLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isAuthScreen && !isGuestPortal && isBottomNavScreen) {
                SunnyBottomBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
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
