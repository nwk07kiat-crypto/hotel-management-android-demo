package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addon")
data class AddOnEntity(
    @PrimaryKey
    @ColumnInfo(name = "AddOnCode")
    val addOnCode: String,

    @ColumnInfo(name = "AddOnName")
    val addOnName: String,

    @ColumnInfo(name = "UnitPrice")
    val unitPrice: Double
)
