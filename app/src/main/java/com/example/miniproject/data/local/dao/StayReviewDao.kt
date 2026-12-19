package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import com.example.miniproject.data.local.model.ReviewWithDetails
import com.example.miniproject.data.local.model.StayWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface StayReviewDao {

    // --- STAY CHECK-IN / CHECK-OUT QUERIES ---

    @Query("SELECT * FROM stay_checkin ORDER BY ActualCheckInTime DESC")
    fun getAllStays(): Flow<List<StayCheckInEntity>>

    @Query("""
        SELECT s.StayID as stayId, s.ActualCheckInTime as actualCheckInTime, 
               s.ActualCheckOutTime as actualCheckOutTime, s.KeyCardNo as keyCardNo, 
               s.StayStatus as stayStatus, s.ReservationID as reservationId, s.RoomID as roomId,
               res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate,
               g.GuestID as guestId, g.FullName as guestName, g.PhoneNo as guestPhone,
               r.RoomNumber as roomNumber, c.CategoryName as categoryName, c.BaseRate as baseRate,
               r.BranchName as branchName
        FROM stay_checkin s
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        GROUP BY s.StayID
        ORDER BY s.ActualCheckInTime DESC
    """)
    fun getStaysWithDetails(): Flow<List<StayWithDetails>>

    @Query("""
        SELECT s.StayID as stayId, s.ActualCheckInTime as actualCheckInTime, 
               s.ActualCheckOutTime as actualCheckOutTime, s.KeyCardNo as keyCardNo, 
               s.StayStatus as stayStatus, s.ReservationID as reservationId, s.RoomID as roomId,
               res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate,
               g.GuestID as guestId, g.FullName as guestName, g.PhoneNo as guestPhone,
               r.RoomNumber as roomNumber, c.CategoryName as categoryName, c.BaseRate as baseRate,
               r.BranchName as branchName
        FROM stay_checkin s
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        WHERE s.StayID = :stayId LIMIT 1
    """)
    suspend fun getStayWithDetailsByIdSync(stayId: Long): StayWithDetails?

    @Query("SELECT COUNT(*) FROM stay_checkin")
    fun getStayCount(): Flow<Int>

    @Query("SELECT * FROM stay_checkin WHERE StayStatus IN ('Checked-In', 'In-House') ORDER BY ActualCheckInTime ASC")
    fun getActiveStays(): Flow<List<StayCheckInEntity>>

    @Query("SELECT * FROM stay_checkin WHERE ReservationID = :reservationId LIMIT 1")
    fun getStayByReservationIdFlow(reservationId: Long): Flow<StayCheckInEntity?>

    @Query("SELECT * FROM stay_checkin WHERE StayID = :stayId LIMIT 1")
    fun getStayById(stayId: Long): Flow<StayCheckInEntity?>

    @Query("SELECT * FROM stay_checkin WHERE StayID = :stayId LIMIT 1")
    suspend fun getStayByIdSync(stayId: Long): StayCheckInEntity?

    @Query("SELECT * FROM stay_checkin WHERE ReservationID = :reservationId LIMIT 1")
    suspend fun getStayByReservationId(reservationId: Long): StayCheckInEntity?

    @Query("SELECT * FROM stay_checkin WHERE ReservationID = :reservationId")
    suspend fun getStaysForReservationSync(reservationId: Long): List<StayCheckInEntity>

    @Query("""
        SELECT COUNT(*) FROM stay_checkin s
        LEFT JOIN invoice_payment i ON s.StayID = i.StayID
        LEFT JOIN guest_review r ON s.StayID = r.StayID
        WHERE s.StayID = :stayId AND (i.InvoiceID IS NOT NULL OR r.ReviewID IS NOT NULL)
    """)
    suspend fun countInvoicesOrReviewsForStay(stayId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStay(stay: StayCheckInEntity): Long

    @Upsert
    suspend fun upsertStay(stay: StayCheckInEntity): Long

    @Query("DELETE FROM stay_checkin")
    suspend fun deleteAllStays()

    @Update
    suspend fun updateStay(stay: StayCheckInEntity)

    @Query("UPDATE stay_checkin SET RoomID = :roomId WHERE StayID = :stayId")
    suspend fun updateStayRoom(stayId: Long, roomId: Long)

    @Query("UPDATE stay_checkin SET ActualCheckOutTime = :checkOutTime, StayStatus = :status WHERE StayID = :stayId")
    suspend fun updateStayOutTime(stayId: Long, checkOutTime: String, status: String)

    @Delete
    suspend fun deleteStay(stay: StayCheckInEntity)

    // --- GUEST REVIEW QUERIES ---

    @Query("SELECT * FROM guest_review ORDER BY ReviewID DESC")
    fun getAllReviews(): Flow<List<GuestReviewEntity>>

    @Query("""
        SELECT rev.ReviewID as reviewId, rev.StarRating as starRating, 
               rev.ReviewComment as reviewComment, rev.IssueCategory as issueCategory, 
               rev.IsFlagged as isFlagged, rev.ResolutionStatus as resolutionStatus, 
               rev.StayID as stayId, s.RoomID as roomId, r.RoomNumber as roomNumber, 
               g.FullName as guestName, r.BranchName as branchName
        FROM guest_review rev
        JOIN stay_checkin s ON rev.StayID = s.StayID
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        ORDER BY rev.ReviewID DESC
    """)
    fun getReviewsWithDetails(): Flow<List<ReviewWithDetails>>

    @Query("""
        SELECT rev.ReviewID as reviewId, rev.StarRating as starRating, 
               rev.ReviewComment as reviewComment, rev.IssueCategory as issueCategory, 
               rev.IsFlagged as isFlagged, rev.ResolutionStatus as resolutionStatus, 
               rev.StayID as stayId, s.RoomID as roomId, r.RoomNumber as roomNumber, 
               g.FullName as guestName, r.BranchName as branchName
        FROM guest_review rev
        JOIN stay_checkin s ON rev.StayID = s.StayID
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        WHERE g.GuestID = :guestId
        ORDER BY rev.ReviewID DESC
    """)
    fun getReviewsForGuest(guestId: Long): Flow<List<ReviewWithDetails>>

    @Query("""
        SELECT rev.ReviewID as reviewId, rev.StarRating as starRating, 
               rev.ReviewComment as reviewComment, rev.IssueCategory as issueCategory, 
               rev.IsFlagged as isFlagged, rev.ResolutionStatus as resolutionStatus, 
               rev.StayID as stayId, s.RoomID as roomId, r.RoomNumber as roomNumber, 
               g.FullName as guestName, r.BranchName as branchName
        FROM guest_review rev
        JOIN stay_checkin s ON rev.StayID = s.StayID
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        WHERE rev.IsFlagged = 1
        ORDER BY rev.ReviewID DESC
    """)
    fun getFlaggedReviewsWithDetails(): Flow<List<ReviewWithDetails>>

    @Query("SELECT * FROM guest_review WHERE IsFlagged = 1 ORDER BY ReviewID DESC")
    fun getFlaggedReviews(): Flow<List<GuestReviewEntity>>

    @Query("SELECT COUNT(*) FROM guest_review")
    fun getReviewCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM guest_review WHERE IsFlagged = 1")
    fun getFlaggedReviewCount(): Flow<Int>

    @Query("SELECT * FROM guest_review WHERE ReviewID = :reviewId LIMIT 1")
    fun getReviewById(reviewId: Long): Flow<GuestReviewEntity?>

    @Query("SELECT * FROM guest_review WHERE ReviewID = :reviewId LIMIT 1")
    suspend fun getReviewByIdSync(reviewId: Long): GuestReviewEntity?

    @Query("""
        SELECT COUNT(*) FROM guest_review rev
        JOIN stay_checkin s ON rev.StayID = s.StayID
        WHERE s.RoomID = :roomId AND rev.IsFlagged = 1 AND rev.ResolutionStatus != 'Resolved'
    """)
    suspend fun countUnresolvedReviewsForRoom(roomId: Long): Int

    @Query("SELECT * FROM guest_review WHERE StayID = :stayId LIMIT 1")
    fun getReviewByStayId(stayId: Long): Flow<GuestReviewEntity?>

    @Query("SELECT * FROM guest_review WHERE StayID = :stayId LIMIT 1")
    suspend fun getReviewByStayIdSync(stayId: Long): GuestReviewEntity?

    @Query("UPDATE guest_review SET ResolutionStatus = :resolutionStatus, ResolutionRemarks = :resolutionRemarks WHERE ReviewID = :reviewId")
    suspend fun updateReviewResolutionStatus(reviewId: Long, resolutionStatus: String, resolutionRemarks: String = "")

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReview(review: GuestReviewEntity): Long

    @Upsert
    suspend fun upsertReview(review: GuestReviewEntity): Long

    @Query("DELETE FROM guest_review")
    suspend fun deleteAllReviews()

    @Update
    suspend fun updateReview(review: GuestReviewEntity)

    @Delete
    suspend fun deleteReview(review: GuestReviewEntity)
}
