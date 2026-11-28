package com.example.miniproject.ui.screens.guest

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusGreenBg
import com.example.miniproject.ui.theme.StatusGreenText
import com.example.miniproject.ui.theme.SunnyYellow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@Composable
fun GuestPortalScreen(
    appContainer: AppContainer,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Explore, 1: My Bookings, 2: Profile
    val session by appContainer.authRepository.currentSession.collectAsState()
    val guestId = session?.guestId ?: 1L

    Scaffold(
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
                    onGoToBookings = { selectedTab = 1 }
                )
                1 -> MyBookingsTabContent(
                    appContainer = appContainer,
                    guestId = guestId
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

@Composable
private fun ExploreTabContent(
    appContainer: AppContainer,
    guestId: Long,
    onGoToBookings: () -> Unit
) {
    val categories by appContainer.roomRepository.getRoomCategories().collectAsState(initial = null)
    val addOns by appContainer.reservationRepository.getAllAddOns().collectAsState(initial = emptyList())

    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedCategoryForBooking by remember { mutableStateOf<RoomCategoryEntity?>(null) }
    var isBookingSheetOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Figma Header Banner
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

                // Location Banner Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Destination",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Sunny Hotel Subang · Selangor",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "14 Nov 2026 → 16 Nov 2026 · 2 nights (2 adults)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
            val filteredCategories = if (selectedCategoryFilter == "All") {
                currentCategories
            } else {
                currentCategories.filter { it.categoryName.contains(selectedCategoryFilter, ignoreCase = true) }
            }

            filteredCategories.forEach { category ->
                RoomCategoryCard(
                    category = category,
                    onBookClick = {
                        selectedCategoryForBooking = category
                        isBookingSheetOpen = true
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Booking Checkout Sheet
    if (isBookingSheetOpen && selectedCategoryForBooking != null) {
        BookingCheckoutSheet(
            appContainer = appContainer,
            category = selectedCategoryForBooking!!,
            guestId = guestId,
            addOns = addOns,
            onDismiss = {
                isBookingSheetOpen = false
                selectedCategoryForBooking = null
            },
            onBookingComplete = {
                isBookingSheetOpen = false
                selectedCategoryForBooking = null
                onGoToBookings()
            }
        )
    }
}

@Composable
private fun RoomCategoryCard(
    category: RoomCategoryEntity,
    onBookClick: () -> Unit
) {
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
                    .height(100.dp),
                color = Color(0xFF1E293B)
            ) {
                Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.BottomStart) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusGreenBg
                        ) {
                            Text(
                                text = "Available",
                                color = StatusGreenText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
                    text = "Sleeps max ${category.maxOccupancy} guests · ${category.windowType}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

// --- MULTI-STEP BOOKING CHECKOUT SHEET ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingCheckoutSheet(
    appContainer: AppContainer,
    category: RoomCategoryEntity,
    guestId: Long,
    addOns: List<AddOnEntity>,
    onDismiss: () -> Unit,
    onBookingComplete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var checkInDate by remember { mutableStateOf("2026-11-14") }
    var checkOutDate by remember { mutableStateOf("2026-11-16") }
    var numGuests by remember { mutableIntStateOf(category.maxOccupancy) }
    var paymentMethod by remember { mutableStateOf("Pay at Hotel") } // "Pay at Hotel" or "Card"
    val addOnQuantities = remember { mutableStateMapOf<String, Int>() }

    var isBookedSuccess by remember { mutableStateOf(false) }
    var createdReservationId by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    // Calculation
    val nights = 2 // 14 to 16
    val roomSubtotal = category.baseRate * nights
    val addOnsTotal = addOns.sumOf { addOn -> (addOnQuantities[addOn.addOnCode] ?: 0) * addOn.unitPrice }
    val grandTotal = roomSubtotal + addOnsTotal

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
                        text = "See you in Subang!",
                        fontSize = 16.sp,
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

                            Text(text = "Sunny Hotel Subang · ${category.categoryName}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Check-In: $checkInDate (from 2:00 PM)", fontSize = 13.sp)
                            Text(text = "Check-Out: $checkOutDate (by 12:00 PM)", fontSize = 13.sp)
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
                    text = "${category.categoryName} · Sunny Hotel Subang",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dates & Guests
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Check-In", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = checkInDate, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Check-Out", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = checkOutDate, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Guests", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "$numGuests guest(s)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Optional Add-Ons
                Text(
                    text = "Select Optional Add-Ons",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                addOns.forEach { addOn ->
                    val qty = addOnQuantities[addOn.addOnCode] ?: 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = addOn.addOnName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(text = "RM ${"%.2f".format(addOn.unitPrice)} each", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (qty > 0) addOnQuantities[addOn.addOnCode] = qty - 1
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            Text(text = "$qty", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(
                                onClick = {
                                    addOnQuantities[addOn.addOnCode] = qty + 1
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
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

                Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            errorMessage = null

                            // Find an available room ID for this category
                            val targetRoom = appContainer.database.roomDao().getAvailableRoomForCategory(category.categoryId)
                                ?: appContainer.database.roomDao().getAllRooms().firstOrNull()?.firstOrNull()

                            val assignedRoomId = targetRoom?.roomId ?: 1L

                            val newReservation = ReservationEntity(
                                bookingDate = "2026-11-28",
                                checkInDate = checkInDate,
                                checkOutDate = checkOutDate,
                                numGuests = numGuests,
                                bookingStatus = "Confirmed",
                                guestId = guestId,
                                roomId = assignedRoomId
                            )

                            val saveRes = appContainer.reservationRepository.saveReservation(
                                reservation = newReservation,
                                maxOccupancy = category.maxOccupancy
                            )

                            if (saveRes.isValid) {
                                val allResList = appContainer.database.reservationDao().getAllReservations().firstOrNull()
                                val resId = allResList?.firstOrNull()?.reservationId ?: 100L
                                createdReservationId = resId

                                // Save Reservation Add-Ons
                                addOnQuantities.forEach { (code, qty) ->
                                    if (qty > 0) {
                                        appContainer.database.reservationDao().insertReservationAddOn(
                                            ReservationAddOnEntity(reservationId = resId, addOnCode = code, quantity = qty)
                                        )
                                    }
                                }

                                // Create Invoice
                                appContainer.invoiceRepository.saveInvoice(
                                    InvoicePaymentEntity(
                                        roomTotalAmount = roomSubtotal,
                                        addOnAmount = addOnsTotal,
                                        lateCheckOutFee = 0.0,
                                        grandTotal = grandTotal,
                                        paymentMethod = if (paymentMethod == "Card") "Credit Card" else "Pay at Hotel",
                                        paymentStatus = if (paymentMethod == "Card") "Paid" else "Unpaid",
                                        paymentDate = "2026-11-28T22:00:00",
                                        stayId = 1L
                                    )
                                )

                                isBookedSuccess = true
                            } else {
                                errorMessage = saveRes.errorMessage
                            }
                            isProcessing = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(
                        text = if (isProcessing) "Processing..." else "Reserve · Pay RM ${"%.2f".format(grandTotal)}",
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
    guestId: Long
) {
    val reservations by appContainer.reservationRepository.getReservationsByGuest(guestId).collectAsState(initial = null)
    var selectedReservationForReview by remember { mutableStateOf<ReservationEntity?>(null) }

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
                        reservation = res,
                        onRateClick = { selectedReservationForReview = res }
                    )
                }
            }
        }
    }

    if (selectedReservationForReview != null) {
        GuestReviewDialog(
            appContainer = appContainer,
            reservation = selectedReservationForReview!!,
            onDismiss = { selectedReservationForReview = null }
        )
    }
}

@Composable
private fun BookingCardItem(
    reservation: ReservationEntity,
    onRateClick: () -> Unit
) {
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
                StatusPill(status = reservation.bookingStatus)
                Text(text = "Ref: B${reservation.reservationId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Sunny Hotel Subang", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "${reservation.checkInDate} → ${reservation.checkOutDate} (${reservation.numGuests} guests)",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRateClick,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, RoyalBlue),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(text = "Rate stay", color = RoyalBlue, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun GuestReviewDialog(
    appContainer: AppContainer,
    reservation: ReservationEntity,
    onDismiss: () -> Unit
) {
    var starRating by remember { mutableIntStateOf(5) }
    var issueCategory by remember { mutableStateOf("None") }
    var comment by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isSubmitted) "Thank you!" else "How was your stay?", fontWeight = FontWeight.Bold) },
        text = {
            if (isSubmitted) {
                Text(text = "Your feedback has been submitted to hotel management.")
            } else {
                Column {
                    Text(text = "Select Star Rating (1 - 5):", fontSize = 13.sp)
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { starRating = star }) {
                                Icon(
                                    imageVector = if (star <= starRating) Icons.Default.Star else Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = SunnyYellow
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Issue Category:", fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("None", "AC", "Plumbing", "Cleanliness").forEach { category ->
                            FilterChip(
                                selected = issueCategory == category,
                                onClick = { issueCategory = category },
                                label = { Text(category, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Comment / Details") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            if (isSubmitted) {
                TextButton(onClick = onDismiss) { Text("Close") }
            } else {
                Button(
                    onClick = {
                        scope.launch {
                            appContainer.stayReviewRepository.saveReview(
                                GuestReviewEntity(
                                    starRating = starRating,
                                    reviewComment = comment.ifBlank { "Guest stay review" },
                                    issueCategory = issueCategory,
                                    isFlagged = starRating <= 2 || issueCategory != "None",
                                    resolutionStatus = "Pending",
                                    stayId = 1L
                                )
                            )
                            isSubmitted = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Submit Review")
                }
            }
        },
        dismissButton = {
            if (!isSubmitted) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

// --- TAB 3: PROFILE ---

@Composable
private fun ProfileTabContent(
    appContainer: AppContainer,
    guestId: Long,
    onSignOut: () -> Unit
) {
    val guestFlow = remember(guestId) { appContainer.guestRepository.getGuestById(guestId) }
    val guestState by guestFlow.collectAsState(initial = null)

    var isEditProfileOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Profile & Account", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        val guest = guestState
        if (guest == null) {
            CircularProgressIndicator(color = RoyalBlue)
        } else {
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
                Text(text = "Sign Out", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (isEditProfileOpen && guestState != null) {
        EditProfileDialog(
            appContainer = appContainer,
            guest = guestState!!,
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
    var fullName by remember { mutableStateOf(guest.fullName) }
    var phoneNo by remember { mutableStateOf(guest.phoneNo) }
    var vipPreference by remember { mutableStateOf(guest.vipPreference) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phoneNo,
                    onValueChange = { phoneNo = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = vipPreference,
                    onValueChange = { vipPreference = it },
                    label = { Text("VIP Preference") },
                    modifier = Modifier.fillMaxWidth()
                )
                InlineErrorText(message = errorMessage)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val updated = guest.copy(
                            fullName = fullName,
                            phoneNo = phoneNo,
                            vipPreference = vipPreference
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
