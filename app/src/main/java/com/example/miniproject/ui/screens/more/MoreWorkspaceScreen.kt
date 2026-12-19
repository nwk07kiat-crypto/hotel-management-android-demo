package com.example.miniproject.ui.screens.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BookOnline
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusRedText

@Composable
fun MoreWorkspaceScreen(
    currentRole: String,
    onNavigateToReservations: () -> Unit,
    onNavigateToGuests: () -> Unit,
    onNavigateToBilling: () -> Unit,
    onNavigateToReviewTracker: () -> Unit,
    onLogout: () -> Unit,
    onSwitchRole: () -> Unit = onLogout
) {
    val logoutAction = onLogout

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Role Overview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CardBorderGrey)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEFF6FF),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Active Session Role",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$currentRole Role",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue
                    )
                }
                Surface(
                    modifier = Modifier.clickable { logoutAction() },
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalBlue,
                    border = null
                ) {
                    Text(
                        text = "Logout",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "System Workspaces",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        WorkspaceMenuItem(
            title = "Reservations & Add-Ons Directory",
            subtitle = "Booking history, date ranges, add-on codes",
            icon = Icons.Default.BookOnline,
            onClick = onNavigateToReservations
        )

        Spacer(modifier = Modifier.height(10.dp))

        WorkspaceMenuItem(
            title = "Guest Directory & Records",
            subtitle = "IC/Passport verification, contact data, VIP status",
            icon = Icons.Default.People,
            onClick = onNavigateToGuests
        )

        Spacer(modifier = Modifier.height(10.dp))

        WorkspaceMenuItem(
            title = "Billing & Payment Invoices",
            subtitle = "Grand total, extra fees, payment methods",
            icon = Icons.Default.Receipt,
            onClick = onNavigateToBilling
        )

        Spacer(modifier = Modifier.height(10.dp))

        WorkspaceMenuItem(
            title = "Problem Resolution Tracker",
            subtitle = "Staff assignment for flagged guest reviews",
            icon = Icons.Default.ReportProblem,
            iconTint = StatusRedText,
            onClick = onNavigateToReviewTracker
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WorkspaceMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color = RoyalBlue,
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
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
