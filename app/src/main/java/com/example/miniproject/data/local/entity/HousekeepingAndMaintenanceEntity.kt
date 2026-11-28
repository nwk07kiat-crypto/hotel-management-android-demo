package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "housekeeping_and_maintenance",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["RoomID"],
            childColumns = ["RoomID"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = GuestReviewEntity::class,
            parentColumns = ["ReviewID"],
            childColumns = ["ReviewID"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["RoomID"]),
        Index(value = ["ReviewID"])
    ]
)
data class HousekeepingAndMaintenanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "TaskID")
    val taskId: Long = 0,

    @ColumnInfo(name = "TaskType")
    val taskType: String,

    @ColumnInfo(name = "PriorityLevel")
    val priorityLevel: String,

    @ColumnInfo(name = "AssignedStaffName")
    val assignedStaffName: String,

    @ColumnInfo(name = "ScheduledDate")
    val scheduledDate: String,

    @ColumnInfo(name = "TaskStatus")
    val taskStatus: String,

    @ColumnInfo(name = "Remarks")
    val remarks: String,

    @ColumnInfo(name = "RoomID")
    val roomId: Long,

    @ColumnInfo(name = "ReviewID")
    val reviewId: Long? = null
)
