package com.example.miniproject.data.repository

import android.util.Patterns
import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.entity.GuestEntity
import kotlinx.coroutines.flow.Flow

class GuestRepository(private val guestDao: GuestDao) {
    fun getAllGuests(): Flow<List<GuestEntity>> = guestDao.getAllGuests()
    fun searchGuests(query: String): Flow<List<GuestEntity>> = guestDao.searchGuests(query)
    fun getGuestById(guestId: Long): Flow<GuestEntity?> = guestDao.getGuestById(guestId)
    fun getGuestCount(): Flow<Int> = guestDao.getGuestCount()

    suspend fun saveGuest(guest: GuestEntity): ValidationResult {
        if (guest.fullName.isBlank()) {
            return ValidationResult.error("Full name is required.")
        }
        if (guest.icPassportNo.isBlank()) {
            return ValidationResult.error("IC / Passport No is required.")
        }
        val duplicateCount = guestDao.countGuestByIc(guest.icPassportNo, if (guest.guestId == 0L) -1 else guest.guestId)
        if (duplicateCount > 0) {
            return ValidationResult.error("IC / Passport No '${guest.icPassportNo}' is already registered.")
        }
        if (guest.email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(guest.email).matches()) {
            return ValidationResult.error("Invalid email address format.")
        }
        if (guest.phoneNo.isBlank()) {
            return ValidationResult.error("Phone number is required.")
        }
        if (guest.guestId == 0L) {
            guestDao.insertGuest(guest)
        } else {
            guestDao.updateGuest(guest)
        }
        return ValidationResult.Success
    }

    suspend fun deleteGuest(guest: GuestEntity): ValidationResult {
        val activeBookings = guestDao.countActiveBookingsForGuest(guest.guestId)
        if (activeBookings > 0) {
            return ValidationResult.error("Cannot delete guest '${guest.fullName}' because they have active or confirmed reservations.")
        }
        guestDao.deleteGuest(guest)
        return ValidationResult.Success
    }
}
