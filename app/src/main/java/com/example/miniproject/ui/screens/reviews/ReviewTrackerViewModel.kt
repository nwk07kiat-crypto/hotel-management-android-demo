package com.example.miniproject.ui.screens.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.model.ReviewWithDetails
import com.example.miniproject.data.repository.HousekeepingRepository
import com.example.miniproject.data.repository.StayReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ReviewTrackerUiState(
    val reviews: List<ReviewWithDetails> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "All", // "All", "Flagged / Pending", "Resolved"
    val selectedBranchFilter: String = "All Branches",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ReviewTrackerViewModel(
    private val stayReviewRepository: StayReviewRepository,
    private val housekeepingRepository: HousekeepingRepository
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

    val uiState: StateFlow<ReviewTrackerUiState> = combine(
        stayReviewRepository.getReviewsWithDetails(),
        _searchQuery,
        _selectedStatusFilter,
        _selectedBranchFilter
    ) { allRevs, query, filter, branch ->
        val filtered = allRevs.filter { rev ->
            val matchesBranch = branch == "All Branches" || rev.branchName.trim().equals(branch.trim(), ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    rev.roomNumber.contains(query, ignoreCase = true) ||
                    rev.guestName.contains(query, ignoreCase = true) ||
                    rev.issueCategory.contains(query, ignoreCase = true) ||
                    rev.reviewComment.contains(query, ignoreCase = true) ||
                    rev.branchName.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                "All" -> true
                "Flagged / Pending" -> rev.isFlagged && !rev.resolutionStatus.equals("Resolved", ignoreCase = true)
                "Resolved" -> rev.resolutionStatus.equals("Resolved", ignoreCase = true)
                else -> rev.resolutionStatus.equals(filter, ignoreCase = true)
            }
            matchesBranch && matchesQuery && matchesFilter
        }

        ReviewTrackerUiState(
            reviews = filtered,
            searchQuery = query,
            selectedStatusFilter = filter,
            selectedBranchFilter = branch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReviewTrackerUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(filter: String) {
        _selectedStatusFilter.value = filter
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun dispatchMaintenanceTask(
        review: ReviewWithDetails,
        assignedStaffName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            if (assignedStaffName.isBlank()) {
                _errorMessage.value = "Assigned staff name is required."
                return@launch
            }

            val task = HousekeepingAndMaintenanceEntity(
                taskType = "Maintenance Repair",
                priorityLevel = "Urgent",
                assignedStaffName = assignedStaffName.trim(),
                scheduledDate = LocalDate.now().toString(),
                taskStatus = "In Progress",
                remarks = "Problem Resolution Tracker: ${review.issueCategory} - ${review.reviewComment}",
                roomId = review.roomId,
                reviewId = review.reviewId
            )

            housekeepingRepository.saveTask(task)
            stayReviewRepository.updateReviewResolutionStatus(review.reviewId, "In Progress")

            _successMessage.value = "Maintenance task dispatched to $assignedStaffName!"
            onSuccess()
        }
    }

    fun resolveReview(
        review: ReviewWithDetails,
        resolutionRemarks: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            if (resolutionRemarks.isBlank()) {
                _errorMessage.value = "Resolution remarks are required."
                return@launch
            }

            // 1. Mark review as Resolved
            stayReviewRepository.updateReviewResolutionStatus(review.reviewId, "Resolved", resolutionRemarks.trim())

            // 2. Complete linked housekeeping task if exists & update room availability
            val linkedTask = housekeepingRepository.getTaskByReviewIdSync(review.reviewId)
            if (linkedTask != null) {
                housekeepingRepository.completeTask(linkedTask.taskId, review.roomId)
            } else {
                housekeepingRepository.checkAndRestoreRoomAvailability(review.roomId)
            }

            _successMessage.value = "Review for Room ${review.roomNumber} resolved!"
            onSuccess()
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ReviewTrackerViewModel(
                    appContainer.stayReviewRepository,
                    appContainer.housekeepingRepository
                ) as T
            }
        }
    }
}
