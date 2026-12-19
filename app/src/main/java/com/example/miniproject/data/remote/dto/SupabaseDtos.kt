package com.example.miniproject.data.remote.dto

import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.local.entity.GuestReviewEntity
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomCategoryEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.entity.StayCheckInEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RoomCategoryDto(
    @SerialName("category_id") val categoryId: Long? = null,
    @SerialName("category_name") val categoryName: String,
    @SerialName("base_rate") val baseRate: Double,
    @SerialName("max_occupancy") val maxOccupancy: Int,
    @SerialName("window_type") val windowType: String
) {
    fun toEntity() = RoomCategoryEntity(
        categoryId = categoryId ?: 0L,
        categoryName = categoryName,
        baseRate = baseRate,
        maxOccupancy = maxOccupancy,
        windowType = windowType
    )

    companion object {
        fun fromEntity(entity: RoomCategoryEntity) = RoomCategoryDto(
            categoryId = if (entity.categoryId == 0L) null else entity.categoryId,
            categoryName = entity.categoryName,
            baseRate = entity.baseRate,
            maxOccupancy = entity.maxOccupancy,
            windowType = entity.windowType
        )
    }
}

@Serializable
data class RoomDto(
    @SerialName("room_id") val roomId: Long? = null,
    @SerialName("room_number") val roomNumber: String,
    @SerialName("floor_number") val floorNumber: Int,
    @SerialName("room_status") val roomStatus: String,
    @SerialName("category_id") val categoryId: Long,
    @SerialName("branch_name") val branchName: String = "Sunny Hotel Subang"
) {
    fun toEntity() = RoomEntity(
        roomId = roomId ?: 0L,
        roomNumber = roomNumber,
        floorNumber = floorNumber,
        roomStatus = roomStatus,
        categoryId = categoryId,
        branchName = branchName
    )

    companion object {
        fun fromEntity(entity: RoomEntity) = RoomDto(
            roomId = if (entity.roomId == 0L) null else entity.roomId,
            roomNumber = entity.roomNumber,
            floorNumber = entity.floorNumber,
            roomStatus = entity.roomStatus,
            categoryId = entity.categoryId,
            branchName = entity.branchName
        )
    }
}

@Serializable
data class GuestDto(
    @SerialName("guest_id") val guestId: Long? = null,
    @SerialName("full_name") val fullName: String,
    @SerialName("ic_passport_no") val icPassportNo: String,
    @SerialName("phone_no") val phoneNo: String,
    @SerialName("email") val email: String,
    @SerialName("vip_preference") val vipPreference: String,
    @SerialName("password") val password: String = ""
) {
    fun toEntity() = GuestEntity(
        guestId = guestId ?: 0L,
        fullName = fullName,
        icPassportNo = icPassportNo,
        phoneNo = phoneNo,
        email = email,
        vipPreference = vipPreference,
        password = password
    )

    companion object {
        fun fromEntity(entity: GuestEntity) = GuestDto(
            guestId = if (entity.guestId == 0L) null else entity.guestId,
            fullName = entity.fullName,
            icPassportNo = entity.icPassportNo,
            phoneNo = entity.phoneNo,
            email = entity.email,
            vipPreference = entity.vipPreference,
            password = entity.password
        )
    }
}

@Serializable
data class ReservationDto(
    @SerialName("reservation_id") val reservationId: Long? = null,
    @SerialName("booking_date") val bookingDate: String,
    @SerialName("check_in_date") val checkInDate: String,
    @SerialName("check_out_date") val checkOutDate: String,
    @SerialName("num_guests") val numGuests: Int,
    @SerialName("booking_status") val bookingStatus: String,
    @SerialName("guest_id") val guestId: Long,
    @SerialName("room_id") val roomId: Long,
    @SerialName("branch_name") val branchName: String = "Sunny Hotel Subang"
) {
    fun toEntity() = ReservationEntity(
        reservationId = reservationId ?: 0L,
        bookingDate = bookingDate,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        numGuests = numGuests,
        bookingStatus = bookingStatus,
        guestId = guestId,
        roomId = roomId,
        branchName = branchName
    )

    companion object {
        fun fromEntity(entity: ReservationEntity) = ReservationDto(
            reservationId = if (entity.reservationId == 0L) null else entity.reservationId,
            bookingDate = entity.bookingDate,
            checkInDate = entity.checkInDate,
            checkOutDate = entity.checkOutDate,
            numGuests = entity.numGuests,
            bookingStatus = entity.bookingStatus,
            guestId = entity.guestId,
            roomId = entity.roomId,
            branchName = entity.branchName
        )
    }
}

@Serializable
data class AddOnDto(
    @SerialName("add_on_code") val addOnCode: String,
    @SerialName("add_on_name") val addOnName: String,
    @SerialName("unit_price") val unitPrice: Double
) {
    fun toEntity() = AddOnEntity(
        addOnCode = addOnCode,
        addOnName = addOnName,
        unitPrice = unitPrice
    )

    companion object {
        fun fromEntity(entity: AddOnEntity) = AddOnDto(
            addOnCode = entity.addOnCode,
            addOnName = entity.addOnName,
            unitPrice = entity.unitPrice
        )
    }
}

@Serializable
data class ReservationAddOnDto(
    @SerialName("reservation_id") val reservationId: Long,
    @SerialName("add_on_code") val addOnCode: String,
    @SerialName("quantity") val quantity: Int
) {
    fun toEntity() = ReservationAddOnEntity(
        reservationId = reservationId,
        addOnCode = addOnCode,
        quantity = quantity
    )

    companion object {
        fun fromEntity(entity: ReservationAddOnEntity) = ReservationAddOnDto(
            reservationId = entity.reservationId,
            addOnCode = entity.addOnCode,
            quantity = entity.quantity
        )
    }
}

