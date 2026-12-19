package com.example.miniproject.ui.screens.rooms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.List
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.LiveRoomMatrixSection
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberBg
import com.example.miniproject.ui.theme.StatusAmberText
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomsScreen(
    appContainer: AppContainer,
    viewModel: RoomsViewModel = viewModel(factory = RoomsViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var roomToEdit by remember { mutableStateOf<RoomWithCategory?>(null) }

    var showCategoryEditDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<RoomCategoryEntity?>(null) }

    var showDetailSheet by remember { mutableStateOf(false) }
    var selectedRoomForDetail by remember { mutableStateOf<RoomWithCategory?>(null) }

    var showQuickBookSheet by remember { mutableStateOf(false) }
    var quickBookRoom by remember { mutableStateOf<RoomWithCategory?>(null) }

    var showAddRoomDialog by remember { mutableStateOf(false) }
    var showDeleteRoomDialog by remember { mutableStateOf(false) }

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
            // Header: Search & View Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search room no, category...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = CardBorderGrey
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(10.dp))

                // View Mode Toggle Switch
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, CardBorderGrey)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.viewMode == RoomViewMode.LIST) RoyalBlue else Color.Transparent,
                            modifier = Modifier.clickable { viewModel.setViewMode(RoomViewMode.LIST) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "List View",
                                tint = if (uiState.viewMode == RoomViewMode.LIST) Color.White else Color.Gray,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.viewMode == RoomViewMode.MATRIX) RoyalBlue else Color.Transparent,
                            modifier = Modifier.clickable { viewModel.setViewMode(RoomViewMode.MATRIX) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridOn,
                                contentDescription = "Matrix View",
                                tint = if (uiState.viewMode == RoomViewMode.MATRIX) Color.White else Color.Gray,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.viewMode == RoomViewMode.LIST) {
                // LIST VIEW
                // Branch Selector Row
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

                // Summary Bar
                val totalCount = uiState.rooms.size
                val availCount = uiState.rooms.count { it.roomStatus.equals("Available", true) }
                val occCount = uiState.rooms.count { it.roomStatus.equals("Occupied", true) }
                val dirtyCount = uiState.rooms.count { it.roomStatus.equals("Dirty", true) }
                val maintCount = uiState.rooms.count { it.roomStatus.equals("Maintenance", true) }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, CardBorderGrey)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total: $totalCount | Avail: $availCount | Occ: $occCount | Dirty: $dirtyCount | Maint: $maintCount",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Status Filter Chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("All", "Available", "Occupied", "Dirty", "Maintenance")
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

                if (uiState.rooms.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        Text(text = "No matching rooms found.", color = Color.Gray, modifier = Modifier.padding(24.dp))
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.rooms) { room ->
                            val hasReserved = uiState.confirmedReservationsRoomIds.contains(room.roomId)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedRoomForDetail = room
                                        showDetailSheet = true
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderGrey)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Room ${room.roomNumber}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            StatusPill(status = room.roomStatus)

                                            if (hasReserved) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xFFEFF6FF),
                                                    border = BorderStroke(1.dp, RoyalBlue)
                                                ) {
                                                    Text(
                                                        text = "Reserved",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = RoyalBlue,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${room.branchName} · ${room.categoryName} · Floor ${room.floorNumber}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Rate: RM ${"%.2f".format(room.baseRate)} / night (Max ${room.maxOccupancy} guests)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = RoyalBlue
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            roomToEdit = room
                                            showEditDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Room Info / Tier",
                                            tint = RoyalBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // MATRIX VIEW
                LiveRoomMatrixSection(
                    selectedBranch = uiState.selectedMatrixBranch,
                    onBranchSelected = { viewModel.setSelectedMatrixBranch(it) },
                    selectedFloor = uiState.selectedFloorFilter,
                    onFloorSelected = { viewModel.setFloorFilter(it) },
                    rooms = uiState.rooms,
                    confirmedReservationsRoomIds = uiState.confirmedReservationsRoomIds,
                    onRoomTileClick = { room ->
                        selectedRoomForDetail = room
                        showDetailSheet = true
                    },
                    onAddRoomClick = { showAddRoomDialog = true },
                    onDeleteRoomClick = { showDeleteRoomDialog = true }
                )
            }
        }
    }

    // Room Detail Sheet (Staff Mode)
    if (showDetailSheet && selectedRoomForDetail != null) {
        val targetRoom = selectedRoomForDetail!!
        val hasReserved = uiState.confirmedReservationsRoomIds.contains(targetRoom.roomId)

        ModalBottomSheet(
            onDismissRequest = { showDetailSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Room ${targetRoom.roomNumber} Details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(status = targetRoom.roomStatus)
                        if (hasReserved) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.dp, RoyalBlue)
                            ) {
                                Text(
                                    text = "Reserved",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Branch: ${targetRoom.branchName}", fontSize = 14.sp)
                Text("Category: ${targetRoom.categoryName}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Floor: Floor ${targetRoom.floorNumber}", fontSize = 13.sp)
                Text("Window Type: ${targetRoom.windowType}", fontSize = 13.sp)
                Text("Base Rate: RM ${"%.2f".format(targetRoom.baseRate)} / night", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                Text("Max Occupancy: ${targetRoom.maxOccupancy} guests", fontSize = 13.sp)

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showDetailSheet = false
                            roomToEdit = targetRoom
                            showEditDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Edit Room / Tier", fontWeight = FontWeight.Bold)
                    }

                    if (targetRoom.roomStatus.equals("Available", ignoreCase = true)) {
                        Button(
                            onClick = {
                                showDetailSheet = false
                                quickBookRoom = targetRoom
                                showQuickBookSheet = true
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Create Booking", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    // Edit Room / Tier Dialog
    if (showEditDialog && roomToEdit != null) {
        val targetRoom = roomToEdit!!
        EditRoomAndTierDialog(
            existingRoom = targetRoom,
            categories = uiState.categories,
            onDismiss = { showEditDialog = false },
            onEditCategoryClick = { cat ->
                categoryToEdit = cat
                showCategoryEditDialog = true
            },
            onSave = { newStatus, newCatId ->
                viewModel.saveRoom(
                    room = targetRoom,
                    newStatus = newStatus,
                    newCategoryId = newCatId,
                    onSuccess = { showEditDialog = false }
                )
            }
        )
    }

    // Edit Category Pricing & Details Dialog
    if (showCategoryEditDialog && categoryToEdit != null) {
        EditCategoryPricingDialog(
            category = categoryToEdit!!,
            onDismiss = { showCategoryEditDialog = false },
            onSave = { updatedCat ->
                viewModel.saveCategoryDetails(
                    category = updatedCat,
                    onSuccess = { showCategoryEditDialog = false }
                )
            }
        )
    }

    // Quick Book Sheet
    if (showQuickBookSheet && quickBookRoom != null) {
        val targetRoom = quickBookRoom!!
        QuickBookBottomSheet(
            room = targetRoom,
            guests = uiState.guests,
            onDismiss = { showQuickBookSheet = false },
            onConfirmBooking = { guestId, checkIn, checkOut, numGuests, addOnsMap ->
                viewModel.quickBookRoom(
                    roomId = targetRoom.roomId,
                    guestId = guestId,
                    checkInDate = checkIn,
                    checkOutDate = checkOut,
                    numGuests = numGuests,
                    maxOccupancy = targetRoom.maxOccupancy,
                    addOnQuantities = addOnsMap,
                    onSuccess = { showQuickBookSheet = false }
                )
            }
        )
    }

    // Add Room Dialog
    if (showAddRoomDialog) {
        AddRoomDialog(
            categories = uiState.categories,
            initialBranch = uiState.selectedMatrixBranch,
            onDismiss = { showAddRoomDialog = false },
            onSave = { roomNo, floor, catId, branch ->
                viewModel.addRoom(
                    roomNumber = roomNo,
                    floorNumber = floor,
                    categoryId = catId,
                    branchName = branch,
                    onSuccess = { showAddRoomDialog = false }
                )
            }
        )
    }

    // Delete Room Dialog
    if (showDeleteRoomDialog) {
        DeleteRoomDialog(
            rooms = uiState.rooms,
            initialBranch = uiState.selectedMatrixBranch,
            onDismiss = { showDeleteRoomDialog = false },
            onConfirmDelete = { roomToDelete ->
                viewModel.deleteRoom(
                    room = roomToDelete,
                    onSuccess = { showDeleteRoomDialog = false }
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditRoomAndTierDialog(
    existingRoom: RoomWithCategory,
    categories: List<RoomCategoryEntity>,
    onDismiss: () -> Unit,
    onEditCategoryClick: (RoomCategoryEntity) -> Unit,
    onSave: (roomStatus: String, categoryId: Long) -> Unit
) {
    var roomStatus by remember { mutableStateOf(existingRoom.roomStatus) }
    var selectedCategoryId by remember { mutableLongStateOf(existingRoom.categoryId) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val isOccupied = existingRoom.roomStatus.equals("Occupied", ignoreCase = true)
    val statusOptions = listOf("Available", "Dirty", "Maintenance")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Room ${existingRoom.roomNumber} & Tier", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Locked / Read-Only Fields
                OutlinedTextField(
                    value = existingRoom.branchName,
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text("Branch (Locked)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = existingRoom.roomNumber,
                        onValueChange = {},
                        enabled = false,
                        readOnly = true,
                        label = { Text("Room No. (Locked)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = "Floor ${existingRoom.floorNumber}",
                        onValueChange = {},
                        enabled = false,
                        readOnly = true,
                        label = { Text("Floor (Locked)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Upgrade / Downgrade Room Tier (Category) Dropdown
                Text("Room Tier / Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    val currentCategory = categories.find { it.categoryId == selectedCategoryId }
                    val currentCategoryName = currentCategory?.categoryName ?: "Select Category"
                    OutlinedTextField(
                        value = currentCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category Tier") },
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
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.categoryName} (RM ${"%.2f".format(cat.baseRate)})") },
                                onClick = {
                                    selectedCategoryId = cat.categoryId
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                val currentSelectedCat = categories.find { it.categoryId == selectedCategoryId }
                if (currentSelectedCat != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = { onEditCategoryClick(currentSelectedCat) }
                    ) {
                        Text("Edit Pricing & Details for ${currentSelectedCat.categoryName}", fontSize = 12.sp, color = RoyalBlue)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Status Dropdown
                Text("Room Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                if (isOccupied) {
                    OutlinedTextField(
                        value = "Occupied",
                        onValueChange = {},
                        enabled = false,
                        readOnly = true,
                        label = { Text("Room Status") },
                        supportingText = { Text("Occupied rooms can only change status after guest check-out.", color = StatusAmberText, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                } else {
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = roomStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Room Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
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
                                        roomStatus = status
                                        statusExpanded = false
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
                onClick = { onSave(roomStatus, selectedCategoryId) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EditCategoryPricingDialog(
    category: RoomCategoryEntity,
    onDismiss: () -> Unit,
    onSave: (updatedCategory: RoomCategoryEntity) -> Unit
) {
    var baseRateText by remember { mutableStateOf(category.baseRate.toString()) }
    var maxOccupancyText by remember { mutableStateOf(category.maxOccupancy.toString()) }
    var windowType by remember { mutableStateOf(category.windowType) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Tier Details: ${category.categoryName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = baseRateText,
                    onValueChange = {
                        baseRateText = it
                        errorMessage = null
                    },
                    label = { Text("Base Rate (RM / night) *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = maxOccupancyText,
                    onValueChange = {
                        maxOccupancyText = it
                        errorMessage = null
                    },
                    label = { Text("Max Occupancy (Guests) *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = windowType,
                    onValueChange = { windowType = it },
                    label = { Text("Window / View Type") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                InlineErrorText(message = errorMessage)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rate = baseRateText.toDoubleOrNull()
                    val occ = maxOccupancyText.toIntOrNull()

                    if (rate == null || rate < 50) {
                        errorMessage = "Base rate must be greater than 50 or a non-negative number."
                    } else if (occ == null || occ < 1) {
                        errorMessage = "Max occupancy must be at least 1 guest."
                    } else {
                        onSave(
                            category.copy(
                                baseRate = rate,
                                maxOccupancy = occ,
                                windowType = windowType.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save Category Details")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickBookBottomSheet(
    room: RoomWithCategory,
    guests: List<com.example.miniproject.data.local.entity.GuestEntity>,
    onDismiss: () -> Unit,
    onConfirmBooking: (guestId: Long, checkIn: String, checkOut: String, numGuests: Int, addOnsMap: Map<String, Int>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedGuestId by remember { mutableLongStateOf(guests.firstOrNull()?.guestId ?: 0L) }
    var checkInDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var checkOutDate by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var numGuests by remember { mutableIntStateOf(1) }

    var guestExpanded by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var guestError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Quick-Book Room ${room.roomNumber}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalBlue
            )
            Text(
                text = "${room.categoryName} · RM ${"%.2f".format(room.baseRate)} / night · Max ${room.maxOccupancy} guests",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Select Guest Dropdown
            ExposedDropdownMenuBox(
                expanded = guestExpanded,
                onExpandedChange = { guestExpanded = !guestExpanded }
            ) {
                val selectedGuest = guests.find { it.guestId == selectedGuestId }
                val display = if (selectedGuest != null) "${selectedGuest.fullName} (${selectedGuest.icPassportNo})" else "Select Guest"

                OutlinedTextField(
                    value = display,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Guest") },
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
                    guests.forEach { g ->
                        DropdownMenuItem(
                            text = { Text("${g.fullName} - ${g.icPassportNo}") },
                            onClick = {
                                selectedGuestId = g.guestId
                                guestExpanded = false
                            }
                        )
                    }
                }
            }
            InlineErrorText(message = guestError)

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = checkInDate,
                    onValueChange = {
                        checkInDate = it
                        dateError = null
                    },
                    label = { Text("Check-In Date") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = checkOutDate,
                    onValueChange = {
                        checkOutDate = it
                        dateError = null
                    },
                    label = { Text("Check-Out Date") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }
            InlineErrorText(message = dateError)

            Spacer(modifier = Modifier.height(12.dp))

            Text("Number of Guests (Max ${room.maxOccupancy}):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { if (numGuests > 1) numGuests-- }) {
                    Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "$numGuests",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                TextButton(onClick = { if (numGuests < room.maxOccupancy) numGuests++ }) {
                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (selectedGuestId == 0L) {
                        guestError = "Please select a guest."
                    } else if (checkOutDate <= checkInDate) {
                        dateError = "Check-Out date must be strictly after Check-In date."
                    } else {
                        onConfirmBooking(selectedGuestId, checkInDate, checkOutDate, numGuests, emptyMap())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Create Quick Booking", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRoomDialog(
    categories: List<RoomCategoryEntity>,
    initialBranch: String?,
    onDismiss: () -> Unit,
    onSave: (roomNumber: String, floorNumber: Int, categoryId: Long, branchName: String) -> Unit
) {
    var roomNumberText by remember { mutableStateOf("") }
    var selectedFloor by remember { mutableIntStateOf(1) }
    var selectedCategoryId by remember { mutableLongStateOf(categories.firstOrNull()?.categoryId ?: 1L) }
    var selectedBranch by remember { mutableStateOf(initialBranch ?: "Sunny Hotel Subang") }

    var branchExpanded by remember { mutableStateOf(false) }
    var floorExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var roomNumberError by remember { mutableStateOf<String?>(null) }

    val branches = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Room", fontWeight = FontWeight.Bold, color = RoyalBlue) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Branch Selector
                ExposedDropdownMenuBox(
                    expanded = branchExpanded,
                    onExpandedChange = { branchExpanded = !branchExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBranch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Branch *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = branchExpanded,
                        onDismissRequest = { branchExpanded = false }
                    ) {
                        branches.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b) },
                                onClick = {
                                    selectedBranch = b
                                    branchExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Room Number Input
                OutlinedTextField(
                    value = roomNumberText,
                    onValueChange = {
                        roomNumberText = it
                        roomNumberError = null
                    },
                    label = { Text("Room Number * (e.g. 105)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                InlineErrorText(message = roomNumberError)

                Spacer(modifier = Modifier.height(10.dp))

                // Floor Number Dropdown
                ExposedDropdownMenuBox(
                    expanded = floorExpanded,
                    onExpandedChange = { floorExpanded = !floorExpanded }
                ) {
                    OutlinedTextField(
                        value = "Floor $selectedFloor",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Floor Number *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = floorExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = floorExpanded,
                        onDismissRequest = { floorExpanded = false }
                    ) {
                        (1..4).forEach { fl ->
                            DropdownMenuItem(
                                text = { Text("Floor $fl") },
                                onClick = {
                                    selectedFloor = fl
                                    floorExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    val cat = categories.find { it.categoryId == selectedCategoryId }
                    val catName = if (cat != null) "${cat.categoryName} (RM ${"%.2f".format(cat.baseRate)})" else "Select Category"
                    OutlinedTextField(
                        value = catName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Room Category *") },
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
                        categories.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.categoryName} (RM ${"%.2f".format(c.baseRate)})") },
                                onClick = {
                                    selectedCategoryId = c.categoryId
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Default Status: Available (Green)", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (roomNumberText.isBlank()) {
                        roomNumberError = "Room number cannot be blank."
                        return@Button
                    }
                    onSave(roomNumberText.trim(), selectedFloor, selectedCategoryId, selectedBranch.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Add Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteRoomDialog(
    rooms: List<RoomWithCategory>,
    initialBranch: String?,
    onDismiss: () -> Unit,
    onConfirmDelete: (RoomWithCategory) -> Unit
) {
    var selectedBranch by remember { mutableStateOf(initialBranch ?: "Sunny Hotel Subang") }
    var selectedRoomId by remember { mutableLongStateOf(0L) }

    var branchExpanded by remember { mutableStateOf(false) }
    var roomExpanded by remember { mutableStateOf(false) }

    val branches = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
    val branchRooms = rooms.filter { it.branchName.trim().equals(selectedBranch.trim(), ignoreCase = true) }

    var selectedRoomForDeleteConfirmation by remember { mutableStateOf<RoomWithCategory?>(null) }

    if (selectedRoomForDeleteConfirmation != null) {
        val rm = selectedRoomForDeleteConfirmation!!
        ConfirmDeleteDialog(
            title = "Delete Room ${rm.roomNumber}?",
            message = "Are you sure you want to delete Room ${rm.roomNumber} from ${rm.branchName}? This operation will sync deletion to Supabase.",
            onConfirm = {
                onConfirmDelete(rm)
                selectedRoomForDeleteConfirmation = null
            },
            onDismiss = { selectedRoomForDeleteConfirmation = null }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Physical Room", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Select the branch and room to delete:", fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))

                // Branch Selector
                ExposedDropdownMenuBox(
                    expanded = branchExpanded,
                    onExpandedChange = { branchExpanded = !branchExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBranch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Branch *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = branchExpanded,
                        onDismissRequest = { branchExpanded = false }
                    ) {
                        branches.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b) },
                                onClick = {
                                    selectedBranch = b
                                    selectedRoomId = 0L
                                    branchExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Room Selector Dropdown
                ExposedDropdownMenuBox(
                    expanded = roomExpanded,
                    onExpandedChange = { roomExpanded = !roomExpanded }
                ) {
                    val rm = branchRooms.find { it.roomId == selectedRoomId }
                    val display = if (rm != null) "Room ${rm.roomNumber} (${rm.categoryName}) — ${rm.roomStatus}" else "Select Room to Delete"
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
                        branchRooms.forEach { room ->
                            DropdownMenuItem(
                                text = { Text("Room ${room.roomNumber} (${room.categoryName}) — ${room.roomStatus}") },
                                onClick = {
                                    selectedRoomId = room.roomId
                                    roomExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = branchRooms.find { it.roomId == selectedRoomId }
                    if (target != null) {
                        selectedRoomForDeleteConfirmation = target
                    }
                },
                enabled = selectedRoomId != 0L,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
