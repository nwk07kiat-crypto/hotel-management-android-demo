package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.InvoiceDao
import com.example.miniproject.data.local.dao.ReservationDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.dao.StayReviewDao
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import com.example.miniproject.data.local.model.ReviewWithDetails
import com.example.miniproject.data.local.model.StayWithDetails
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.Flow

class StayReviewRepository(
    private val stayReviewDao: StayReviewDao,
    private val syncManager: SupabaseSyncManager? = null,
    private val roomDao: RoomDao? = null,
    private val reservationDao: ReservationDao? = null,
    private val housekeepingDao: HousekeepingDao? = null,
    private val invoiceDao: InvoiceDao? = null
) {
    fun getAllStays(): Flow<List<StayCheckInEntity>> = stayReviewDao.getAllStays()
    fun getStaysWithDetails(): Flow<List<StayWithDetails>> = stayReviewDao.getStaysWithDetails()
    suspend fun getStayWithDetailsByIdSync(stayId: Long): StayWithDetails? = stayReviewDao.getStayWithDetailsByIdSync(stayId)
    fun getActiveStays(): Flow<List<StayCheckInEntity>> = stayReviewDao.getActiveStays()
    fun getStayById(stayId: Long): Flow<StayCheckInEntity?> = stayReviewDao.getStayById(stayId)
    suspend fun getStayByIdSync(stayId: Long): StayCheckInEntity? = stayReviewDao.getStayByIdSync(stayId)
    suspend fun getStayByReservationId(reservationId: Long): StayCheckInEntity? = stayReviewDao.getStayByReservationId(reservationId)
    fun getStayByReservationIdFlow(reservationId: Long): Flow<StayCheckInEntity?> = stayReviewDao.getStayByReservationIdFlow(reservationId)
    suspend fun countUnresolvedReviewsForRoom(roomId: Long): Int = stayReviewDao.countUnresolvedReviewsForRoom(roomId)
    fun getStayCount(): Flow<Int> = stayReviewDao.getStayCount()

    fun getAllReviews(): Flow<List<GuestReviewEntity>> = stayReviewDao.getAllReviews()
    fun getReviewsWithDetails(): Flow<List<ReviewWithDetails>> = stayReviewDao.getReviewsWithDetails()
    fun getReviewsForGuest(guestId: Long): Flow<List<ReviewWithDetails>> = stayReviewDao.getReviewsForGuest(guestId)
    fun getFlaggedReviewsWithDetails(): Flow<List<ReviewWithDetails>> = stayReviewDao.getFlaggedReviewsWithDetails()
    fun getFlaggedReviews(): Flow<List<GuestReviewEntity>> = stayReviewDao.getFlaggedReviews()
    fun getReviewCount(): Flow<Int> = stayReviewDao.getReviewCount()
    fun getFlaggedReviewCount(): Flow<Int> = stayReviewDao.getFlaggedReviewCount()

    suspend fun saveStay(stay: StayCheckInEntity): ValidationResult {
        if (stay.keyCardNo.isBlank()) {
            return ValidationResult.error("Key card number is required.")
        }

        // Room status & maintenance defect guard
        if (roomDao != null) {
            val room = roomDao.getRoomByIdSync(stay.roomId)
            if (room != null) {
                val unresolvedDefects = stayReviewDao.countUnresolvedReviewsForRoom(room.roomId)
                if (!room.roomStatus.equals("Available", ignoreCase = true) || unresolvedDefects > 0) {
                    val statusLabel = if (unresolvedDefects > 0 && room.roomStatus.equals("Available", ignoreCase = true)) "Maintenance" else room.roomStatus
                    return ValidationResult.error("Room ${room.roomNumber} is currently $statusLabel and cannot be checked in until Housekeeping clears it.")
                }
            }
        }

        val existingStay = stayReviewDao.getStayByReservationId(stay.reservationId)
        if (stay.stayId == 0L && existingStay != null && (existingStay.stayStatus.equals("Checked-In", ignoreCase = true) || existingStay.stayStatus.equals("In-House", ignoreCase = true))) {
            return ValidationResult.error("Reservation #${stay.reservationId} is already checked in.")
        }

        val targetStay = if (stay.stayId == 0L && existingStay != null) {
            stay.copy(stayId = existingStay.stayId)
        } else {
            stay
        }

        val isNew = targetStay.stayId == 0L
        val stayToPush = if (isNew) {
            val genId = stayReviewDao.insertStay(targetStay)
            targetStay.copy(stayId = genId)
        } else {
            stayReviewDao.updateStay(targetStay)
            targetStay
        }
        syncManager?.pushStayCheckIn(stayToPush, isNew = isNew)
        return ValidationResult.Success
    }

    suspend fun insertStay(stay: StayCheckInEntity): Long {
        val existingStay = stayReviewDao.getStayByReservationId(stay.reservationId)
        if (existingStay != null) {
            val updatedStay = stay.copy(stayId = existingStay.stayId)
            stayReviewDao.updateStay(updatedStay)
            syncManager?.pushStayCheckIn(updatedStay, isNew = false)
            return existingStay.stayId
        }
        val isNew = stay.stayId == 0L
        val genId = stayReviewDao.insertStay(stay)
        val stayToPush = stay.copy(stayId = genId)
        val confirmed = syncManager?.pushStayCheckIn(stayToPush, isNew = isNew) ?: stayToPush
        return confirmed.stayId
    }

    suspend fun updateStayRoom(stayId: Long, roomId: Long) {
        stayReviewDao.updateStayRoom(stayId, roomId)
        val stay = stayReviewDao.getStayByIdSync(stayId)
        if (stay != null) syncManager?.pushStayCheckIn(stay)
    }

    suspend fun checkOutStay(stayId: Long, actualCheckOutTime: String) {
        stayReviewDao.updateStayOutTime(stayId, actualCheckOutTime, "Checked-Out")
        val stay = stayReviewDao.getStayByIdSync(stayId)
        if (stay != null) syncManager?.pushStayCheckIn(stay)
    }

    suspend fun saveReview(review: GuestReviewEntity): ValidationResult {
        val isFlagged = review.starRating <= 2 || (review.issueCategory != "None" && review.issueCategory.isNotBlank())
        val finalReview = review.copy(isFlagged = isFlagged)
        val isNew = finalReview.reviewId == 0L
        val reviewToPush = if (isNew) {
            val genId = stayReviewDao.insertReview(finalReview)
            finalReview.copy(reviewId = genId)
        } else {
            stayReviewDao.updateReview(finalReview)
            finalReview
        }
        syncManager?.pushGuestReview(reviewToPush, isNew = isNew)
        return ValidationResult.Success
    }

    suspend fun insertReviewAndReturnId(review: GuestReviewEntity): Long {
        val isFlagged = review.starRating <= 2 || (review.issueCategory != "None" && review.issueCategory.isNotBlank())
        val finalReview = review.copy(isFlagged = isFlagged)
        val isNew = finalReview.reviewId == 0L
        val genId = stayReviewDao.insertReview(finalReview)
        val reviewToPush = finalReview.copy(reviewId = genId)
        val confirmed = syncManager?.pushGuestReview(reviewToPush, isNew = isNew) ?: reviewToPush
        return confirmed.reviewId
    }

    suspend fun updateReviewResolutionStatus(reviewId: Long, resolutionStatus: String, resolutionRemarks: String = "") {
        stayReviewDao.updateReviewResolutionStatus(reviewId, resolutionStatus, resolutionRemarks)
        val rev = stayReviewDao.getReviewByStayIdSync(reviewId) ?: stayReviewDao.getReviewByIdSync(reviewId)
        if (rev != null) {
            syncManager?.pushGuestReview(rev.copy(resolutionStatus = resolutionStatus, resolutionRemarks = resolutionRemarks))
        }
    }

    suspend fun canDeleteStay(stayId: Long): ValidationResult {
        val billedOrReviewedCount = stayReviewDao.countInvoicesOrReviewsForStay(stayId)
        if (billedOrReviewedCount > 0) {
            return ValidationResult.error("Cannot delete stay record that has associated invoice payments or guest reviews.")
        }
        return ValidationResult.Success
    }

    suspend fun deleteStay(stay: StayCheckInEntity): ValidationResult {
        val check = canDeleteStay(stay.stayId)
        if (!check.isValid) {
            return check
        }
        stayReviewDao.deleteStay(stay)
        syncManager?.deleteStayCheckIn(stay.stayId)
        return ValidationResult.Success
    }
}
