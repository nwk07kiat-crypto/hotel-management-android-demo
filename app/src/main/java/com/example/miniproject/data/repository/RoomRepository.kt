package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
import kotlinx.coroutines.flow.Flow

class RoomRepository(private val roomDao: RoomDao) {
    fun getAllRooms(): Flow<List<RoomEntity>> = roomDao.getAllRooms()
    fun getRoomsByFloor(floor: Int): Flow<List<RoomEntity>> = roomDao.getRoomsByFloor(floor)
    fun getRoomsByStatus(status: String): Flow<List<RoomEntity>> = roomDao.getRoomsByStatus(status)
    fun getRoomsFiltered(floor: Int?, categoryId: Long?, status: String?): Flow<List<RoomEntity>> =
        roomDao.getRoomsFiltered(floor, categoryId, status)

    fun getRoomCategories(): Flow<List<RoomCategoryEntity>> = roomDao.getAllRoomCategories()
    fun getRoomById(roomId: Long): Flow<RoomEntity?> = roomDao.getRoomById(roomId)
    fun getRoomCount(): Flow<Int> = roomDao.getRoomCount()
    fun getOccupiedRoomCount(): Flow<Int> = roomDao.getOccupiedRoomCount()

    suspend fun saveRoom(room: RoomEntity): ValidationResult {
        if (room.floorNumber !in 1..4) {
            return ValidationResult.error("Floor number must be between 1 and 4.")
        }
        val duplicateCount = roomDao.countRoomByNumber(room.roomNumber, if (room.roomId == 0L) -1 else room.roomId)
        if (duplicateCount > 0) {
            return ValidationResult.error("Room Number '${room.roomNumber}' already exists.")
        }
        if (room.roomId == 0L) {
            roomDao.insertRoom(room)
        } else {
            roomDao.updateRoom(room)
        }
        return ValidationResult.Success
    }

    suspend fun updateRoomStatus(roomId: Long, status: String) {
        roomDao.updateRoomStatus(roomId, status)
    }

    suspend fun deleteRoom(room: RoomEntity): ValidationResult {
        if (room.roomStatus == "Occupied") {
            return ValidationResult.error("Cannot delete room '${room.roomNumber}' because it is currently Occupied.")
        }
        val activeCount = roomDao.countActiveReservationsOrStaysForRoom(room.roomId)
        if (activeCount > 0) {
            return ValidationResult.error("Cannot delete room '${room.roomNumber}' because it has active bookings or stay records.")
        }
        roomDao.deleteRoom(room)
        return ValidationResult.Success
    }
}
