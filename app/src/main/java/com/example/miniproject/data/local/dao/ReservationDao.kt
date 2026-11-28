package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao {

    // --- RESERVATION QUERIES ---

    @Query("SELECT * FROM reservation ORDER BY CheckInDate DESC")
    fun getAllReservations(): Flow<List<ReservationEntity>>

    @Query("SELECT COUNT(*) FROM reservation")
    fun getReservationCount(): Flow<Int>

    @Query("SELECT * FROM reservation WHERE GuestID = :guestId ORDER BY CheckInDate DESC")
    fun getReservationsByGuest(guestId: Long): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservation WHERE RoomID = :roomId ORDER BY CheckInDate DESC")
    fun getReservationsByRoom(roomId: Long): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservation WHERE ReservationID = :reservationId LIMIT 1")
    fun getReservationById(reservationId: Long): Flow<ReservationEntity?>

    @Query("""
        SELECT COUNT(*) FROM reservation 
        WHERE RoomID = :roomId 
          AND ReservationID != :excludeReservationId
          AND BookingStatus IN ('Confirmed', 'Checked-In')
          AND CheckInDate < :checkOutDate 
          AND CheckOutDate > :checkInDate
    """)
    suspend fun countOverlappingReservations(
        roomId: Long,
        checkInDate: String,
        checkOutDate: String,
        excludeReservationId: Long = -1
    ): Int

    @Query("SELECT COUNT(*) FROM stay_checkin WHERE ReservationID = :reservationId")
    suspend fun countStaysForReservation(reservationId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReservation(reservation: ReservationEntity): Long

    @Update
    suspend fun updateReservation(reservation: ReservationEntity)

    @Query("UPDATE reservation SET BookingStatus = :status WHERE ReservationID = :reservationId")
    suspend fun updateReservationStatus(reservationId: Long, status: String)

    @Delete
    suspend fun deleteReservation(reservation: ReservationEntity)

    // --- ADDON QUERIES ---

    @Query("SELECT * FROM addon ORDER BY AddOnName ASC")
    fun getAllAddOns(): Flow<List<AddOnEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddOn(addOn: AddOnEntity)

    @Query("SELECT * FROM reservation_addon WHERE ReservationID = :reservationId")
    fun getReservationAddOns(reservationId: Long): Flow<List<ReservationAddOnEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservationAddOn(reservationAddOn: ReservationAddOnEntity)

    @Delete
    suspend fun deleteReservationAddOn(reservationAddOn: ReservationAddOnEntity)

    @Query("DELETE FROM reservation_addon WHERE ReservationID = :reservationId")
    suspend fun clearReservationAddOns(reservationId: Long)
}
