package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "guest",
    indices = [
        Index(value = ["IcPassportNo"], unique = true)
    ]
)
data class GuestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "GuestID")
    val guestId: Long = 0,

    @ColumnInfo(name = "FullName")
    val fullName: String,

    @ColumnInfo(name = "IcPassportNo")
    val icPassportNo: String,

    @ColumnInfo(name = "PhoneNo")
    val phoneNo: String,

    @ColumnInfo(name = "Email")
    val email: String,

    @ColumnInfo(name = "VipPreference")
    val vipPreference: String,

    @ColumnInfo(name = "Password")
    val password: String = ""
)
