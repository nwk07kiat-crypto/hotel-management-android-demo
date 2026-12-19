package com.example.miniproject.ui.screens.guest

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import com.example.miniproject.data.local.model.ReviewWithDetails
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.remote.SyncStatus
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.LiveRoomMatrixSection
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusAmberBg
import com.example.miniproject.ui.theme.StatusAmberText
import com.example.miniproject.ui.theme.StatusGreenBg
import com.example.miniproject.ui.theme.StatusGreenText
import com.example.miniproject.ui.theme.StatusRedBg
import com.example.miniproject.ui.theme.StatusRedText
import com.example.miniproject.ui.theme.SunnyYellow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestPortalScreen(
    appContainer: AppContainer,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Explore, 1: My Bookings, 2: Profile
    val session by appContainer.authRepository.currentSession.collectAsState()
    val guestId = session?.guestId ?: 1L
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sunny Hotel Guest Portal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = RoyalBlue
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                val status = appContainer.supabaseSyncManager.pullAllFromSupabase()
                                when (status) {
                                    is SyncStatus.Synced -> snackbarHostState.showSnackbar("Synced ${status.roomCount} rooms from Supabase!")
                                    is SyncStatus.Error -> snackbarHostState.showSnackbar(status.message)
                                    else -> snackbarHostState.showSnackbar("Syncing...")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync / Refresh",
                            tint = RoyalBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Explore") },
                    label = { Text("Explore") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalBlue,
                        selectedTextColor = RoyalBlue,
                        indicatorColor = Color(0xFFEFF6FF)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "My Bookings") },
                    label = { Text("My Bookings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalBlue,
                        selectedTextColor = RoyalBlue,
                        indicatorColor = Color(0xFFEFF6FF)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalBlue,
                        selectedTextColor = RoyalBlue,
                        indicatorColor = Color(0xFFEFF6FF)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ExploreTabContent(
                    appContainer = appContainer,
                    guestId = guestId,
                    onGoToBookings = { selectedTab = 1 },
                    snackbarHostState = snackbarHostState
                )
                1 -> MyBookingsTabContent(
                    appContainer = appContainer,
                    guestId = guestId,
                    snackbarHostState = snackbarHostState
                )
                2 -> ProfileTabContent(
                    appContainer = appContainer,
                    guestId = guestId,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

// --- TAB 1: EXPLORE & BOOKING FLOW ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreTabContent(
    appContainer: AppContainer,
    guestId: Long,
    onGoToBookings: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val scope = rememberCoroutineScope()
    val categories by appContainer.roomRepository.getRoomCategories().collectAsState(initial = null)
    val roomsWithCategory by appContainer.roomRepository.getRoomsWithCategory().collectAsState(initial = emptyList())
    val addOns by appContainer.reservationRepository.getAllAddOns().collectAsState(initial = emptyList())
    val confirmedRoomIdsList by appContainer.roomRepository.getConfirmedReservationRoomIds().collectAsState(initial = emptyList())
    val confirmedRoomIds = remember(confirmedRoomIdsList) { confirmedRoomIdsList.toSet() }

    // Explore Sub-View Mode: "Categories" vs "Room Matrix"
    var exploreViewMode by remember { mutableStateOf("Categories") }

    // Matrix state
    var selectedMatrixBranch by remember { mutableStateOf<String?>(null) }
    var selectedMatrixFloor by remember { mutableStateOf<Int?>(null) }

    // Category state
    val defaultBranches = listOf("All Branches", "Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
    val dynamicBranches = remember(roomsWithCategory) {
        (defaultBranches + roomsWithCategory.map { it.branchName.trim() }).distinct()
    }

    var selectedBranch by remember { mutableStateOf("All Branches") }
    var branchDropdownExpanded by remember { mutableStateOf(false) }

    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var exploreGuestsCount by remember { mutableIntStateOf(2) }

    var selectedCategoryForBooking by remember { mutableStateOf<RoomCategoryEntity?>(null) }
    var selectedRoomForBooking by remember { mutableStateOf<RoomWithCategory?>(null) }
    var isBookingSheetOpen by remember { mutableStateOf(false) }

    var matrixRoomSummary by remember { mutableStateOf<RoomWithCategory?>(null) }
    var showMatrixRoomSummaryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Mode Switcher Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Explore Hotel Rooms",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Browse room categories or live availability matrix",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Row(modifier = Modifier.padding(2.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (exploreViewMode == "Categories") RoyalBlue else Color.Transparent,
                        modifier = Modifier.clickable { exploreViewMode = "Categories" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Categories View",
                            tint = if (exploreViewMode == "Categories") Color.White else Color.Gray,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (exploreViewMode == "Room Matrix") RoyalBlue else Color.Transparent,
                        modifier = Modifier.clickable { exploreViewMode = "Room Matrix" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = "Room Matrix View",
                            tint = if (exploreViewMode == "Room Matrix") Color.White else Color.Gray,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (exploreViewMode == "Room Matrix") {
            // Live Room Matrix for Customers
            LiveRoomMatrixSection(
                selectedBranch = selectedMatrixBranch,
                onBranchSelected = { selectedMatrixBranch = it },
                selectedFloor = selectedMatrixFloor,
                onFloorSelected = { selectedMatrixFloor = it },
                rooms = roomsWithCategory,
                confirmedReservationsRoomIds = confirmedRoomIds,
                onRoomTileClick = { room ->
                    if (room.roomStatus.equals("Available", ignoreCase = true)) {
                        val cat = categories?.find { it.categoryId == room.categoryId }
                        if (cat != null) {
                            selectedBranch = room.branchName
                            selectedCategoryForBooking = cat
                            selectedRoomForBooking = room
                            isBookingSheetOpen = true
                        }
                    } else {
                        matrixRoomSummary = room
                        showMatrixRoomSummaryDialog = true
                    }
                }
            )
        } else {
            // Figma Header Banner & Category Browsing
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "GOOD STAYS. GREAT VALUE.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Where to next?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location & Branch Selector Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Choose a location",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            ExposedDropdownMenuBox(
                                expanded = branchDropdownExpanded,
                                onExpandedChange = { branchDropdownExpanded = !branchDropdownExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedBranch,
                                    onValueChange = {},
                                    readOnly = true,
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = RoyalBlue) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = RoyalBlue,
                                        unfocusedBorderColor = CardBorderGrey
                                    )
                                )

                                ExposedDropdownMenu(
                                    expanded = branchDropdownExpanded,
                                    onDismissRequest = { branchDropdownExpanded = false }
                                ) {
                                    dynamicBranches.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontWeight = FontWeight.Medium) },
                                            onClick = {
                                                selectedBranch = option
                                                branchDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Number of Guests Stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Guests Count",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$exploreGuestsCount guest(s) selected",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (exploreGuestsCount > 1) exploreGuestsCount-- },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease guests")
                                    }
                                    Text(
                                        text = "$exploreGuestsCount",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (exploreGuestsCount < 6) {
                                                exploreGuestsCount++
                                            } else {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Maximum guest limit per booking is 6 guests.")
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Increase guests",
                                            tint = if (exploreGuestsCount >= 6) Color.Gray else RoyalBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Filter Chips
            Text(
                text = "Choose room category",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("All", "Superior", "Deluxe Queen", "Family Triple")
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedCategoryFilter == filter,
                        onClick = { selectedCategoryFilter = filter },
                        label = { Text(filter, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val currentCategories = categories
            if (currentCategories == null) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            } else {
                val capacityFiltered = currentCategories.filter { (it.maxOccupancy + 2) >= exploreGuestsCount }
                val filteredCategories = if (selectedCategoryFilter == "All") {
                    capacityFiltered
                } else {
                    capacityFiltered.filter { it.categoryName.contains(selectedCategoryFilter, ignoreCase = true) }
                }

                if (filteredCategories.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorderGrey)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No room category accommodates $exploreGuestsCount guests (max 2 extra beds per room).",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Please adjust guest count or book additional rooms.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    filteredCategories.forEach { category ->
                        RoomCategoryCard(
                            appContainer = appContainer,
                            category = category,
                            branchName = selectedBranch,
                            onBookClick = {
                                selectedCategoryForBooking = category
                                selectedRoomForBooking = null
                                isBookingSheetOpen = true
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    // Room Summary Dialog when tapping non-available room tile in matrix
    if (showMatrixRoomSummaryDialog && matrixRoomSummary != null) {
        val r = matrixRoomSummary!!
        AlertDialog(
            onDismissRequest = { showMatrixRoomSummaryDialog = false },
            title = { Text("Room ${r.roomNumber} Summary", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Branch: ${r.branchName}")
                    Text("Category: ${r.categoryName}")
                    Text("Floor: Floor ${r.floorNumber}")
                    Text("Window: ${r.windowType}")
                    Text("Base Rate: RM ${"%.2f".format(r.baseRate)}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Current Status: ")
                        StatusPill(status = r.roomStatus)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMatrixRoomSummaryDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Booking Checkout Sheet
    val currentCategoryForBooking = selectedCategoryForBooking
    if (isBookingSheetOpen && currentCategoryForBooking != null) {
        BookingCheckoutSheet(
            appContainer = appContainer,
            category = currentCategoryForBooking,
            guestId = guestId,
            initialNumGuests = exploreGuestsCount.coerceAtMost(currentCategoryForBooking.maxOccupancy),
            chosenBranch = selectedBranch,
            initialRoomId = selectedRoomForBooking?.roomId,
            addOns = addOns,
            snackbarHostState = snackbarHostState,
            onDismiss = {
                isBookingSheetOpen = false
                selectedCategoryForBooking = null
                selectedRoomForBooking = null
            },
            onBookingComplete = {
                isBookingSheetOpen = false
                selectedCategoryForBooking = null
                selectedRoomForBooking = null
                onGoToBookings()
            }
        )
    }
}

@Composable
private fun RoomCategoryCard(
    appContainer: AppContainer,
    category: RoomCategoryEntity,
    branchName: String,
    onBookClick: () -> Unit
) {
    val availCountState = androidx.compose.runtime.produceState<Int>(initialValue = 0, category.categoryId, branchName) {
        val todayStr = LocalDate.now().toString()
        val tomorrowStr = LocalDate.now().plusDays(1).toString()
        value = appContainer.reservationRepository.countAvailableRoomsForCategoryAndBranch(
            categoryId = category.categoryId,
            branchName = branchName,
            checkInDate = todayStr,
            checkOutDate = tomorrowStr
        )
    }
    val availCount = availCountState.value
    val isSoldOut = availCount == 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderGrey),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Visual Banner Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                color = Color(0xFF1E293B)
            ) {
                Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.BottomStart) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSoldOut) StatusRedBg else StatusGreenBg
                            ) {
                                Text(
                                    text = if (isSoldOut) "Sold out for selected dates" else "$availCount rooms available for selected dates",
                                    color = if (isSoldOut) StatusRedText else StatusGreenText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (branchName == "All Branches") "Available across all branches" else branchName,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.categoryName,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Capacity: Max ${category.maxOccupancy} guests · ${category.windowType}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Free High-Speed Wi-Fi · Air conditioning · Smart TV",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RM ${"%.2f".format(category.baseRate)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                        Text(
                            text = "per night (excl. taxes)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onBookClick,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(text = "Book Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunnyDatePickerDialog(
    initialDateStr: String,
    minDateStr: String = LocalDate.now().toString(),
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMillis = try {
        LocalDate.parse(initialDateStr).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }

    val minMillis = try {
        LocalDate.parse(minDateStr).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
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
            TextButton(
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
                Text("OK", fontWeight = FontWeight.Bold, color = RoyalBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        androidx.compose.material3.DatePicker(state = datePickerState)
    }
}

// --- MULTI-STEP BOOKING CHECKOUT SHEET ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingCheckoutSheet(
    appContainer: AppContainer,
    category: RoomCategoryEntity,
    guestId: Long,
    initialNumGuests: Int,
    chosenBranch: String,
    initialRoomId: Long? = null,
    addOns: List<AddOnEntity>,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit,
    onBookingComplete: () -> Unit
) {
    val session by appContainer.authRepository.currentSession.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val branchOptions = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
    var selectedBookingBranch by remember { mutableStateOf<String?>(if (chosenBranch != "All Branches" && chosenBranch.isNotBlank()) chosenBranch else null) }
    var branchDropdownExpandedInSheet by remember { mutableStateOf(false) }

    var selectedRoomId by remember { mutableStateOf<Long?>(initialRoomId) }

    val maxOccupancy = category.maxOccupancy
    val hardMax = minOf(6, maxOccupancy + 2)
    var checkInDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var checkOutDate by remember { mutableStateOf(LocalDate.now().plusDays(2).toString()) }
    var numGuests by remember { mutableIntStateOf(initialNumGuests.coerceIn(1, hardMax)) }
    var paymentMethod by remember { mutableStateOf("Pay at Hotel") }
    val addOnQuantities = remember { mutableStateMapOf<String, Int>() }

    // Recompute available rooms dynamically whenever branch, dates or category changes
    val availableRoomsState = androidx.compose.runtime.produceState<List<RoomEntity>>(
        initialValue = emptyList(),
        category.categoryId,
        selectedBookingBranch,
        checkInDate,
        checkOutDate
    ) {
        val branch = selectedBookingBranch
        if (branch.isNullOrBlank()) {
            value = emptyList()
        } else {
            value = appContainer.reservationRepository.getAvailableRoomsForCategoryAndBranch(
                categoryId = category.categoryId,
                branchName = branch,
                checkInDate = checkInDate,
                checkOutDate = checkOutDate
            )
        }
    }
    val availableRooms = availableRoomsState.value

    LaunchedEffect(availableRooms, selectedBookingBranch) {
        if (selectedBookingBranch == null || availableRooms.isEmpty()) {
            selectedRoomId = null
        } else {
            val stillValid = availableRooms.any { it.roomId == selectedRoomId }
            if (!stillValid) {
                val initialValid = availableRooms.find { it.roomId == initialRoomId }
                selectedRoomId = initialValid?.roomId ?: availableRooms.firstOrNull()?.roomId
            }
        }
    }

    val requiredExtraBeds = (numGuests - maxOccupancy).coerceAtLeast(0)
    val extraBedCode = remember(addOns) {
        addOns.find { it.addOnCode.uppercase() in listOf("ADD01", "BED_EXTRA") || it.addOnName.contains("Extra Bed", true) }?.addOnCode ?: "ADD01"
    }

    LaunchedEffect(numGuests, requiredExtraBeds) {
        val currentQty = addOnQuantities[extraBedCode] ?: 0
        if (currentQty < requiredExtraBeds) {
            addOnQuantities[extraBedCode] = requiredExtraBeds
        }
    }

    var showCheckInPicker by remember { mutableStateOf(false) }
    var showCheckOutPicker by remember { mutableStateOf(false) }

    var isBookedSuccess by remember { mutableStateOf(false) }
    var createdReservationId by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    // Dynamic Nights Calculation
    val nights = try {
        val inD = LocalDate.parse(checkInDate)
        val outD = LocalDate.parse(checkOutDate)
        java.time.temporal.ChronoUnit.DAYS.between(inD, outD).coerceAtLeast(1)
    } catch (_: Exception) {
        1L
    }
    val roomSubtotal = category.baseRate * nights
    val addOnsTotal = addOns.sumOf { addOn -> (addOnQuantities[addOn.addOnCode] ?: 0) * addOn.unitPrice }
    val grandTotal = roomSubtotal + addOnsTotal

    val activeBranchDisplay = selectedBookingBranch ?: "Select a branch"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (isBookedSuccess) {
                // Success View
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = StatusGreenText,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You're all booked!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "See you at $activeBranchDisplay!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusGreenText
                    )
                    Text(
                        text = if (paymentMethod == "Card") "Payment completed successfully." else "Payment is due upon check-in at reception.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorderGrey)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "BOOKING REFERENCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "B${createdReservationId ?: 100}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "$activeBranchDisplay · ${category.categoryName}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Check-In: $checkInDate (from 2:00 PM)", fontSize = 13.sp)
                            Text(text = "Check-Out: $checkOutDate (by 12:00 PM)", fontSize = 13.sp)
                            Text(text = "Guests: $numGuests guest(s)", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Grand Total: RM ${"%.2f".format(grandTotal)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onBookingComplete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(text = "View my booking", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Checkout Form View
                Text(
                    text = "Complete your booking",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${category.categoryName}${if (selectedBookingBranch != null) " · $selectedBookingBranch" else ""}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Branch Selector Dropdown Box
                ExposedDropdownMenuBox(
                    expanded = branchDropdownExpandedInSheet,
                    onExpandedChange = { branchDropdownExpandedInSheet = !branchDropdownExpandedInSheet }
                ) {
                    OutlinedTextField(
                        value = activeBranchDisplay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hotel Branch *", fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = RoyalBlue) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchDropdownExpandedInSheet) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = RoyalBlue,
                            unfocusedBorderColor = CardBorderGrey
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = branchDropdownExpandedInSheet,
                        onDismissRequest = { branchDropdownExpandedInSheet = false }
                    ) {
                        branchOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    if (selectedBookingBranch != option) {
                                        selectedBookingBranch = option
                                        selectedRoomId = null
                                    }
                                    branchDropdownExpandedInSheet = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Room Number Selection Section
                Text(
                    text = "Choose Room Number *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (selectedBookingBranch == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, RoyalBlue)
                    ) {
                        Text(
                            text = "Please select a hotel branch to view available room numbers.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = RoyalBlue,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (availableRooms.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFEF4444))
                    ) {
                        Text(
                            text = "No rooms available in this branch for the selected dates.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableRooms) { room ->
                            val isSelected = selectedRoomId == room.roomId
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedRoomId = room.roomId },
                                label = {
                                    Text(
                                        text = "Room ${room.roomNumber} (Floor ${room.floorNumber})",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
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
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dates & Guest Stepper
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, CardBorderGrey),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, RoyalBlue),
                                modifier = Modifier
                                    .clickable { showCheckInPicker = true }
                                    .padding(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(text = "Check-In 📅", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = checkInDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, RoyalBlue),
                                modifier = Modifier
                                    .clickable { showCheckOutPicker = true }
                                    .padding(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(text = "Check-Out 📅", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = checkOutDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                }
                            }
                        }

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
                            val minOutDateStr = try { LocalDate.parse(checkInDate).plusDays(1).toString() } catch (_: Exception) { LocalDate.now().plusDays(1).toString() }
                            SunnyDatePickerDialog(
                                initialDateStr = checkOutDate,
                                minDateStr = minOutDateStr,
                                onDateSelected = { selected ->
                                    checkOutDate = selected
                                },
                                onDismiss = { showCheckOutPicker = false }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Guest Count Stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Number of Guests", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Base max: $maxOccupancy guests (Max with extra beds: $hardMax)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (numGuests > 1) {
                                            numGuests--
                                            val newReq = (numGuests - maxOccupancy).coerceAtLeast(0)
                                            val currentQty = addOnQuantities[extraBedCode] ?: 0
                                            if (currentQty < newReq) {
                                                addOnQuantities[extraBedCode] = newReq
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                }
                                Text(
                                    text = "$numGuests",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = {
                                        if (numGuests < hardMax) {
                                            val oldNum = numGuests
                                            numGuests++
                                            val newReq = (numGuests - maxOccupancy).coerceAtLeast(0)
                                            val currentQty = addOnQuantities[extraBedCode] ?: 0
                                            if (currentQty < newReq) {
                                                addOnQuantities[extraBedCode] = newReq
                                            }
                                            if (numGuests > maxOccupancy && oldNum <= maxOccupancy) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Exceeded base capacity ($maxOccupancy pax). $newReq Extra Bed(s) (RM 40.00 each) automatically added.")
                                                }
                                            }
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Maximum occupancy reached ($hardMax guests including max 2 extra beds).")
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = "Increase",
                                        tint = if (numGuests >= hardMax) Color.Gray else RoyalBlue
                                    )
                                }
                            }
                        }

                        if (numGuests > maxOccupancy) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B))
                            ) {
                                Text(
                                    text = "Notice: $numGuests guests exceeds room base capacity ($maxOccupancy pax). $requiredExtraBeds Extra Bed(s) (RM 40.00 each) will be added automatically (max 2 extra beds).",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Optional Add-Ons
                Text(
                    text = "Add-Ons (Optional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                addOns.forEach { addOn ->
                    val code = addOn.addOnCode.uppercase()
                    val isExtraBed = code == "ADD01" || code == "BED_EXTRA" || addOn.addOnName.contains("Extra Bed", true)
                    val isBreakfast = code == "BREAKFAST" || code == "ADD02" || addOn.addOnName.contains("Breakfast", true)
                    val isShuttle = code == "ADD03" || code == "SHUTTLE" || addOn.addOnName.contains("Shuttle", true)
                    val isEarlyCheckIn = code == "ADD04" || code == "EARLY_CHECKIN" || addOn.addOnName.contains("Early Check-In", true)

                    val minQty = if (isExtraBed) requiredExtraBeds else 0
                    val maxQty = when {
                        isExtraBed -> 2
                        isBreakfast -> numGuests
                        isShuttle -> 2
                        isEarlyCheckIn -> 1
                        else -> 99
                    }
                    val qty = (addOnQuantities[addOn.addOnCode] ?: 0).coerceIn(minQty, maxQty)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = addOn.addOnName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "RM ${"%.2f".format(addOn.unitPrice)} each", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (qty > minQty) {
                                        addOnQuantities[addOn.addOnCode] = qty - 1
                                    }
                                },
                                enabled = qty > minQty,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Remove,
                                    contentDescription = "Decrease",
                                    tint = if (qty <= minQty) Color.LightGray else Color.Unspecified
                                )
                            }
                            Text(text = "$qty", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(
                                onClick = {
                                    if (qty < maxQty) {
                                        addOnQuantities[addOn.addOnCode] = qty + 1
                                    }
                                },
                                enabled = qty < maxQty,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Increase",
                                    tint = if (qty >= maxQty) Color.LightGray else RoyalBlue
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Payment Method Toggle
                Text(
                    text = "Payment Method",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { paymentMethod = "Pay at Hotel" },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, if (paymentMethod == "Pay at Hotel") RoyalBlue else CardBorderGrey),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (paymentMethod == "Pay at Hotel") Color(0xFFEFF6FF) else Color.White
                        )
                    ) {
                        Text(text = "Pay at Hotel", color = if (paymentMethod == "Pay at Hotel") RoyalBlue else Color.Gray, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { paymentMethod = "Card" },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, if (paymentMethod == "Card") RoyalBlue else CardBorderGrey),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (paymentMethod == "Card") Color(0xFFEFF6FF) else Color.White
                        )
                    ) {
                        Text(text = "Credit / Debit Card", color = if (paymentMethod == "Card") RoyalBlue else Color.Gray, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price Breakdown Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, CardBorderGrey),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "${category.categoryName} x $nights nights", fontSize = 13.sp)
                            Text(text = "RM ${"%.2f".format(roomSubtotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        if (addOnsTotal > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Selected Add-Ons", fontSize = 13.sp)
                                Text(text = "RM ${"%.2f".format(addOnsTotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Grand Total (MYR)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "RM ${"%.2f".format(grandTotal)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }
                }

                InlineErrorText(message = errorMessage)

                Spacer(modifier = Modifier.height(20.dp))

                val isReserveEnabled = !isProcessing && selectedBookingBranch != null && selectedRoomId != null && availableRooms.isNotEmpty()

                Button(
                    onClick = {
                        scope.launch {
                            try {
                                isProcessing = true
                                errorMessage = null

                                val activeBranch = selectedBookingBranch
                                val chosenRoomId = selectedRoomId

                                if (activeBranch.isNullOrBlank() || chosenRoomId == null) {
                                    errorMessage = "Please select both a hotel branch and an available room number."
                                    return@launch
                                }

                                // 1. Resolve & verify guestId safety
                                val currentSession = session
                                var activeGuestId = guestId
                                var activeGuest = appContainer.database.guestDao().getGuestByIdSync(activeGuestId)

                                val sessionEmail = currentSession?.email
                                if (activeGuest == null && !sessionEmail.isNullOrBlank()) {
                                    activeGuest = appContainer.database.guestDao().getGuestByEmail(sessionEmail)
                                }

                                if (activeGuest == null) {
                                    val emailToUse = currentSession?.email ?: "guest123@gmail.com"
                                    val nameToUse = currentSession?.displayName ?: "Guest User"
                                    val newGuest = GuestEntity(
                                        fullName = nameToUse,
                                        icPassportNo = "99${System.currentTimeMillis() % 10000000000L}",
                                        phoneNo = "0123456789",
                                        email = emailToUse,
                                        vipPreference = "Regular guest",
                                        password = "123456g"
                                    )
                                    val insertedGuestId = appContainer.database.guestDao().insertGuest(newGuest)
                                    appContainer.supabaseSyncManager.pushGuest(newGuest.copy(guestId = insertedGuestId), isNew = true)
                                    activeGuest = appContainer.database.guestDao().getGuestByEmail(emailToUse)
                                    activeGuestId = activeGuest?.guestId ?: insertedGuestId
                                } else {
                                    activeGuestId = activeGuest.guestId
                                }

                                if (activeGuest != null) {
                                    appContainer.authRepository.setGuestSession(activeGuest)
                                }

                                // 2. Validate date range
                                val inD = try { LocalDate.parse(checkInDate) } catch (_: Exception) { LocalDate.now() }
                                val outD = try { LocalDate.parse(checkOutDate) } catch (_: Exception) { inD.plusDays(1) }
                                if (!outD.isAfter(inD)) {
                                    errorMessage = "Check-Out date must be strictly after Check-In date."
                                    return@launch
                                }

                                // 3. Verify target room availability against latest data
                                val targetRoom = appContainer.database.roomDao().getRoomByIdSync(chosenRoomId)
                                if (targetRoom == null) {
                                    errorMessage = "Selected room not found."
                                    return@launch
                                }

                                val overlaps = appContainer.database.reservationDao().countOverlappingReservations(
                                    roomId = chosenRoomId,
                                    checkInDate = checkInDate,
                                    checkOutDate = checkOutDate,
                                    excludeReservationId = -1L
                                )
                                if (overlaps > 0) {
                                    errorMessage = "Room ${targetRoom.roomNumber} is already reserved for these dates (inclusive). Please select another room."
                                    return@launch
                                }

                                val newReservation = ReservationEntity(
                                    bookingDate = LocalDate.now().toString(),
                                    checkInDate = checkInDate,
                                    checkOutDate = checkOutDate,
                                    numGuests = numGuests,
                                    bookingStatus = "Confirmed",
                                    guestId = activeGuestId,
                                    roomId = chosenRoomId,
                                    branchName = activeBranch
                                )

                                // 4. Save reservation
                                val saveRes = appContainer.reservationRepository.saveReservation(
                                    reservation = newReservation,
                                    maxOccupancy = category.maxOccupancy,
                                    addOnQuantities = addOnQuantities,
                                    isGuestBooking = true
                                )

                                if (saveRes.isValid) {
                                    val resId = saveRes.entityId ?: appContainer.database.reservationDao().getAllReservations().firstOrNull()?.firstOrNull()?.reservationId ?: 100L
                                    createdReservationId = resId

                                    // 5. Ensure Stay record exists BEFORE creating Invoice (resolving StayID foreign key)
                                    val existingStay = appContainer.stayReviewRepository.getStayByReservationId(resId)
                                    val stayId = if (existingStay != null) {
                                        existingStay.stayId
                                    } else {
                                        val newStay = StayCheckInEntity(
                                            actualCheckInTime = "${checkInDate}T14:00:00",
                                            actualCheckOutTime = "${checkOutDate}T12:00:00",
                                            keyCardNo = "KC-${resId}",
                                            stayStatus = "Reserved",
                                            reservationId = resId,
                                            roomId = chosenRoomId
                                        )
                                        appContainer.stayReviewRepository.insertStay(newStay)
                                    }

                                    // 6. Create Invoice linked to valid stayId
                                    appContainer.invoiceRepository.saveInvoice(
                                        InvoicePaymentEntity(
                                            roomTotalAmount = roomSubtotal,
                                            addOnAmount = addOnsTotal,
                                            lateCheckOutFee = 0.0,
                                            grandTotal = grandTotal,
                                            paymentMethod = if (paymentMethod == "Card") "Credit Card" else "Pay at Hotel",
                                            paymentStatus = if (paymentMethod == "Card") "Paid" else "Unpaid",
                                            paymentDate = "${LocalDate.now()}T12:00:00",
                                            stayId = stayId
                                        )
                                    )

                                    isBookedSuccess = true
                                } else {
                                    errorMessage = saveRes.errorMessage ?: "Failed to save reservation."
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("GuestBooking", "Reserve failed", e)
                                val msg = e.localizedMessage ?: "An unexpected error occurred during reservation."
                                errorMessage = "Booking error: $msg"
                                snackbarHostState.showSnackbar("Reservation failed: $msg")
                            } finally {
                                isProcessing = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = isReserveEnabled,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Text(
                        text = when {
                            isProcessing -> "Processing..."
                            selectedBookingBranch == null -> "Select a branch to reserve"
                            availableRooms.isEmpty() -> "No rooms available"
                            selectedRoomId == null -> "Select a room number"
                            else -> "Reserve · Pay RM ${"%.2f".format(grandTotal)}"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

// --- TAB 2: MY BOOKINGS ---

@Composable
private fun MyBookingsTabContent(
    appContainer: AppContainer,
    guestId: Long,
    snackbarHostState: SnackbarHostState
) {
    val reservations by appContainer.reservationRepository.getReservationsByGuest(guestId).collectAsState(initial = null)
    var selectedReservationForReview by remember { mutableStateOf<ReservationEntity?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Bookings",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your next little getaway starts here",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        val list = reservations
        if (list == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalBlue)
            }
        } else if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No bookings found. Tap Explore to book your stay!")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list) { res ->
                    BookingCardItem(
                        appContainer = appContainer,
                        reservation = res,
                        onRateClick = { selectedReservationForReview = res }
                    )
                }
            }
        }
    }

    val currentResForReview = selectedReservationForReview
    if (currentResForReview != null) {
        GuestReviewDialog(
            appContainer = appContainer,
            reservation = currentResForReview,
            onDismiss = { selectedReservationForReview = null },
            onSuccess = { msg ->
                selectedReservationForReview = null
                scope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            }
        )
    }
}

@Composable
private fun BookingCardItem(
    appContainer: AppContainer,
    reservation: ReservationEntity,
    onRateClick: () -> Unit
) {
    val currentStay by appContainer.stayReviewRepository.getStayByReservationIdFlow(reservation.reservationId)
        .collectAsState(initial = null)

    val invoiceState = androidx.compose.runtime.produceState<InvoicePaymentEntity?>(initialValue = null, currentStay?.stayId) {
        val sid = currentStay?.stayId
        if (sid != null) {
            value = appContainer.invoiceRepository.getInvoiceByStayIdSync(sid)
        }
    }
    val invoice = invoiceState.value

    val roomState = androidx.compose.runtime.produceState<RoomEntity?>(initialValue = null, reservation.roomId) {
        value = appContainer.database.roomDao().getRoomByIdSync(reservation.roomId)
    }
    val room = roomState.value

    var showReceiptDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val isCheckedIn = reservation.bookingStatus.equals("Checked-In", true) || currentStay?.stayStatus.equals("Checked-In", true) || currentStay?.stayStatus.equals("In-House", true)
    val isCheckedOut = reservation.bookingStatus.equals("Checked-Out", true) || currentStay?.stayStatus.equals("Checked-Out", true)
    val isConfirmed = reservation.bookingStatus.equals("Confirmed", true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderGrey)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(status = if (isCheckedIn) "In-House" else reservation.bookingStatus)
                Text(text = "Ref: B${reservation.reservationId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = reservation.branchName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "${reservation.checkInDate} → ${reservation.checkOutDate} (${reservation.numGuests} guests)",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Digital Stay Confirmation Strip for In-House / Checked-In stays
            if (isCheckedIn && currentStay != null) {
                val activeStay = currentStay!!
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("DIGITAL STAY CONFIRMATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Room Number: Room ${room?.roomNumber ?: reservation.roomId}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Assigned Keycard: ${activeStay.keyCardNo}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Check-In Time: ${activeStay.actualCheckInTime}", fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(6.dp))

                        val isDepartureToday = reservation.checkOutDate == LocalDate.now().toString()
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDepartureToday) StatusAmberBg else Color.White,
                            border = BorderStroke(1.dp, if (isDepartureToday) Color(0xFFF59E0B) else CardBorderGrey)
                        ) {
                            Text(
                                text = "Standard check-out is before 12:00 PM; RM 30.00 late fee applies after 12:00 PM.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDepartureToday) Color(0xFFB45309) else Color.Gray,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Safeguard 4 & Anytime Receipt Viewing: Show button for ANY booking (Confirmed, Checked-In, Checked-Out)
                Button(
                    onClick = { showReceiptDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(text = "View Receipt / Bill", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRateClick,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, RoyalBlue),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(text = "Rate stay", color = RoyalBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (isConfirmed) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                appContainer.reservationRepository.updateReservationStatus(reservation.reservationId, "Cancelled")
                            }
                        }
                    ) {
                        Text("Cancel", color = StatusRedText, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showReceiptDialog) {
        ReceiptDialog(
            appContainer = appContainer,
            reservation = reservation,
            stay = currentStay,
            invoice = invoice,
            onDismiss = { showReceiptDialog = false }
        )
    }
}

@Composable
private fun ReceiptDialog(
    appContainer: AppContainer,
    reservation: ReservationEntity,
    stay: StayCheckInEntity?,
    invoice: InvoicePaymentEntity?,
    onDismiss: () -> Unit
) {
    val addOnsState = androidx.compose.runtime.produceState<List<com.example.miniproject.data.local.model.ReservationAddOnItem>>(initialValue = emptyList(), reservation.reservationId) {
        value = appContainer.reservationRepository.getReservationAddOnsWithDetailsSync(reservation.reservationId)
    }
    val addOnItems = addOnsState.value

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Official Receipt & Itemized Bill", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(reservation.branchName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBlue)
                Text("Booking Ref: B${reservation.reservationId} · Stay ID: #${stay?.stayId ?: "N/A"}", fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, CardBorderGrey)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ITEMIZED CHARGE BREAKDOWN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Room Total: RM ${"%.2f".format(invoice?.roomTotalAmount ?: 0.0)}", fontSize = 13.sp)
                        Text("Add-Ons Amount: RM ${"%.2f".format(invoice?.addOnAmount ?: 0.0)}", fontSize = 13.sp)

                        if (addOnItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            addOnItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("  • ${item.addOnName} x${item.quantity}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("RM ${"%.2f".format(item.unitPrice * item.quantity)}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        if ((invoice?.lateCheckOutFee ?: 0.0) > 0) {
                            Text(
                                text = "Late Check-Out Fee: RM ${"%.2f".format(invoice?.lateCheckOutFee ?: 0.0)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text("Late Check-Out Fee: RM 0.00", fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Grand Total: RM ${"%.2f".format(invoice?.grandTotal ?: 0.0)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Payment Method: ${invoice?.paymentMethod ?: "Pay at Hotel"}", fontSize = 12.sp)
                Text("Payment Status: ${invoice?.paymentStatus ?: "Unpaid"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Payment Date: ${invoice?.paymentDate ?: "N/A"}", fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuestReviewDialog(
    appContainer: AppContainer,
    reservation: ReservationEntity,
    onDismiss: () -> Unit,
    onSuccess: (String) -> Unit
) {
    var starRating by remember { mutableIntStateOf(5) }
    var issueCategory by remember { mutableStateOf("None") }
    var comment by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Rate your stay at ${reservation.branchName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = "Interactive Star Rating (1 - 5):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { starRating = star },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (star <= starRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star Star",
                                tint = if (star <= starRating) SunnyYellow else Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "$starRating / 5 Stars selected",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(text = "Issue Category:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("None", "Air-Cond", "Plumbing", "Cleanliness").forEach { category ->
                        FilterChip(
                            selected = issueCategory == category,
                            onClick = { issueCategory = category },
                            label = { Text(text = category, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Always-Visible Comment Input Box
                OutlinedTextField(
                    value = comment,
                    onValueChange = {
                        comment = it
                        errorMessage = null
                    },
                    label = { Text("Your review & comments (Optional)") },
                    placeholder = { Text("Share your feedback (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = Color(0xFF94A3B8)
                    )
                )

                InlineErrorText(message = errorMessage)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        isSubmitting = true
                        errorMessage = null

                        // 1. Resolve Stay Check-In entity
                        val stay = appContainer.stayReviewRepository.getStayByReservationId(reservation.reservationId)
                        val stayId = if (stay != null) {
                            stay.stayId
                        } else {
                            val newStay = StayCheckInEntity(
                                actualCheckInTime = "${reservation.checkInDate}T14:00:00",
                                actualCheckOutTime = "${reservation.checkOutDate}T12:00:00",
                                keyCardNo = "KC-${reservation.reservationId}",
                                stayStatus = "Checked-Out",
                                reservationId = reservation.reservationId,
                                roomId = reservation.roomId
                            )
                            appContainer.stayReviewRepository.insertStay(newStay)
                        }

                        val isFlagged = starRating <= 2 || (issueCategory != "None" && issueCategory.isNotBlank())
                        val review = GuestReviewEntity(
                            starRating = starRating,
                            reviewComment = comment.trim(),
                            issueCategory = issueCategory,
                            isFlagged = isFlagged,
                            resolutionStatus = if (isFlagged) "Pending" else "Resolved",
                            stayId = stayId
                        )

                        val reviewId = appContainer.stayReviewRepository.insertReviewAndReturnId(review)

                        // 2. If flagged, auto-create Urgent Maintenance Task in HOUSEKEEPING_AND_MAINTENANCE & update room status
                        if (isFlagged) {
                            val isMaint = issueCategory in listOf("Air-Cond", "Plumbing", "Maintenance")
                            val taskType = if (isMaint) "Maintenance Repair" else "Deep Clean"
                            val maintenanceTask = HousekeepingAndMaintenanceEntity(
                                taskType = taskType,
                                priorityLevel = "Urgent",
                                assignedStaffName = "Unassigned Staff",
                                scheduledDate = LocalDate.now().toString(),
                                taskStatus = "Pending",
                                remarks = "Guest Review Issue ($issueCategory): ${comment.trim()}",
                                roomId = reservation.roomId,
                                reviewId = reviewId
                            )
                            appContainer.housekeepingRepository.saveTask(maintenanceTask)

                            val currentRoom = appContainer.roomRepository.getRoomByIdSync(reservation.roomId)
                            if (currentRoom != null && currentRoom.roomStatus.equals("Available", ignoreCase = true)) {
                                val targetStatus = if (isMaint) "Maintenance" else "Dirty"
                                appContainer.roomRepository.updateRoomStatus(reservation.roomId, targetStatus)
                            }
                        }

                        isSubmitting = false
                        onSuccess("Review submitted successfully! Thank you for staying at ${reservation.branchName}.")
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text(text = if (isSubmitting) "Submitting..." else "Submit Review", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- TAB 3: PROFILE & MY REVIEWS HISTORY ---

@Composable
private fun ProfileTabContent(
    appContainer: AppContainer,
    guestId: Long,
    onSignOut: () -> Unit
) {
    val session by appContainer.authRepository.currentSession.collectAsState()
    val effectiveGuestId = guestId.takeIf { it > 0L } ?: session?.guestId ?: 1L

    val guestFlow = remember(effectiveGuestId) { appContainer.guestRepository.getGuestById(effectiveGuestId) }
    val guestState by guestFlow.collectAsState(initial = null)

    val reviewsFlow = remember(effectiveGuestId) { appContainer.stayReviewRepository.getReviewsForGuest(effectiveGuestId) }
    val myReviewsState by reviewsFlow.collectAsState(initial = emptyList())

    var isEditProfileOpen by remember { mutableStateOf(false) }

    val guest = guestState ?: remember(session) {
        val email = session?.email ?: "guest123@gmail.com"
        val name = session?.displayName ?: "Guest User"
        GuestEntity(
            guestId = effectiveGuestId,
            fullName = name,
            icPassportNo = "980101-14-1234",
            phoneNo = "0123456789",
            email = email,
            vipPreference = "Regular guest",
            password = "123456g"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Profile & Account", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = guest.fullName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Guest ID: G00${guest.guestId}", fontSize = 12.sp, color = RoyalBlue)
                        }
                        IconButton(onClick = { isEditProfileOpen = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = RoyalBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "IC / Passport Number", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = guest.icPassportNo, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Phone Number", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = guest.phoneNo, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Email Address", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = guest.email, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "VIP Preference", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = guest.vipPreference, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFFD97706))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // My Reviews History Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RateReview,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "My Review History", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val reviews = myReviewsState
                    if (reviews.isEmpty()) {
                        Text(
                            text = "No reviews submitted yet. Rate your stay after check-out!",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        reviews.forEach { rev ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, CardBorderGrey)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${rev.branchName} · Room ${rev.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = SunnyYellow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${rev.starRating}/5",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFD97706)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    if (rev.issueCategory != "None" && rev.issueCategory.isNotBlank()) {
                                        Text(
                                            text = "Reported Issue: ${rev.issueCategory}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusRedText
                                        )
                                    }

                                    Text(
                                        text = "\"${rev.reviewComment}\"",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Resolution: ${rev.resolutionStatus}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rev.resolutionStatus == "Resolved") Color(0xFF10B981) else Color(0xFFD97706)
                                        )
                                        StatusPill(status = rev.resolutionStatus)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    appContainer.authRepository.logout()
                    onSignOut()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(text = "Logout", fontWeight = FontWeight.Bold)
            }
        }

        if (isEditProfileOpen) {
            EditProfileDialog(
                appContainer = appContainer,
                guest = guest,
                onDismiss = { isEditProfileOpen = false }
            )
        }
    }

@Composable
private fun EditProfileDialog(
    appContainer: AppContainer,
    guest: GuestEntity,
    onDismiss: () -> Unit
) {
    var username by remember { mutableStateOf(guest.fullName) }
    var phoneNo by remember { mutableStateOf(guest.phoneNo.filter { it.isDigit() }.take(11)) }
    var vipPreference by remember { mutableStateOf(guest.vipPreference) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Username Input (Alphabets only)
                OutlinedTextField(
                    value = username,
                    onValueChange = { raw ->
                        username = raw.filter { c -> c.isLetter() || c == ' ' }
                        errorMessage = null
                    },
                    label = { Text("Username") },
                    supportingText = { Text("Alphabets only (no digits or special characters)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Disabled / Read-Only IC Number
                OutlinedTextField(
                    value = guest.icPassportNo,
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text("IC Number") },
                    supportingText = { Text("Identity verification — cannot be edited") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Read-Only Login Email
                OutlinedTextField(
                    value = guest.email,
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text("Email Address") },
                    supportingText = { Text("Account login identifier — cannot be edited") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Phone Number Input (Digits only, max 11)
                OutlinedTextField(
                    value = phoneNo,
                    onValueChange = { raw ->
                        phoneNo = raw.filter { it.isDigit() }.take(11)
                        errorMessage = null
                    },
                    label = { Text("Phone Number") },
                    supportingText = { Text("10 to 11 digits only (no letters or special characters)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Preferences Input
                OutlinedTextField(
                    value = vipPreference,
                    onValueChange = { vipPreference = it },
                    label = { Text("Preferences") },
                    placeholder = { Text("e.g. High Floor, Non-Smoking, Extra Pillows") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                InlineErrorText(message = errorMessage)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val trimmedName = username.trim()
                        if (trimmedName.isBlank() || !trimmedName.any { it.isLetter() } || !trimmedName.all { it.isLetter() || it == ' ' }) {
                            errorMessage = "Username must contain alphabets only (no digits or special characters)."
                            return@launch
                        }

                        val pDigits = phoneNo.filter { it.isDigit() }
                        if (pDigits.length !in 10..11) {
                            errorMessage = "Phone number must be 10 to 11 digits only (no letters or special characters)."
                            return@launch
                        }

                        val updated = guest.copy(
                            fullName = trimmedName,
                            phoneNo = pDigits,
                            vipPreference = vipPreference.trim()
                        )
                        val res = appContainer.guestRepository.saveGuest(updated)
                        if (res.isValid) {
                            appContainer.authRepository.setGuestSession(updated)
                            onDismiss()
                        } else {
                            errorMessage = res.errorMessage
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
