package com.example.miniproject.data.repository

import com.example.miniproject.data.local.dao.InvoiceDao
import com.example.miniproject.data.local.entity.InvoicePaymentEntity
import kotlinx.coroutines.flow.Flow

class InvoiceRepository(private val invoiceDao: InvoiceDao) {
    fun getAllInvoices(): Flow<List<InvoicePaymentEntity>> = invoiceDao.getAllInvoices()
    fun getInvoiceById(invoiceId: Long): Flow<InvoicePaymentEntity?> = invoiceDao.getInvoiceById(invoiceId)
    fun getInvoiceByStayId(stayId: Long): Flow<InvoicePaymentEntity?> = invoiceDao.getInvoiceByStayId(stayId)
    fun getInvoiceCount(): Flow<Int> = invoiceDao.getInvoiceCount()

    suspend fun saveInvoice(invoice: InvoicePaymentEntity): ValidationResult {
        if (invoice.invoiceId == 0L) {
            invoiceDao.insertInvoice(invoice)
        } else {
            invoiceDao.updateInvoice(invoice)
        }
        return ValidationResult.Success
    }

    suspend fun processPayment(invoiceId: Long, method: String, paymentDate: String) {
        invoiceDao.updatePaymentStatus(invoiceId, "Paid", method, paymentDate)
    }

    suspend fun deleteInvoice(invoice: InvoicePaymentEntity): ValidationResult {
        if (invoice.paymentStatus == "Paid") {
            return ValidationResult.error("Cannot delete or void an invoice that is already Paid.")
        }
        invoiceDao.deleteInvoice(invoice)
        return ValidationResult.Success
    }
}
