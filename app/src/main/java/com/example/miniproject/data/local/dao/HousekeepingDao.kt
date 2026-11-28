package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.miniproject.data.local.entity.HousekeepingAndMaintenanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HousekeepingDao {

    @Query("SELECT * FROM housekeeping_and_maintenance ORDER BY ScheduledDate DESC, PriorityLevel DESC")
    fun getAllTasks(): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT COUNT(*) FROM housekeeping_and_maintenance")
    fun getTaskCount(): Flow<Int>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE TaskStatus = :status ORDER BY ScheduledDate ASC")
    fun getTasksByStatus(status: String): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE RoomID = :roomId ORDER BY ScheduledDate DESC")
    fun getTasksByRoom(roomId: Long): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE AssignedStaffName = :staffName ORDER BY ScheduledDate DESC")
    fun getTasksByStaff(staffName: String): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE ReviewID IS NOT NULL ORDER BY ScheduledDate DESC")
    fun getTasksForFlaggedReviews(): Flow<List<HousekeepingAndMaintenanceEntity>>

    @Query("SELECT * FROM housekeeping_and_maintenance WHERE TaskID = :taskId LIMIT 1")
    fun getTaskById(taskId: Long): Flow<HousekeepingAndMaintenanceEntity?>

    @Query("""
        SELECT COUNT(*) FROM housekeeping_and_maintenance 
        WHERE TaskID = :taskId 
          AND (TaskStatus != 'Completed' OR ReviewID IS NOT NULL)
    """)
    suspend fun countActiveOrFlaggedTasks(taskId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: HousekeepingAndMaintenanceEntity): Long

    @Update
    suspend fun updateTask(task: HousekeepingAndMaintenanceEntity)

    @Query("UPDATE housekeeping_and_maintenance SET TaskStatus = :status WHERE TaskID = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: String)

    @Delete
    suspend fun deleteTask(task: HousekeepingAndMaintenanceEntity)
}
