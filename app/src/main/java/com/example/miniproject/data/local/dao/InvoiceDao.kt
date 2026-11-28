package com.example.miniproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {

    @Query("SELECT * FROM invoice_payment ORDER BY PaymentDate DESC")
    fun getAllInvoices(): Flow<List<InvoicePaymentEntity>>

    @Query("SELECT COUNT(*) FROM invoice_payment")
    fun getInvoiceCount(): Flow<Int>

    @Query("SELECT * FROM invoice_payment WHERE InvoiceID = :invoiceId LIMIT 1")
    fun getInvoiceById(invoiceId: Long): Flow<InvoicePaymentEntity?>

    @Query("SELECT * FROM invoice_payment WHERE StayID = :stayId LIMIT 1")
    fun getInvoiceByStayId(stayId: Long): Flow<InvoicePaymentEntity?>

    @Query("SELECT COUNT(*) FROM invoice_payment WHERE InvoiceID = :invoiceId AND PaymentStatus = 'Paid'")
    suspend fun countPaidInvoice(invoiceId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoice(invoice: InvoicePaymentEntity): Long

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
