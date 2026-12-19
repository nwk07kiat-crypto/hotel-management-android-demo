package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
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

    @Query("SELECT * FROM guest WHERE GuestID = :guestId LIMIT 1")
    suspend fun getGuestByIdSync(guestId: Long): GuestEntity?

    @Query("SELECT * FROM guest WHERE LOWER(TRIM(Email)) = LOWER(TRIM(:email)) AND LOWER(TRIM(:email)) != '' LIMIT 1")
    suspend fun getGuestByEmail(email: String): GuestEntity?

    @Query("SELECT * FROM guest WHERE LOWER(TRIM(IcPassportNo)) = LOWER(TRIM(:icPassportNo)) AND LOWER(TRIM(:icPassportNo)) != '' LIMIT 1")
    suspend fun getGuestByIc(icPassportNo: String): GuestEntity?

    @Query("""
        SELECT COUNT(*) FROM guest 
        WHERE LOWER(TRIM(IcPassportNo)) = LOWER(TRIM(:icPassportNo)) 
          AND LOWER(TRIM(:icPassportNo)) != '' 
          AND GuestID != :excludeGuestId
    """)
    suspend fun countGuestByIc(icPassportNo: String, excludeGuestId: Long = -1): Int

    @Query("""
        SELECT COUNT(*) FROM guest 
        WHERE LOWER(TRIM(Email)) = LOWER(TRIM(:email)) 
          AND LOWER(TRIM(:email)) != '' 
          AND GuestID != :excludeGuestId
    """)
    suspend fun countGuestByEmail(email: String, excludeGuestId: Long = -1): Int

    @Query("""
        SELECT COUNT(*) FROM reservation 
        WHERE GuestID = :guestId 
          AND BookingStatus IN ('Confirmed', 'Checked-In')
    """)
    suspend fun countActiveBookingsForGuest(guestId: Long): Int

    @Query("SELECT COUNT(*) FROM reservation WHERE GuestID = :guestId")
    suspend fun countReservationsForGuest(guestId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGuest(guest: GuestEntity): Long

    @Upsert
    suspend fun upsertGuest(guest: GuestEntity): Long

    @Query("DELETE FROM guest")
    suspend fun deleteAllGuests()

    @Update
    suspend fun updateGuest(guest: GuestEntity)

    @Delete
    suspend fun deleteGuest(guest: GuestEntity)
}
