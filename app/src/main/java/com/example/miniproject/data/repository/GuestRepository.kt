package com.example.miniproject.data.repository

import android.util.Patterns
import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.Flow

class GuestRepository(
    private val guestDao: GuestDao,
    private val syncManager: SupabaseSyncManager? = null
) {
    fun getAllGuests(): Flow<List<GuestEntity>> = guestDao.getAllGuests()
    fun searchGuests(query: String): Flow<List<GuestEntity>> = guestDao.searchGuests(query)
    fun getGuestById(guestId: Long): Flow<GuestEntity?> = guestDao.getGuestById(guestId)
    fun getGuestCount(): Flow<Int> = guestDao.getGuestCount()

    suspend fun saveGuest(guest: GuestEntity): ValidationResult {
        val trimmedName = guest.fullName.trim()
        val trimmedIc = guest.icPassportNo.trim()
        val phoneDigits = guest.phoneNo.filter { it.isDigit() }
        val trimmedEmail = guest.email.trim().lowercase()

        if (trimmedName.isBlank() || !trimmedName.any { it.isLetter() } || !trimmedName.all { it.isLetter() || it == ' ' }) {
            return ValidationResult.error("Username must contain alphabets only (no digits or special characters).")
        }

        if (!Regex("^\\d{6}-\\d{2}-\\d{4}$").matches(trimmedIc)) {
            return ValidationResult.error("IC number must follow the format XXXXXX-XX-XXXX (12 digits).")
        }

        if (phoneDigits.length !in 10..11) {
            return ValidationResult.error("Phone number must be 10 to 11 digits only (no letters or special characters).")
        }

        if (trimmedEmail.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            return ValidationResult.error("Invalid email address format.")
        }

        // Pull latest from Supabase before checking duplicate state
        try {
            syncManager?.pullAllFromSupabase()
        } catch (_: Exception) {
            // Offline fallback
        }

        val excludeId = if (guest.guestId == 0L) -1L else guest.guestId

        if (trimmedIc.isNotBlank()) {
            val duplicateIcCount = guestDao.countGuestByIc(trimmedIc, excludeId)
            if (duplicateIcCount > 0) {
                return ValidationResult.error("IC number '$trimmedIc' is already registered to another guest.")
            }
        }

        if (trimmedEmail.isNotBlank()) {
            val duplicateEmailCount = guestDao.countGuestByEmail(trimmedEmail, excludeId)
            if (duplicateEmailCount > 0) {
                return ValidationResult.error("Email address '$trimmedEmail' is already registered to another guest.")
            }
        }

        val normalizedGuest = guest.copy(
            fullName = trimmedName,
            icPassportNo = trimmedIc,
            phoneNo = phoneDigits,
            email = trimmedEmail
        )

        val isNew = normalizedGuest.guestId == 0L
        val guestToPush = if (isNew) {
            val generatedId = guestDao.insertGuest(normalizedGuest)
            normalizedGuest.copy(guestId = generatedId)
        } else {
            guestDao.updateGuest(normalizedGuest)
            normalizedGuest
        }

        syncManager?.pushGuest(guestToPush, isNew = isNew)
        return ValidationResult.Success
    }

    suspend fun canDeleteGuest(guest: GuestEntity): ValidationResult {
        val activeBookings = guestDao.countActiveBookingsForGuest(guest.guestId)
        if (activeBookings > 0) {
            return ValidationResult.error("Cannot delete guest '${guest.fullName}' because they have active or confirmed reservations.")
        }
        val totalReservations = guestDao.countReservationsForGuest(guest.guestId)
        if (totalReservations > 0) {
            return ValidationResult.error("Cannot delete guest '${guest.fullName}' because they are linked to reservation records.")
        }
        return ValidationResult.Success
    }

    suspend fun deleteGuest(guest: GuestEntity): ValidationResult {
        val checkResult = canDeleteGuest(guest)
        if (!checkResult.isValid) {
            return checkResult
        }
        return try {
            guestDao.deleteGuest(guest)
            syncManager?.deleteGuest(guest.guestId)
            ValidationResult.Success
        } catch (_: Exception) {
            ValidationResult.error("Cannot delete guest '${guest.fullName}' because they are linked to existing records.")
        }
    }
}
