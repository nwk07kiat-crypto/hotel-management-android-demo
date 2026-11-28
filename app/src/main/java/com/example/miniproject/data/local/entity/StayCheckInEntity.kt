package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stay_checkin",
    foreignKeys = [
        ForeignKey(
            entity = ReservationEntity::class,
            parentColumns = ["ReservationID"],
            childColumns = ["ReservationID"],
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
        Index(value = ["ReservationID"]),
        Index(value = ["RoomID"])
    ]
)
data class StayCheckInEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "StayID")
    val stayId: Long = 0,

    @ColumnInfo(name = "ActualCheckInTime")
    val actualCheckInTime: String,

    @ColumnInfo(name = "ActualCheckOutTime")
    val actualCheckOutTime: String? = null,

    @ColumnInfo(name = "KeyCardNo")
    val keyCardNo: String,

    @ColumnInfo(name = "StayStatus")
    val stayStatus: String,

    @ColumnInfo(name = "ReservationID")
    val reservationId: Long,

    @ColumnInfo(name = "RoomID")
    val roomId: Long
)
