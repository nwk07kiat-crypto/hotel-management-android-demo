package com.example.miniproject.ui.screens.stays

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import com.example.miniproject.data.local.model.ReservationWithDetails
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.local.model.StayWithDetails
import com.example.miniproject.data.repository.HousekeepingRepository
import com.example.miniproject.data.repository.InvoiceRepository
import com.example.miniproject.data.repository.ReservationRepository
import com.example.miniproject.data.repository.RoomRepository
import com.example.miniproject.data.repository.StayReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class UnpaidCheckOutInfo(
    val roomNumber: String,
    val stayId: Long,
    val grandTotal: Double,
    val paymentStatus: String
)

data class StaysUiState(
    val stays: List<StayWithDetails> = emptyList(),
    val arrivingReservations: List<ReservationWithDetails> = emptyList(),
    val availableRooms: List<RoomWithCategory> = emptyList(),
    val searchQuery: String = "",
    val selectedSubTab: String = "In-house",
    val selectedBranchFilter: String = "All Branches",
    val simulatedTime: LocalTime = LocalTime.of(11, 45), // Demo friendly clock simulation
    val isCheckingIn: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val unpaidCheckOutError: UnpaidCheckOutInfo? = null
)

class StaysViewModel(
    private val stayReviewRepository: StayReviewRepository,
    private val reservationRepository: ReservationRepository,
    private val roomRepository: RoomRepository,
    private val housekeepingRepository: HousekeepingRepository,
    private val invoiceRepository: InvoiceRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedSubTab = MutableStateFlow("In-house")
    val selectedSubTab: StateFlow<String> = _selectedSubTab

    private val _selectedBranchFilter = MutableStateFlow("All Branches")
    val selectedBranchFilter: StateFlow<String> = _selectedBranchFilter

    private val _simulatedTime = MutableStateFlow(LocalTime.of(11, 45))
    val simulatedTime: StateFlow<LocalTime> = _simulatedTime

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private val _unpaidCheckOutError = MutableStateFlow<UnpaidCheckOutInfo?>(null)
    val unpaidCheckOutError: StateFlow<UnpaidCheckOutInfo?> = _unpaidCheckOutError

    val staysWithDetails: StateFlow<List<StayWithDetails>> = stayReviewRepository.getStaysWithDetails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reservationsWithDetails: StateFlow<List<ReservationWithDetails>> = reservationRepository.getReservationsWithDetails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val roomsWithCategory: StateFlow<List<RoomWithCategory>> = roomRepository.getRoomsWithCategory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isCheckingIn = MutableStateFlow(false)

    val uiState: StateFlow<StaysUiState> = combine(
        staysWithDetails,
        reservationsWithDetails,
        roomsWithCategory,
        _searchQuery,
        _selectedSubTab,
        _selectedBranchFilter,
        _simulatedTime,
        _isCheckingIn,
        _unpaidCheckOutError
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val stays = array[0] as List<StayWithDetails>
        @Suppress("UNCHECKED_CAST")
        val resList = array[1] as List<ReservationWithDetails>
        @Suppress("UNCHECKED_CAST")
        val rooms = array[2] as List<RoomWithCategory>
        val query = array[3] as String
        val tab = array[4] as String
        val branch = array[5] as String
        val simTime = array[6] as LocalTime
        val checkingIn = array[7] as Boolean
        val unpaidError = array[8] as UnpaidCheckOutInfo?

        val arriving = resList.filter {
            it.bookingStatus.equals("Confirmed", ignoreCase = true) &&
                    (branch == "All Branches" || it.branchName.trim().equals(branch.trim(), ignoreCase = true))
        }
        val availRooms = rooms.filter {
            it.roomStatus.equals("Available", ignoreCase = true) &&
                    (branch == "All Branches" || it.branchName.trim().equals(branch.trim(), ignoreCase = true))
        }

        val filteredStays = stays.filter { stay ->
            val matchesBranch = branch == "All Branches" || stay.branchName.trim().equals(branch.trim(), ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    stay.guestName.contains(query, ignoreCase = true) ||
                    stay.roomNumber.contains(query, ignoreCase = true) ||
                    stay.keyCardNo.contains(query, ignoreCase = true) ||
                    stay.stayId.toString().contains(query) ||
                    stay.branchName.contains(query, ignoreCase = true)
            matchesBranch && matchesQuery
        }

        StaysUiState(
            stays = filteredStays,
            arrivingReservations = arriving,
            availableRooms = availRooms,
            searchQuery = query,
            selectedSubTab = tab,
            selectedBranchFilter = branch,
            simulatedTime = simTime,
            isCheckingIn = checkingIn,
            unpaidCheckOutError = unpaidError
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StaysUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedSubTab(tab: String) {
        _selectedSubTab.value = tab
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun setSimulatedTime(time: LocalTime) {
        _simulatedTime.value = time
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun clearUnpaidCheckOutError() {
        _unpaidCheckOutError.value = null
    }

    fun performCheckIn(
        reservation: ReservationWithDetails,
        keyCardNo: String,
        onSuccess: (StayCheckInEntity) -> Unit
    ) {
        if (_isCheckingIn.value) return
        _isCheckingIn.value = true
        viewModelScope.launch {
            try {
                if (keyCardNo.isBlank()) {
                    _errorMessage.value = "Key card number is required."
                    return@launch
                }

                // Check Room availability & housekeeping clearance
                val targetRoom = roomRepository.getRoomByIdSync(reservation.roomId)
                if (targetRoom != null) {
                    val unresolvedCount = stayReviewRepository.countUnresolvedReviewsForRoom(targetRoom.roomId)
                    if (!targetRoom.roomStatus.equals("Available", ignoreCase = true) || unresolvedCount > 0) {
                        val statusLabel = if (unresolvedCount > 0 && targetRoom.roomStatus.equals("Available", ignoreCase = true)) "Maintenance" else targetRoom.roomStatus
                        _errorMessage.value = "Room ${targetRoom.roomNumber} is currently $statusLabel and cannot be checked in until Housekeeping clears it."
                        return@launch
                    }
                }

                val checkInTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                val stay = StayCheckInEntity(
                    actualCheckInTime = checkInTime,
                    actualCheckOutTime = null,
                    keyCardNo = keyCardNo.trim(),
                    stayStatus = "Checked-In",
                    reservationId = reservation.reservationId,
                    roomId = reservation.roomId
                )

                val result = stayReviewRepository.saveStay(stay)
                if (result.isValid) {
                    // Update Reservation to Checked-In (and persist updated roomId if room was swapped during check-in)
                    val origRes = reservationRepository.getReservationByIdSync(reservation.reservationId)
                    if (origRes != null) {
                        val updatedRes = origRes.copy(roomId = reservation.roomId, bookingStatus = "Checked-In")
                        val resResult = reservationRepository.saveReservation(updatedRes, 4)
                        if (!resResult.isValid) {
                            _errorMessage.value = resResult.errorMessage
                            return@launch
                        }
                    } else {
                        val resResult = reservationRepository.updateReservationStatus(reservation.reservationId, "Checked-In")
                        if (!resResult.isValid) {
                            _errorMessage.value = resResult.errorMessage
                            return@launch
                        }
                    }

                    // Update Room Status to Occupied (system transition)
                    val roomResult = roomRepository.updateRoomStatus(reservation.roomId, "Occupied", isSystemTransition = true)
                    if (!roomResult.isValid) {
                        _errorMessage.value = roomResult.errorMessage
                        return@launch
                    }

                    val insertedStay = stayReviewRepository.getStayByReservationId(reservation.reservationId) ?: stay

                    // Safeguard 1: Auto-create Unpaid invoice on check-in if missing
                    val existingInvoice = invoiceRepository.getInvoiceByStayIdSync(insertedStay.stayId)
                    if (existingInvoice == null) {
                        var nights = 1L
                        try {
                            val inDate = LocalDate.parse(reservation.checkInDate)
                            val outDate = LocalDate.parse(reservation.checkOutDate)
                            nights = ChronoUnit.DAYS.between(inDate, outDate).coerceAtLeast(1)
                        } catch (_: Exception) {
                            nights = 1L
                        }
                        val roomTotal = reservation.baseRate * nights
                        val addOnItems = reservationRepository.getReservationAddOnsWithDetailsSync(reservation.reservationId)
                        val addOnTotal = addOnItems.sumOf { it.unitPrice * it.quantity }
                        val grandTotal = roomTotal + addOnTotal

                        val unpaidInvoice = InvoicePaymentEntity(
                            roomTotalAmount = roomTotal,
                            addOnAmount = addOnTotal,
                            lateCheckOutFee = 0.0,
                            grandTotal = grandTotal,
                            paymentMethod = "Pay at Hotel",
                            paymentStatus = "Unpaid",
                            paymentDate = checkInTime,
                            stayId = insertedStay.stayId
                        )
                        invoiceRepository.saveInvoice(unpaidInvoice)
                    }

                    _successMessage.value = "Check-in completed for Guest ${reservation.guestName} (Room ${reservation.roomNumber})!"
                    onSuccess(insertedStay)
                } else {
                    _errorMessage.value = result.errorMessage
                }
            } finally {
                _isCheckingIn.value = false
            }
        }
    }

    fun extendStay(stay: StayWithDetails, newCheckOutDate: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (newCheckOutDate <= stay.checkInDate) {
                _errorMessage.value = "New Check-Out date must be strictly after Check-In date (${stay.checkInDate})."
                return@launch
            }

            val res = reservationRepository.getReservationByIdSync(stay.reservationId)
            if (res != null) {
                val updatedRes = res.copy(checkOutDate = newCheckOutDate.trim())
                val result = reservationRepository.saveReservation(updatedRes, 4)
                if (result.isValid) {
                    _successMessage.value = "Stay extended to $newCheckOutDate!"
                    onSuccess()
                } else {
                    _errorMessage.value = result.errorMessage
                }
            } else {
                _errorMessage.value = "Reservation record not found."
            }
        }
    }

    fun roomSwap(stay: StayWithDetails, newRoomId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val oldRoomId = stay.roomId
            val newRoom = roomsWithCategory.value.find { it.roomId == newRoomId }
            if (newRoom == null || !newRoom.roomStatus.equals("Available", ignoreCase = true)) {
                _errorMessage.value = "Selected new room is not available."
                return@launch
            }

            // Verify inclusive overlap for new room
            val overlap = reservationRepository.findAvailableRoomForCategoryAndBranch(
                categoryId = newRoom.categoryId,
                branchName = newRoom.branchName,
                checkInDate = stay.checkInDate,
                checkOutDate = stay.checkOutDate
            )
            if (overlap == null || overlap.roomId != newRoomId) {
                _errorMessage.value = "Room ${newRoom.roomNumber} is already reserved for these dates."
                return@launch
            }

            // Update Stay & Reservation Room IDs
            stayReviewRepository.updateStayRoom(stay.stayId, newRoomId)
            val res = reservationRepository.getReservationByIdSync(stay.reservationId)
            if (res != null) {
                reservationRepository.saveReservation(res.copy(roomId = newRoomId), newRoom.maxOccupancy)
            }

            // Set old room to Dirty, new room to Occupied (system transitions)
            val oldResult = roomRepository.updateRoomStatus(oldRoomId, "Dirty", isSystemTransition = true)
            val newResult = roomRepository.updateRoomStatus(newRoomId, "Occupied", isSystemTransition = true)
            if (!oldResult.isValid || !newResult.isValid) {
                _errorMessage.value = oldResult.errorMessage ?: newResult.errorMessage
                return@launch
            }

            _successMessage.value = "Room swapped to Room ${newRoom.roomNumber} successfully!"
            onSuccess()
        }
    }

    fun performCheckOut(
        stay: StayWithDetails,
        onSuccess: (InvoicePaymentEntity) -> Unit
    ) {
        viewModelScope.launch {
            val nowTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            val todayDateStr = LocalDate.now().toString()

            var nights = 1L
            try {
                val inDate = LocalDate.parse(stay.checkInDate)
                val outDate = LocalDate.parse(stay.checkOutDate)
                nights = ChronoUnit.DAYS.between(inDate, outDate)
                if (nights <= 0) nights = 1L
            } catch (_: Exception) {
                nights = 1L
            }

            val roomTotal = stay.baseRate * nights
            val addOnItems = reservationRepository.getReservationAddOnsWithDetailsSync(stay.reservationId)
            val addOnTotal = addOnItems.sumOf { it.unitPrice * it.quantity }

            var existingInvoice = invoiceRepository.getInvoiceByStayIdSync(stay.stayId)

            // Safeguard 1: If invoice is missing, auto-create Unpaid invoice first so staff can settle in Billing
            if (existingInvoice == null) {
                val newUnpaidInvoice = InvoicePaymentEntity(
                    roomTotalAmount = roomTotal,
                    addOnAmount = addOnTotal,
                    lateCheckOutFee = 0.0,
                    grandTotal = roomTotal + addOnTotal,
                    paymentMethod = "Pay at Hotel",
                    paymentStatus = "Unpaid",
                    paymentDate = nowTimeStr,
                    stayId = stay.stayId
                )
                invoiceRepository.saveInvoice(newUnpaidInvoice)
                existingInvoice = invoiceRepository.getInvoiceByStayIdSync(stay.stayId) ?: newUnpaidInvoice
            }

            // Safeguard 2: Compute Late Fee & Save/Update Invoice FIRST
            val isLate = simulatedTime.value.isAfter(LocalTime.of(12, 0))
            val lateFee = if (isLate) 30.0 else 0.0
            val effectiveAddOnTotal = if (addOnItems.isNotEmpty()) addOnTotal else existingInvoice.addOnAmount
            val totalWithLateFee = roomTotal + effectiveAddOnTotal + lateFee

            val updatedInvoice = existingInvoice.copy(
                roomTotalAmount = roomTotal,
                addOnAmount = effectiveAddOnTotal,
                lateCheckOutFee = lateFee,
                grandTotal = totalWithLateFee
            )
            invoiceRepository.saveInvoice(updatedInvoice)
            existingInvoice = invoiceRepository.getInvoiceByStayIdSync(stay.stayId) ?: updatedInvoice

            if (!existingInvoice.paymentStatus.equals("Paid", ignoreCase = true)) {
                _unpaidCheckOutError.value = UnpaidCheckOutInfo(
                    roomNumber = stay.roomNumber,
                    stayId = stay.stayId,
                    grandTotal = totalWithLateFee,
                    paymentStatus = existingInvoice.paymentStatus
                )
                _errorMessage.value = "Cannot check out. Invoice payment status for Room ${stay.roomNumber} is ${existingInvoice.paymentStatus}. Please settle payment in Billing before checking out."
                return@launch
            }

            // Payment IS Paid -> Proceed with database mutations
            // 1. Update Stay & Reservation
            stayReviewRepository.checkOutStay(stay.stayId, nowTimeStr)
            val resResult = reservationRepository.updateReservationStatus(stay.reservationId, "Checked-Out")
            if (!resResult.isValid) {
                _errorMessage.value = resResult.errorMessage
                return@launch
            }

            // 2. Update Room Status to Dirty (system transition)
            val roomResult = roomRepository.updateRoomStatus(stay.roomId, "Dirty", isSystemTransition = true)
            if (!roomResult.isValid) {
                _errorMessage.value = roomResult.errorMessage
                return@launch
            }

            // 3. Auto-create Routine Cleaning Task in Housekeeping if no pending task exists for room
            val activeTasks = housekeepingRepository.getTasksByRoomSync(stay.roomId)
            val hasPendingTask = activeTasks.any { !it.taskStatus.equals("Completed", ignoreCase = true) }
            if (!hasPendingTask) {
                val cleaningTask = HousekeepingAndMaintenanceEntity(
                    taskType = "Cleaning",
                    priorityLevel = "Normal",
                    assignedStaffName = "Unassigned Staff",
                    scheduledDate = todayDateStr,
                    taskStatus = "Pending",
                    remarks = "Routine cleaning post check-out for Room ${stay.roomNumber}",
                    roomId = stay.roomId,
                    reviewId = null
                )
                housekeepingRepository.saveTask(cleaningTask)
            }

            // 4. Update INVOICE_PAYMENT preserving Paid payment metadata & adding late fee if applicable (Safeguard 4)
            val finalInvoiceToSave = existingInvoice.copy(
                roomTotalAmount = roomTotal,
                addOnAmount = effectiveAddOnTotal,
                lateCheckOutFee = lateFee,
                grandTotal = totalWithLateFee,
                paymentMethod = existingInvoice.paymentMethod,
                paymentStatus = existingInvoice.paymentStatus, // Retain "Paid"
                paymentDate = existingInvoice.paymentDate.ifBlank { nowTimeStr }
            )
            invoiceRepository.saveInvoice(finalInvoiceToSave)

            _successMessage.value = "Check-out completed for Room ${stay.roomNumber}!"
            onSuccess(finalInvoiceToSave)
        }
    }

    fun submitGuestReview(
        stayId: Long,
        roomId: Long,
        starRating: Int,
        issueCategory: String,
        reviewComment: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val isFlagged = starRating <= 2 || (issueCategory != "None" && issueCategory.isNotBlank())
            val review = GuestReviewEntity(
                starRating = starRating,
                reviewComment = reviewComment.trim(),
                issueCategory = issueCategory,
                isFlagged = isFlagged,
                resolutionStatus = if (isFlagged) "Pending" else "Resolved",
                stayId = stayId
            )

            val reviewId = stayReviewRepository.insertReviewAndReturnId(review)

            // If flagged, auto-create Urgent Maintenance Task linked by reviewId & update room status
            if (isFlagged) {
                val isMaint = issueCategory in listOf("Air-Cond", "Plumbing", "Maintenance")
                val taskType = if (isMaint) "Maintenance Repair" else "Deep Clean"
                val maintenanceTask = HousekeepingAndMaintenanceEntity(
                    taskType = taskType,
                    priorityLevel = "Urgent",
                    assignedStaffName = "Unassigned Staff",
                    scheduledDate = LocalDate.now().toString(),
                    taskStatus = "Pending",
                    remarks = "Fix $issueCategory: $reviewComment",
                    roomId = roomId,
                    reviewId = reviewId
                )
                housekeepingRepository.saveTask(maintenanceTask)

                val currentRoom = roomRepository.getRoomByIdSync(roomId)
                if (currentRoom != null && currentRoom.roomStatus.equals("Available", ignoreCase = true)) {
                    val targetStatus = if (isMaint) "Maintenance" else "Dirty"
                    roomRepository.updateRoomStatus(roomId, targetStatus)
                }
            }

            _successMessage.value = "Guest review submitted successfully!"
            onSuccess()
        }
    }

    fun requestDeleteStay(stay: StayWithDetails, onBlocked: (String) -> Unit, onConfirmNeeded: () -> Unit) {
        viewModelScope.launch {
            val check = stayReviewRepository.canDeleteStay(stay.stayId)
            if (!check.isValid) {
                onBlocked(check.errorMessage ?: "Cannot delete stay record.")
            } else {
                onConfirmNeeded()
            }
        }
    }

    fun confirmDeleteStay(stay: StayWithDetails) {
        viewModelScope.launch {
            val result = stayReviewRepository.deleteStay(stay.toStayEntity())
            if (result.isValid) {
                _successMessage.value = "Stay record #${stay.stayId} deleted."
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StaysViewModel(
                    appContainer.stayReviewRepository,
                    appContainer.reservationRepository,
                    appContainer.roomRepository,
                    appContainer.housekeepingRepository,
                    appContainer.invoiceRepository
                ) as T
            }
        }
    }
}
