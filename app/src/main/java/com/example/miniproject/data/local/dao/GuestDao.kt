package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.miniproject.data.local.entity.GuestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GuestDao {

    @Query("SELECT * FROM guest ORDER BY FullName ASC")
    fun getAllGuests(): Flow<List<GuestEntity>>

    @Query("SELECT COUNT(*) FROM guest")
    fun getGuestCount(): Flow<Int>

    @Query("""
        SELECT * FROM guest 
        WHERE FullName LIKE '%' || :query || '%' 
           OR IcPassportNo LIKE '%' || :query || '%'
           OR PhoneNo LIKE '%' || :query || '%'
           OR Email LIKE '%' || :query || '%'
        ORDER BY FullName ASC
    """)
    fun searchGuests(query: String): Flow<List<GuestEntity>>

    @Query("SELECT * FROM guest WHERE GuestID = :guestId LIMIT 1")
    fun getGuestById(guestId: Long): Flow<GuestEntity?>

    @Query("SELECT * FROM guest WHERE Email = :email LIMIT 1")
    suspend fun getGuestByEmail(email: String): GuestEntity?

    @Query("SELECT * FROM guest WHERE IcPassportNo = :icPassportNo LIMIT 1")
    suspend fun getGuestByIc(icPassportNo: String): GuestEntity?

    @Query("SELECT COUNT(*) FROM guest WHERE IcPassportNo = :icPassportNo AND GuestID != :excludeGuestId")
    suspend fun countGuestByIc(icPassportNo: String, excludeGuestId: Long = -1): Int

    @Query("""
        SELECT COUNT(*) FROM reservation 
        WHERE GuestID = :guestId 
          AND BookingStatus IN ('Confirmed', 'Checked-In')
    """)
    suspend fun countActiveBookingsForGuest(guestId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGuest(guest: GuestEntity): Long

    @Update
    suspend fun updateGuest(guest: GuestEntity)

    @Delete
    suspend fun deleteGuest(guest: GuestEntity)
}
