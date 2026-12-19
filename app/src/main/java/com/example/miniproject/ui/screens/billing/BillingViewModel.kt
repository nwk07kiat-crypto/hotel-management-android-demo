package com.example.miniproject.ui.screens.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.model.InvoiceWithDetails
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.data.repository.InvoiceRepository
import com.example.miniproject.data.repository.ReservationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class BillingUiState(
    val invoices: List<InvoiceWithDetails> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "All",
    val selectedBranchFilter: String = "All Branches",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BillingViewModel(
    private val invoiceRepository: InvoiceRepository,
    private val reservationRepository: ReservationRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedStatusFilter = MutableStateFlow("All")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter

    private val _selectedBranchFilter = MutableStateFlow("All Branches")
    val selectedBranchFilter: StateFlow<String> = _selectedBranchFilter

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val uiState: StateFlow<BillingUiState> = combine(
        invoiceRepository.getInvoicesWithDetails(),
        _searchQuery,
        _selectedStatusFilter,
        _selectedBranchFilter
    ) { invoices, query, filter, branch ->
        val filtered = invoices.filter { inv ->
            val matchesBranch = branch == "All Branches" || inv.branchName.trim().equals(branch.trim(), ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    inv.invoiceId.toString().contains(query) ||
                    inv.stayId.toString().contains(query) ||
                    inv.guestName.contains(query, ignoreCase = true) ||
                    inv.roomNumber.contains(query, ignoreCase = true) ||
                    inv.branchName.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                "All" -> true
                "Pending", "Unpaid" -> inv.paymentStatus.equals("Pending", ignoreCase = true) || inv.paymentStatus.equals("Unpaid", ignoreCase = true)
                else -> inv.paymentStatus.equals(filter, ignoreCase = true)
            }
            matchesBranch && matchesQuery && matchesFilter
        }

        BillingUiState(
            invoices = filtered,
            searchQuery = query,
            selectedStatusFilter = filter,
            selectedBranchFilter = branch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BillingUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(filter: String) {
        _selectedStatusFilter.value = filter
    }

    fun setBranchFilter(branch: String) {
        _selectedBranchFilter.value = branch
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    suspend fun getAddOnItemsForInvoice(reservationId: Long): List<ReservationAddOnItem> {
        return reservationRepository.getReservationAddOnsWithDetailsSync(reservationId)
    }

    fun processPayment(
        invoiceId: Long,
        paymentMethod: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val nowTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            val res = invoiceRepository.processPayment(invoiceId, paymentMethod, nowTimeStr)
            if (res.isValid) {
                _successMessage.value = "Payment settled via $paymentMethod for Invoice #$invoiceId!"
                onSuccess()
            } else {
                _errorMessage.value = res.errorMessage
            }
        }
    }

    fun updatePaymentStatus(
        invoiceId: Long,
        newStatus: String,
        paymentMethod: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val nowTimeStr = if (newStatus.equals("Paid", ignoreCase = true)) {
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            } else {
                ""
            }
            val res = invoiceRepository.updatePaymentStatus(invoiceId, newStatus, paymentMethod, nowTimeStr)
            if (res.isValid) {
                _successMessage.value = "Invoice #$invoiceId payment status updated to $newStatus."
                onSuccess()
            } else {
                _errorMessage.value = res.errorMessage
            }
        }
    }

    fun voidInvoice(
        invoice: InvoiceWithDetails,
        voidReason: String,
        onBlocked: (String) -> Unit,
        onConfirmed: () -> Unit
    ) {
        viewModelScope.launch {
            val result = invoiceRepository.voidInvoice(invoice.toInvoiceEntity(), voidReason)
            if (!result.isValid) {
                onBlocked(result.errorMessage ?: "Cannot void invoice.")
            } else {
                onConfirmed()
                _successMessage.value = "Invoice #${invoice.invoiceId} voided."
            }
        }
    }

    fun deleteInvoice(
        invoice: InvoiceWithDetails,
        onBlocked: (String) -> Unit,
        onConfirmed: () -> Unit
    ) {
        viewModelScope.launch {
            val result = invoiceRepository.deleteInvoice(invoice.toInvoiceEntity())
            if (!result.isValid) {
                onBlocked(result.errorMessage ?: "Cannot delete invoice.")
            } else {
                onConfirmed()
                _successMessage.value = "Invoice #${invoice.invoiceId} deleted."
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BillingViewModel(
                    appContainer.invoiceRepository,
                    appContainer.reservationRepository
                ) as T
            }
        }
    }
}
