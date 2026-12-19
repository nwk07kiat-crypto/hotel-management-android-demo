package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.dao.StayReviewDao
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.model.TaskWithDetails
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.Flow

class HousekeepingRepository(
    private val housekeepingDao: HousekeepingDao,
    private val roomDao: RoomDao,
    private val stayReviewDao: StayReviewDao? = null,
    private val syncManager: SupabaseSyncManager? = null
) {
    fun getAllTasks(): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getAllTasks()
    fun getTasksWithDetails(): Flow<List<TaskWithDetails>> = housekeepingDao.getTasksWithDetails()
    fun getTasksByStatus(status: String): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getTasksByStatus(status)
    fun getTasksForFlaggedReviews(): Flow<List<HousekeepingAndMaintenanceEntity>> = housekeepingDao.getTasksForFlaggedReviews()
    fun getTaskCount(): Flow<Int> = housekeepingDao.getTaskCount()
    suspend fun getTasksByRoomSync(roomId: Long): List<HousekeepingAndMaintenanceEntity> = housekeepingDao.getTasksByRoomSync(roomId)
    suspend fun getTaskByReviewIdSync(reviewId: Long): HousekeepingAndMaintenanceEntity? =
        housekeepingDao.getTaskByReviewIdSync(reviewId)

    suspend fun saveTask(task: HousekeepingAndMaintenanceEntity): ValidationResult {
        if (task.assignedStaffName.isBlank()) {
            return ValidationResult.error("Assigned staff name is required.")
        }
        if (task.scheduledDate.isBlank()) {
            return ValidationResult.error("Scheduled date is required.")
        }

        val existingTask = if (task.taskId > 0L) housekeepingDao.getTaskByIdSync(task.taskId) else null
        val oldRoomId = if (existingTask != null && existingTask.roomId != task.roomId) existingTask.roomId else null

        val taskToPush = if (task.taskId == 0L) {
            val genId = housekeepingDao.insertTask(task)
            task.copy(taskId = genId)
        } else {
            housekeepingDao.updateTask(task)
            task
        }
        syncManager?.pushHousekeepingTask(taskToPush)

        if (taskToPush.taskStatus.equals("Completed", ignoreCase = true)) {
            checkAndRestoreRoomAvailability(taskToPush.roomId)
        } else {
            val currentRoom = roomDao.getRoomByIdSync(taskToPush.roomId)
            if (currentRoom != null && !currentRoom.roomStatus.equals("Occupied", ignoreCase = true)) {
                val targetStatus = if (taskToPush.taskType.contains("Maintenance", ignoreCase = true)) "Maintenance" else "Dirty"
                val isCurrentlyMaintenance = currentRoom.roomStatus.equals("Maintenance", ignoreCase = true)

                if (isCurrentlyMaintenance && targetStatus.equals("Dirty", ignoreCase = true)) {
                    val activeTasks = housekeepingDao.getTasksByRoomSync(taskToPush.roomId)
                        .filter { !it.taskStatus.equals("Completed", ignoreCase = true) }
                    val hasOtherMaintenanceTask = activeTasks.any { it.taskId != taskToPush.taskId && it.taskType.contains("Maintenance", ignoreCase = true) }
                    val unresolvedReviews = stayReviewDao?.countUnresolvedReviewsForRoom(taskToPush.roomId) ?: 0
                    if (!hasOtherMaintenanceTask && unresolvedReviews == 0) {
                        roomDao.updateRoomStatus(taskToPush.roomId, "Dirty")
                        val updatedRoom = roomDao.getRoomByIdSync(taskToPush.roomId)
                        if (updatedRoom != null) syncManager?.pushRoom(updatedRoom)
                    }
                } else if (!currentRoom.roomStatus.equals(targetStatus, ignoreCase = true)) {
                    roomDao.updateRoomStatus(taskToPush.roomId, targetStatus)
                    val updatedRoom = roomDao.getRoomByIdSync(taskToPush.roomId)
                    if (updatedRoom != null) syncManager?.pushRoom(updatedRoom)
                }
            }
        }

        if (oldRoomId != null) {
            checkAndRestoreRoomAvailability(oldRoomId)
        }

        return ValidationResult.Success
    }

    suspend fun checkAndRestoreRoomAvailability(roomId: Long) {
        val currentRoom = roomDao.getRoomByIdSync(roomId)
        if (currentRoom != null && currentRoom.roomStatus.equals("Occupied", ignoreCase = true)) {
            return
        }
        val remainingTasks = housekeepingDao.countUncompletedTasksForRoom(roomId)
        val unresolvedReviews = stayReviewDao?.countUnresolvedReviewsForRoom(roomId) ?: 0
        if (remainingTasks == 0 && unresolvedReviews == 0) {
            roomDao.updateRoomStatus(roomId, "Available")
            val updatedRoom = roomDao.getRoomByIdSync(roomId)
            if (updatedRoom != null) syncManager?.pushRoom(updatedRoom)
        }
    }

    suspend fun completeTask(taskId: Long, roomId: Long) {
        if (taskId > 0) {
            housekeepingDao.updateTaskStatus(taskId, "Completed")
            val task = housekeepingDao.getTaskByIdSync(taskId)
            if (task != null) syncManager?.pushHousekeepingTask(task)
        }
        checkAndRestoreRoomAvailability(roomId)
    }

    suspend fun canDeleteTask(task: HousekeepingAndMaintenanceEntity): ValidationResult {
        if (task.taskStatus.equals("In Progress", ignoreCase = true)) {
            return ValidationResult.error("Cannot delete task #${task.taskId} because it is currently 'In Progress'.")
        }
        if (task.reviewId != null) {
            val unresolved = housekeepingDao.countUnresolvedReviewForTask(task.reviewId)
            if (unresolved > 0) {
                return ValidationResult.error("Cannot delete task #${task.taskId} because it is linked to an unresolved flagged review.")
            }
        }
        return ValidationResult.Success
    }

    suspend fun deleteTask(task: HousekeepingAndMaintenanceEntity): ValidationResult {
        val check = canDeleteTask(task)
        if (!check.isValid) {
            return check
        }
        housekeepingDao.deleteTask(task)
        syncManager?.deleteHousekeepingTask(task.taskId)
        checkAndRestoreRoomAvailability(task.roomId)
        return ValidationResult.Success
    }
}
