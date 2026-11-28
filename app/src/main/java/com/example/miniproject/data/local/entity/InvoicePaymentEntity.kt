package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoice_payment",
    foreignKeys = [
        ForeignKey(
            entity = StayCheckInEntity::class,
            parentColumns = ["StayID"],
            childColumns = ["StayID"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["StayID"])
    ]
)
data class InvoicePaymentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "InvoiceID")
    val invoiceId: Long = 0,

    @ColumnInfo(name = "RoomTotalAmount")
    val roomTotalAmount: Double,

    @ColumnInfo(name = "AddOnAmount")
    val addOnAmount: Double,

    @ColumnInfo(name = "LateCheckOutFee")
    val lateCheckOutFee: Double,

    @ColumnInfo(name = "GrandTotal")
    val grandTotal: Double,

    @ColumnInfo(name = "PaymentMethod")
    val paymentMethod: String,

    @ColumnInfo(name = "PaymentStatus")
    val paymentStatus: String,

    @ColumnInfo(name = "PaymentDate")
    val paymentDate: String,

    @ColumnInfo(name = "StayID")
    val stayId: Long
)