@Serializable
data class StayCheckInDto(
    @SerialName("stay_id") val stayId: Long? = null,
    @SerialName("actual_check_in_time") val actualCheckInTime: String,
    @SerialName("actual_check_out_time") val actualCheckOutTime: String? = null,
    @SerialName("key_card_no") val keyCardNo: String,
    @SerialName("stay_status") val stayStatus: String,
    @SerialName("reservation_id") val reservationId: Long,
    @SerialName("room_id") val roomId: Long
) {
    fun toEntity() = StayCheckInEntity(
        stayId = stayId ?: 0L,
        actualCheckInTime = actualCheckInTime,
        actualCheckOutTime = actualCheckOutTime,
        keyCardNo = keyCardNo,
        stayStatus = stayStatus,
        reservationId = reservationId,
        roomId = roomId
    )

    companion object {
        fun fromEntity(entity: StayCheckInEntity) = StayCheckInDto(
            stayId = if (entity.stayId == 0L) null else entity.stayId,
            actualCheckInTime = entity.actualCheckInTime,
            actualCheckOutTime = entity.actualCheckOutTime,
            keyCardNo = entity.keyCardNo,
            stayStatus = entity.stayStatus,
            reservationId = entity.reservationId,
            roomId = entity.roomId
        )
    }
}

@Serializable
data class GuestReviewDto(
    @SerialName("review_id") val reviewId: Long? = null,
    @SerialName("star_rating") val starRating: Int,
    @SerialName("review_comment") val reviewComment: String,
    @SerialName("issue_category") val issueCategory: String,
    @SerialName("is_flagged") val isFlagged: Boolean,
    @SerialName("resolution_status") val resolutionStatus: String,
    @SerialName("stay_id") val stayId: Long,
    @SerialName("resolution_remarks") val resolutionRemarks: String = ""
) {
    fun toEntity() = GuestReviewEntity(
        reviewId = reviewId ?: 0L,
        starRating = starRating,
        reviewComment = reviewComment,
        issueCategory = issueCategory,
        isFlagged = isFlagged,
        resolutionStatus = resolutionStatus,
        stayId = stayId,
        resolutionRemarks = resolutionRemarks
    )

    companion object {
        fun fromEntity(entity: GuestReviewEntity) = GuestReviewDto(
            reviewId = if (entity.reviewId == 0L) null else entity.reviewId,
            starRating = entity.starRating,
            reviewComment = entity.reviewComment,
            issueCategory = entity.issueCategory,
            isFlagged = entity.isFlagged,
            resolutionStatus = entity.resolutionStatus,
            stayId = entity.stayId,
            resolutionRemarks = entity.resolutionRemarks
        )
    }
}

@Serializable
data class InvoicePaymentDto(
    @SerialName("invoice_id") val invoiceId: Long? = null,
    @SerialName("room_total_amount") val roomTotalAmount: Double,
    @SerialName("add_on_amount") val addOnAmount: Double,
    @SerialName("late_check_out_fee") val lateCheckOutFee: Double,
    @SerialName("grand_total") val grandTotal: Double,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("payment_status") val paymentStatus: String,
    @SerialName("payment_date") val paymentDate: String,
    @SerialName("stay_id") val stayId: Long
) {
    fun toEntity() = InvoicePaymentEntity(
        invoiceId = invoiceId ?: 0L,
        roomTotalAmount = roomTotalAmount,
        addOnAmount = addOnAmount,
        lateCheckOutFee = lateCheckOutFee,
        grandTotal = grandTotal,
        paymentMethod = paymentMethod,
        paymentStatus = paymentStatus,
        paymentDate = paymentDate,
        stayId = stayId
    )

    companion object {
        fun fromEntity(entity: InvoicePaymentEntity) = InvoicePaymentDto(
            invoiceId = if (entity.invoiceId == 0L) null else entity.invoiceId,
            roomTotalAmount = entity.roomTotalAmount,
            addOnAmount = entity.addOnAmount,
            lateCheckOutFee = entity.lateCheckOutFee,
            grandTotal = entity.grandTotal,
            paymentMethod = entity.paymentMethod,
            paymentStatus = entity.paymentStatus,
            paymentDate = entity.paymentDate,
            stayId = entity.stayId
        )
    }
}

@Serializable
data class HousekeepingAndMaintenanceDto(
    @SerialName("task_id") val taskId: Long? = null,
    @SerialName("task_type") val taskType: String,
    @SerialName("priority_level") val priorityLevel: String,
    @SerialName("assigned_staff_name") val assignedStaffName: String,
    @SerialName("scheduled_date") val scheduledDate: String,
    @SerialName("task_status") val taskStatus: String,
    @SerialName("remarks") val remarks: String,
    @SerialName("room_id") val roomId: Long,
    @SerialName("review_id") val reviewId: Long? = null
) {
    fun toEntity() = HousekeepingAndMaintenanceEntity(
        taskId = taskId ?: 0L,
        taskType = taskType,
        priorityLevel = priorityLevel,
        assignedStaffName = assignedStaffName,
        scheduledDate = scheduledDate,
        taskStatus = taskStatus,
        remarks = remarks,
        roomId = roomId,
        reviewId = reviewId
    )

    companion object {
        fun fromEntity(entity: HousekeepingAndMaintenanceEntity) = HousekeepingAndMaintenanceDto(
            taskId = if (entity.taskId == 0L) null else entity.taskId,
            taskType = entity.taskType,
            priorityLevel = entity.priorityLevel,
            assignedStaffName = entity.assignedStaffName,
            scheduledDate = entity.scheduledDate,
            taskStatus = entity.taskStatus,
            remarks = entity.remarks,
            roomId = entity.roomId,
            reviewId = entity.reviewId
        )
    }
}
