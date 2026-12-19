package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.ReservationDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class RoomRepository(
    private val roomDao: RoomDao,
    private val syncManager: SupabaseSyncManager? = null,
    private val reservationDao: ReservationDao? = null,
    private val housekeepingDao: HousekeepingDao? = null
) {
    fun getAllRooms(): Flow<List<RoomEntity>> = roomDao.getAllRooms()
    fun getRoomsWithCategory(): Flow<List<RoomWithCategory>> = roomDao.getRoomsWithCategory()
    fun getRoomWithCategoryById(roomId: Long): Flow<RoomWithCategory?> = roomDao.getRoomWithCategoryById(roomId)
    fun getRoomsByFloor(floor: Int): Flow<List<RoomEntity>> = roomDao.getRoomsByFloor(floor)
    fun getRoomsByStatus(status: String): Flow<List<RoomEntity>> = roomDao.getRoomsByStatus(status)
    fun getRoomsFiltered(floor: Int?, categoryId: Long?, status: String?): Flow<List<RoomEntity>> =
        roomDao.getRoomsFiltered(floor, categoryId, status)

    fun getRoomCategories(): Flow<List<RoomCategoryEntity>> = roomDao.getAllRoomCategories()
    fun getRoomById(roomId: Long): Flow<RoomEntity?> = roomDao.getRoomById(roomId)
    suspend fun getRoomByIdSync(roomId: Long): RoomEntity? = roomDao.getRoomByIdSync(roomId)
    fun getRoomCount(): Flow<Int> = roomDao.getRoomCount()
    fun getOccupiedRoomCount(): Flow<Int> = roomDao.getOccupiedRoomCount()

    fun getConfirmedReservationRoomIds(): Flow<List<Long>> {
        return reservationDao?.getConfirmedReservationRoomIds() ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }

    suspend fun saveRoomCategory(category: RoomCategoryEntity): ValidationResult {
        if (category.categoryName.isBlank()) {
            return ValidationResult.error("Category name cannot be blank.")
        }
        if (category.baseRate < 0) {
            return ValidationResult.error("Base rate cannot be negative.")
        }
        if (category.maxOccupancy < 1) {
            return ValidationResult.error("Max occupancy must be at least 1.")
        }
        roomDao.upsertRoomCategory(category)
        syncManager?.pushRoomCategory(category)
        return ValidationResult.Success
    }

    suspend fun saveRoom(room: RoomEntity): ValidationResult {
        if (room.roomNumber.isBlank()) {
            return ValidationResult.error("Room number cannot be blank.")
        }
        if (room.floorNumber !in 1..4) {
            return ValidationResult.error("Floor number must be between 1 and 4.")
        }
        if (room.branchName.isBlank()) {
            return ValidationResult.error("Branch name is required.")
        }

        val duplicateCount = roomDao.countRoomByNumberAndBranch(room.branchName.trim(), room.roomNumber.trim(), room.roomId)
        if (duplicateCount > 0) {
            return ValidationResult.error("Room ${room.roomNumber.trim()} already exists in ${room.branchName.trim()}.")
        }

        if (room.roomId == 0L) {
            val insertedId = roomDao.insertRoom(room)
            val insertedRoom = room.copy(roomId = insertedId)
            syncManager?.pushRoom(insertedRoom, isNew = true)
            return ValidationResult.Success
        }

        val existingInDb = roomDao.getRoomByIdSync(room.roomId)
            ?: return ValidationResult.error("Room ID ${room.roomId} not found.")

        // Occupied lock guard
        if (existingInDb.roomStatus.equals("Occupied", ignoreCase = true) && !room.roomStatus.equals("Occupied", ignoreCase = true)) {
            return ValidationResult.error("Occupied rooms can only change status after guest check-out.")
        }

        // Manual set to Occupied guard
        if (!existingInDb.roomStatus.equals("Occupied", ignoreCase = true) && room.roomStatus.equals("Occupied", ignoreCase = true)) {
            return ValidationResult.error("Occupied status can only be assigned automatically during guest check-in.")
        }

        roomDao.updateRoom(room)
        syncManager?.pushRoom(room)

        // Check if room has an active confirmed reservation when setting status to Dirty or Maintenance
        if (room.roomStatus.equals("Dirty", ignoreCase = true) || room.roomStatus.equals("Maintenance", ignoreCase = true)) {
            val confirmedCount = reservationDao?.countConfirmedReservationsForRoom(room.roomId) ?: 0
            if (confirmedCount > 0 && housekeepingDao != null) {
                val urgentTask = HousekeepingAndMaintenanceEntity(
                    taskType = if (room.roomStatus.equals("Maintenance", true)) "Maintenance Repair" else "Deep Clean",
                    priorityLevel = "Urgent",
                    assignedStaffName = "Unassigned Staff",
                    scheduledDate = LocalDate.now().toString(),
                    taskStatus = "Pending",
                    remarks = "Urgent: Guest arriving for confirmed reservation on Room ${room.roomNumber}",
                    roomId = room.roomId,
                    reviewId = null
                )
                val taskId = housekeepingDao.insertTask(urgentTask)
                syncManager?.pushHousekeepingTask(urgentTask.copy(taskId = taskId), isNew = true)
            }
        }

        return ValidationResult.Success
    }

    suspend fun updateRoomStatus(roomId: Long, status: String, isSystemTransition: Boolean = false): ValidationResult {
        val existingInDb = roomDao.getRoomByIdSync(roomId)
            ?: return ValidationResult.error("Room ID $roomId not found.")

        if (!isSystemTransition) {
            if (existingInDb.roomStatus.equals("Occupied", ignoreCase = true) && !status.equals("Occupied", ignoreCase = true)) {
                return ValidationResult.error("Occupied rooms can only change status after guest check-out.")
            }

            if (!existingInDb.roomStatus.equals("Occupied", ignoreCase = true) && status.equals("Occupied", ignoreCase = true)) {
                return ValidationResult.error("Occupied status can only be assigned automatically during guest check-in.")
            }
        }

        roomDao.updateRoomStatus(roomId, status)
        val updatedRoom = roomDao.getRoomByIdSync(roomId)
        if (updatedRoom != null) {
            syncManager?.pushRoom(updatedRoom)

            if (status.equals("Dirty", ignoreCase = true) || status.equals("Maintenance", ignoreCase = true)) {
                val confirmedCount = reservationDao?.countConfirmedReservationsForRoom(roomId) ?: 0
                if (confirmedCount > 0 && housekeepingDao != null) {
                    val urgentTask = HousekeepingAndMaintenanceEntity(
                        taskType = if (status.equals("Maintenance", true)) "Maintenance Repair" else "Deep Clean",
                        priorityLevel = "Urgent",
                        assignedStaffName = "Unassigned Staff",
                        scheduledDate = LocalDate.now().toString(),
                        taskStatus = "Pending",
                        remarks = "Urgent: Guest arriving for confirmed reservation on Room ${updatedRoom.roomNumber}",
                        roomId = roomId,
                        reviewId = null
                    )
                    val taskId = housekeepingDao.insertTask(urgentTask)
                    syncManager?.pushHousekeepingTask(urgentTask.copy(taskId = taskId), isNew = true)
                }
            }
        }
        return ValidationResult.Success
    }

    suspend fun deleteRoom(room: RoomEntity): ValidationResult {
        if (room.roomStatus.equals("Occupied", ignoreCase = true)) {
            return ValidationResult.error("Cannot delete Room ${room.roomNumber}. The room is currently Occupied.")
        }
        val activeCount = roomDao.countActiveReservationsOrStaysForRoom(room.roomId)
        if (activeCount > 0) {
            return ValidationResult.error("Cannot delete Room ${room.roomNumber}. The room has active reservations or stays.")
        }
        val anyRefCount = roomDao.countAnyReservationsStaysOrTasksForRoom(room.roomId)
        if (anyRefCount > 0) {
            return ValidationResult.error("Cannot delete Room ${room.roomNumber}. The room has linked records in reservations, stays, or tasks.")
        }

        roomDao.deleteRoom(room)
        syncManager?.deleteRoom(room.roomId)
        return ValidationResult.Success
    }
}
