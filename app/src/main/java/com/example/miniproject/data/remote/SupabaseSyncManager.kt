package com.example.miniproject.data.remote

import android.util.Log
import androidx.room.withTransaction
import com.example.miniproject.data.local.SunnyHotelDatabase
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
import com.example.miniproject.data.remote.dto.AddOnDto
import com.example.miniproject.data.remote.dto.GuestDto
import com.example.miniproject.data.remote.dto.GuestReviewDto
import com.example.miniproject.data.remote.dto.HousekeepingAndMaintenanceDto
import com.example.miniproject.data.remote.dto.InvoicePaymentDto
import com.example.miniproject.data.remote.dto.ReservationAddOnDto
import com.example.miniproject.data.remote.dto.ReservationDto
import com.example.miniproject.data.remote.dto.RoomCategoryDto
import com.example.miniproject.data.remote.dto.RoomDto
import com.example.miniproject.data.remote.dto.StayCheckInDto
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    data class Synced(val roomCount: Int, val timestamp: Long = System.currentTimeMillis()) : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}

class SupabaseSyncManager(private val database: SunnyHotelDatabase) {

    private val TAG = "SupabaseSyncManager"
    private val syncMutex = Mutex()

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    suspend fun pullAllFromSupabase(): SyncStatus {
        val client = SupabaseClientProvider.client
        if (client == null) {
            val err = "Supabase configuration missing in local.properties"
            _syncStatus.value = SyncStatus.Error(err)
            return SyncStatus.Error(err)
        }
        _syncStatus.value = SyncStatus.Syncing
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    // 1. Fetch all 10 tables into memory first
                    val roomCatDtos = client.from("room_category").select().decodeList<RoomCategoryDto>()
                    val addOnDtos = client.from("addon").select().decodeList<AddOnDto>()
                    val guestDtos = client.from("guest").select().decodeList<GuestDto>()
                    val roomDtos = client.from("room").select().decodeList<RoomDto>()
                    val reservationDtos = client.from("reservation").select().decodeList<ReservationDto>()
                    val resAddOnDtos = client.from("reservation_addon").select().decodeList<ReservationAddOnDto>()
                    val stayDtos = client.from("stay_checkin").select().decodeList<StayCheckInDto>()
                    val reviewDtos = client.from("guest_review").select().decodeList<GuestReviewDto>()
                    val invoiceDtos = client.from("invoice_payment").select().decodeList<InvoicePaymentDto>()
                    val taskDtos = client.from("housekeeping_and_maintenance").select().decodeList<HousekeepingAndMaintenanceDto>()

                    // 2. Perform Room transaction: clear child-to-parent, insert parent-to-child
                    database.withTransaction {
                        // Delete child-to-parent order
                        database.housekeepingDao().deleteAllTasks()
                        database.invoiceDao().deleteAllInvoices()
                        database.stayReviewDao().deleteAllReviews()
                        database.stayReviewDao().deleteAllStays()
                        database.reservationDao().deleteAllReservationAddOns()
                        database.reservationDao().deleteAllReservations()
                        database.roomDao().deleteAllRooms()
                        database.guestDao().deleteAllGuests()
                        database.reservationDao().deleteAllAddOns()
                        database.roomDao().deleteAllRoomCategories()

                        // Insert parent-to-child order
                        roomCatDtos.forEach { database.roomDao().upsertRoomCategory(it.toEntity()) }
                        addOnDtos.forEach { database.reservationDao().upsertAddOn(it.toEntity()) }
                        guestDtos.forEach { database.guestDao().upsertGuest(it.toEntity()) }
                        roomDtos.forEach { database.roomDao().upsertRoom(it.toEntity()) }
                        reservationDtos.forEach { database.reservationDao().upsertReservation(it.toEntity()) }
                        resAddOnDtos.forEach { database.reservationDao().upsertReservationAddOn(it.toEntity()) }
                        stayDtos.forEach { database.stayReviewDao().upsertStay(it.toEntity()) }
                        reviewDtos.forEach { database.stayReviewDao().upsertReview(it.toEntity()) }
                        invoiceDtos.forEach { database.invoiceDao().upsertInvoice(it.toEntity()) }
                        taskDtos.forEach { database.housekeepingDao().upsertTask(it.toEntity()) }
                    }

                    val count = roomDtos.size
                    Log.d(TAG, "Successfully pulled all 10 tables from Supabase ($count rooms).")
                    val status = SyncStatus.Synced(roomCount = count)
                    _syncStatus.value = status
                    status
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to pull from Supabase: ${e.message}", e)
                    val status = SyncStatus.Error(e.message ?: "Supabase sync failed")
                    _syncStatus.value = status
                    status
                }
            }
        }
    }

    suspend fun pushRoomCategory(entity: RoomCategoryEntity): RoomCategoryEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = RoomCategoryDto.fromEntity(entity)
                    if (entity.categoryId == 0L) {
                        val inserted = client.from("room_category").insert(dto) { select() }.decodeSingle<RoomCategoryDto>()
                        val confirmed = inserted.toEntity()
                        database.roomDao().upsertRoomCategory(confirmed)
                        confirmed
                    } else {
                        client.from("room_category").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push room_category to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushRoom(entity: RoomEntity, isNew: Boolean = false): RoomEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = RoomDto.fromEntity(entity)
                    if (isNew || entity.roomId == 0L) {
                        val inserted = client.from("room").insert(dto) { select() }.decodeSingle<RoomDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.roomId != 0L && entity.roomId != confirmed.roomId) {
                            database.roomDao().deleteRoom(entity)
                        }
                        database.roomDao().upsertRoom(confirmed)
                        confirmed
                    } else {
                        client.from("room").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push room to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushGuest(entity: GuestEntity, isNew: Boolean = false): GuestEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = GuestDto.fromEntity(entity)
                    if (isNew || entity.guestId == 0L) {
                        val inserted = client.from("guest").insert(dto) { select() }.decodeSingle<GuestDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.guestId != 0L && entity.guestId != confirmed.guestId) {
                            database.guestDao().deleteGuest(entity)
                        }
                        database.guestDao().upsertGuest(confirmed)
                        confirmed
                    } else {
                        client.from("guest").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push guest to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushReservation(entity: ReservationEntity, isNew: Boolean = false): ReservationEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = ReservationDto.fromEntity(entity)
                    if (isNew || entity.reservationId == 0L) {
                        val inserted = client.from("reservation").insert(dto) { select() }.decodeSingle<ReservationDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.reservationId != 0L && entity.reservationId != confirmed.reservationId) {
                            database.reservationDao().deleteReservation(entity)
                        }
                        database.reservationDao().upsertReservation(confirmed)
                        confirmed
                    } else {
                        client.from("reservation").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push reservation to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushAddOn(entity: AddOnEntity) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("addon").upsert(AddOnDto.fromEntity(entity))
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push addon to Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun pushReservationAddOn(entity: ReservationAddOnEntity) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("reservation_addon").upsert(ReservationAddOnDto.fromEntity(entity))
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push reservation_addon to Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun pushStayCheckIn(entity: StayCheckInEntity, isNew: Boolean = false): StayCheckInEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = StayCheckInDto.fromEntity(entity)
                    if (isNew || entity.stayId == 0L) {
                        val inserted = client.from("stay_checkin").insert(dto) { select() }.decodeSingle<StayCheckInDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.stayId != 0L && entity.stayId != confirmed.stayId) {
                            database.stayReviewDao().deleteStay(entity)
                        }
                        database.stayReviewDao().upsertStay(confirmed)
                        confirmed
                    } else {
                        client.from("stay_checkin").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push stay_checkin to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushGuestReview(entity: GuestReviewEntity, isNew: Boolean = false): GuestReviewEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = GuestReviewDto.fromEntity(entity)
                    if (isNew || entity.reviewId == 0L) {
                        val inserted = client.from("guest_review").insert(dto) { select() }.decodeSingle<GuestReviewDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.reviewId != 0L && entity.reviewId != confirmed.reviewId) {
                            database.stayReviewDao().deleteReview(entity)
                        }
                        database.stayReviewDao().upsertReview(confirmed)
                        confirmed
                    } else {
                        client.from("guest_review").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push guest_review to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushInvoicePayment(entity: InvoicePaymentEntity, isNew: Boolean = false): InvoicePaymentEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = InvoicePaymentDto.fromEntity(entity)
                    if (isNew || entity.invoiceId == 0L) {
                        val inserted = client.from("invoice_payment").insert(dto) { select() }.decodeSingle<InvoicePaymentDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.invoiceId != 0L && entity.invoiceId != confirmed.invoiceId) {
                            database.invoiceDao().deleteInvoice(entity)
                        }
                        database.invoiceDao().upsertInvoice(confirmed)
                        confirmed
                    } else {
                        client.from("invoice_payment").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push invoice_payment to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun pushHousekeepingTask(entity: HousekeepingAndMaintenanceEntity, isNew: Boolean = false): HousekeepingAndMaintenanceEntity {
        val client = SupabaseClientProvider.client ?: return entity
        return syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dto = HousekeepingAndMaintenanceDto.fromEntity(entity)
                    if (isNew || entity.taskId == 0L) {
                        val inserted = client.from("housekeeping_and_maintenance").insert(dto) { select() }.decodeSingle<HousekeepingAndMaintenanceDto>()
                        val confirmed = inserted.toEntity()
                        if (entity.taskId != 0L && entity.taskId != confirmed.taskId) {
                            database.housekeepingDao().deleteTask(entity)
                        }
                        database.housekeepingDao().upsertTask(confirmed)
                        confirmed
                    } else {
                        client.from("housekeeping_and_maintenance").upsert(dto)
                        entity
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to push housekeeping task to Supabase: ${e.message}", e)
                    entity
                }
            }
        }
    }

    suspend fun deleteRoom(roomId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("room").delete { filter { eq("room_id", roomId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete room from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteGuest(guestId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("guest").delete { filter { eq("guest_id", guestId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete guest from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteReservation(reservationId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("reservation").delete { filter { eq("reservation_id", reservationId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete reservation from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteStayCheckIn(stayId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("stay_checkin").delete { filter { eq("stay_id", stayId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete stay_checkin from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteGuestReview(reviewId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("guest_review").delete { filter { eq("review_id", reviewId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete guest_review from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteInvoicePayment(invoiceId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("invoice_payment").delete { filter { eq("invoice_id", invoiceId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete invoice_payment from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteReservationAddOnsForReservation(reservationId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("reservation_addon").delete { filter { eq("reservation_id", reservationId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete reservation_addon from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteHousekeepingTask(taskId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    client.from("housekeeping_and_maintenance").delete { filter { eq("task_id", taskId) } }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete housekeeping task from Supabase: ${e.message}", e)
                }
            }
        }
    }

    suspend fun deleteReservationCascade(reservationId: Long) {
        val client = SupabaseClientProvider.client ?: return
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val stays = try {
                        client.from("stay_checkin")
                            .select { filter { eq("reservation_id", reservationId) } }
                            .decodeList<StayCheckInDto>()
                    } catch (_: Exception) {
                        emptyList()
                    }

                    for (stayDto in stays) {
                        val stayId = stayDto.stayId ?: continue
                        val reviews = try {
                            client.from("guest_review")
                                .select { filter { eq("stay_id", stayId) } }
                                .decodeList<GuestReviewDto>()
                        } catch (_: Exception) {
                            emptyList()
                        }

                        for (revDto in reviews) {
                            val revId = revDto.reviewId ?: continue
                            try {
                                client.from("housekeeping_and_maintenance")
                                    .update(mapOf("review_id" to null)) { filter { eq("review_id", revId) } }
                            } catch (e: Exception) {
                                Log.w(TAG, "Safe ignore unlink review task error: ${e.message}")
                            }
                            try {
                                client.from("guest_review").delete { filter { eq("review_id", revId) } }
                            } catch (e: Exception) {
                                Log.w(TAG, "Safe ignore delete review error: ${e.message}")
                            }
                        }

                        try {
                            client.from("invoice_payment").delete { filter { eq("stay_id", stayId) } }
                        } catch (e: Exception) {
                            Log.w(TAG, "Safe ignore delete invoice error: ${e.message}")
                        }

                        try {
                            client.from("stay_checkin").delete { filter { eq("stay_id", stayId) } }
                        } catch (e: Exception) {
                            Log.w(TAG, "Safe ignore delete stay error: ${e.message}")
                        }
                    }

                    try {
                        client.from("reservation_addon").delete { filter { eq("reservation_id", reservationId) } }
                    } catch (e: Exception) {
                        Log.w(TAG, "Safe ignore delete reservation_addon error: ${e.message}")
                    }

                    try {
                        client.from("reservation").delete { filter { eq("reservation_id", reservationId) } }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to delete reservation from Supabase: ${e.message}", e)
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Failed to delete reservation cascade from Supabase: ${e.message}", e)
                }
            }
        }
    }
}
