package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import kotlinx.coroutines.flow.Flow

class HousekeepingRepository(
    private val housekeepingDao: HousekeepingDao,
    private val roomDao: RoomDao
) {
    fun getAllTasks(): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getAllTasks()
    fun getTasksByStatus(status: String): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getTasksByStatus(status)
    fun getTasksForFlaggedReviews(): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getTasksForFlaggedReviews()
    fun getTaskCount(): Flow<Int> = housekeepingDao.getTaskCount()

    suspend fun saveTask(task: HousekeepingAndMaintenanceEntity): ValidationResult {
        if (task.assignedStaffName.isBlank()) {
            return ValidationResult.error("Assigned staff name is required.")
        }
        if (task.scheduledDate.isBlank()) {
            return ValidationResult.error("Scheduled date is required.")
        }
        if (task.taskId == 0L) {
            housekeepingDao.insertTask(task)
        } else {
            housekeepingDao.updateTask(task)
        }
        return ValidationResult.Success
    }

    suspend fun completeTask(taskId: Long, roomId: Long) {
        housekeepingDao.updateTaskStatus(taskId, "Completed")
        roomDao.updateRoomStatus(roomId, "Available")
    }

    suspend fun deleteTask(task: HousekeepingAndMaintenanceEntity): ValidationResult {
        val activeOrFlagged = housekeepingDao.countActiveOrFlaggedTasks(task.taskId)
        if (activeOrFlagged > 0) {
            return ValidationResult.error("Cannot delete an active task or a task linked to a flagged review.")
        }
        housekeepingDao.deleteTask(task)
        return ValidationResult.Success
    }
}
