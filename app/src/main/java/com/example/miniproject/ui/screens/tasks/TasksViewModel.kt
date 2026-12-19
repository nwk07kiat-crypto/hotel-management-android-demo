package com.example.miniproject.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.local.model.TaskWithDetails
import com.example.miniproject.data.repository.HousekeepingRepository
import com.example.miniproject.data.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TasksUiState(
    val tasks: List<TaskWithDetails> = emptyList(),
    val rooms: List<RoomWithCategory> = emptyList(),
    val allRooms: List<RoomWithCategory> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val selectedBranchFilter: String = "All Branches",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TasksViewModel(
    private val housekeepingRepository: HousekeepingRepository,
    private val roomRepository: RoomRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter: StateFlow<String> = _selectedFilter

    private val _selectedBranchFilter = MutableStateFlow("All Branches")
    val selectedBranchFilter: StateFlow<String> = _selectedBranchFilter

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val roomsWithCategory: StateFlow<List<RoomWithCategory>> = roomRepository.getRoomsWithCategory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<TasksUiState> = combine(
        housekeepingRepository.getTasksWithDetails(),
        roomsWithCategory,
        _searchQuery,
        _selectedFilter,
        _selectedBranchFilter
    ) { tasks, rms, query, filter, branch ->
        val filteredRooms = rms.filter { r ->
            branch == "All Branches" || r.branchName.trim().equals(branch.trim(), ignoreCase = true)
        }

        val filteredTasks = tasks.filter { task ->
            val matchesBranch = branch == "All Branches" || task.branchName.trim().equals(branch.trim(), ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    task.roomNumber.contains(query, ignoreCase = true) ||
                    task.assignedStaffName.contains(query, ignoreCase = true) ||
                    task.taskType.contains(query, ignoreCase = true) ||
                    task.remarks.contains(query, ignoreCase = true) ||
                    task.branchName.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                "All" -> true
                "Urgent" -> task.priorityLevel.equals("Urgent", ignoreCase = true)
                "High" -> task.priorityLevel.equals("High", ignoreCase = true)
                else -> task.taskStatus.equals(filter, ignoreCase = true)
            }
            matchesBranch && matchesQuery && matchesFilter
        }

        TasksUiState(
            tasks = filteredTasks,
            rooms = filteredRooms,
            allRooms = rms,
            searchQuery = query,
            selectedFilter = filter,
            selectedBranchFilter = branch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasksUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun saveTask(
        taskId: Long,
        roomId: Long,
        taskType: String,
        priorityLevel: String,
        assignedStaffName: String,
        scheduledDate: String,
        taskStatus: String,
        remarks: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val task = HousekeepingAndMaintenanceEntity(
                taskId = taskId,
                taskType = taskType,
                priorityLevel = priorityLevel,
                assignedStaffName = assignedStaffName.trim(),
                scheduledDate = scheduledDate.trim().ifBlank { LocalDate.now().toString() },
                taskStatus = taskStatus,
                remarks = remarks.trim(),
                roomId = roomId,
                reviewId = null
            )

            val result = housekeepingRepository.saveTask(task)
            if (result.isValid) {
                _successMessage.value = if (taskId == 0L) "Housekeeping task created." else "Task updated."
                onSuccess()
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    fun completeTask(task: TaskWithDetails) {
        viewModelScope.launch {
            housekeepingRepository.completeTask(task.taskId, task.roomId)
            _successMessage.value = "Task #${task.taskId} marked as Completed. Room ${task.roomNumber} updated!"
        }
    }

    fun requestDeleteTask(task: TaskWithDetails, onBlocked: (String) -> Unit, onConfirmNeeded: () -> Unit) {
        viewModelScope.launch {
            val check = housekeepingRepository.canDeleteTask(task.toTaskEntity())
            if (!check.isValid) {
                onBlocked(check.errorMessage ?: "Cannot delete task.")
            } else {
                onConfirmNeeded()
            }
        }
    }

    fun confirmDeleteTask(task: TaskWithDetails) {
        viewModelScope.launch {
            val result = housekeepingRepository.deleteTask(task.toTaskEntity())
            if (result.isValid) {
                _successMessage.value = "Task #${task.taskId} deleted."
            } else {
                _errorMessage.value = result.errorMessage
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TasksViewModel(
                    appContainer.housekeepingRepository,
                    appContainer.roomRepository
                ) as T
            }
        }
    }
}
