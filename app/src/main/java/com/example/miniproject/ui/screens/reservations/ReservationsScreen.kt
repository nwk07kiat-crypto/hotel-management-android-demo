package com.example.miniproject.ui.screens.reservations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookOnline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.data.local.model.ReservationWithDetails
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.ui.components.BlockedDeleteDialog
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.components.SunnyDatePickerDialog
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberText
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationsScreen(
    appContainer: AppContainer,
    viewModel: ReservationsViewModel = viewModel(factory = ReservationsViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showAddEditDialog by remember { mutableStateOf(false) }
    var resToEdit by remember { mutableStateOf<ReservationWithDetails?>(null) }

    var resToDelete by remember { mutableStateOf<ReservationWithDetails?>(null) }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    resToEdit = null
                    showAddEditDialog = true
                },
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Reservation")
            }
        }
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
                placeholder = { Text("Search booking ID, guest, room...") },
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

            // Status Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "Confirmed", "Checked-In", "Checked-Out", "Cancelled")
                items(filters) { status ->
                    val selected = uiState.selectedStatusFilter == status
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setStatusFilter(status) },
                        label = {
                            Text(
                                text = status,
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

            // Reservations List
            if (uiState.reservations.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No reservation records found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.reservations) { res ->
                        var addOnsList by remember { mutableStateOf<List<ReservationAddOnItem>>(emptyList()) }

                        LaunchedEffect(res.reservationId) {
                            addOnsList = viewModel.getReservationAddOns(res.reservationId)
                        }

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
                                            imageVector = Icons.Default.BookOnline,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Booking #${res.reservationId} · Room ${res.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusPill(status = res.bookingStatus)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Guest: ${res.guestName} (${res.guestIc})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Dates: ${res.checkInDate} to ${res.checkOutDate} (${res.numGuests} guests)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Category: ${res.categoryName} · RM ${"%.2f".format(res.baseRate)}/night",
                                        fontSize = 12.sp,
                                        color = RoyalBlue
                                    )

                                    if (addOnsList.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFEFF6FF),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = "Add-Ons:",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RoyalBlue
                                                )
                                                addOnsList.forEach { item ->
                                                    Text(
                                                        text = "• ${item.addOnName} x${item.quantity} (RM ${"%.2f".format(item.unitPrice * item.quantity)})",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = {
                                            resToEdit = res
                                            showAddEditDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Reservation",
                                            tint = RoyalBlue
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.requestDeleteReservation(
                                                reservation = res,
                                                onBlocked = { msg -> blockedDeleteMsg = msg },
                                                onConfirmNeeded = { resToDelete = res }
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Reservation",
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

    // Add / Edit Reservation Dialog
    if (showAddEditDialog) {
        var dialogError by remember { mutableStateOf<String?>(null) }
        AddEditReservationDialog(
            existingRes = resToEdit,
            guests = uiState.guests,
            rooms = uiState.rooms,
            addOns = uiState.addOns,
            dialogError = dialogError,
            onGetExistingAddOns = { resId -> viewModel.getReservationAddOns(resId) },
            onDismiss = {
                showAddEditDialog = false
                resToEdit = null
            },
            onSave = { guestId, roomId, checkIn, checkOut, numGuests, status, addOnQtys ->
                viewModel.saveReservation(
                    reservationId = resToEdit?.reservationId ?: 0L,
                    guestId = guestId,
                    roomId = roomId,
                    checkInDate = checkIn,
                    checkOutDate = checkOut,
                    numGuests = numGuests,
                    bookingStatus = status,
                    addOnQuantities = addOnQtys,
                    onSuccess = {
                        showAddEditDialog = false
                        resToEdit = null
                        dialogError = null
                    },
                    onError = { err ->
                        dialogError = err
                    }
                )
            }
        )
    }

    // Confirm Delete Dialog
    resToDelete?.let { res ->
        ConfirmDeleteDialog(
            title = "Delete Reservation #${res.reservationId}?",
            message = "Are you sure you want to delete reservation #${res.reservationId} for Guest ${res.guestName} (Room ${res.roomNumber})?",
            onConfirm = {
                val targetRes = res
                resToDelete = null
                resToEdit = null
                viewModel.confirmDeleteReservation(targetRes)
            },
            onDismiss = { resToDelete = null }
        )
    }

    // Blocked Delete Dialog
    blockedDeleteMsg?.let { msg ->
        BlockedDeleteDialog(
            message = msg,
            onDismiss = { blockedDeleteMsg = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditReservationDialog(
    existingRes: ReservationWithDetails?,
    guests: List<GuestEntity>,
    rooms: List<RoomWithCategory>,
    addOns: List<AddOnEntity>,
    dialogError: String? = null,
    onGetExistingAddOns: suspend (Long) -> List<ReservationAddOnItem>,
    onDismiss: () -> Unit,
    onSave: (
        guestId: Long,
        roomId: Long,
        checkInDate: String,
        checkOutDate: String,
        numGuests: Int,
        bookingStatus: String,
        addOnQuantities: Map<String, Int>
    ) -> Unit
) {
    var selectedGuestId by remember { mutableLongStateOf(existingRes?.guestId ?: guests.firstOrNull()?.guestId ?: 0L) }
    var selectedRoomId by remember { mutableLongStateOf(existingRes?.roomId ?: rooms.firstOrNull()?.roomId ?: 0L) }

    var checkInDate by remember { mutableStateOf(existingRes?.checkInDate ?: LocalDate.now().toString()) }
    var checkOutDate by remember { mutableStateOf(existingRes?.checkOutDate ?: LocalDate.now().plusDays(1).toString()) }
    var numGuests by remember { mutableIntStateOf(existingRes?.numGuests ?: 1) }
    var bookingStatus by remember { mutableStateOf(existingRes?.bookingStatus ?: "Confirmed") }

    var addOnMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    LaunchedEffect(existingRes) {
        if (existingRes != null) {
            val existingAddOns = onGetExistingAddOns(existingRes.reservationId)
            val map = mutableMapOf<String, Int>()
            existingAddOns.forEach { map[it.addOnCode] = it.quantity }
            addOnMap = map
        }
    }

    var guestExpanded by remember { mutableStateOf(false) }
    var roomExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var showCheckInPicker by remember { mutableStateOf(false) }
    var showCheckOutPicker by remember { mutableStateOf(false) }

    var guestError by remember { mutableStateOf<String?>(null) }
    var roomError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    val selectedRoom = rooms.find { it.roomId == selectedRoomId }
    val baseMaxOccupancy = selectedRoom?.maxOccupancy ?: 2
    val hardMaxOccupancy = minOf(6, baseMaxOccupancy + 2)
    val requiredExtraBeds = (numGuests - baseMaxOccupancy).coerceAtLeast(0)

    LaunchedEffect(numGuests, selectedRoomId, addOns) {
        val updatedMap = addOnMap.toMutableMap()
        addOns.forEach { addOn ->
            val code = addOn.addOnCode
            val upperCode = code.uppercase()
            val isExtraBed = upperCode in listOf("ADD01", "BED_EXTRA") || addOn.addOnName.contains("Extra Bed", true)
            val isBreakfast = upperCode in listOf("BREAKFAST", "ADD02") || addOn.addOnName.contains("Breakfast", true)
            val isShuttle = upperCode in listOf("ADD03", "SHUTTLE") || addOn.addOnName.contains("Shuttle", true)
            val isEarlyCheckIn = upperCode in listOf("ADD04", "EARLY_CHECKIN") || addOn.addOnName.contains("Early Check-In", true)

            val minQty = if (isExtraBed) requiredExtraBeds else 0
            val maxQty = when {
                isExtraBed -> 2
                isBreakfast -> numGuests
                isShuttle -> 2
                isEarlyCheckIn -> 1
                else -> 99
            }
            val currentQty = updatedMap[code] ?: 0
            val clamped = currentQty.coerceIn(minQty, maxQty)
            if (clamped > 0 || minQty > 0) {
                updatedMap[code] = clamped
            } else {
                updatedMap.remove(code)
            }
        }
        addOnMap = updatedMap
    }

    val statusOptions = listOf("Confirmed", "Checked-In", "Checked-Out", "Cancelled")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingRes == null) "Create Reservation" else "Edit Booking #${existingRes.reservationId}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Select Guest Dropdown
                ExposedDropdownMenuBox(
                    expanded = guestExpanded,
                    onExpandedChange = { guestExpanded = !guestExpanded }
                ) {
                    val g = guests.find { it.guestId == selectedGuestId }
                    val display = if (g != null) "${g.fullName} (${g.icPassportNo})" else "Select Guest"
                    OutlinedTextField(
                        value = display,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Guest *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = guestExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = guestExpanded,
                        onDismissRequest = { guestExpanded = false }
                    ) {
                        guests.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.fullName} - ${item.icPassportNo}") },
                                onClick = {
                                    selectedGuestId = item.guestId
                                    guestExpanded = false
                                    guestError = null
                                }
                            )
                        }
                    }
                }
                InlineErrorText(message = guestError)

                Spacer(modifier = Modifier.height(10.dp))

                // Select Room Dropdown
                ExposedDropdownMenuBox(
                    expanded = roomExpanded,
                    onExpandedChange = { roomExpanded = !roomExpanded }
                ) {
                    val r = rooms.find { it.roomId == selectedRoomId }
                    val display = if (r != null) "Room ${r.roomNumber} (${r.categoryName} · ${r.roomStatus})" else "Select Room"
                    OutlinedTextField(
                        value = display,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Room *") },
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
                        rooms.forEach { item ->
                            val statusExtra = if (item.roomStatus.equals("Maintenance", ignoreCase = true)) " - Maintenance (Unavailable)" else " · ${item.roomStatus}"
                            DropdownMenuItem(
                                text = { Text("Room ${item.roomNumber} (${item.categoryName}$statusExtra)") },
                                onClick = {
                                    selectedRoomId = item.roomId
                                    roomExpanded = false
                                    roomError = null
                                }
                            )
                        }
                    }
                }
                InlineErrorText(message = roomError)

                Spacer(modifier = Modifier.height(10.dp))

                // Dates with Interactive DatePickers
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, RoyalBlue),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showCheckInPicker = true }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Check-In 📅", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(checkInDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, RoyalBlue),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showCheckOutPicker = true }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Check-Out 📅", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(checkOutDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }
                }
                InlineErrorText(message = dateError)

                if (showCheckInPicker) {
                    SunnyDatePickerDialog(
                        initialDateStr = checkInDate,
                        minDateStr = LocalDate.now().toString(),
                        onDateSelected = { selected ->
                            checkInDate = selected
                            val inD = LocalDate.parse(selected)
                            val outD = try { LocalDate.parse(checkOutDate) } catch (_: Exception) { inD.plusDays(1) }
                            if (!outD.isAfter(inD)) {
                                checkOutDate = inD.plusDays(1).toString()
                            }
                        },
                        onDismiss = { showCheckInPicker = false }
                    )
                }

                if (showCheckOutPicker) {
                    val minOutStr = try { LocalDate.parse(checkInDate).plusDays(1).toString() } catch (_: Exception) { LocalDate.now().plusDays(1).toString() }
                    SunnyDatePickerDialog(
                        initialDateStr = checkOutDate,
                        minDateStr = minOutStr,
                        onDateSelected = { selected ->
                            checkOutDate = selected
                        },
                        onDismiss = { showCheckOutPicker = false }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Num Guests & Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Num Guests (Hard Max $hardMaxOccupancy):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { if (numGuests > 1) numGuests-- }) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("$numGuests", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { if (numGuests < hardMaxOccupancy) numGuests++ }) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Status Dropdown
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = bookingStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .width(140.dp),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statusOptions.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        bookingStatus = status
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Add-Ons & Mandatory Extra Beds:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                Spacer(modifier = Modifier.height(6.dp))

                addOns.forEach { addOn ->
                    val code = addOn.addOnCode.uppercase()
                    val isExtraBed = code == "ADD01" || code == "BED_EXTRA" || addOn.addOnName.contains("Extra Bed", true)
                    val isBreakfast = code == "BREAKFAST" || code == "ADD02" || addOn.addOnName.contains("Breakfast", true)
                    val isShuttle = code == "ADD03" || code == "SHUTTLE" || addOn.addOnName.contains("Shuttle", true)
                    val isEarlyCheckIn = code == "ADD04" || code == "EARLY_CHECKIN" || addOn.addOnName.contains("Early Check-In", true)

                    val maxQty = when {
                        isExtraBed -> 2
                        isBreakfast -> numGuests
                        isShuttle -> 2
                        isEarlyCheckIn -> 1
                        else -> 99
                    }
                    val minQty = if (isExtraBed) requiredExtraBeds else 0
                    val qty = (addOnMap[addOn.addOnCode] ?: 0).coerceIn(minQty, maxQty)
                    val subtotal = qty * addOn.unitPrice

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = addOn.addOnName, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "RM ${"%.2f".format(addOn.unitPrice)} each${if (qty > 0) " · Subtotal: RM ${"%.2f".format(subtotal)}" else ""}",
                                fontSize = 11.sp,
                                fontWeight = if (qty > 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (qty > 0) RoyalBlue else Color.Gray
                            )
                            if (isExtraBed) {
                                Text(
                                    text = "Max 2 extra beds per room${if (requiredExtraBeds > 0) " (Mandatory min. $requiredExtraBeds)" else ""}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusAmberText
                                )
                            } else if (isBreakfast) {
                                Text(
                                    text = "Max $numGuests (1 per guest)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            } else if (isShuttle) {
                                Text(
                                    text = "Max 2 trips per stay",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            } else if (isEarlyCheckIn) {
                                Text(
                                    text = "Max 1 per stay",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    if (qty > minQty) {
                                        val newQty = qty - 1
                                        addOnMap = if (newQty > 0 || minQty > 0) addOnMap + (addOn.addOnCode to newQty) else addOnMap - addOn.addOnCode
                                    }
                                },
                                enabled = qty > minQty
                            ) {
                                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("$qty", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = {
                                    if (qty < maxQty) {
                                        val newQty = qty + 1
                                        addOnMap = addOnMap + (addOn.addOnCode to newQty)
                                    }
                                },
                                enabled = qty < maxQty
                            ) {
                                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                InlineErrorText(message = dialogError ?: dateError ?: roomError ?: guestError)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var isValid = true
                    if (selectedGuestId == 0L) {
                        guestError = "Guest is required."
                        isValid = false
                    }
                    if (selectedRoomId == 0L) {
                        roomError = "Room is required."
                        isValid = false
                    }
                    if (checkOutDate <= checkInDate) {
                        dateError = "Check-Out date must be strictly after Check-In date."
                        isValid = false
                    }
                    if (isValid) {
                        onSave(
                            selectedGuestId,
                            selectedRoomId,
                            checkInDate,
                            checkOutDate,
                            numGuests,
                            bookingStatus,
                            addOnMap
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
