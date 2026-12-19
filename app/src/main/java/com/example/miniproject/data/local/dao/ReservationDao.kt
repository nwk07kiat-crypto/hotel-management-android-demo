package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.data.local.model.ReservationWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao {

    // --- RESERVATION QUERIES ---

    @Query("SELECT * FROM reservation ORDER BY CheckInDate DESC")
    fun getAllReservations(): Flow<List<ReservationEntity>>

    @Query("""
        SELECT res.ReservationID as reservationId, res.BookingDate as bookingDate, 
               res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate, 
               res.NumGuests as numGuests, res.BookingStatus as bookingStatus, 
               res.GuestID as guestId, res.RoomID as roomId,
               g.FullName as guestName, g.IcPassportNo as guestIc, g.PhoneNo as guestPhone,
               r.RoomNumber as roomNumber, c.CategoryName as categoryName, c.BaseRate as baseRate, c.MaxOccupancy as maxOccupancy,
               res.BranchName as branchName
        FROM reservation res
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON res.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        ORDER BY res.CheckInDate DESC
    """)
    fun getReservationsWithDetails(): Flow<List<ReservationWithDetails>>

    @Query("""
        SELECT res.ReservationID as reservationId, res.BookingDate as bookingDate, 
               res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate, 
               res.NumGuests as numGuests, res.BookingStatus as bookingStatus, 
               res.GuestID as guestId, res.RoomID as roomId,
               g.FullName as guestName, g.IcPassportNo as guestIc, g.PhoneNo as guestPhone,
               r.RoomNumber as roomNumber, c.CategoryName as categoryName, c.BaseRate as baseRate, c.MaxOccupancy as maxOccupancy,
               res.BranchName as branchName
        FROM reservation res
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON res.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        WHERE res.ReservationID = :reservationId LIMIT 1
    """)
    fun getReservationWithDetailsById(reservationId: Long): Flow<ReservationWithDetails?>

    @Query("""
        SELECT res.ReservationID as reservationId, res.BookingDate as bookingDate, 
               res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate, 
               res.NumGuests as numGuests, res.BookingStatus as bookingStatus, 
               res.GuestID as guestId, res.RoomID as roomId,
               g.FullName as guestName, g.IcPassportNo as guestIc, g.PhoneNo as guestPhone,
               r.RoomNumber as roomNumber, c.CategoryName as categoryName, c.BaseRate as baseRate, c.MaxOccupancy as maxOccupancy,
               res.BranchName as branchName
        FROM reservation res
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON res.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        WHERE res.ReservationID = :reservationId LIMIT 1
    """)
    suspend fun getReservationWithDetailsByIdSync(reservationId: Long): ReservationWithDetails?

    @Query("SELECT COUNT(*) FROM reservation")
    fun getReservationCount(): Flow<Int>

    @Query("SELECT DISTINCT RoomID FROM reservation WHERE BookingStatus = 'Confirmed'")
    fun getConfirmedReservationRoomIds(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM reservation WHERE RoomID = :roomId AND BookingStatus = 'Confirmed'")
    suspend fun countConfirmedReservationsForRoom(roomId: Long): Int

    @Query("SELECT * FROM reservation WHERE GuestID = :guestId ORDER BY CheckInDate DESC")
    fun getReservationsByGuest(guestId: Long): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservation WHERE RoomID = :roomId ORDER BY CheckInDate DESC")
    fun getReservationsByRoom(roomId: Long): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservation WHERE ReservationID = :reservationId LIMIT 1")
    fun getReservationById(reservationId: Long): Flow<ReservationEntity?>

    @Query("SELECT * FROM reservation WHERE ReservationID = :reservationId LIMIT 1")
    suspend fun getReservationByIdSync(reservationId: Long): ReservationEntity?

    @Query("""
        SELECT COUNT(*) FROM reservation 
        WHERE RoomID = :roomId 
          AND ReservationID != :excludeReservationId
          AND BookingStatus IN ('Confirmed', 'Checked-In')
          AND CheckInDate <= :checkOutDate 
          AND CheckOutDate >= :checkInDate
    """)
    suspend fun countOverlappingReservations(
        roomId: Long,
        checkInDate: String,
        checkOutDate: String,
        excludeReservationId: Long = -1
    ): Int

    @Query("""
        SELECT * FROM reservation 
        WHERE RoomID = :roomId 
          AND ReservationID != :excludeReservationId
          AND BookingStatus IN ('Confirmed', 'Checked-In')
          AND CheckInDate <= :checkOutDate 
          AND CheckOutDate >= :checkInDate
        LIMIT 1
    """)
    suspend fun getOverlappingReservationForRoom(
        roomId: Long,
        checkInDate: String,
        checkOutDate: String,
        excludeReservationId: Long = -1
    ): ReservationEntity?

    @Query("""
        SELECT COUNT(*) FROM reservation 
        WHERE GuestID = :guestId 
          AND ReservationID != :excludeReservationId
          AND BookingStatus IN ('Confirmed', 'Checked-In')
          AND CheckInDate <= :checkOutDate 
          AND CheckOutDate >= :checkInDate
    """)
    suspend fun countOverlappingReservationsForGuest(
        guestId: Long,
        checkInDate: String,
        checkOutDate: String,
        excludeReservationId: Long = -1
    ): Int

    @Query("""
        SELECT * FROM reservation 
        WHERE GuestID = :guestId 
          AND ReservationID != :excludeReservationId
          AND BookingStatus IN ('Confirmed', 'Checked-In')
          AND CheckInDate <= :checkOutDate 
          AND CheckOutDate >= :checkInDate
        LIMIT 1
    """)
    suspend fun getOverlappingReservationForGuest(
        guestId: Long,
        checkInDate: String,
        checkOutDate: String,
        excludeReservationId: Long = -1
    ): ReservationEntity?

    @Query("SELECT COUNT(*) FROM stay_checkin WHERE ReservationID = :reservationId")
    suspend fun countStaysForReservation(reservationId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReservation(reservation: ReservationEntity): Long

    @Upsert
    suspend fun upsertReservation(reservation: ReservationEntity): Long

    @Query("DELETE FROM reservation")
    suspend fun deleteAllReservations()

    @Update
    suspend fun updateReservation(reservation: ReservationEntity)

    @Query("UPDATE reservation SET BookingStatus = :status WHERE ReservationID = :reservationId")
    suspend fun updateReservationStatus(reservationId: Long, status: String)

    @Delete
    suspend fun deleteReservation(reservation: ReservationEntity)

    // --- ADDON QUERIES ---

    @Query("SELECT * FROM addon ORDER BY AddOnName ASC")
    fun getAllAddOns(): Flow<List<AddOnEntity>>

    @Query("SELECT * FROM addon ORDER BY AddOnName ASC")
    suspend fun getAllAddOnsSync(): List<AddOnEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddOn(addOn: AddOnEntity)

    @Upsert
    suspend fun upsertAddOn(addOn: AddOnEntity)

    @Query("DELETE FROM addon")
    suspend fun deleteAllAddOns()

    @Query("SELECT * FROM reservation_addon WHERE ReservationID = :reservationId")
    fun getReservationAddOns(reservationId: Long): Flow<List<ReservationAddOnEntity>>

    @Query("""
        SELECT a.AddOnCode as addOnCode, a.AddOnName as addOnName, a.UnitPrice as unitPrice, ra.Quantity as quantity
        FROM reservation_addon ra
        JOIN addon a ON ra.AddOnCode = a.AddOnCode
        WHERE ra.ReservationID = :reservationId
    """)
    fun getReservationAddOnsWithDetails(reservationId: Long): Flow<List<ReservationAddOnItem>>

    @Query("""
        SELECT a.AddOnCode as addOnCode, a.AddOnName as addOnName, a.UnitPrice as unitPrice, ra.Quantity as quantity
        FROM reservation_addon ra
        JOIN addon a ON ra.AddOnCode = a.AddOnCode
        WHERE ra.ReservationID = :reservationId
    """)
    suspend fun getReservationAddOnsWithDetailsSync(reservationId: Long): List<ReservationAddOnItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservationAddOn(reservationAddOn: ReservationAddOnEntity)

    @Upsert
    suspend fun upsertReservationAddOn(reservationAddOn: ReservationAddOnEntity)

    @Query("DELETE FROM reservation_addon")
    suspend fun deleteAllReservationAddOns()

    @Delete
    suspend fun deleteReservationAddOn(reservationAddOn: ReservationAddOnEntity)

    @Query("DELETE FROM reservation_addon WHERE ReservationID = :reservationId")
    suspend fun clearReservationAddOns(reservationId: Long)
}
