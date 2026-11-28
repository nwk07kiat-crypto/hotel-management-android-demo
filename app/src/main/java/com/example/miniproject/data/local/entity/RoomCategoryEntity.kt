package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_category")
data class RoomCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CategoryID")
    val categoryId: Long = 0,

    @ColumnInfo(name = "CategoryName")
    val categoryName: String,

    @ColumnInfo(name = "BaseRate")
    val baseRate: Double,

    @ColumnInfo(name = "MaxOccupancy")
    val maxOccupancy: Int,

    @ColumnInfo(name = "WindowType")
    val windowType: String
)
