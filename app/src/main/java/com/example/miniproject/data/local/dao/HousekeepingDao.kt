package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import com.example.miniproject.data.local.model.TaskWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface HousekeepingDao {

    @Query("SELECT * FROM housekeeping_and_maintenance ORDER BY ScheduledDate DESC, PriorityLevel DESC")
    fun getAllTasks(): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("""
        SELECT t.TaskID as taskId, t.TaskType as taskType, t.PriorityLevel as priorityLevel, 
               t.AssignedStaffName as assignedStaffName, t.ScheduledDate as scheduledDate, 
               t.TaskStatus as taskStatus, t.Remarks as remarks, t.RoomID as roomId, 
               t.ReviewID as reviewId, r.RoomNumber as roomNumber, r.RoomStatus as roomStatus,
               r.BranchName as branchName,
               rev.ReviewComment as reviewComment, rev.IssueCategory as issueCategory
        FROM housekeeping_and_maintenance t
        JOIN room r ON t.RoomID = r.RoomID
        LEFT JOIN guest_review rev ON t.ReviewID = rev.ReviewID
        ORDER BY t.ScheduledDate DESC, t.PriorityLevel DESC
    """)
    fun getTasksWithDetails(): Flow<List<TaskWithDetails>>

    @Query("SELECT COUNT(*) FROM housekeeping_and_maintenance")
    fun getTaskCount(): Flow<Int>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE TaskStatus = :status ORDER BY ScheduledDate ASC")
    fun getTasksByStatus(status: String): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE RoomID = :roomId ORDER BY ScheduledDate DESC")
    fun getTasksByRoom(roomId: Long): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE RoomID = :roomId ORDER BY ScheduledDate DESC")
    suspend fun getTasksByRoomSync(roomId: Long): List<HousekeepingAndMaintenanceEntity>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE AssignedStaffName = :staffName ORDER BY ScheduledDate DESC")
    fun getTasksByStaff(staffName: String): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE ReviewID IS NOT NULL ORDER BY ScheduledDate DESC")
    fun getTasksForFlaggedReviews(): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE TaskID = :taskId LIMIT 1")
    fun getTaskById(taskId: Long): Flow<HousekeepingAndMaintenanceEntity?>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE TaskID = :taskId LIMIT 1")
    suspend fun getTaskByIdSync(taskId: Long): HousekeepingAndMaintenanceEntity?

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE ReviewID = :reviewId LIMIT 1")
    suspend fun getTaskByReviewIdSync(reviewId: Long): HousekeepingAndMaintenanceEntity?

    @Query("SELECT COUNT(*) FROM housekeeping_and_maintenance WHERE RoomID = :roomId AND TaskStatus != 'Completed'")
    suspend fun countUncompletedTasksForRoom(roomId: Long): Int

    @Query("""
        SELECT COUNT(*) FROM guest_review 
        WHERE ReviewID = :reviewId AND ResolutionStatus != 'Resolved'
    """)
    suspend fun countUnresolvedReviewForTask(reviewId: Long): Int

    @Query("""
        SELECT COUNT(*) FROM housekeeping_and_maintenance 
        WHERE TaskID = :taskId 
          AND (TaskStatus = 'In Progress' OR ReviewID IS NOT NULL)
    """)
    suspend fun countActiveOrFlaggedTasks(taskId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: HousekeepingAndMaintenanceEntity): Long

    @Upsert
    suspend fun upsertTask(task: HousekeepingAndMaintenanceEntity): Long

    @Query("DELETE FROM housekeeping_and_maintenance")
    suspend fun deleteAllTasks()

    @Update
    suspend fun updateTask(task: HousekeepingAndMaintenanceEntity)

    @Query("UPDATE housekeeping_and_maintenance SET TaskStatus = :status WHERE TaskID = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: String)

    @Query("UPDATE housekeeping_and_maintenance SET ReviewID = NULL WHERE ReviewID = :reviewId")
    suspend fun clearReviewIdFromTasks(reviewId: Long)

    @Delete
    suspend fun deleteTask(task: HousekeepingAndMaintenanceEntity)
}
