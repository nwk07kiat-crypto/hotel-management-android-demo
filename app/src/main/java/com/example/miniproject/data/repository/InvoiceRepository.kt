package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.InvoiceDao
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import com.example.miniproject.data.local.model.InvoiceWithDetails
import com.example.miniproject.data.remote.SupabaseSyncManager
import kotlinx.coroutines.flow.Flow

class InvoiceRepository(
    private val invoiceDao: InvoiceDao,
    private val syncManager: SupabaseSyncManager? = null
) {
    fun getAllInvoices(): Flow<List<InvoicePaymentEntity>> = invoiceDao.getAllInvoices()
    fun getInvoicesWithDetails(): Flow<List<InvoiceWithDetails>> = invoiceDao.getInvoicesWithDetails()
    fun getInvoiceById(invoiceId: Long): Flow<InvoicePaymentEntity?> = invoiceDao.getInvoiceById(invoiceId)
    fun getInvoiceByStayId(stayId: Long): Flow<InvoicePaymentEntity?> = invoiceDao.getInvoiceByStayId(stayId)
    suspend fun getInvoiceByStayIdSync(stayId: Long): InvoicePaymentEntity? = invoiceDao.getInvoiceByStayIdSync(stayId)
    fun getInvoiceCount(): Flow<Int> = invoiceDao.getInvoiceCount()

    suspend fun saveInvoice(invoice: InvoicePaymentEntity): ValidationResult {
        if (invoice.grandTotal < 0) {
            return ValidationResult.error("Grand total cannot be negative.")
        }
        val invoiceToPush = if (invoice.invoiceId == 0L) {
            val genId = invoiceDao.insertInvoice(invoice)
            invoice.copy(invoiceId = genId)
        } else {
            invoiceDao.updateInvoice(invoice)
            invoice
        }
        syncManager?.pushInvoicePayment(invoiceToPush)
        return ValidationResult.Success
    }

    suspend fun processPayment(invoiceId: Long, method: String, paymentDate: String): ValidationResult {
        val bookingStatus = invoiceDao.getBookingStatusForInvoiceSync(invoiceId)
        if (bookingStatus.equals("Cancelled", ignoreCase = true)) {
            return ValidationResult.error("Cannot process payment for a cancelled reservation.")
        }
        invoiceDao.updatePaymentStatus(invoiceId, "Paid", method, paymentDate)
        val invoice = invoiceDao.getInvoiceByIdSync(invoiceId) ?: invoiceDao.getInvoiceByStayIdSync(invoiceId)
        if (invoice != null) syncManager?.pushInvoicePayment(invoice)
        return ValidationResult.Success
    }

    suspend fun updatePaymentStatus(invoiceId: Long, status: String, paymentMethod: String, paymentDate: String): ValidationResult {
        val bookingStatus = invoiceDao.getBookingStatusForInvoiceSync(invoiceId)
        if (bookingStatus.equals("Cancelled", ignoreCase = true)) {
            return ValidationResult.error("Cannot process payment for a cancelled reservation.")
        }
        val existing = invoiceDao.getInvoiceByIdSync(invoiceId)
            ?: return ValidationResult.error("Invoice #$invoiceId not found.")

        val dateToSet = if (status.equals("Paid", ignoreCase = true)) {
            paymentDate.ifBlank { java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) }
        } else {
            ""
        }

        val updatedInvoice = existing.copy(
            paymentStatus = status,
            paymentMethod = paymentMethod,
            paymentDate = dateToSet
        )
        invoiceDao.updateInvoice(updatedInvoice)
        syncManager?.pushInvoicePayment(updatedInvoice)
        return ValidationResult.Success
    }

    suspend fun voidInvoice(invoice: InvoicePaymentEntity, voidReason: String): ValidationResult {
        if (invoice.paymentStatus == "Paid") {
            return ValidationResult.error("Cannot void an invoice that is already Paid.")
        }
        if (voidReason.isBlank()) {
            return ValidationResult.error("Void reason is required.")
        }
        val updatedInvoice = invoice.copy(paymentStatus = "Void")
        invoiceDao.updateInvoice(updatedInvoice)
        syncManager?.pushInvoicePayment(updatedInvoice)
        return ValidationResult.Success
    }

    suspend fun deleteInvoice(invoice: InvoicePaymentEntity): ValidationResult {
        if (invoice.paymentStatus == "Paid") {
            return ValidationResult.error("Cannot delete or void an invoice that is already Paid.")
        }
        invoiceDao.deleteInvoice(invoice)
        syncManager?.deleteInvoicePayment(invoice.invoiceId)
        return ValidationResult.Success
    }
}
