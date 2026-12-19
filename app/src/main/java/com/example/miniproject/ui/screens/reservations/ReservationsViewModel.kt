package com.example.miniproject.ui.screens.reservations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.data.local.model.ReservationWithDetails
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.repository.GuestRepository
import com.example.miniproject.data.repository.ReservationRepository
import com.example.miniproject.data.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ReservationsUiState(
    val reservations: List<ReservationWithDetails> = emptyList(),
    val guests: List<GuestEntity> = emptyList(),
    val rooms: List<RoomWithCategory> = emptyList(),
    val addOns: List<AddOnEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "All",
    val selectedBranchFilter: String = "All Branches",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ReservationsViewModel(
    private val reservationRepository: ReservationRepository,
    private val guestRepository: GuestRepository,
    private val roomRepository: RoomRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedStatusFilter = MutableStateFlow("All")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter

    private val _selectedBranchFilter = MutableStateFlow("All Branches")
    val selectedBranchFilter: StateFlow<String> = _selectedBranchFilter

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val guests: StateFlow<List<GuestEntity>> = guestRepository.getAllGuests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rooms: StateFlow<List<RoomWithCategory>> = roomRepository.getRoomsWithCategory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addOns: StateFlow<List<AddOnEntity>> = reservationRepository.getAllAddOns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<ReservationsUiState> = combine(
        reservationRepository.getReservationsWithDetails(),
        guests,
        rooms,
        addOns,
        _searchQuery,
        _selectedStatusFilter,
        _selectedBranchFilter
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val resList = array[0] as List<ReservationWithDetails>
        @Suppress("UNCHECKED_CAST")
        val gsts = array[1] as List<GuestEntity>
        @Suppress("UNCHECKED_CAST")
        val rms = array[2] as List<RoomWithCategory>
        @Suppress("UNCHECKED_CAST")
        val aos = array[3] as List<AddOnEntity>
        val query = array[4] as String
        val status = array[5] as String
        val branch = array[6] as String

        val filtered = resList.filter { res ->
            val matchesBranch = branch == "All Branches" || res.branchName.trim().equals(branch.trim(), ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    res.reservationId.toString().contains(query) ||
                    res.guestName.contains(query, ignoreCase = true) ||
                    res.roomNumber.contains(query, ignoreCase = true) ||
                    res.guestIc.contains(query, ignoreCase = true) ||
                    res.branchName.contains(query, ignoreCase = true)

            val matchesStatus = status == "All" || res.bookingStatus.equals(status, ignoreCase = true)
            matchesBranch && matchesQuery && matchesStatus
        }

        ReservationsUiState(
            reservations = filtered,
            guests = gsts,
            rooms = rms,
            addOns = aos,
            searchQuery = query,
            selectedStatusFilter = status,
            selectedBranchFilter = branch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReservationsUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    suspend fun getReservationAddOns(reservationId: Long): List<ReservationAddOnItem> {
        return reservationRepository.getReservationAddOnsWithDetailsSync(reservationId)
    }

    fun saveReservation(
        reservationId: Long,
        guestId: Long,
        roomId: Long,
        checkInDate: String,
        checkOutDate: String,
        numGuests: Int,
        bookingStatus: String,
        addOnQuantities: Map<String, Int>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val room = rooms.value.find { it.roomId == roomId }
            if (room == null) {
                val msg = "Please select a valid room."
                _errorMessage.value = msg
                onError(msg)
                return@launch
            }

            val reservation = ReservationEntity(
                reservationId = reservationId,
                bookingDate = if (reservationId == 0L) LocalDate.now().toString() else LocalDate.now().toString(),
                checkInDate = checkInDate.trim(),
                checkOutDate = checkOutDate.trim(),
                numGuests = numGuests,
                bookingStatus = bookingStatus,
                guestId = guestId,
                roomId = roomId,
                branchName = room.branchName
            )

            val result = reservationRepository.saveReservation(
                reservation = reservation,
                maxOccupancy = room.maxOccupancy,
                addOnQuantities = addOnQuantities
            )

            if (result.isValid) {
                _successMessage.value = if (reservationId == 0L) "Reservation created." else "Reservation updated."
                onSuccess()
            } else {
                val msg = result.errorMessage ?: "Failed to save reservation."
                _errorMessage.value = msg
                onError(msg)
            }
        }
    }

    fun requestDeleteReservation(reservation: ReservationWithDetails, onBlocked: (String) -> Unit, onConfirmNeeded: () -> Unit) {
        viewModelScope.launch {
            val check = reservationRepository.canDeleteReservation(reservation.toReservationEntity())
            if (!check.isValid) {
                onBlocked(check.errorMessage ?: "Cannot delete reservation.")
            } else {
                onConfirmNeeded()
            }
        }
    }

    fun confirmDeleteReservation(reservation: ReservationWithDetails) {
        viewModelScope.launch {
            val result = reservationRepository.deleteReservation(reservation.toReservationEntity())
            if (result.isValid) {
                _successMessage.value = "Reservation #${reservation.reservationId} deleted."
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ReservationsViewModel(
                    appContainer.reservationRepository,
                    appContainer.guestRepository,
                    appContainer.roomRepository
                ) as T
            }
        }
    }
}
