package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "reservation_addon",
    primaryKeys = ["ReservationID", "AddOnCode"],
    foreignKeys = [
        ForeignKey(
            entity = ReservationEntity::class,
            parentColumns = ["ReservationID"],
            childColumns = ["ReservationID"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = AddOnEntity::class,
            parentColumns = ["AddOnCode"],
            childColumns = ["AddOnCode"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["ReservationID"]),
        Index(value = ["AddOnCode"])
    ]
)
data class ReservationAddOnEntity(
    @ColumnInfo(name = "ReservationID")
    val reservationId: Long,

    @ColumnInfo(name = "AddOnCode")
    val addOnCode: String,

    @ColumnInfo(name = "Quantity")
    val quantity: Int
)
