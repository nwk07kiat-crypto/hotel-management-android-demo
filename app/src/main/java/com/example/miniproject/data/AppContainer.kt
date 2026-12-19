package com.example.miniproject.data

import android.content.Context
import com.example.miniproject.data.local.SunnyHotelDatabase
import com.example.miniproject.data.remote.SupabaseSyncManager
import com.example.miniproject.data.repository.AuthRepository
import com.example.miniproject.data.repository.GuestRepository
import com.example.miniproject.data.repository.HousekeepingRepository
import com.example.miniproject.data.repository.InvoiceRepository
import com.example.miniproject.data.repository.ReservationRepository
import com.example.miniproject.data.repository.RoomRepository
import com.example.miniproject.data.repository.StayReviewRepository

interface AppContainer {
    val database: SunnyHotelDatabase
    val supabaseSyncManager: SupabaseSyncManager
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
    override val supabaseSyncManager: SupabaseSyncManager by lazy { SupabaseSyncManager(database) }
    override val authRepository: AuthRepository by lazy { AuthRepository(context, database.guestDao(), supabaseSyncManager) }
    override val roomRepository: RoomRepository by lazy { RoomRepository(database.roomDao(), supabaseSyncManager, database.reservationDao(), database.housekeepingDao()) }
    override val guestRepository: GuestRepository by lazy { GuestRepository(database.guestDao(), supabaseSyncManager) }
    override val reservationRepository: ReservationRepository by lazy {
        ReservationRepository(
            reservationDao = database.reservationDao(),
            roomDao = database.roomDao(),
            syncManager = supabaseSyncManager,
            guestDao = database.guestDao(),
            stayReviewDao = database.stayReviewDao(),
            database = database,
            housekeepingDao = database.housekeepingDao(),
            invoiceDao = database.invoiceDao()
        )
    }
    override val stayReviewRepository: StayReviewRepository by lazy { StayReviewRepository(database.stayReviewDao(), supabaseSyncManager, database.roomDao(), database.reservationDao(), database.housekeepingDao(), database.invoiceDao()) }
    override val housekeepingRepository: HousekeepingRepository by lazy { HousekeepingRepository(database.housekeepingDao(), database.roomDao(), database.stayReviewDao(), supabaseSyncManager) }
    override val invoiceRepository: InvoiceRepository by lazy { InvoiceRepository(database.invoiceDao(), supabaseSyncManager) }
}
