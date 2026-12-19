package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.model.RoomWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {

    // --- ROOM CATEGORY QUERIES ---

    @Query("SELECT * FROM room_category ORDER BY CategoryName ASC")
    fun getAllRoomCategories(): Flow<List<RoomCategoryEntity>>

    @Query("SELECT * FROM room_category WHERE CategoryID = :categoryId LIMIT 1")
    fun getRoomCategoryById(categoryId: Long): Flow<RoomCategoryEntity?>

    @Query("SELECT * FROM room_category WHERE CategoryID = :categoryId LIMIT 1")
    suspend fun getRoomCategoryByIdSync(categoryId: Long): RoomCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomCategory(category: RoomCategoryEntity): Long

    @Upsert
    suspend fun upsertRoomCategory(category: RoomCategoryEntity): Long

    @Query("DELETE FROM room_category")
    suspend fun deleteAllRoomCategories()

    @Update
    suspend fun updateRoomCategory(category: RoomCategoryEntity)

    @Delete
    suspend fun deleteRoomCategory(category: RoomCategoryEntity)

    // --- ROOM QUERIES ---

    @Query("SELECT * FROM room ORDER BY RoomNumber ASC")
    fun getAllRooms(): Flow<List<RoomEntity>>

    @Query("""
        SELECT r.RoomID as roomId, r.RoomNumber as roomNumber, r.FloorNumber as floorNumber, 
               r.RoomStatus as roomStatus, r.CategoryID as categoryId, 
               c.CategoryName as categoryName, c.BaseRate as baseRate, 
               c.MaxOccupancy as maxOccupancy, c.WindowType as windowType,
               r.BranchName as branchName
        FROM room r
        JOIN room_category c ON r.CategoryID = c.CategoryID
        ORDER BY r.RoomNumber ASC
    """)
    fun getRoomsWithCategory(): Flow<List<RoomWithCategory>>

    @Query("""
        SELECT r.RoomID as roomId, r.RoomNumber as roomNumber, r.FloorNumber as floorNumber, 
               r.RoomStatus as roomStatus, r.CategoryID as categoryId, 
               c.CategoryName as categoryName, c.BaseRate as baseRate, 
               c.MaxOccupancy as maxOccupancy, c.WindowType as windowType,
               r.BranchName as branchName
        FROM room r
        JOIN room_category c ON r.CategoryID = c.CategoryID
        WHERE r.RoomID = :roomId LIMIT 1
    """)
    fun getRoomWithCategoryById(roomId: Long): Flow<RoomWithCategory?>

    @Query("SELECT COUNT(*) FROM room")
    fun getRoomCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM room WHERE RoomStatus = 'Occupied'")
    fun getOccupiedRoomCount(): Flow<Int>

    @Query("SELECT * FROM room WHERE CategoryID = :categoryId ORDER BY RoomNumber ASC")
    suspend fun getRoomsByCategoryIdSync(categoryId: Long): List<RoomEntity>

    @Query("SELECT * FROM room WHERE CategoryID = :categoryId AND RoomStatus = 'Available' LIMIT 1")
    suspend fun getAvailableRoomForCategory(categoryId: Long): RoomEntity?

    @Query("SELECT COUNT(*) FROM room WHERE CategoryID = :categoryId AND RoomStatus = 'Available'")
    fun getAvailableRoomCountForCategory(categoryId: Long): Flow<Int>

    @Query("SELECT * FROM room WHERE FloorNumber = :floorNumber ORDER BY RoomNumber ASC")
    fun getRoomsByFloor(floorNumber: Int): Flow<List<RoomEntity>>

    @Query("SELECT * FROM room WHERE RoomStatus = :status ORDER BY RoomNumber ASC")
    fun getRoomsByStatus(status: String): Flow<List<RoomEntity>>

    @Query("""
        SELECT * FROM room 
        WHERE (:floor IS NULL OR FloorNumber = :floor)
          AND (:categoryId IS NULL OR CategoryID = :categoryId)
          AND (:status IS NULL OR RoomStatus = :status)
        ORDER BY RoomNumber ASC
    """)
    fun getRoomsFiltered(floor: Int?, categoryId: Long?, status: String?): Flow<List<RoomEntity>>

    @Query("SELECT * FROM room WHERE RoomID = :roomId LIMIT 1")
    fun getRoomById(roomId: Long): Flow<RoomEntity?>

    @Query("SELECT * FROM room WHERE RoomID = :roomId LIMIT 1")
    suspend fun getRoomByIdSync(roomId: Long): RoomEntity?

    @Query("SELECT * FROM room WHERE RoomNumber = :roomNumber LIMIT 1")
    suspend fun getRoomByNumber(roomNumber: String): RoomEntity?

    @Query("SELECT COUNT(*) FROM room WHERE RoomNumber = :roomNumber AND RoomID != :excludeRoomId")
    suspend fun countRoomByNumber(roomNumber: String, excludeRoomId: Long = -1): Int

    @Query("SELECT COUNT(*) FROM room WHERE BranchName = :branchName AND RoomNumber = :roomNumber AND RoomID != :excludeRoomId")
    suspend fun countRoomByNumberAndBranch(branchName: String, roomNumber: String, excludeRoomId: Long = -1): Int

    @Query("""
        SELECT COUNT(*) FROM room r
        LEFT JOIN reservation res ON r.RoomID = res.RoomID AND res.BookingStatus IN ('Confirmed', 'Checked-In', 'In-House')
        LEFT JOIN stay_checkin s ON r.RoomID = s.RoomID AND s.StayStatus IN ('Checked-In', 'In-House')
        WHERE r.RoomID = :roomId AND (res.ReservationID IS NOT NULL OR s.StayID IS NOT NULL OR r.RoomStatus = 'Occupied')
    """)
    suspend fun countActiveReservationsOrStaysForRoom(roomId: Long): Int

    @Query("""
        SELECT (
            (SELECT COUNT(*) FROM reservation WHERE RoomID = :roomId) +
            (SELECT COUNT(*) FROM stay_checkin WHERE RoomID = :roomId) +
            (SELECT COUNT(*) FROM housekeeping_and_maintenance WHERE RoomID = :roomId)
        )
    """)
    suspend fun countAnyReservationsStaysOrTasksForRoom(roomId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRoom(room: RoomEntity): Long

    @Upsert
    suspend fun upsertRoom(room: RoomEntity): Long

    @Query("DELETE FROM room")
    suspend fun deleteAllRooms()

    @Update
    suspend fun updateRoom(room: RoomEntity)

    @Query("UPDATE room SET RoomStatus = :status WHERE RoomID = :roomId")
    suspend fun updateRoomStatus(roomId: Long, status: String)

    @Delete
    suspend fun deleteRoom(room: RoomEntity)
}
