package com.example.miniproject.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BookOnline
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.data.AppContainer
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberBg
import com.example.miniproject.ui.theme.StatusAmberText
import com.example.miniproject.ui.theme.StatusRedText

@Composable
fun HomeDashboardScreen(
    appContainer: AppContainer,
    currentRole: String,
    onNavigateToRooms: () -> Unit,
    onNavigateToGuests: () -> Unit,
    onNavigateToReservations: () -> Unit,
    onNavigateToStays: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToReviewTracker: () -> Unit,
    onNavigateToBilling: () -> Unit
) {
    val totalRooms by appContainer.roomRepository.getRoomCount().collectAsState(initial = 0)
    val occupiedRooms by appContainer.roomRepository.getOccupiedRoomCount().collectAsState(initial = 0)
    val totalReservations by appContainer.reservationRepository.getReservationCount().collectAsState(initial = 0)
    val totalStays by appContainer.stayReviewRepository.getStayCount().collectAsState(initial = 0)
    val totalTasks by appContainer.housekeepingRepository.getTaskCount().collectAsState(initial = 0)
    val flaggedReviews by appContainer.stayReviewRepository.getFlaggedReviewCount().collectAsState(initial = 0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Welcome Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RoyalBlue),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Sun Inns Hotel Branch Operations",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Welcome, $currentRole Staff",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live Branch Dashboard & Core Module Status",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Check-Out Watch Alert Banner (Unique Feature)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = StatusAmberBg),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFF59E0B))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = StatusAmberText,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Automated Check-Out Watch",
                        fontWeight = FontWeight.Bold,
                        color = StatusAmberText,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Warning at 11:30 AM | Red Alert at 12:00 PM (Sets Room to Dirty)",
                        fontSize = 12.sp,
                        color = StatusAmberText.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Live Operational Stats ($totalStays total stay logs)",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Stats Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Occupancy",
                value = "$occupiedRooms / $totalRooms",
                subtitle = "Rooms Occupied",
                icon = Icons.Default.Hotel,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToRooms
            )
            StatCard(
                title = "Reservations",
                value = "$totalReservations",
                subtitle = "Active Bookings",
                icon = Icons.Default.BookOnline,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToReservations
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Tasks",
                value = "$totalTasks",
                subtitle = "Housekeeping",
                icon = Icons.Default.CleaningServices,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToTasks
            )
            StatCard(
                title = "Flagged",
                value = "$flaggedReviews",
                subtitle = "Issue Tracker",
                icon = Icons.Default.ReportProblem,
                modifier = Modifier.weight(1f),
                tint = if (flaggedReviews > 0) StatusRedText else RoyalBlue,
                onClick = onNavigateToReviewTracker
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Quick Actions & Workspaces",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 1: Room Matrix & Availability",
            description = "View floor plans, filter status, manage room directory",
            icon = Icons.Default.MeetingRoom,
            onClick = onNavigateToRooms
        )
        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 2: Guest Directory",
            description = "Register guest IC/Passport, contact details & VIP preferences",
            icon = Icons.Default.People,
            onClick = onNavigateToGuests
        )
        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 3: Reservations & Add-Ons",
            description = "Manage bookings, extra beds, breakfast add-ons",
            icon = Icons.Default.BookOnline,
            onClick = onNavigateToReservations
        )
        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 4: Check-In / Check-Out",
            description = "Keycard assignment, stay tracking & guest reviews",
            icon = Icons.Default.Hotel,
            onClick = onNavigateToStays
        )
        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 5: Housekeeping & Task Tracker",
            description = "Staff assignment, priority levels & flagged review fixes",
            icon = Icons.AutoMirrored.Filled.Assignment,
            onClick = onNavigateToTasks
        )
        Spacer(modifier = Modifier.height(10.dp))

        QuickActionButton(
            title = "Module 6: Billing & Invoices",
            description = "Room total, add-ons, late checkout fee calculation",
            icon = Icons.Default.Receipt,
            onClick = onNavigateToBilling
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = RoyalBlue,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderGrey),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorderGrey)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
