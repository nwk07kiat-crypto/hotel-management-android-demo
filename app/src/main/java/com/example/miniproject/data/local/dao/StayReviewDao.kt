package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StayReviewDao {

    // --- STAY CHECK-IN / CHECK-OUT QUERIES ---

    @Query("SELECT * FROM stay_checkin ORDER BY ActualCheckInTime DESC")
    fun getAllStays(): Flow<List<StayCheckInEntity>>

    @Query("SELECT COUNT(*) FROM stay_checkin")
    fun getStayCount(): Flow<Int>

    @Query("SELECT * FROM stay_checkin WHERE StayStatus = 'Checked-In' ORDER BY ActualCheckInTime ASC")
    fun getActiveStays(): Flow<List<StayCheckInEntity>>

    @Query("SELECT * FROM stay_checkin WHERE StayID = :stayId LIMIT 1")
    fun getStayById(stayId: Long): Flow<StayCheckInEntity?>

    @Query("SELECT * FROM stay_checkin WHERE ReservationID = :reservationId LIMIT 1")
    suspend fun getStayByReservationId(reservationId: Long): StayCheckInEntity?

    @Query("""
        SELECT COUNT(*) FROM stay_checkin s
        LEFT JOIN invoice_payment i ON s.StayID = i.StayID
        LEFT JOIN guest_review r ON s.StayID = r.StayID
        WHERE s.StayID = :stayId AND (i.InvoiceID IS NOT NULL OR r.ReviewID IS NOT NULL)
    """)
    suspend fun countInvoicesOrReviewsForStay(stayId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStay(stay: StayCheckInEntity): Long

    @Update
    suspend fun updateStay(stay: StayCheckInEntity)

    @Query("UPDATE stay_checkin SET ActualCheckOutTime = :checkOutTime, StayStatus = :status WHERE StayID = :stayId")
    suspend fun updateStayOutTime(stayId: Long, checkOutTime: String, status: String)

    @Delete
    suspend fun deleteStay(stay: StayCheckInEntity)

    // --- GUEST REVIEW QUERIES ---

    @Query("SELECT * FROM guest_review ORDER BY ReviewID DESC")
    fun getAllReviews(): Flow<List<GuestReviewEntity>>

    @Query("SELECT * FROM guest_review WHERE IsFlagged = 1 ORDER BY ReviewID DESC")
    fun getFlaggedReviews(): Flow<List<GuestReviewEntity>>

    @Query("SELECT COUNT(*) FROM guest_review")
    fun getReviewCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM guest_review WHERE IsFlagged = 1")
    fun getFlaggedReviewCount(): Flow<Int>

    @Query("SELECT * FROM guest_review WHERE ReviewID = :reviewId LIMIT 1")
    fun getReviewById(reviewId: Long): Flow<GuestReviewEntity?>

    @Query("SELECT * FROM guest_review WHERE StayID = :stayId LIMIT 1")
    fun getReviewByStayId(stayId: Long): Flow<GuestReviewEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReview(review: GuestReviewEntity): Long

    @Update
    suspend fun updateReview(review: GuestReviewEntity)

    @Delete
    suspend fun deleteReview(review: GuestReviewEntity)
}
