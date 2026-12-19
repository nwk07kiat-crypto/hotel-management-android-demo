package com.example.miniproject.ui.screens.guests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.repository.GuestRepository
import com.example.miniproject.data.repository.StayReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GuestsUiState(
    val guests: List<GuestEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All guests",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class GuestsViewModel(
    private val guestRepository: GuestRepository,
    private val stayReviewRepository: StayReviewRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow("All guests")
    val selectedFilter: StateFlow<String> = _selectedFilter

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val uiState: StateFlow<GuestsUiState> = combine(
        guestRepository.getAllGuests(),
        stayReviewRepository.getActiveStays(),
        _searchQuery,
        _selectedFilter
    ) { guests, activeStays, query, filter ->
        val activeReservationIds = activeStays.map { it.reservationId }.toSet()

        val filtered = guests.filter { guest ->
            val matchesQuery = query.isBlank() ||
                    guest.fullName.contains(query, ignoreCase = true) ||
                    guest.icPassportNo.contains(query, ignoreCase = true) ||
                    guest.phoneNo.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                "VIP" -> guest.vipPreference.isNotBlank()
                "In-house" -> false // filtered dynamically in reservation if needed, or by VIP/Query
                else -> true
            }
            matchesQuery && matchesFilter
        }

        GuestsUiState(
            guests = filtered,
            searchQuery = query,
            selectedFilter = filter
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GuestsUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun saveGuest(
        guestId: Long,
        fullName: String,
        icPassportNo: String,
        phoneNo: String,
        email: String,
        vipPreference: String,
        existingPassword: String = "",
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val passwordToUse = if (guestId > 0L && existingPassword.isNotBlank()) {
                existingPassword
            } else if (guestId > 0L) {
                guestRepository.getGuestById(guestId).firstOrNull()?.password ?: ""
            } else {
                "123456g"
            }

            val entity = GuestEntity(
                guestId = guestId,
                fullName = fullName.trim(),
                icPassportNo = icPassportNo.trim(),
                phoneNo = phoneNo.trim(),
                email = email.trim(),
                vipPreference = vipPreference.trim(),
                password = passwordToUse
            )
            val result = guestRepository.saveGuest(entity)
            if (result.isValid) {
                _successMessage.value = "Guest details saved"
                onSuccess()
            } else {
                val msg = result.errorMessage ?: "Failed to save guest."
                _errorMessage.value = msg
                onError(msg)
            }
        }
    }

    fun checkCanDeleteGuest(
        guest: GuestEntity,
        onBlocked: (String) -> Unit,
        onCanDelete: (GuestEntity) -> Unit
    ) {
        viewModelScope.launch {
            val result = guestRepository.canDeleteGuest(guest)
            if (!result.isValid) {
                onBlocked(result.errorMessage ?: "Cannot delete guest.")
            } else {
                onCanDelete(guest)
            }
        }
    }

    fun confirmDeleteGuest(
        guest: GuestEntity,
        onBlocked: (String) -> Unit = {},
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = guestRepository.deleteGuest(guest)
            if (!result.isValid) {
                val msg = result.errorMessage ?: "Cannot delete guest."
                _errorMessage.value = msg
                onBlocked(msg)
            } else {
                _successMessage.value = "Guest '${guest.fullName}' deleted."
                onSuccess()
            }
        }
    }

    fun deleteGuest(guest: GuestEntity, onBlocked: (String) -> Unit, onConfirmed: () -> Unit) {
        confirmDeleteGuest(guest, onBlocked, onConfirmed)
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GuestsViewModel(
                    appContainer.guestRepository,
                    appContainer.stayReviewRepository
                ) as T
            }
        }
    }
}
