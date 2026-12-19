package com.example.miniproject.ui.screens.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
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

enum class RoomViewMode { LIST, MATRIX }

data class RoomsUiState(
    val rooms: List<RoomWithCategory> = emptyList(),
    val categories: List<RoomCategoryEntity> = emptyList(),
    val guests: List<GuestEntity> = emptyList(),
    val confirmedReservationsRoomIds: Set<Long> = emptySet(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "All",
    val selectedFloorFilter: Int? = null,
    val selectedBranchFilter: String = "All Branches",
    val selectedMatrixBranch: String? = null,
    val viewMode: RoomViewMode = RoomViewMode.LIST,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RoomsViewModel(
    private val roomRepository: RoomRepository,
    private val guestRepository: GuestRepository,
    private val reservationRepository: ReservationRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedStatusFilter = MutableStateFlow("All")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter

    private val _selectedFloorFilter = MutableStateFlow<Int?>(null)
    val selectedFloorFilter: StateFlow<Int?> = _selectedFloorFilter

    private val _selectedBranchFilter = MutableStateFlow("All Branches")
    val selectedBranchFilter: StateFlow<String> = _selectedBranchFilter

    private val _selectedMatrixBranch = MutableStateFlow<String?>(null)
    val selectedMatrixBranch: StateFlow<String?> = _selectedMatrixBranch

    private val _viewMode = MutableStateFlow(RoomViewMode.LIST)
    val viewMode: StateFlow<RoomViewMode> = _viewMode

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val categories: StateFlow<List<RoomCategoryEntity>> = roomRepository.getRoomCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val guests: StateFlow<List<GuestEntity>> = guestRepository.getAllGuests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val confirmedReservationRoomIds: StateFlow<List<Long>> = roomRepository.getConfirmedReservationRoomIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<RoomsUiState> = combine(
        roomRepository.getRoomsWithCategory(),
        categories,
        guests,
        confirmedReservationRoomIds,
        _searchQuery,
        _selectedStatusFilter,
        _selectedFloorFilter,
        _selectedBranchFilter,
        _selectedMatrixBranch,
        _viewMode
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val rooms = array[0] as List<RoomWithCategory>
        @Suppress("UNCHECKED_CAST")
        val cats = array[1] as List<RoomCategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val gsts = array[2] as List<GuestEntity>
        @Suppress("UNCHECKED_CAST")
        val confirmedIds = (array[3] as List<Long>).toSet()
        val query = array[4] as String
        val status = array[5] as String
        val floor = array[6] as Int?
        val branch = array[7] as String
        val matrixBranch = array[8] as String?
        val mode = array[9] as RoomViewMode

        val trimmedQuery = query.trim()
        val filtered = rooms.filter { room ->
            val matchesQuery = trimmedQuery.isBlank() ||
                    room.roomNumber.contains(trimmedQuery, ignoreCase = true) ||
                    room.categoryName.contains(trimmedQuery, ignoreCase = true) ||
                    room.branchName.contains(trimmedQuery, ignoreCase = true) ||
                    room.roomStatus.contains(trimmedQuery, ignoreCase = true) ||
                    room.windowType.contains(trimmedQuery, ignoreCase = true) ||
                    "Floor ${room.floorNumber}".contains(trimmedQuery, ignoreCase = true)

            val matchesStatus = status == "All" || room.roomStatus.equals(status, ignoreCase = true)
            val matchesFloor = floor == null || room.floorNumber == floor
            val matchesBranch = branch == "All Branches" || room.branchName.trim().equals(branch.trim(), ignoreCase = true)

            matchesQuery && matchesStatus && matchesFloor && matchesBranch
        }

        RoomsUiState(
            rooms = filtered,
            categories = cats,
            guests = gsts,
            confirmedReservationsRoomIds = confirmedIds,
            searchQuery = query,
            selectedStatusFilter = status,
            selectedFloorFilter = floor,
            selectedBranchFilter = branch,
            selectedMatrixBranch = matrixBranch,
            viewMode = mode
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoomsUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    fun setFloorFilter(floor: Int?) {
        _selectedFloorFilter.value = floor
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun setSelectedMatrixBranch(branch: String?) {
        _selectedMatrixBranch.value = branch
    }

    fun setViewMode(mode: RoomViewMode) {
        _viewMode.value = mode
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun saveRoom(
        room: RoomWithCategory,
        newStatus: String,
        newCategoryId: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val entity = room.toRoomEntity().copy(
                roomStatus = newStatus,
                categoryId = newCategoryId
            )
            val result = roomRepository.saveRoom(entity)
            if (result.isValid) {
                _successMessage.value = "Room ${room.roomNumber} updated successfully!"
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    fun addRoom(
        roomNumber: String,
        floorNumber: Int,
        categoryId: Long,
        branchName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val newRoom = RoomEntity(
                roomId = 0L,
                roomNumber = roomNumber.trim(),
                floorNumber = floorNumber,
                roomStatus = "Available",
                categoryId = categoryId,
                branchName = branchName.trim()
            )
            val result = roomRepository.saveRoom(newRoom)
            if (result.isValid) {
                _successMessage.value = "Room ${roomNumber.trim()} added successfully to ${branchName.trim()}!"
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    fun deleteRoom(
        room: RoomWithCategory,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val result = roomRepository.deleteRoom(room.toRoomEntity())
            if (result.isValid) {
                _successMessage.value = "Room ${room.roomNumber} deleted from ${room.branchName}."
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    fun saveCategoryDetails(
        category: RoomCategoryEntity,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val result = roomRepository.saveRoomCategory(category)
            if (result.isValid) {
                _successMessage.value = "Category '${category.categoryName}' pricing & details updated!"
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    fun quickBookRoom(
        roomId: Long,
        guestId: Long,
        checkInDate: String,
        checkOutDate: String,
        numGuests: Int,
        maxOccupancy: Int,
        addOnQuantities: Map<String, Int> = emptyMap(),
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val room = roomRepository.getRoomByIdSync(roomId)
            val reservation = ReservationEntity(
                bookingDate = LocalDate.now().toString(),
                checkInDate = checkInDate,
                checkOutDate = checkOutDate,
                numGuests = numGuests,
                bookingStatus = "Confirmed",
                guestId = guestId,
                roomId = roomId,
                branchName = room?.branchName ?: "Sunny Hotel Subang"
            )
            val result = reservationRepository.saveReservation(reservation, maxOccupancy, addOnQuantities)
            if (result.isValid) {
                _successMessage.value = "Quick booking created successfully!"
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RoomsViewModel(
                    appContainer.roomRepository,
                    appContainer.guestRepository,
                    appContainer.reservationRepository
                ) as T
            }
        }
    }
}
