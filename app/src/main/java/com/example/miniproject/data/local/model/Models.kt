package com.example.miniproject.data.local.model

import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity

data class RoomWithCategory(
    val roomId: Long,
    val roomNumber: String,
    val floorNumber: Int,
    val roomStatus: String,
    val categoryId: Long,
    val categoryName: String,
    val baseRate: Double,
    val maxOccupancy: Int,
    val windowType: String,
    val branchName: String = "Sunny Hotel Subang"
) {
    fun toRoomEntity(): RoomEntity = RoomEntity(
        roomId = roomId,
        roomNumber = roomNumber,
        floorNumber = floorNumber,
        roomStatus = roomStatus,
        categoryId = categoryId,
        branchName = branchName
    )
}

data class ReservationWithDetails(
    val reservationId: Long,
    val bookingDate: String,
    val checkInDate: String,
    val checkOutDate: String,
    val numGuests: Int,
    val bookingStatus: String,
    val guestId: Long,
    val roomId: Long,
    val guestName: String,
    val guestIc: String,
    val guestPhone: String,
    val roomNumber: String,
    val categoryName: String,
    val baseRate: Double,
    val maxOccupancy: Int,
    val branchName: String = "Sunny Hotel Subang"
) {
    fun toReservationEntity(): ReservationEntity = ReservationEntity(
        reservationId = reservationId,
        bookingDate = bookingDate,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        numGuests = numGuests,
        bookingStatus = bookingStatus,
        guestId = guestId,
        roomId = roomId,
        branchName = branchName
    )
}

data class ReservationAddOnItem(
    val addOnCode: String,
    val addOnName: String,
    val unitPrice: Double,
    val quantity: Int
)

data class StayWithDetails(
    val stayId: Long,
    val actualCheckInTime: String,
    val actualCheckOutTime: String?,
    val keyCardNo: String,
    val stayStatus: String,
    val reservationId: Long,
    val roomId: Long,
    val checkInDate: String,
    val checkOutDate: String,
    val guestId: Long,
    val guestName: String,
    val guestPhone: String,
    val roomNumber: String,
    val categoryName: String,
    val baseRate: Double,
    val branchName: String = "Sunny Hotel Subang"
) {
    fun toStayEntity(): StayCheckInEntity = StayCheckInEntity(
        stayId = stayId,
        actualCheckInTime = actualCheckInTime,
        actualCheckOutTime = actualCheckOutTime,
        keyCardNo = keyCardNo,
        stayStatus = stayStatus,
        reservationId = reservationId,
        roomId = roomId
    )
}

data class TaskWithDetails(
    val taskId: Long,
    val taskType: String,
    val priorityLevel: String,
    val assignedStaffName: String,
    val scheduledDate: String,
    val taskStatus: String,
    val remarks: String,
    val roomId: Long,
    val reviewId: Long?,
    val roomNumber: String,
    val roomStatus: String = "Dirty",
    val branchName: String = "Sunny Hotel Subang",
    val reviewComment: String?,
    val issueCategory: String?
) {
    fun toTaskEntity(): HousekeepingAndMaintenanceEntity = HousekeepingAndMaintenanceEntity(
        taskId = taskId,
        taskType = taskType,
        priorityLevel = priorityLevel,
        assignedStaffName = assignedStaffName,
        scheduledDate = scheduledDate,
        taskStatus = taskStatus,
        remarks = remarks,
        roomId = roomId,
        reviewId = reviewId
    )
}

data class ReviewWithDetails(
    val reviewId: Long,
    val starRating: Int,
    val reviewComment: String,
    val issueCategory: String,
    val isFlagged: Boolean,
    val resolutionStatus: String,
    val stayId: Long,
    val roomId: Long,
    val roomNumber: String,
    val guestName: String,
    val branchName: String = "Sunny Hotel Subang"
) {
    fun toReviewEntity(): GuestReviewEntity = GuestReviewEntity(
        reviewId = reviewId,
        starRating = starRating,
        reviewComment = reviewComment,
        issueCategory = issueCategory,
        isFlagged = isFlagged,
        resolutionStatus = resolutionStatus,
        stayId = stayId
    )
}

data class InvoiceWithDetails(
    val invoiceId: Long,
    val roomTotalAmount: Double,
    val addOnAmount: Double,
    val lateCheckOutFee: Double,
    val grandTotal: Double,
    val paymentMethod: String,
    val paymentStatus: String,
    val paymentDate: String,
    val stayId: Long,
    val roomId: Long,
    val roomNumber: String,
    val categoryName: String,
    val baseRate: Double,
    val guestName: String,
    val checkInDate: String,
    val checkOutDate: String,
    val reservationId: Long,
    val branchName: String = "Sunny Hotel Subang",
    val bookingStatus: String = "Confirmed"
) {
    fun toInvoiceEntity(): InvoicePaymentEntity = InvoicePaymentEntity(
        invoiceId = invoiceId,
        roomTotalAmount = roomTotalAmount,
        addOnAmount = addOnAmount,
        lateCheckOutFee = lateCheckOutFee,
        grandTotal = grandTotal,
        paymentMethod = paymentMethod,
        paymentStatus = paymentStatus,
        paymentDate = paymentDate,
        stayId = stayId
    )
}
