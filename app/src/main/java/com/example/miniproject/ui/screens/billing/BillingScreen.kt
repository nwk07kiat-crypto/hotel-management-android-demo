package com.example.miniproject.ui.screens.billing

import com.example.miniproject.ui.theme.StatusAmberText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.model.InvoiceWithDetails
import com.example.miniproject.data.local.model.ReservationAddOnItem
import com.example.miniproject.ui.components.BlockedDeleteDialog
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(
    appContainer: AppContainer,
    viewModel: BillingViewModel = viewModel(factory = BillingViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showSettleDialog by remember { mutableStateOf(false) }
    var targetInvoiceToSettle by remember { mutableStateOf<InvoiceWithDetails?>(null) }

    var showReceiptDialog by remember { mutableStateOf(false) }
    var targetInvoiceForReceipt by remember { mutableStateOf<InvoiceWithDetails?>(null) }

    var showVoidDialog by remember { mutableStateOf(false) }
    var targetInvoiceToVoid by remember { mutableStateOf<InvoiceWithDetails?>(null) }

    var invoiceToDelete by remember { mutableStateOf<InvoiceWithDetails?>(null) }
    var blockedDeleteMsg by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val successMsg = uiState.successMessage
    val errorMsg = uiState.errorMessage

    LaunchedEffect(successMsg) {
        if (!successMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(successMsg)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMsg) {
        if (!errorMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(errorMsg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search invoice ID, stay ID, guest, room...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = CardBorderGrey
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Branch Filter Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val branches = listOf("All Branches", "Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
                items(branches) { branch ->
                    val selected = uiState.selectedBranchFilter == branch
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setBranchFilter(branch) },
                        label = {
                            Text(
                                text = branch,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "Pending", "Paid", "Void")
                items(filters) { status ->
                    val selected = uiState.selectedStatusFilter == status
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setStatusFilter(status) },
                        label = {
                            Text(
                                text = status,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.invoices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No billing invoice records found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.invoices) { inv ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorderGrey)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Receipt,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Invoice #${inv.invoiceId} (Stay #${inv.stayId})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }

                                    StatusPill(status = inv.paymentStatus)
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${inv.branchName} · Guest: ${inv.guestName} · Room ${inv.roomNumber} (${inv.categoryName})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Grand Total: RM ${"%.2f".format(inv.grandTotal)}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                                if (inv.lateCheckOutFee > 0) {
                                    Text(
                                        text = "Includes RM ${"%.2f".format(inv.lateCheckOutFee)} Late Check-Out Fee",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = "Method: ${inv.paymentMethod} | Date: ${inv.paymentDate}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isBookingCancelled = inv.bookingStatus.equals("Cancelled", ignoreCase = true)

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (isBookingCancelled) {
                                            Text(
                                                text = "Booking Cancelled — Payment Disabled",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        } else {
                                            if (inv.paymentStatus.equals("Pending", ignoreCase = true) || inv.paymentStatus.equals("Unpaid", ignoreCase = true)) {
                                                Button(
                                                    onClick = {
                                                        targetInvoiceToSettle = inv
                                                        showSettleDialog = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                                    shape = RoundedCornerShape(16.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Settle Payment", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            if (inv.paymentStatus.equals("Paid", ignoreCase = true)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        viewModel.updatePaymentStatus(inv.invoiceId, "Unpaid", inv.paymentMethod, {})
                                                    },
                                                    shape = RoundedCornerShape(16.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Mark Unpaid", fontSize = 12.sp, color = StatusAmberText)
                                                }
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                targetInvoiceForReceipt = inv
                                                showReceiptDialog = true
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("View Receipt", fontSize = 12.sp, color = RoyalBlue)
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            if (inv.paymentStatus.equals("Paid", ignoreCase = true)) {
                                                blockedDeleteMsg = "Cannot delete or void an invoice that is already Paid."
                                            } else {
                                                targetInvoiceToVoid = inv
                                                showVoidDialog = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Void/Delete Invoice",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Settlement Modal
    if (showSettleDialog && targetInvoiceToSettle != null) {
        val inv = targetInvoiceToSettle!!
        var selectedMethod by remember { mutableStateOf("Credit Card") }
        var cashTenderedText by remember { mutableStateOf("") }
        var cashError by remember { mutableStateOf<String?>(null) }
        var addOnsList by remember { mutableStateOf<List<ReservationAddOnItem>>(emptyList()) }

        LaunchedEffect(inv.reservationId) {
            addOnsList = viewModel.getAddOnItemsForInvoice(inv.reservationId)
        }

        AlertDialog(
            onDismissRequest = { showSettleDialog = false },
            title = { Text("Payment Settlement (Invoice #${inv.invoiceId})", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Guest: ${inv.guestName} · Room ${inv.roomNumber}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Itemized Breakdown
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, CardBorderGrey),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Itemized Breakdown:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Room Charges (${inv.categoryName}):", fontSize = 12.sp)
                                Text("RM ${"%.2f".format(inv.roomTotalAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            if (inv.addOnAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Add-Ons Total:", fontSize = 12.sp)
                                    Text("RM ${"%.2f".format(inv.addOnAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                addOnsList.forEach { item ->
                                    Text("  • ${item.addOnName} x${item.quantity}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            if (inv.lateCheckOutFee > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Late Check-Out Fee:", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    Text("RM ${"%.2f".format(inv.lateCheckOutFee)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Grand Total:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("RM ${"%.2f".format(inv.grandTotal)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBlue)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Select Payment Method:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val methods = listOf("Credit Card", "Cash", "QR e-Wallet")
                    methods.forEach { method ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedMethod == method,
                                onClick = { selectedMethod = method },
                                colors = RadioButtonDefaults.colors(selectedColor = RoyalBlue)
                            )
                            Text(method, fontSize = 13.sp)
                        }
                    }

                    if (selectedMethod == "Cash") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cashTenderedText,
                            onValueChange = {
                                cashTenderedText = it
                                cashError = null
                            },
                            label = { Text("Amount Tendered (RM)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        val tendered = cashTenderedText.toDoubleOrNull() ?: 0.0
                        if (tendered >= inv.grandTotal) {
                            val change = tendered - inv.grandTotal
                            Text(
                                text = "Change Due: RM ${"%.2f".format(change)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        InlineErrorText(message = cashError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedMethod == "Cash") {
                            val tendered = cashTenderedText.toDoubleOrNull() ?: 0.0
                            if (tendered < inv.grandTotal) {
                                cashError = "Amount tendered must be at least RM ${"%.2f".format(inv.grandTotal)}"
                                return@Button
                            }
                        }
                        viewModel.processPayment(
                            invoiceId = inv.invoiceId,
                            paymentMethod = selectedMethod,
                            onSuccess = { showSettleDialog = false }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Confirm Settlement", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Receipt Modal
    if (showReceiptDialog && targetInvoiceForReceipt != null) {
        val inv = targetInvoiceForReceipt!!
        var addOnsList by remember { mutableStateOf<List<ReservationAddOnItem>>(emptyList()) }

        LaunchedEffect(inv.reservationId) {
            addOnsList = viewModel.getAddOnItemsForInvoice(inv.reservationId)
        }

        AlertDialog(
            onDismissRequest = { showReceiptDialog = false },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("SUNNY HOTEL - ${inv.branchName.uppercase()}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBlue)
                    Text("Official Payment Receipt", fontSize = 12.sp, color = Color.Gray)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Invoice #: ${inv.invoiceId} · Stay #: ${inv.stayId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Guest: ${inv.guestName}", fontSize = 13.sp)
                    Text("Room: ${inv.roomNumber} (${inv.categoryName})", fontSize = 13.sp)
                    Text("Dates: ${inv.checkInDate} to ${inv.checkOutDate}", fontSize = 12.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, CardBorderGrey),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Receipt Items:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBlue)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Room Charges:", fontSize = 12.sp)
                                Text("RM ${"%.2f".format(inv.roomTotalAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }

                            if (addOnsList.isNotEmpty()) {
                                addOnsList.forEach { addOn ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("  • ${addOn.addOnName} x${addOn.quantity}", fontSize = 12.sp)
                                        Text("RM ${"%.2f".format(addOn.unitPrice * addOn.quantity)}", fontSize = 12.sp)
                                    }
                                }
                            }

                            if (inv.lateCheckOutFee > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Late Check-Out Fee:", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    Text("RM ${"%.2f".format(inv.lateCheckOutFee)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Grand Total:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("RM ${"%.2f".format(inv.grandTotal)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalBlue)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Payment Method: ${inv.paymentMethod}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("Payment Date: ${inv.paymentDate}", fontSize = 11.sp, color = Color.Gray)
                        }
                        StatusPill(status = inv.paymentStatus)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReceiptDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Void Invoice Dialog
    if (showVoidDialog && targetInvoiceToVoid != null) {
        val inv = targetInvoiceToVoid!!
        var voidReason by remember { mutableStateOf("Booking cancelled by guest") }
        var reasonError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showVoidDialog = false },
            title = { Text("Void Invoice #${inv.invoiceId}?", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Unpaid Pending Invoice for ${inv.guestName} (RM ${"%.2f".format(inv.grandTotal)})")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = voidReason,
                        onValueChange = {
                            voidReason = it
                            reasonError = if (it.isBlank()) "Void reason is required." else null
                        },
                        label = { Text("Reason for Voiding *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    InlineErrorText(message = reasonError)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (voidReason.isBlank()) {
                            reasonError = "Void reason is required."
                        } else {
                            viewModel.voidInvoice(
                                invoice = inv,
                                voidReason = voidReason,
                                onBlocked = { msg -> blockedDeleteMsg = msg },
                                onConfirmed = { showVoidDialog = false }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Void Invoice")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoidDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Blocked Delete / Void Dialog
    blockedDeleteMsg?.let { msg ->
        BlockedDeleteDialog(
            title = "Invoice Protection",
            message = msg,
            onDismiss = { blockedDeleteMsg = null }
        )
    }
}
