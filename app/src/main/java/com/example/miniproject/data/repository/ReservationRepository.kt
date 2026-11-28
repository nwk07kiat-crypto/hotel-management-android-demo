package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.ReservationDao
import com.example.miniproject.data.local.entity.AddOnEntity
import com.example.miniproject.data.local.entity.ReservationAddOnEntity
import com.example.miniproject.data.local.entity.ReservationEntity
import kotlinx.coroutines.flow.Flow

class ReservationRepository(private val reservationDao: ReservationDao) {
    fun getAllReservations(): Flow<List<ReservationEntity>> = reservationDao.getAllReservations()
    fun getReservationsByGuest(guestId: Long): Flow<List<ReservationEntity>> = reservationDao.getReservationsByGuest(guestId)
    fun getReservationById(reservationId: Long): Flow<ReservationEntity?> = reservationDao.getReservationById(reservationId)
    fun getReservationCount(): Flow<Int> = reservationDao.getReservationCount()
    fun getAllAddOns(): Flow<List<AddOnEntity>> = reservationDao.getAllAddOns()
    fun getReservationAddOns(reservationId: Long): Flow<List<ReservationAddOnEntity>> = reservationDao.getReservationAddOns(reservationId)

    suspend fun saveReservation(
        reservation: ReservationEntity,
        maxOccupancy: Int
    ): ValidationResult {
        if (reservation.checkOutDate <= reservation.checkInDate) {
            return ValidationResult.error("Check-Out date must be strictly after Check-In date.")
        }
        if (reservation.numGuests > maxOccupancy) {
            return ValidationResult.error("Number of guests (${reservation.numGuests}) exceeds category max occupancy ($maxOccupancy).")
        }
        val overlapCount = reservationDao.countOverlappingReservations(
            roomId = reservation.roomId,
            checkInDate = reservation.checkInDate,
            checkOutDate = reservation.checkOutDate,
            excludeReservationId = if (reservation.reservationId == 0L) -1 else reservation.reservationId
        )
        if (overlapCount > 0) {
            return ValidationResult.error("Selected room is already booked for these dates.")
        }
        if (reservation.reservationId == 0L) {
            reservationDao.insertReservation(reservation)
        } else {
            reservationDao.updateReservation(reservation)
        }
        return ValidationResult.Success
    }

    suspend fun deleteReservation(reservation: ReservationEntity): ValidationResult {
        if (reservation.bookingStatus == "Checked-In") {
            return ValidationResult.error("Cannot delete a reservation that is currently Checked-In.")
        }
        val stayCount = reservationDao.countStaysForReservation(reservation.reservationId)
        if (stayCount > 0) {
            return ValidationResult.error("Cannot delete a reservation with existing stay records.")
        }
        reservationDao.clearReservationAddOns(reservation.reservationId)
        reservationDao.deleteReservation(reservation)
        return ValidationResult.Success
    }
}
