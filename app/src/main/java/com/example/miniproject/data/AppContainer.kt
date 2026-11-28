package com.example.miniproject.data

import android.content.Context
import com.example.miniproject.data.local.SunnyHotelDatabase
import com.example.miniproject.data.repository.AuthRepository
import com.example.miniproject.data.repository.GuestRepository
import com.example.miniproject.data.repository.HousekeepingRepository
import com.example.miniproject.data.repository.InvoiceRepository
import com.example.miniproject.data.repository.ReservationRepository
import com.example.miniproject.data.repository.RoomRepository
import com.example.miniproject.data.repository.StayReviewRepository

interface AppContainer {
    val database: SunnyHotelDatabase
    val authRepository: AuthRepository
    val roomRepository: RoomRepository
    val guestRepository: GuestRepository
    val reservationRepository: ReservationRepository
    val stayReviewRepository: StayReviewRepository
    val housekeepingRepository: HousekeepingRepository
    val invoiceRepository: InvoiceRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val database: SunnyHotelDatabase by lazy { SunnyHotelDatabase.getDatabase(context) }
    override val authRepository: AuthRepository by lazy { AuthRepository(database.guestDao()) }
    override val roomRepository: RoomRepository by lazy { RoomRepository(database.roomDao()) }
    override val guestRepository: GuestRepository by lazy { GuestRepository(database.guestDao()) }
    override val reservationRepository: ReservationRepository by lazy { ReservationRepository(database.reservationDao()) }
    override val stayReviewRepository: StayReviewRepository by lazy { StayReviewRepository(database.stayReviewDao()) }
    override val housekeepingRepository: HousekeepingRepository by lazy { HousekeepingRepository(database.housekeepingDao(), database.roomDao()) }
    override val invoiceRepository: InvoiceRepository by lazy { InvoiceRepository(database.invoiceDao()) }
}
