package com.example.miniproject.ui.screens.stays

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.model.ReservationWithDetails
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.local.model.StayWithDetails
import com.example.miniproject.ui.components.BlockedDeleteDialog
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberBg
import com.example.miniproject.ui.theme.StatusAmberText
import com.example.miniproject.ui.theme.StatusGreenBg
import com.example.miniproject.ui.theme.StatusGreenText
import com.example.miniproject.ui.theme.StatusRedBg
import com.example.miniproject.ui.theme.StatusRedText
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaysScreen(
    appContainer: AppContainer,
    onNavigateToBilling: () -> Unit = {},
    onNavigateToReviewTracker: () -> Unit = {},
    viewModel: StaysViewModel = viewModel(factory = StaysViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showCheckInDialog by remember { mutableStateOf(false) }
    var targetReservation by remember { mutableStateOf<ReservationWithDetails?>(null) }
    var confirmedStayCheckIn by remember { mutableStateOf<com.example.miniproject.data.local.entity.StayCheckInEntity?>(null) }
    var confirmedStayRoomNumber by remember { mutableStateOf("") }

    var showCheckOutConfirmDialog by remember { mutableStateOf(false) }
    var targetStayToCheckOut by remember { mutableStateOf<StayWithDetails?>(null) }
    var completedCheckOutInvoice by remember { mutableStateOf<com.example.miniproject.data.local.entity.InvoicePaymentEntity?>(null) }
    var completedStayForReview by remember { mutableStateOf<StayWithDetails?>(null) }

    var showExtendDialog by remember { mutableStateOf(false) }
    var targetStayToExtend by remember { mutableStateOf<StayWithDetails?>(null) }

    var showSwapDialog by remember { mutableStateOf(false) }
    var targetStayToSwap by remember { mutableStateOf<StayWithDetails?>(null) }

    var showReviewDialog by remember { mutableStateOf(false) }
    var targetStayToReview by remember { mutableStateOf<StayWithDetails?>(null) }

    var stayToDelete by remember { mutableStateOf<StayWithDetails?>(null) }
    var blockedDeleteMsg by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val successMsg = uiState.successMessage
    val errorMsg = uiState.errorMessage

    LaunchedEffect(successMsg) {
        if (!successMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(successMsg)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(errorMsg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search stay guest, room, keycard, ID...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = CardBorderGrey
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Branch Filter Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val branches = listOf("All Branches", "Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
                items(branches) { branch ->
                    val selected = uiState.selectedBranchFilter == branch
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setBranchFilter(branch) },
                        label = {
                            Text(
                                text = branch,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Check-Out Watch Clock Simulator Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFF59E0B))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = StatusAmberText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Check-Out Watch Clock Simulator: ${uiState.simulatedTime}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = StatusAmberText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.simulatedTime == LocalTime.of(10, 0),
                                onClick = { viewModel.setSimulatedTime(LocalTime.of(10, 0)) },
                                label = {
                                    Text(
                                        text = "10:00 AM Normal",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StatusGreenBg)
                            )
                        }
                        item {
                            FilterChip(
                                selected = uiState.simulatedTime == LocalTime.of(11, 45),
                                onClick = { viewModel.setSimulatedTime(LocalTime.of(11, 45)) },
                                label = {
                                    Text(
                                        text = "11:45 AM Warning",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StatusAmberBg)
                            )
                        }
                        item {
                            FilterChip(
                                selected = uiState.simulatedTime == LocalTime.of(12, 30),
                                onClick = { viewModel.setSimulatedTime(LocalTime.of(12, 30)) },
                                label = {
                                    Text(
                                        text = "12:30 PM Overdue",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StatusRedBg)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-Tabs
            val subTabs = listOf("In-house", "Arriving", "Check-Out Watch", "Past")
            val selectedTabIndex = subTabs.indexOf(uiState.selectedSubTab).coerceAtLeast(0)

            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = RoyalBlue,
                edgePadding = 0.dp
            ) {
                subTabs.forEachIndexed { index, tabTitle ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { viewModel.setSelectedSubTab(tabTitle) },
                        text = {
                            Text(
                                text = tabTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (uiState.selectedSubTab) {
                "In-house" -> {
                    // Active Stays
                    val activeStays = uiState.stays.filter { it.stayStatus.equals("Checked-In", true) || it.stayStatus.equals("In-House", true) }
                    if (activeStays.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No active in-house guests.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(activeStays) { stay ->
                                StayCard(
                                    stay = stay,
                                    simulatedTime = uiState.simulatedTime,
                                    onCheckOut = { viewModel.performCheckOut(stay) {} },
                                    onExtend = {
                                        targetStayToExtend = stay
                                        showExtendDialog = true
                                    },
                                    onSwap = {
                                        targetStayToSwap = stay
                                        showSwapDialog = true
                                    },
                                    onDelete = {
                                        viewModel.requestDeleteStay(
                                            stay = stay,
                                            onBlocked = { msg -> blockedDeleteMsg = msg },
                                            onConfirmNeeded = { stayToDelete = stay }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                "Arriving" -> {
                    // Arriving Confirmed Bookings
                    if (uiState.arrivingReservations.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No confirmed arrivals ready for check-in.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(uiState.arrivingReservations) { res ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CardBorderGrey)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Hotel,
                                                    contentDescription = null,
                                                    tint = RoyalBlue,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Arriving: Room ${res.roomNumber}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Guest: ${res.guestName} (${res.guestIc})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Dates: ${res.checkInDate} to ${res.checkOutDate} (${res.numGuests} guests)",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                targetReservation = res
                                                showCheckInDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                            shape = RoundedCornerShape(18.dp)
                                        ) {
                                            Text("Check In", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Check-Out Watch" -> {
                    // Check-Out Watch Alert Monitor
                    val activeStays = uiState.stays.filter { it.stayStatus.equals("Checked-In", true) || it.stayStatus.equals("In-House", true) }
                    if (activeStays.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No active stays to monitor for check-out.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(activeStays) { stay ->
                                CheckOutWatchCard(
                                    stay = stay,
                                    simulatedTime = uiState.simulatedTime,
                                    onCheckOut = { viewModel.performCheckOut(stay) {} }
                                )
                            }
                        }
                    }
                }

                "Past" -> {
                    // Checked-Out Stays
                    val pastStays = uiState.stays.filter { it.stayStatus.equals("Checked-Out", true) }
                    if (pastStays.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No past stay history.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(pastStays) { stay ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CardBorderGrey)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Past Stay #${stay.stayId} · Room ${stay.roomNumber}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                StatusPill(status = stay.stayStatus)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Guest: ${stay.guestName} (${stay.guestPhone})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "In: ${stay.actualCheckInTime} | Out: ${stay.actualCheckOutTime ?: "N/A"}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row {
                                            IconButton(
                                                onClick = {
                                                    targetStayToReview = stay
                                                    showReviewDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.RateReview,
                                                    contentDescription = "Submit Guest Review",
                                                    tint = RoyalBlue
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    viewModel.requestDeleteStay(
                                                        stay = stay,
                                                        onBlocked = { msg -> blockedDeleteMsg = msg },
                                                        onConfirmNeeded = { stayToDelete = stay }
                                                    )
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Stay",
                                                    tint = MaterialTheme.colorScheme.error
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
    }

    // Check-In Dialog (Process 4.1 Automated Check-In)
    if (showCheckInDialog && targetReservation != null) {
        val res = targetReservation!!
        var keyCardNo by remember { mutableStateOf("KC-${res.roomNumber}A") }
        var selectedRoomForCheckIn by remember { mutableLongStateOf(res.roomId) }
        var isSwapDropdownExpanded by remember { mutableStateOf(false) }

        val currentAssignedRoom = uiState.availableRooms.find { it.roomId == selectedRoomForCheckIn }
        val currentRoomStatus = currentAssignedRoom?.roomStatus ?: "Available"
        val isRoomCleanAndAvailable = currentRoomStatus.equals("Available", ignoreCase = true)

        AlertDialog(
            onDismissRequest = { showCheckInDialog = false },
            title = { Text("Automated Check-In · Guest ${res.guestName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Pre-loaded Reservation Details:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Guest Name: ${res.guestName} (${res.guestIc})", fontSize = 13.sp)
                    Text("Branch: ${res.branchName}", fontSize = 13.sp)
                    Text("Category: ${res.categoryName} · Room ${res.roomNumber}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Stay Dates: ${res.checkInDate} to ${res.checkOutDate} (${res.numGuests} guests)", fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Assigned Room Status: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        StatusPill(status = currentRoomStatus)
                    }

                    if (!isRoomCleanAndAvailable) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StatusRedBg,
                            border = BorderStroke(1.dp, StatusRedText)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Room ${res.roomNumber} is currently $currentRoomStatus and cannot be checked in until Housekeeping clears it.",
                                    color = StatusRedText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Reassign to another available room below:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)

                                Spacer(modifier = Modifier.height(4.dp))
                                ExposedDropdownMenuBox(
                                    expanded = isSwapDropdownExpanded,
                                    onExpandedChange = { isSwapDropdownExpanded = !isSwapDropdownExpanded }
                                ) {
                                    val r = uiState.availableRooms.find { it.roomId == selectedRoomForCheckIn }
                                    val display = if (r != null) "Room ${r.roomNumber} (${r.categoryName})" else "Select Free Available Room"
                                    OutlinedTextField(
                                        value = display,
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isSwapDropdownExpanded) },
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = isSwapDropdownExpanded,
                                        onDismissRequest = { isSwapDropdownExpanded = false }
                                    ) {
                                        uiState.availableRooms.forEach { room ->
                                            DropdownMenuItem(
                                                text = { Text("Room ${room.roomNumber} (${room.categoryName}) — ${room.roomStatus}") },
                                                onClick = {
                                                    selectedRoomForCheckIn = room.roomId
                                                    isSwapDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = keyCardNo,
                        onValueChange = { keyCardNo = it },
                        label = { Text("Assign Keycard Number *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalResToUse = if (selectedRoomForCheckIn != res.roomId) res.copy(roomId = selectedRoomForCheckIn) else res
                        viewModel.performCheckIn(
                            reservation = finalResToUse,
                            keyCardNo = keyCardNo,
                            onSuccess = { stay ->
                                showCheckInDialog = false
                                confirmedStayCheckIn = stay
                                confirmedStayRoomNumber = res.roomNumber
                            }
                        )
                    },
                    enabled = !uiState.isCheckingIn && isRoomCleanAndAvailable,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(if (uiState.isCheckingIn) "Checking In..." else "Confirm Check-In")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Extend Stay Dialog
    if (showExtendDialog && targetStayToExtend != null) {
        val stay = targetStayToExtend!!
        var newCheckOutDate by remember { mutableStateOf(stay.checkOutDate) }
        var extendError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showExtendDialog = false },
            title = { Text("Extend Stay for Room ${stay.roomNumber}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Guest: ${stay.guestName}")
                    Text("Current Check-Out Date: ${stay.checkOutDate}")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newCheckOutDate,
                        onValueChange = {
                            newCheckOutDate = it
                            extendError = null
                        },
                        label = { Text("New Check-Out Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    InlineErrorText(message = extendError)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.extendStay(
                            stay = stay,
                            newCheckOutDate = newCheckOutDate,
                            onSuccess = { showExtendDialog = false }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Save Extension")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExtendDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Room Swap Dialog
    if (showSwapDialog && targetStayToSwap != null) {
        val stay = targetStayToSwap!!
        var selectedNewRoomId by remember { mutableLongStateOf(uiState.availableRooms.firstOrNull()?.roomId ?: 0L) }
        var roomExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showSwapDialog = false },
            title = { Text("Swap Room for Guest ${stay.guestName}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Current Room: Room ${stay.roomNumber}")
                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.availableRooms.isEmpty()) {
                        Text("No other available rooms for swap.", color = StatusRedText)
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = roomExpanded,
                            onExpandedChange = { roomExpanded = !roomExpanded }
                        ) {
                            val r = uiState.availableRooms.find { it.roomId == selectedNewRoomId }
                            val display = if (r != null) "Room ${r.roomNumber} (${r.categoryName})" else "Select New Room"
                            OutlinedTextField(
                                value = display,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Available Room") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = roomExpanded,
                                onDismissRequest = { roomExpanded = false }
                            ) {
                                uiState.availableRooms.forEach { room ->
                                    DropdownMenuItem(
                                        text = { Text("Room ${room.roomNumber} (${room.categoryName})") },
                                        onClick = {
                                            selectedNewRoomId = room.roomId
                                            roomExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedNewRoomId != 0L) {
                            viewModel.roomSwap(
                                stay = stay,
                                newRoomId = selectedNewRoomId,
                                onSuccess = { showSwapDialog = false }
                            )
                        }
                    },
                    enabled = selectedNewRoomId != 0L,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Confirm Room Swap")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwapDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Submit Guest Review Dialog
    if (showReviewDialog && targetStayToReview != null) {
        val stay = targetStayToReview!!
        var starRating by remember { mutableIntStateOf(5) }
        var issueCategory by remember { mutableStateOf("None") }
        var reviewComment by remember { mutableStateOf("") }
        var categoryExpanded by remember { mutableStateOf(false) }
        var commentError by remember { mutableStateOf<String?>(null) }

        val issueOptions = listOf("None", "Air-Cond", "Plumbing", "Cleanliness", "Maintenance")

        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Submit Post-Stay Review (Room ${stay.roomNumber})", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Star Rating (1 to 5):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { starRating = star }) {
                                Icon(
                                    imageVector = if (star <= starRating) Icons.Default.Star else Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = if (star <= starRating) Color(0xFFD97706) else Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Issue Category
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = issueCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Issue Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            issueOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        issueCategory = opt
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("Guest Review Comment (Optional)") },
                        placeholder = { Text("Share your feedback (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    InlineErrorText(message = commentError)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitGuestReview(
                            stayId = stay.stayId,
                            roomId = stay.roomId,
                            starRating = starRating,
                            issueCategory = issueCategory,
                            reviewComment = reviewComment,
                            onSuccess = { showReviewDialog = false }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Submit Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirm Delete Dialog
    stayToDelete?.let { stay ->
        ConfirmDeleteDialog(
            title = "Delete Stay #${stay.stayId}?",
            message = "Are you sure you want to delete stay record #${stay.stayId} for Guest ${stay.guestName}?",
            onConfirm = {
                viewModel.confirmDeleteStay(stay)
                stayToDelete = null
            },
            onDismiss = { stayToDelete = null }
        )
    }

    // Blocked Delete Dialog
    blockedDeleteMsg?.let { msg ->
        BlockedDeleteDialog(
            message = msg,
            onDismiss = { blockedDeleteMsg = null }
        )
    }

    // Unpaid Check-Out Blocked Dialog
    uiState.unpaidCheckOutError?.let { info ->
        val formattedAmount = String.format(java.util.Locale.US, "%.2f", info.grandTotal)
        AlertDialog(
            onDismissRequest = { viewModel.clearUnpaidCheckOutError() },
            title = { Text("Check-Out Blocked: Payment Required", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = {
                Column {
                    Text("Room ${info.roomNumber} (Stay #${info.stayId}) has an unpaid invoice balance.", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Amount Due: RM $formattedAmount", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalBlue)
                    Text("Payment Status: ${info.paymentStatus}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Guest must settle payment in the Billing module before staff can process check-out.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearUnpaidCheckOutError()
                        onNavigateToBilling()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Go to Billing")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearUnpaidCheckOutError() }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun StayCard(
    stay: StayWithDetails,
    simulatedTime: LocalTime,
    onCheckOut: () -> Unit,
    onExtend: () -> Unit,
    onSwap: () -> Unit,
    onDelete: () -> Unit
) {
    val isWarning = simulatedTime >= LocalTime.of(11, 30) && simulatedTime <= LocalTime.of(12, 0)
    val isOverdue = simulatedTime > LocalTime.of(12, 0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderGrey)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Room ${stay.roomNumber}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPill(status = stay.stayStatus)
                }

                if (isOverdue) {
                    StatusPill(status = "Overdue")
                } else if (isWarning) {
                    StatusPill(status = "Pending")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Guest: ${stay.guestName} (${stay.guestPhone}) · Keycard: ${stay.keyCardNo}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Check-In: ${stay.actualCheckInTime} | Expected Out: ${stay.checkOutDate}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onExtend,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Extend", fontSize = 11.sp, color = RoyalBlue)
                    }
                    OutlinedButton(
                        onClick = onSwap,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Swap", fontSize = 11.sp, color = RoyalBlue)
                    }
                }

                Button(
                    onClick = onCheckOut,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isOverdue) StatusRedText else RoyalBlue),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Check Out", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CheckOutWatchCard(
    stay: StayWithDetails,
    simulatedTime: LocalTime,
    onCheckOut: () -> Unit
) {
    val isWarning = simulatedTime >= LocalTime.of(11, 30) && simulatedTime <= LocalTime.of(12, 0)
    val isOverdue = simulatedTime > LocalTime.of(12, 0)

    val cardBg = when {
        isOverdue -> StatusRedBg
        isWarning -> StatusAmberBg
        else -> Color.White
    }

    val borderColor = when {
        isOverdue -> Color(0xFFEF4444)
        isWarning -> Color(0xFFF59E0B)
        else -> CardBorderGrey
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOverdue || isWarning) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isOverdue) StatusRedText else if (isWarning) StatusAmberText else StatusGreenText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Room ${stay.roomNumber} - ${stay.guestName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                StatusPill(
                    status = when {
                        isOverdue -> "Overdue"
                        isWarning -> "Warning"
                        else -> "Available"
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (isOverdue) {
                Text(
                    text = "OVERDUE (> 12:00 PM): RM 30.00 Late Check-Out Fee will apply automatically.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusRedText
                )
            } else if (isWarning) {
                Text(
                    text = "WARNING (>= 11:30 AM): Approaching standard 12:00 PM check-out deadline.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusAmberText
                )
            } else {
                Text(
                    text = "Departing Today (Check-Out Date: ${stay.checkOutDate})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onCheckOut,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (isOverdue) StatusRedText else RoyalBlue),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Process Check-Out Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
