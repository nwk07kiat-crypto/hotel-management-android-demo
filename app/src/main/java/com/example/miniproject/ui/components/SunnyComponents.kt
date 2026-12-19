package com.example.miniproject.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.ui.theme.CardBorderGrey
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
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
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
    onLogout: (() -> Unit)? = null,
    onSwitchRole: (() -> Unit)? = null
) {
    val logoutAction = onLogout ?: onSwitchRole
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f)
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

                    if (logoutAction != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { logoutAction() }
                        ) {
                            Text(
                                text = "Logout",
                                color = RoyalBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    )
}

/**
 * Reusable Branch-Gated Live Room Availability Matrix Section for both Staff and Customer screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomMatrixSection(
    selectedBranch: String?,
    onBranchSelected: (String?) -> Unit,
    selectedFloor: Int?,
    onFloorSelected: (Int?) -> Unit,
    rooms: List<RoomWithCategory>,
    confirmedReservationsRoomIds: Set<Long> = emptySet(),
    onRoomTileClick: (RoomWithCategory) -> Unit,
    onAddRoomClick: (() -> Unit)? = null,
    onDeleteRoomClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var branchExpanded by remember { mutableStateOf(false) }
    val branches = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")

    Column(modifier = modifier.fillMaxWidth()) {
        // Mandatory Branch Selector Dropdown
        ExposedDropdownMenuBox(
            expanded = branchExpanded,
            onExpandedChange = { branchExpanded = !branchExpanded }
        ) {
            OutlinedTextField(
                value = selectedBranch ?: "Select a branch",
                onValueChange = {},
                readOnly = true,
                label = { Text("Hotel Branch *", fontWeight = FontWeight.Bold) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = CardBorderGrey
                )
            )

            ExposedDropdownMenu(
                expanded = branchExpanded,
                onDismissRequest = { branchExpanded = false }
            ) {
                branches.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontWeight = FontWeight.Bold) },
                        onClick = {
                            onBranchSelected(option)
                            branchExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedBranch == null) {
            // Mandatory Branch Prompt Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MeetingRoom,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Select a hotel branch above to view the live room availability matrix.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            // Render Add / Delete Room action buttons for Staff
            if (onAddRoomClick != null || onDeleteRoomClick != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onAddRoomClick != null) {
                        Button(
                            onClick = onAddRoomClick,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onAddRoomClick != null && onDeleteRoomClick != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (onDeleteRoomClick != null) {
                        OutlinedButton(
                            onClick = onDeleteRoomClick,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            // Render Live Matrix for Selected Branch
            val branchRooms = rooms.filter { room ->
                val matchesBranch = room.branchName.trim().equals(selectedBranch.trim(), ignoreCase = true)
                val matchesFloor = selectedFloor == null || room.floorNumber == selectedFloor
                matchesBranch && matchesFloor
            }

            // Floor Filter Tabs
            val floorTabs = listOf("All Floors", "Floor 1", "Floor 2", "Floor 3", "Floor 4")
            val selectedTabIndex = when (selectedFloor) {
                null -> 0
                1 -> 1
                2 -> 2
                3 -> 3
                4 -> 4
                else -> 0
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = RoyalBlue,
                edgePadding = 0.dp
            ) {
                floorTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            val floor = if (index == 0) null else index
                            onFloorSelected(floor)
                        },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status Legend
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { LegendDot(label = "Available", color = Color(0xFF10B981)) }
                item { LegendDot(label = "Occupied", color = Color(0xFFEF4444)) }
                item { LegendDot(label = "Dirty", color = Color(0xFFF59E0B)) }
                item { LegendDot(label = "Maintenance", color = Color(0xFF6B7280)) }
                item { LegendDot(label = "Reserved", color = RoyalBlue) }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-Column Color-Coded Room Grid
            if (branchRooms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No rooms found for $selectedBranch on selected floor.", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    items(branchRooms) { room ->
                        val (bgColor, textColor) = when (room.roomStatus.trim().lowercase()) {
                            "available" -> StatusGreenBg to Color(0xFF047857)
                            "occupied" -> StatusRedBg to Color(0xFFB91C1C)
                            "dirty" -> StatusAmberBg to Color(0xFFB45309)
                            else -> StatusGreyBg to Color(0xFF374151)
                        }

                        val hasConfirmedReservation = confirmedReservationsRoomIds.contains(room.roomId)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRoomTileClick(room) },
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, textColor.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Room ${room.roomNumber}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = room.categoryName,
                                    fontSize = 10.sp,
                                    color = textColor.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusPill(status = room.roomStatus)

                                if (hasConfirmedReservation) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFEFF6FF),
                                        border = BorderStroke(1.dp, RoyalBlue)
                                    ) {
                                        Text(
                                            text = "Reserved",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SunnyDatePickerDialog(
    initialDateStr: String,
    minDateStr: String = java.time.LocalDate.now().toString(),
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMillis = try {
        java.time.LocalDate.parse(initialDateStr).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }

    val minMillis = try {
        java.time.LocalDate.parse(minDateStr).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }

    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= (minMillis - 86400000L)
            }
        }
    )

    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    val selMillis = datePickerState.selectedDateMillis
                    if (selMillis != null) {
                        val selectedDate = java.time.Instant.ofEpochMilli(selMillis)
                            .atZone(java.time.ZoneOffset.UTC)
                            .toLocalDate()
                            .toString()
                        onDateSelected(selectedDate)
                    }
                    onDismiss()
                }
            ) {
                Text("OK", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = RoyalBlue)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        androidx.compose.material3.DatePicker(state = datePickerState)
    }
}
