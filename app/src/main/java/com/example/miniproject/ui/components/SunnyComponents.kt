package com.example.miniproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberBg
import com.example.miniproject.ui.theme.StatusAmberText
import com.example.miniproject.ui.theme.StatusGreenBg
import com.example.miniproject.ui.theme.StatusGreenText
import com.example.miniproject.ui.theme.StatusGreyBg
import com.example.miniproject.ui.theme.StatusGreyText
import com.example.miniproject.ui.theme.StatusRedBg
import com.example.miniproject.ui.theme.StatusRedText
import com.example.miniproject.ui.theme.SunnyYellow

/**
 * Reusable Status Pill for Room, Reservation, Task, Stay, and Payment statuses.
 */
@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.trim().lowercase()) {
        "available", "confirmed", "paid", "completed", "resolved" -> StatusGreenBg to StatusGreenText
        "occupied", "urgent", "cancelled", "overdue" -> StatusRedBg to StatusRedText
        "dirty", "pending", "in progress", "high" -> StatusAmberBg to StatusAmberText
        "maintenance", "medium", "low", "void", "checked-out" -> StatusGreyBg to StatusGreyText
        "checked-in" -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
        else -> StatusGreyBg to StatusGreyText
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Inline field error validation message component.
 */
@Composable
fun InlineErrorText(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (!message.isNullOrBlank()) {
        val nonNullMsg: String = message
        Row(
            modifier = modifier.padding(top = 4.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = nonNullMsg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp
            )
        }
    }
}

/**
 * Dialog to confirm deletion action matching safety rules.
 */
@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(text = "Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}

/**
 * Dialog to inform user when deletion is blocked by business logic.
 */
@Composable
fun BlockedDeleteDialog(
    title: String = "Action Blocked",
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = StatusRedText,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Understand", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Standard Top Bar with Sunny Hotel branding and role badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunnyTopBar(
    title: String,
    modifier: Modifier = Modifier,
    currentRole: String? = null,
    backAction: (() -> Unit)? = null,
    onSwitchRole: (() -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = RoyalBlue,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        navigationIcon = {
            if (backAction != null) {
                IconButton(onClick = backAction) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            } else {
                Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                    Icon(
                        imageVector = Icons.Default.Hotel,
                        contentDescription = null,
                        tint = SunnyYellow,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        actions = {
            if (!currentRole.isNullOrBlank()) {
                val roleName: String = currentRole
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (onSwitchRole != null) Modifier.clickable { onSwitchRole() } else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = roleName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    )
}
