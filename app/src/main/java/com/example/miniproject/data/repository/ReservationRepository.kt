package com.example.miniproject.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.example.miniproject.data.local.SunnyHotelDatabase
import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.InvoiceDao
import com.example.miniproject.data.local.dao.ReservationDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.dao.StayReviewDao
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import com.example.miniproject.data.local.entity.RoomEntity
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.data.local.model.ReservationWithDetails
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate

class ReservationRepository(
    private val reservationDao: ReservationDao,
    private val roomDao: RoomDao? = null,
    private val syncManager: SupabaseSyncManager? = null,
    private val guestDao: GuestDao? = null,
    private val stayReviewDao: StayReviewDao? = null,
    private val database: SunnyHotelDatabase? = null,
    private val housekeepingDao: HousekeepingDao? = null,
    private val invoiceDao: InvoiceDao? = null
) {
    fun getAllReservations(): Flow<List<ReservationEntity>> = reservationDao.getAllReservations()
    fun getReservationsWithDetails(): Flow<List<ReservationWithDetails>> = reservationDao.getReservationsWithDetails()
    fun getReservationWithDetailsById(reservationId: Long): Flow<ReservationWithDetails?> =
        reservationDao.getReservationWithDetailsById(reservationId)
    suspend fun getReservationWithDetailsByIdSync(reservationId: Long): ReservationWithDetails? =
        reservationDao.getReservationWithDetailsByIdSync(reservationId)

    fun getReservationsByGuest(guestId: Long): Flow<List<ReservationEntity>> = reservationDao.getReservationsByGuest(guestId)
    fun getReservationById(reservationId: Long): Flow<ReservationEntity?> = reservationDao.getReservationById(reservationId)
    suspend fun getReservationByIdSync(reservationId: Long): ReservationEntity? = reservationDao.getReservationByIdSync(reservationId)
    fun getReservationCount(): Flow<Int> = reservationDao.getReservationCount()

    fun getAllAddOns(): Flow<List<AddOnEntity>> = reservationDao.getAllAddOns()
    suspend fun getAllAddOnsSync(): List<AddOnEntity> = reservationDao.getAllAddOnsSync()
    fun getReservationAddOns(reservationId: Long): Flow<List<ReservationAddOnEntity>> = reservationDao.getReservationAddOns(reservationId)
    fun getReservationAddOnsWithDetails(reservationId: Long): Flow<List<ReservationAddOnItem>> =
        reservationDao.getReservationAddOnsWithDetails(reservationId)
    suspend fun getReservationAddOnsWithDetailsSync(reservationId: Long): List<ReservationAddOnItem> =
        reservationDao.getReservationAddOnsWithDetailsSync(reservationId)

    suspend fun getAvailableRoomsForCategoryAndBranch(
        categoryId: Long,
        branchName: String,
        checkInDate: String,
        checkOutDate: String
    ): List<RoomEntity> {
        val dao = roomDao ?: return emptyList()
        val rooms = dao.getRoomsByCategoryIdSync(categoryId)
        if (rooms.isEmpty()) return emptyList()

        val todayStr = LocalDate.now().toString()
        val isSameDay = checkInDate == todayStr

        val branchRooms = rooms.filter { room ->
            val isNotMaintenance = !room.roomStatus.equals("Maintenance", ignoreCase = true)
            val matchesBranch = branchName == "All Branches" || room.branchName.trim().equals(branchName.trim(), ignoreCase = true)
            val hasNoUnresolvedDefects = (stayReviewDao?.countUnresolvedReviewsForRoom(room.roomId) ?: 0) == 0
            val isCleanForSameDay = !isSameDay || (!room.roomStatus.equals("Dirty", ignoreCase = true) && !room.roomStatus.equals("Occupied", ignoreCase = true))

            isNotMaintenance && matchesBranch && hasNoUnresolvedDefects && isCleanForSameDay
        }

        val availableRooms = mutableListOf<RoomEntity>()
        for (room in branchRooms) {
            val overlaps = reservationDao.countOverlappingReservations(
                roomId = room.roomId,
                checkInDate = checkInDate,
                checkOutDate = checkOutDate,
                excludeReservationId = -1L
            )
            if (overlaps == 0) {
                availableRooms.add(room)
            }
        }
        return availableRooms
    }

    suspend fun findAvailableRoomForCategoryAndBranch(
        categoryId: Long,
        branchName: String,
        checkInDate: String,
        checkOutDate: String
    ): RoomEntity? {
        return getAvailableRoomsForCategoryAndBranch(categoryId, branchName, checkInDate, checkOutDate).firstOrNull()
    }

    suspend fun countAvailableRoomsForCategoryAndBranch(
        categoryId: Long,
        branchName: String,
        checkInDate: String,
        checkOutDate: String
    ): Int {
        return getAvailableRoomsForCategoryAndBranch(categoryId, branchName, checkInDate, checkOutDate).size
    }

    suspend fun saveReservation(
        reservation: ReservationEntity,
        maxOccupancy: Int,
        addOnQuantities: Map<String, Int>? = null,
        @Suppress("UNUSED_PARAMETER") isGuestBooking: Boolean = false
    ): ValidationResult {
        // Trigger lightweight sync from Supabase so cross-device bookings are caught immediately
        try {
            syncManager?.pullAllFromSupabase()
        } catch (_: Exception) {
            // Safe offline fallback
        }

        if (reservation.checkOutDate <= reservation.checkInDate) {
            return ValidationResult.error("Check-Out date must be strictly after Check-In date.")
        }
        val hardMax = minOf(6, maxOccupancy + 2)
        if (reservation.numGuests > hardMax) {
            return ValidationResult.error("Maximum occupancy for this room (including extra beds) is $hardMax guests.")
        }
        if (reservation.numGuests < 1) {
            return ValidationResult.error("Number of guests must be at least 1.")
        }

        val requiredExtraBeds = (reservation.numGuests - maxOccupancy).coerceAtLeast(0)

        // Foreign key validation: Verify GuestID exists
        if (guestDao != null) {
            val guest = guestDao.getGuestByIdSync(reservation.guestId)
            if (guest == null) {
                return ValidationResult.error("Guest record (ID ${reservation.guestId}) does not exist in database.")
            }
        }

        // Verify Target Room status & maintenance guards
        val targetRoom = roomDao?.getRoomByIdSync(reservation.roomId)
        if (targetRoom != null) {
            if (targetRoom.roomStatus.equals("Maintenance", ignoreCase = true)) {
                return ValidationResult.error("Room ${targetRoom.roomNumber} is currently under maintenance and unavailable for booking.")
            }
            val unresolvedDefects = stayReviewDao?.countUnresolvedReviewsForRoom(targetRoom.roomId) ?: 0
            if (unresolvedDefects > 0) {
                return ValidationResult.error("Room ${targetRoom.roomNumber} is currently under maintenance and unavailable for booking.")
            }
            val todayStr = LocalDate.now().toString()
            if (reservation.checkInDate == todayStr && (targetRoom.roomStatus.equals("Dirty", ignoreCase = true) || targetRoom.roomStatus.equals("Occupied", ignoreCase = true))) {
                return ValidationResult.error("Room ${targetRoom.roomNumber} is currently ${targetRoom.roomStatus} and unavailable for same-day booking until cleaned.")
            }
        }

        // Safeguard 3: Determine effective add-ons for validation
        val validationAddOns: Map<String, Int> = if (addOnQuantities != null) {
            addOnQuantities
        } else if (reservation.reservationId != 0L) {
            val existing = reservationDao.getReservationAddOnsWithDetailsSync(reservation.reservationId)
            existing.associate { it.addOnCode to it.quantity }
        } else {
            emptyMap()
        }

        // Validate Add-On Quantity Caps & Mandatory Extra Beds using validationAddOns
        validationAddOns.forEach { (code, qty) ->
            when (code.uppercase()) {
                "ADD01", "BED_EXTRA" -> {
                    if (qty < requiredExtraBeds) {
                        return ValidationResult.error("At least $requiredExtraBeds Extra Bed(s) required for ${reservation.numGuests} guests in a $maxOccupancy-pax room.")
                    }
                    if (qty > 2) {
                        return ValidationResult.error("Extra Bed (ADD01) quantity cannot exceed 2 per room.")
                    }
                }
                "BREAKFAST", "ADD02" -> {
                    if (qty > reservation.numGuests) return ValidationResult.error("Buffet Breakfast quantity cannot exceed number of guests (${reservation.numGuests}).")
                }
                "ADD03", "SHUTTLE" -> {
                    if (qty > 2) return ValidationResult.error("Airport Shuttle (ADD03) quantity cannot exceed 2 per stay.")
                }
                "ADD04", "EARLY_CHECKIN" -> {
                    if (qty > 1) return ValidationResult.error("Early Check-In (ADD04) quantity cannot exceed 1 per stay.")
                }
            }
        }

        val excludeId = if (reservation.reservationId == 0L) -1L else reservation.reservationId

        // Room Overlap Check (All Guests - strictly per physical RoomID)
        val roomOverlap = reservationDao.getOverlappingReservationForRoom(
            roomId = reservation.roomId,
            checkInDate = reservation.checkInDate,
            checkOutDate = reservation.checkOutDate,
            excludeReservationId = excludeId
        )
        if (roomOverlap != null) {
            val roomNum = targetRoom?.roomNumber ?: reservation.roomId.toString()
            return ValidationResult.error("Room $roomNum is already reserved from ${roomOverlap.checkInDate} to ${roomOverlap.checkOutDate} (inclusive). Please choose different dates or another room.")
        }

        val isNew = reservation.reservationId == 0L
        val resId = if (isNew) {
            reservationDao.insertReservation(reservation)
        } else {
            reservationDao.updateReservation(reservation)
            reservation.reservationId
        }
        val resToPush = reservation.copy(reservationId = resId)
        val confirmedRes = syncManager?.pushReservation(resToPush, isNew = isNew) ?: resToPush
        val finalResId = confirmedRes.reservationId

        // Update add-ons ONLY if addOnQuantities is non-null
        if (addOnQuantities != null) {
            reservationDao.clearReservationAddOns(finalResId)
            syncManager?.deleteReservationAddOnsForReservation(finalResId)

            val dbAddOns = reservationDao.getAllAddOnsSync()
            val validCodesMap = dbAddOns.associateBy { it.addOnCode.uppercase() }

            val processedAddOns = mutableMapOf<String, Int>()
            addOnQuantities.forEach { (code, qty) ->
                if (qty > 0) {
                    val upperCode = code.uppercase()
                    val normalizedCode = when (upperCode) {
                        "BED_EXTRA" -> "ADD01"
                        "ADD02" -> "BREAKFAST"
                        "SHUTTLE" -> "ADD03"
                        "EARLY_CHECKIN" -> "ADD04"
                        else -> upperCode
                    }
                    val matchedAddOn = validCodesMap[upperCode]
                        ?: validCodesMap[normalizedCode]
                        ?: dbAddOns.find { it.addOnName.equals(code, ignoreCase = true) }
                        ?: dbAddOns.find { it.addOnCode.equals(code, ignoreCase = true) }

                    if (matchedAddOn != null) {
                        val actualCode = matchedAddOn.addOnCode
                        processedAddOns[actualCode] = (processedAddOns[actualCode] ?: 0) + qty
                    } else {
                        processedAddOns[code] = (processedAddOns[code] ?: 0) + qty
                    }
                }
            }

            processedAddOns.forEach { (actualCode, qty) ->
                val raEntity = ReservationAddOnEntity(
                    reservationId = finalResId,
                    addOnCode = actualCode,
                    quantity = qty
                )
                reservationDao.insertReservationAddOn(raEntity)
                syncManager?.pushReservationAddOn(raEntity)
            }
        }

        if (reservation.bookingStatus.equals("Checked-In", ignoreCase = true)) {
            val transitionCheck = handleCheckedInTransition(resToPush.copy(reservationId = finalResId))
            if (!transitionCheck.isValid) return transitionCheck
        } else if (reservation.bookingStatus.equals("Checked-Out", ignoreCase = true)) {
            val transitionCheck = handleCheckedOutTransition(resToPush.copy(reservationId = finalResId))
            if (!transitionCheck.isValid) return transitionCheck
        } else if (reservation.bookingStatus.equals("Cancelled", ignoreCase = true)) {
            cleanupUnpaidInvoicesForCancelledReservation(finalResId)
        }

        return ValidationResult.success(finalResId)
    }

    private suspend fun handleCheckedInTransition(reservation: ReservationEntity): ValidationResult {
        val targetRoom = roomDao?.getRoomByIdSync(reservation.roomId)
        val existingStay = stayReviewDao?.getStayByReservationId(reservation.reservationId)
        val alreadyCheckedInOnThisRoom = existingStay != null &&
                (existingStay.stayStatus.equals("Checked-In", ignoreCase = true) || existingStay.stayStatus.equals("In-House", ignoreCase = true)) &&
                existingStay.roomId == reservation.roomId

        if (!alreadyCheckedInOnThisRoom && targetRoom != null) {
            val unresolvedCount = stayReviewDao?.countUnresolvedReviewsForRoom(reservation.roomId) ?: 0
            if (!targetRoom.roomStatus.equals("Available", ignoreCase = true) || unresolvedCount > 0) {
                val statusLabel = if (unresolvedCount > 0 && targetRoom.roomStatus.equals("Available", ignoreCase = true)) "Maintenance" else targetRoom.roomStatus
                return ValidationResult.error("Room ${targetRoom.roomNumber} is currently $statusLabel and cannot be checked in until Housekeeping clears it.")
            }
        }

        val nowStr = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        val roomNum = targetRoom?.roomNumber ?: reservation.roomId.toString()
        val keyCardToUse = if (existingStay != null && existingStay.keyCardNo.isNotBlank() && !existingStay.keyCardNo.startsWith("KC-${reservation.reservationId}")) {
            existingStay.keyCardNo
        } else {
            "KC-${roomNum}A"
        }

        val targetStay = if (existingStay != null) {
            existingStay.copy(
                actualCheckInTime = nowStr,
                actualCheckOutTime = null,
                keyCardNo = keyCardToUse,
                stayStatus = "Checked-In",
                roomId = reservation.roomId
            )
        } else {
            com.example.miniproject.data.local.entity.StayCheckInEntity(
                actualCheckInTime = nowStr,
                actualCheckOutTime = null,
                keyCardNo = keyCardToUse,
                stayStatus = "Checked-In",
                reservationId = reservation.reservationId,
                roomId = reservation.roomId
            )
        }

        val stayId = if (stayReviewDao != null) {
            val isNew = targetStay.stayId == 0L
            val genId = if (isNew) {
                stayReviewDao.insertStay(targetStay)
            } else {
                stayReviewDao.updateStay(targetStay)
                targetStay.stayId
            }
            syncManager?.pushStayCheckIn(targetStay.copy(stayId = genId), isNew = isNew)
            genId
        } else {
            0L
        }

        if (roomDao != null) {
            roomDao.updateRoomStatus(reservation.roomId, "Occupied")
            val updatedRoom = roomDao.getRoomByIdSync(reservation.roomId)
            if (updatedRoom != null) {
                syncManager?.pushRoom(updatedRoom)
            }
        }

        // Safeguard 1: Auto-create Unpaid invoice on check-in if not present
        if (invoiceDao != null && stayId > 0L) {
            val existingInvoice = invoiceDao.getInvoiceByStayIdSync(stayId)
            if (existingInvoice == null) {
                val room = roomDao?.getRoomByIdSync(reservation.roomId)
                val categoryRate = if (room != null) {
                    database?.roomDao()?.getRoomCategoryByIdSync(room.categoryId)?.baseRate ?: 150.0
                } else 150.0

                var nights = 1L
                try {
                    val inDate = java.time.LocalDate.parse(reservation.checkInDate)
                    val outDate = java.time.LocalDate.parse(reservation.checkOutDate)
                    nights = java.time.temporal.ChronoUnit.DAYS.between(inDate, outDate).coerceAtLeast(1)
                } catch (_: Exception) {
                    nights = 1L
                }

                val roomTotal = categoryRate * nights
                val addOnItems = reservationDao.getReservationAddOnsWithDetailsSync(reservation.reservationId)
                val addOnTotal = addOnItems.sumOf { it.unitPrice * it.quantity }
                val grandTotal = roomTotal + addOnTotal

                val invoice = com.example.miniproject.data.local.entity.InvoicePaymentEntity(
                    roomTotalAmount = roomTotal,
                    addOnAmount = addOnTotal,
                    lateCheckOutFee = 0.0,
                    grandTotal = grandTotal,
                    paymentMethod = "Pay at Hotel",
                    paymentStatus = "Unpaid",
                    paymentDate = nowStr,
                    stayId = stayId
                )
                val invId = invoiceDao.insertInvoice(invoice)
                syncManager?.pushInvoicePayment(invoice.copy(invoiceId = invId), isNew = true)
            }
        }

        return ValidationResult.Success
    }

    private suspend fun handleCheckedOutTransition(reservation: ReservationEntity): ValidationResult {
        val nowStr = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        val todayStr = java.time.LocalDate.now().toString()

        val existingStay = stayReviewDao?.getStayByReservationId(reservation.reservationId)
        val stayId = existingStay?.stayId ?: 0L

        // Safeguard 1 & 2: Ensure invoice exists, and validate payment BEFORE mutating tables
        if (invoiceDao != null) {
            var existingInvoice = if (stayId > 0L) invoiceDao.getInvoiceByStayIdSync(stayId) else null

            // Auto-generate Unpaid invoice first if missing so staff can settle in Billing
            if (existingInvoice == null) {
                // Ensure stay entity exists first to get stayId if missing
                val targetStayId = if (stayId > 0L) {
                    stayId
                } else if (stayReviewDao != null) {
                    val newStay = com.example.miniproject.data.local.entity.StayCheckInEntity(
                        actualCheckInTime = nowStr,
                        actualCheckOutTime = nowStr,
                        keyCardNo = "KC-${reservation.reservationId}",
                        stayStatus = "Checked-In",
                        reservationId = reservation.reservationId,
                        roomId = reservation.roomId
                    )
                    val genId = stayReviewDao.insertStay(newStay)
                    syncManager?.pushStayCheckIn(newStay.copy(stayId = genId), isNew = true)
                    genId
                } else 0L

                if (targetStayId > 0L) {
                    val room = roomDao?.getRoomByIdSync(reservation.roomId)
                    val categoryRate = if (room != null) {
                        database?.roomDao()?.getRoomCategoryByIdSync(room.categoryId)?.baseRate ?: 150.0
                    } else 150.0

                    var nights = 1L
                    try {
                        val inDate = java.time.LocalDate.parse(reservation.checkInDate)
                        val outDate = java.time.LocalDate.parse(reservation.checkOutDate)
                        nights = java.time.temporal.ChronoUnit.DAYS.between(inDate, outDate).coerceAtLeast(1)
                    } catch (_: Exception) {
                        nights = 1L
                    }

                    val roomTotal = categoryRate * nights
                    val addOnItems = reservationDao.getReservationAddOnsWithDetailsSync(reservation.reservationId)
                    val addOnTotal = addOnItems.sumOf { it.unitPrice * it.quantity }
                    val grandTotal = roomTotal + addOnTotal

                    val invoice = com.example.miniproject.data.local.entity.InvoicePaymentEntity(
                        roomTotalAmount = roomTotal,
                        addOnAmount = addOnTotal,
                        lateCheckOutFee = 0.0,
                        grandTotal = grandTotal,
                        paymentMethod = "Pay at Hotel",
                        paymentStatus = "Unpaid",
                        paymentDate = nowStr,
                        stayId = targetStayId
                    )
                    val invId = invoiceDao.insertInvoice(invoice)
                    val insertedInvoice = invoice.copy(invoiceId = invId)
                    syncManager?.pushInvoicePayment(insertedInvoice, isNew = true)
                    existingInvoice = insertedInvoice
                }
            }

            if (existingInvoice == null || !existingInvoice.paymentStatus.equals("Paid", ignoreCase = true)) {
                val statusStr = existingInvoice?.paymentStatus ?: "Unpaid"
                return ValidationResult.error("Cannot check out. Invoice payment status for Stay #${existingStay?.stayId ?: reservation.reservationId} is $statusStr. Please settle payment in Billing before checking out.")
            }
        }

        // If payment is Paid, proceed with mutations:
        if (existingStay != null) {
            val updatedStay = existingStay.copy(
                actualCheckOutTime = nowStr,
                stayStatus = "Checked-Out"
            )
            stayReviewDao?.updateStay(updatedStay)
            syncManager?.pushStayCheckIn(updatedStay, isNew = false)
        } else {
            val newStay = com.example.miniproject.data.local.entity.StayCheckInEntity(
                actualCheckInTime = nowStr,
                actualCheckOutTime = nowStr,
                keyCardNo = "KC-${reservation.reservationId}",
                stayStatus = "Checked-Out",
                reservationId = reservation.reservationId,
                roomId = reservation.roomId
            )
            val genId = stayReviewDao?.insertStay(newStay) ?: 0L
            syncManager?.pushStayCheckIn(newStay.copy(stayId = genId), isNew = true)
        }

        if (roomDao != null) {
            roomDao.updateRoomStatus(reservation.roomId, "Dirty")
            val updatedRoom = roomDao.getRoomByIdSync(reservation.roomId)
            if (updatedRoom != null) {
                syncManager?.pushRoom(updatedRoom)
            }
        }

        if (housekeepingDao != null) {
            val activeTasks = housekeepingDao.getTasksByRoomSync(reservation.roomId)
            val hasPendingTask = activeTasks.any { !it.taskStatus.equals("Completed", ignoreCase = true) }
            if (!hasPendingTask) {
                val targetRoom = roomDao?.getRoomByIdSync(reservation.roomId)
                val roomNum = targetRoom?.roomNumber ?: reservation.roomId.toString()
                val cleaningTask = com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity(
                    taskType = "Cleaning",
                    priorityLevel = "Normal",
                    assignedStaffName = "Unassigned Staff",
                    scheduledDate = todayStr,
                    taskStatus = "Pending",
                    remarks = "Routine cleaning post check-out for Room $roomNum",
                    roomId = reservation.roomId,
                    reviewId = null
                )
                val taskId = housekeepingDao.insertTask(cleaningTask)
                syncManager?.pushHousekeepingTask(cleaningTask.copy(taskId = taskId), isNew = true)
            }
        }

        return ValidationResult.Success
    }

    private suspend fun cleanupUnpaidInvoicesForCancelledReservation(reservationId: Long) {
        val stays = stayReviewDao?.getStaysForReservationSync(reservationId) ?: emptyList()
        for (stay in stays) {
            val invoice = invoiceDao?.getInvoiceByStayIdSync(stay.stayId)
            if (invoice != null && !invoice.paymentStatus.equals("Paid", ignoreCase = true)) {
                invoiceDao.deleteInvoice(invoice)
                syncManager?.deleteInvoicePayment(invoice.invoiceId)
            }
        }
    }

    suspend fun updateReservationStatus(reservationId: Long, status: String): ValidationResult {
        val res = reservationDao.getReservationByIdSync(reservationId)
            ?: return ValidationResult.error("Reservation #$reservationId not found.")

        val updatedRes = res.copy(bookingStatus = status)

        if (status.equals("Checked-In", ignoreCase = true)) {
            val check = handleCheckedInTransition(updatedRes)
            if (!check.isValid) return check
        } else if (status.equals("Checked-Out", ignoreCase = true)) {
            val check = handleCheckedOutTransition(updatedRes)
            if (!check.isValid) return check
        } else if (status.equals("Cancelled", ignoreCase = true)) {
            cleanupUnpaidInvoicesForCancelledReservation(reservationId)
        }

        reservationDao.updateReservationStatus(reservationId, status)
        syncManager?.pushReservation(updatedRes)
        return ValidationResult.Success
    }

    suspend fun canDeleteReservation(reservation: ReservationEntity): ValidationResult {
        if (reservation.bookingStatus.equals("Checked-In", ignoreCase = true)) {
            return ValidationResult.error("Cannot delete a reservation that is currently Checked-In.")
        }
        val activeStay = stayReviewDao?.getStayByReservationId(reservation.reservationId)
        if (activeStay != null && (activeStay.stayStatus.equals("Checked-In", ignoreCase = true) || activeStay.stayStatus.equals("In-House", ignoreCase = true))) {
            return ValidationResult.error("Cannot delete a reservation that is currently Checked-In.")
        }
        return ValidationResult.Success
    }

    suspend fun deleteReservation(reservation: ReservationEntity): ValidationResult = withContext(Dispatchers.IO) {
        try {
            val check = canDeleteReservation(reservation)
            if (!check.isValid) {
                return@withContext check
            }

            val resId = reservation.reservationId

            // Local Room DB atomic deletion in strict child-to-parent order
            if (database != null) {
                database.withTransaction {
                    val stays = stayReviewDao?.getStaysForReservationSync(resId) ?: emptyList()
                    for (stay in stays) {
                        val review = stayReviewDao?.getReviewByStayIdSync(stay.stayId)
                        if (review != null) {
                            housekeepingDao?.clearReviewIdFromTasks(review.reviewId)
                            stayReviewDao?.deleteReview(review)
                        }
                        invoiceDao?.deleteInvoiceByStayId(stay.stayId)
                        stayReviewDao?.deleteStay(stay)
                    }
                    reservationDao.clearReservationAddOns(resId)
                    reservationDao.deleteReservation(reservation)
                }
            } else {
                val stays = stayReviewDao?.getStaysForReservationSync(resId) ?: emptyList()
                for (stay in stays) {
                    val review = stayReviewDao?.getReviewByStayIdSync(stay.stayId)
                    if (review != null) {
                        housekeepingDao?.clearReviewIdFromTasks(review.reviewId)
                        stayReviewDao?.deleteReview(review)
                    }
                    invoiceDao?.deleteInvoiceByStayId(stay.stayId)
                    stayReviewDao?.deleteStay(stay)
                }
                reservationDao.clearReservationAddOns(resId)
                reservationDao.deleteReservation(reservation)
            }

            // Supabase remote deletion in exact child-to-parent order
            syncManager?.deleteReservationCascade(resId)

            ValidationResult.Success
        } catch (e: Exception) {
            Log.e("DeleteReservation", "Failed to delete reservation #${reservation.reservationId}", e)
            ValidationResult.error("Failed to delete reservation #${reservation.reservationId}: ${e.localizedMessage}")
        }
    }
}
