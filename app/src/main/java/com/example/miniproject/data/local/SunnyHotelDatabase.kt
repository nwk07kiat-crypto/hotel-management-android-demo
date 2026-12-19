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
    version = 5,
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
                    .fallbackToDestructiveMigration(dropAllTables = true)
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
            val reservationDao = database.reservationDao()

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

            // 2. Seed Clean 36 Rooms across 3 Branches (Floors 1-4, 3 rooms/floor)
            val branches = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")

            for (branch in branches) {
                for (floor in 1..4) {
                    val cat1 = catSuperiorId
                    val cat2 = catDeluxeId
                    val cat3 = catFamilyId

                    roomDao.insertRoom(
                        RoomEntity(
                            roomNumber = "${floor}01",
                            floorNumber = floor,
                            roomStatus = "Available",
                            categoryId = cat1,
                            branchName = branch
                        )
                    )
                    roomDao.insertRoom(
                        RoomEntity(
                            roomNumber = "${floor}02",
                            floorNumber = floor,
                            roomStatus = "Available",
                            categoryId = cat2,
                            branchName = branch
                        )
                    )
                    roomDao.insertRoom(
                        RoomEntity(
                            roomNumber = "${floor}03",
                            floorNumber = floor,
                            roomStatus = "Available",
                            categoryId = cat3,
                            branchName = branch
                        )
                    )
                }
            }

            // 3. Seed Master Add-Ons
            reservationDao.insertAddOn(
                AddOnEntity(
                    addOnCode = "ADD01",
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
                    addOnCode = "ADD03",
                    addOnName = "Airport Shuttle",
                    unitPrice = 60.0
                )
            )
            reservationDao.insertAddOn(
                AddOnEntity(
                    addOnCode = "ADD04",
                    addOnName = "Early Check-In",
                    unitPrice = 30.0
                )
            )
        }
    }
}
