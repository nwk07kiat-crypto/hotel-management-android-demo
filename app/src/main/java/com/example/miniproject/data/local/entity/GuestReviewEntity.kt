package com.example.miniproject.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "guest_review",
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
data class GuestReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ReviewID")
    val reviewId: Long = 0,

    @ColumnInfo(name = "StarRating")
    val starRating: Int,

    @ColumnInfo(name = "ReviewComment")
    val reviewComment: String,

    @ColumnInfo(name = "IssueCategory")
    val issueCategory: String,

    @ColumnInfo(name = "IsFlagged")
    val isFlagged: Boolean,

    @ColumnInfo(name = "ResolutionStatus")
    val resolutionStatus: String,

    @ColumnInfo(name = "StayID")
    val stayId: Long,

    @ColumnInfo(name = "ResolutionRemarks")
    val resolutionRemarks: String = ""
)
