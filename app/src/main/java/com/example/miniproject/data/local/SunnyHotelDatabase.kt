package com.example.miniproject.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.miniproject.data.local.dao.GuestDao
import com.example.miniproject.data.local.dao.HousekeepingDao
import com.example.miniproject.data.local.dao.InvoiceDao
import com.example.miniproject.data.local.dao.ReservationDao
import com.example.miniproject.data.local.dao.RoomDao
import com.example.miniproject.data.local.dao.StayReviewDao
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RoomCategoryEntity::class,
        RoomEntity::class,
        GuestEntity::class,
        ReservationEntity::class,
        AddOnEntity::class,
        ReservationAddOnEntity::class,
        StayCheckInEntity::class,
        GuestReviewEntity::class,
        InvoicePaymentEntity::class,
        HousekeepingAndMaintenanceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SunnyHotelDatabase : RoomDatabase() {

    abstract fun roomDao(): RoomDao
    abstract fun guestDao(): GuestDao
    abstract fun reservationDao(): ReservationDao
    abstract fun stayReviewDao(): StayReviewDao
    abstract fun housekeepingDao(): HousekeepingDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: SunnyHotelDatabase? = null

        fun getDatabase(context: Context): SunnyHotelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SunnyHotelDatabase::class.java,
                    "sunny_hotel_database"
                )
                    .addCallback(SeedDataCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDataCallback(
        private val context: Context
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                populateDatabase(getDatabase(context))
            }
        }

        private suspend fun populateDatabase(database: SunnyHotelDatabase) {
            val roomDao = database.roomDao()
            val guestDao = database.guestDao()
            val reservationDao = database.reservationDao()
            val stayReviewDao = database.stayReviewDao()
            val housekeepingDao = database.housekeepingDao()
            val invoiceDao = database.invoiceDao()

            // 1. Seed Room Categories
            val catSuperiorId = roomDao.insertRoomCategory(
                RoomCategoryEntity(
                    categoryName = "Superior",
                    baseRate = 98.0,
                    maxOccupancy = 2,
                    windowType = "City View"
                )
            )
            val catDeluxeId = roomDao.insertRoomCategory(
                RoomCategoryEntity(
                    categoryName = "Deluxe Queen",
                    baseRate = 138.0,
                    maxOccupancy = 2,
                    windowType = "Courtyard View"
                )
            )
            val catFamilyId = roomDao.insertRoomCategory(
                RoomCategoryEntity(
                    categoryName = "Family Triple",
                    baseRate = 168.0,
                    maxOccupancy = 3,
                    windowType = "Balcony View"
                )
            )

            // 2. Seed Rooms (Floors 1-4)
            roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "101",
                    floorNumber = 1,
                    roomStatus = "Available",
                    categoryId = catSuperiorId
                )
            )
            val room102Id = roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "102",
                    floorNumber = 1,
                    roomStatus = "Occupied",
                    categoryId = catDeluxeId
                )
            )
            val room201Id = roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "201",
                    floorNumber = 2,
                    roomStatus = "Dirty",
                    categoryId = catSuperiorId
                )
            )
            val room202Id = roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "202",
                    floorNumber = 2,
                    roomStatus = "Available",
                    categoryId = catFamilyId
                )
            )
            val room301Id = roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "301",
                    floorNumber = 3,
                    roomStatus = "Maintenance",
                    categoryId = catDeluxeId
                )
            )
            roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "302",
                    floorNumber = 3,
                    roomStatus = "Available",
                    categoryId = catSuperiorId
                )
            )
            roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "401",
                    floorNumber = 4,
                    roomStatus = "Available",
                    categoryId = catDeluxeId
                )
            )
            roomDao.insertRoom(
                RoomEntity(
                    roomNumber = "402",
                    floorNumber = 4,
                    roomStatus = "Available",
                    categoryId = catFamilyId
                )
            )

            // 3. Seed Add-Ons
            reservationDao.insertAddOn(
                AddOnEntity(
                    addOnCode = "BED_EXTRA",
                    addOnName = "Extra Bed",
                    unitPrice = 40.0
                )
            )
            reservationDao.insertAddOn(
                AddOnEntity(
                    addOnCode = "BREAKFAST",
                    addOnName = "Buffet Breakfast",
                    unitPrice = 15.0
                )
            )
            reservationDao.insertAddOn(
                AddOnEntity(
                    addOnCode = "LATE_CHECKOUT",
                    addOnName = "Late Check-Out Fee",
                    unitPrice = 20.0
                )
            )

            // 4. Seed Guests
            val guest1Id = guestDao.insertGuest(
                GuestEntity(
                    fullName = "John Tan",
                    icPassportNo = "900101-14-5555",
                    phoneNo = "012-3456789",
                    email = "john.tan@example.com",
                    vipPreference = "High floor, quiet room"
                )
            )
            val guest2Id = guestDao.insertGuest(
                GuestEntity(
                    fullName = "Siti Nurhaliza",
                    icPassportNo = "950505-10-1234",
                    phoneNo = "019-8765432",
                    email = "siti@example.com",
                    vipPreference = "Extra pillows"
                )
            )

            // 5. Seed Reservations & Add-Ons
            val res1Id = reservationDao.insertReservation(
                ReservationEntity(
                    bookingDate = "2025-05-01",
                    checkInDate = "2025-05-10",
                    checkOutDate = "2025-05-12",
                    numGuests = 2,
                    bookingStatus = "Checked-In",
                    guestId = guest1Id,
                    roomId = room102Id
                )
            )
            reservationDao.insertReservationAddOn(
                ReservationAddOnEntity(
                    reservationId = res1Id,
                    addOnCode = "BREAKFAST",
                    quantity = 2
                )
            )

            val res2Id = reservationDao.insertReservation(
                ReservationEntity(
                    bookingDate = "2025-05-02",
                    checkInDate = "2025-05-15",
                    checkOutDate = "2025-05-17",
                    numGuests = 1,
                    bookingStatus = "Confirmed",
                    guestId = guest2Id,
                    roomId = room202Id
                )
            )
            reservationDao.insertReservationAddOn(
                ReservationAddOnEntity(
                    reservationId = res2Id,
                    addOnCode = "BED_EXTRA",
                    quantity = 1
                )
            )

            // 6. Seed Stays
            val stay1Id = stayReviewDao.insertStay(
                StayCheckInEntity(
                    actualCheckInTime = "2025-05-10T14:00:00",
                    actualCheckOutTime = null,
                    keyCardNo = "KC-102",
                    stayStatus = "Checked-In",
                    reservationId = res1Id,
                    roomId = room102Id
                )
            )

            // 7. Seed Reviews
            val review1Id = stayReviewDao.insertReview(
                GuestReviewEntity(
                    starRating = 2,
                    reviewComment = "AC leaking water into room",
                    issueCategory = "Maintenance",
                    isFlagged = true,
                    resolutionStatus = "Pending",
                    stayId = stay1Id
                )
            )

            // 8. Seed Housekeeping & Maintenance Tasks
            housekeepingDao.insertTask(
                HousekeepingAndMaintenanceEntity(
                    taskType = "Cleaning",
                    priorityLevel = "High",
                    assignedStaffName = "Ahmad",
                    scheduledDate = "2025-05-10",
                    taskStatus = "Pending",
                    remarks = "Routine room cleaning post check-out",
                    roomId = room201Id
                )
            )
            housekeepingDao.insertTask(
                HousekeepingAndMaintenanceEntity(
                    taskType = "Maintenance",
                    priorityLevel = "Urgent",
                    assignedStaffName = "Muthu",
                    scheduledDate = "2025-05-10",
                    taskStatus = "In Progress",
                    remarks = "Fix leaking AC reported in guest review",
                    roomId = room301Id,
                    reviewId = review1Id
                )
            )

            // 9. Seed Invoices
            invoiceDao.insertInvoice(
                InvoicePaymentEntity(
                    roomTotalAmount = 276.0,
                    addOnAmount = 30.0,
                    lateCheckOutFee = 0.0,
                    grandTotal = 306.0,
                    paymentMethod = "Credit Card",
                    paymentStatus = "Paid",
                    paymentDate = "2025-05-10T14:05:00",
                    stayId = stay1Id
                )
            )
        }
    }
}
