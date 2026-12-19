package com.example.miniproject.ui.screens.guests

import android.util.Patterns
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.miniproject.data.local.entity.GuestEntity
import com.example.miniproject.ui.components.BlockedDeleteDialog
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.screens.login.IcNumberVisualTransformation
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestsScreen(
    appContainer: AppContainer,
    viewModel: GuestsViewModel = viewModel(factory = GuestsViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showAddEditDialog by remember { mutableStateOf(false) }
    var guestToEdit by remember { mutableStateOf<GuestEntity?>(null) }

    var guestToDelete by remember { mutableStateOf<GuestEntity?>(null) }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    guestToEdit = null
                    showAddEditDialog = true
                },
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Guest")
            }
        }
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
                placeholder = { Text("Search guest name, IC/Passport, phone...") },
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

            // Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All guests", "VIP", "In-house")
                items(filters) { filter ->
                    val selected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setFilter(filter) },
                        label = {
                            Text(
                                text = filter,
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

            // Guests List
            if (uiState.guests.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No guest records found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.guests) { guest ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorderGrey)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = guest.fullName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        if (guest.vipPreference.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFFFEF3C7),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = Color(0xFFD97706),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        text = "VIP",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "IC/Passport: ${guest.icPassportNo} (ID: ${guest.guestId})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Phone: ${guest.phoneNo} | Email: ${guest.email}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (guest.vipPreference.isNotBlank()) {
                                        Text(
                                            text = "Preferences: ${guest.vipPreference}",
                                            fontSize = 12.sp,
                                            color = Color(0xFFD97706)
                                        )
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = {
                                            guestToEdit = guest
                                            showAddEditDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Guest",
                                            tint = RoyalBlue
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.checkCanDeleteGuest(
                                                guest = guest,
                                                onBlocked = { msg -> blockedDeleteMsg = msg },
                                                onCanDelete = { g -> guestToDelete = g }
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Guest",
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

    // Add / Edit Guest Dialog
    if (showAddEditDialog) {
        var dialogError by remember { mutableStateOf<String?>(null) }
        AddEditGuestDialog(
            existingGuest = guestToEdit,
            dialogError = dialogError,
            onDismiss = {
                showAddEditDialog = false
                guestToEdit = null
            },
            onSave = { name, ic, phone, email, vip ->
                viewModel.saveGuest(
                    guestId = guestToEdit?.guestId ?: 0L,
                    fullName = name,
                    icPassportNo = ic,
                    phoneNo = phone,
                    email = email,
                    vipPreference = vip,
                    existingPassword = guestToEdit?.password ?: "",
                    onSuccess = {
                        showAddEditDialog = false
                        guestToEdit = null
                        dialogError = null
                    },
                    onError = { err ->
                        dialogError = err
                    }
                )
            }
        )
    }

    // Confirm Delete Dialog
    guestToDelete?.let { guest ->
        ConfirmDeleteDialog(
            title = "Delete Guest ${guest.fullName}?",
            message = "Are you sure you want to delete Guest record for ${guest.fullName} (IC: ${guest.icPassportNo})?",
            onConfirm = {
                val targetGuest = guest
                guestToDelete = null
                viewModel.confirmDeleteGuest(
                    guest = targetGuest,
                    onBlocked = { msg -> blockedDeleteMsg = msg }
                )
            },
            onDismiss = { guestToDelete = null }
        )
    }

    // Blocked Delete Dialog
    blockedDeleteMsg?.let { msg ->
        BlockedDeleteDialog(
            message = msg,
            onDismiss = { blockedDeleteMsg = null }
        )
    }
}

private fun formatIcNumber(rawInput: String): String {
    val digits = rawInput.filter { it.isDigit() }.take(12)
    val sb = StringBuilder()
    for (i in digits.indices) {
        if (i == 6 || i == 8) {
            sb.append('-')
        }
        sb.append(digits[i])
    }
    return sb.toString()
}

@Composable
private fun AddEditGuestDialog(
    existingGuest: GuestEntity?,
    dialogError: String? = null,
    onDismiss: () -> Unit,
    onSave: (fullName: String, icPassportNo: String, phoneNo: String, email: String, vipPreference: String) -> Unit
) {
    var fullName by remember { mutableStateOf(existingGuest?.fullName ?: "") }
    var icPassportNo by remember { mutableStateOf(existingGuest?.icPassportNo?.filter { it.isDigit() }?.take(12) ?: "") }
    var phoneNo by remember { mutableStateOf(existingGuest?.phoneNo?.filter { it.isDigit() }?.take(11) ?: "") }
    var email by remember { mutableStateOf(existingGuest?.email ?: "") }
    var vipPreference by remember { mutableStateOf(existingGuest?.vipPreference ?: "") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var icError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingGuest == null) "Add New Guest" else "Edit Guest Details",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { raw ->
                        fullName = raw.filter { c -> c.isLetter() || c == ' ' }
                        nameError = if (fullName.isBlank() || !fullName.any { it.isLetter() }) "Username must contain alphabets only (no digits or special characters)." else null
                    },
                    label = { Text("Username *") },
                    placeholder = { Text("Username (alphabets only)") },
                    supportingText = { Text("Alphabets only (no digits or special characters)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                InlineErrorText(message = nameError)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = icPassportNo,
                    onValueChange = { raw ->
                        icPassportNo = raw.filter { it.isDigit() }.take(12)
                        val formatted = if (icPassportNo.length == 12) "${icPassportNo.substring(0, 6)}-${icPassportNo.substring(6, 8)}-${icPassportNo.substring(8, 12)}" else icPassportNo
                        icError = if (!Regex("^\\d{6}-\\d{2}-\\d{4}$").matches(formatted)) "IC number must follow the format XXXXXX-XX-XXXX (12 digits)." else null
                    },
                    label = { Text("IC Number *") },
                    placeholder = { Text("XXXXXX-XX-XXXX") },
                    supportingText = { Text("12 numeric digits (format XXXXXX-XX-XXXX)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    visualTransformation = IcNumberVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                InlineErrorText(message = icError)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phoneNo,
                    onValueChange = { raw ->
                        phoneNo = raw.filter { it.isDigit() }.take(11)
                        phoneError = if (phoneNo.length !in 10..11) "Phone number must be 10 to 11 digits only (no letters or special characters)." else null
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("0123456789") },
                    supportingText = { Text("10 to 11 digits only") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                InlineErrorText(message = phoneError)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = if (it.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(it).matches()) {
                            "Invalid email address format."
                        } else null
                    },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                InlineErrorText(message = emailError)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = vipPreference,
                    onValueChange = { vipPreference = it },
                    label = { Text("VIP / Special Preferences") },
                    placeholder = { Text("e.g. Extra pillows, Quiet room") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                InlineErrorText(message = dialogError ?: emailError ?: phoneError ?: icError ?: nameError)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var isValid = true
                    if (fullName.isBlank() || !fullName.any { it.isLetter() } || !fullName.all { it.isLetter() || it == ' ' }) {
                        nameError = "Username must contain alphabets only (no digits or special characters)."
                        isValid = false
                    }
                    val formattedIc = if (icPassportNo.length == 12) "${icPassportNo.substring(0, 6)}-${icPassportNo.substring(6, 8)}-${icPassportNo.substring(8, 12)}" else icPassportNo
                    if (!Regex("^\\d{6}-\\d{2}-\\d{4}$").matches(formattedIc)) {
                        icError = "IC number must follow the format XXXXXX-XX-XXXX (12 digits)."
                        isValid = false
                    }
                    if (phoneNo.filter { it.isDigit() }.length !in 10..11) {
                        phoneError = "Phone number must be 10 to 11 digits only (no letters or special characters)."
                        isValid = false
                    }
                    if (email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        emailError = "Invalid email address format."
                        isValid = false
                    }

                    if (isValid) {
                        onSave(fullName, formattedIc, phoneNo, email, vipPreference)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
