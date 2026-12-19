package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.model.InvoiceWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {

    @Query("SELECT * FROM invoice_payment ORDER BY PaymentDate DESC")
    fun getAllInvoices(): Flow<List<InvoicePaymentEntity>>

    @Query("""
        SELECT inv.InvoiceID as invoiceId, inv.RoomTotalAmount as roomTotalAmount, 
               inv.AddOnAmount as addOnAmount, inv.LateCheckOutFee as lateCheckOutFee, 
               inv.GrandTotal as grandTotal, inv.PaymentMethod as paymentMethod, 
               inv.PaymentStatus as paymentStatus, inv.PaymentDate as paymentDate, 
               inv.StayID as stayId, s.RoomID as roomId, r.RoomNumber as roomNumber, 
               c.CategoryName as categoryName, c.BaseRate as baseRate,
               g.FullName as guestName, res.CheckInDate as checkInDate, res.CheckOutDate as checkOutDate,
               res.ReservationID as reservationId, r.BranchName as branchName,
               res.BookingStatus as bookingStatus
        FROM invoice_payment inv
        JOIN stay_checkin s ON inv.StayID = s.StayID
        JOIN reservation res ON s.ReservationID = res.ReservationID
        JOIN guest g ON res.GuestID = g.GuestID
        JOIN room r ON s.RoomID = r.RoomID
        JOIN room_category c ON r.CategoryID = c.CategoryID
        ORDER BY inv.InvoiceID DESC
    """)
    fun getInvoicesWithDetails(): Flow<List<InvoiceWithDetails>>

    @Query("""
        SELECT res.BookingStatus
        FROM invoice_payment inv
        JOIN stay_checkin s ON inv.StayID = s.StayID
        JOIN reservation res ON s.ReservationID = res.ReservationID
        WHERE inv.InvoiceID = :invoiceId
        LIMIT 1
    """)
    suspend fun getBookingStatusForInvoiceSync(invoiceId: Long): String?

    @Query("SELECT COUNT(*) FROM invoice_payment")
    fun getInvoiceCount(): Flow<Int>

    @Query("SELECT * FROM invoice_payment WHERE InvoiceID = :invoiceId LIMIT 1")
    fun getInvoiceById(invoiceId: Long): Flow<InvoicePaymentEntity?>

    @Query("SELECT * FROM invoice_payment WHERE InvoiceID = :invoiceId LIMIT 1")
    suspend fun getInvoiceByIdSync(invoiceId: Long): InvoicePaymentEntity?

    @Query("SELECT * FROM invoice_payment WHERE StayID = :stayId LIMIT 1")
    fun getInvoiceByStayId(stayId: Long): Flow<InvoicePaymentEntity?>

    @Query("SELECT * FROM invoice_payment WHERE StayID = :stayId LIMIT 1")
    suspend fun getInvoiceByStayIdSync(stayId: Long): InvoicePaymentEntity?

    @Query("SELECT COUNT(*) FROM invoice_payment WHERE InvoiceID = :invoiceId AND PaymentStatus = 'Paid'")
    suspend fun countPaidInvoice(invoiceId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoice(invoice: InvoicePaymentEntity): Long

    @Upsert
    suspend fun upsertInvoice(invoice: InvoicePaymentEntity): Long

    @Query("DELETE FROM invoice_payment")
    suspend fun deleteAllInvoices()

    @Query("DELETE FROM invoice_payment WHERE StayID = :stayId")
    suspend fun deleteInvoiceByStayId(stayId: Long)

    @Update
    suspend fun updateInvoice(invoice: InvoicePaymentEntity)

    @Query("""
        UPDATE invoice_payment 
        SET PaymentStatus = :status, PaymentMethod = :paymentMethod, PaymentDate = :paymentDate 
        WHERE InvoiceID = :invoiceId
    """)
    suspend fun updatePaymentStatus(
        invoiceId: Long,
        status: String,
        paymentMethod: String,
        paymentDate: String
    )

    @Delete
    suspend fun deleteInvoice(invoice: InvoicePaymentEntity)
}
