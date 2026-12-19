package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reservation",
    foreignKeys = [
        ForeignKey(
            entity = GuestEntity::class,
            parentColumns = ["GuestID"],
            childColumns = ["GuestID"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["RoomID"],
            childColumns = ["RoomID"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["GuestID"]),
        Index(value = ["RoomID"])
    ]
)
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ReservationID")
    val reservationId: Long = 0,

    @ColumnInfo(name = "BookingDate")
    val bookingDate: String,

    @ColumnInfo(name = "CheckInDate")
    val checkInDate: String,

    @ColumnInfo(name = "CheckOutDate")
    val checkOutDate: String,

    @ColumnInfo(name = "NumGuests")
    val numGuests: Int,

    @ColumnInfo(name = "BookingStatus")
    val bookingStatus: String,

    @ColumnInfo(name = "GuestID")
    val guestId: Long,

    @ColumnInfo(name = "RoomID")
    val roomId: Long,

    @ColumnInfo(name = "BranchName")
    val branchName: String = "Sunny Hotel Subang"
)
