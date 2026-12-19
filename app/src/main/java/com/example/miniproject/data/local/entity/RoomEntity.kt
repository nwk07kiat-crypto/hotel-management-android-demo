package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "room",
    foreignKeys = [
        ForeignKey(
            entity = RoomCategoryEntity::class,
            parentColumns = ["CategoryID"],
            childColumns = ["CategoryID"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["BranchName", "RoomNumber"], unique = true),
        Index(value = ["CategoryID"])
    ]
)
data class RoomEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "RoomID")
    val roomId: Long = 0,

    @ColumnInfo(name = "RoomNumber")
    val roomNumber: String,

    @ColumnInfo(name = "FloorNumber")
    val floorNumber: Int,

    @ColumnInfo(name = "RoomStatus")
    val roomStatus: String,

    @ColumnInfo(name = "CategoryID")
    val categoryId: Long,

    @ColumnInfo(name = "BranchName")
    val branchName: String = "Sunny Hotel Subang"
)
