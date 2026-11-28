package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.StayReviewDao
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import kotlinx.coroutines.flow.Flow

class StayReviewRepository(private val stayReviewDao: StayReviewDao) {
    fun getAllStays(): Flow<List<StayCheckInEntity>> = stayReviewDao.getAllStays()
    fun getActiveStays(): Flow<List<StayCheckInEntity>> = stayReviewDao.getActiveStays()
    fun getStayById(stayId: Long): Flow<StayCheckInEntity?> = stayReviewDao.getStayById(stayId)
    fun getStayCount(): Flow<Int> = stayReviewDao.getStayCount()

    fun getAllReviews(): Flow<List<GuestReviewEntity>> = stayReviewDao.getAllReviews()
    fun getFlaggedReviews(): Flow<List<GuestReviewEntity>> = stayReviewDao.getFlaggedReviews()
    fun getReviewCount(): Flow<Int> = stayReviewDao.getReviewCount()
    fun getFlaggedReviewCount(): Flow<Int> = stayReviewDao.getFlaggedReviewCount()

    suspend fun saveStay(stay: StayCheckInEntity): ValidationResult {
        if (stay.keyCardNo.isBlank()) {
            return ValidationResult.error("Key card number is required.")
        }
        if (stay.stayId == 0L) {
            stayReviewDao.insertStay(stay)
        } else {
            stayReviewDao.updateStay(stay)
        }
        return ValidationResult.Success
    }

    suspend fun checkOutStay(stayId: Long, actualCheckOutTime: String) {
        stayReviewDao.updateStayOutTime(stayId, actualCheckOutTime, "Checked-Out")
    }

    suspend fun saveReview(review: GuestReviewEntity): ValidationResult {
        val isFlagged = review.starRating <= 2 || (review.issueCategory != "None" && review.issueCategory.isNotBlank())
        val finalReview = review.copy(isFlagged = isFlagged)
        if (finalReview.reviewId == 0L) {
            stayReviewDao.insertReview(finalReview)
        } else {
            stayReviewDao.updateReview(finalReview)
        }
        return ValidationResult.Success
    }

    suspend fun deleteStay(stay: StayCheckInEntity): ValidationResult {
        val billedOrReviewedCount = stayReviewDao.countInvoicesOrReviewsForStay(stay.stayId)
        if (billedOrReviewedCount > 0) {
            return ValidationResult.error("Cannot delete stay record that has associated invoice payments or guest reviews.")
        }
        stayReviewDao.deleteStay(stay)
        return ValidationResult.Success
    }
}
