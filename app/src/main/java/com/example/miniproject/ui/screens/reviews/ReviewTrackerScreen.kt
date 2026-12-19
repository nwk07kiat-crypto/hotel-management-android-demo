package com.example.miniproject.ui.screens.reviews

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ReportProblem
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miniproject.data.AppContainer
import com.example.miniproject.data.local.model.ReviewWithDetails
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import com.example.miniproject.ui.theme.StatusRedText
import com.example.miniproject.ui.theme.SunnyYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewTrackerScreen(
    appContainer: AppContainer,
    viewModel: ReviewTrackerViewModel = viewModel(factory = ReviewTrackerViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showDispatchDialog by remember { mutableStateOf(false) }
    var reviewToDispatch by remember { mutableStateOf<ReviewWithDetails?>(null) }

    var showResolveDialog by remember { mutableStateOf(false) }
    var reviewToResolve by remember { mutableStateOf<ReviewWithDetails?>(null) }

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
            // Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, Color(0xFFFCA5A5))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Customer Reviews & Problem Resolution",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Browse all guest reviews across branches and resolve flagged issues.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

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

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search room, guest, issue, comments...") },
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

            // Filter Chips ("All", "Flagged / Pending", "Resolved")
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "Flagged / Pending", "Resolved")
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

            if (uiState.reviews.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No guest reviews found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.reviews) { review ->
                        val isPendingFlagged = review.isFlagged && !review.resolutionStatus.equals("Resolved", ignoreCase = true)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isPendingFlagged) 2.dp else 1.dp,
                                color = if (isPendingFlagged) Color(0xFFFCA5A5) else CardBorderGrey
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Room ${review.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = SunnyYellow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${review.starRating}/5",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFD97706)
                                            )
                                        }
                                    }

                                    StatusPill(status = review.resolutionStatus)
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${review.branchName} · Guest: ${review.guestName}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (review.issueCategory != "None" && review.issueCategory.isNotBlank()) {
                                    Text(
                                        text = "Issue Category: ${review.issueCategory}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusRedText
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "\"${review.reviewComment}\"",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (review.isFlagged && !review.resolutionStatus.equals("Resolved", ignoreCase = true)) {
                                        OutlinedButton(
                                            onClick = {
                                                reviewToDispatch = review
                                                showDispatchDialog = true
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Assign Staff", fontSize = 11.sp, color = RoyalBlue)
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Button(
                                            onClick = {
                                                reviewToResolve = review
                                                showResolveDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text(
                                            text = if (review.resolutionStatus.equals("Resolved", true)) "✓ Issue Resolved" else "Standard Review",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (review.resolutionStatus.equals("Resolved", true)) Color(0xFF10B981) else Color.Gray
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

    // Dispatch Maintenance Task Dialog
    if (showDispatchDialog && reviewToDispatch != null) {
        val rev = reviewToDispatch!!
        var staffName by remember { mutableStateOf("Muthu") }
        var staffError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showDispatchDialog = false },
            title = { Text("Assign Staff for Room ${rev.roomNumber}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Issue: ${rev.issueCategory}")
                    Text("Comment: \"${rev.reviewComment}\"")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = staffName,
                        onValueChange = {
                            staffName = it
                            staffError = if (it.isBlank()) "Staff name is required." else null
                        },
                        label = { Text("Maintenance / Housekeeping Staff Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    InlineErrorText(message = staffError)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (staffName.isBlank()) {
                            staffError = "Staff name is required."
                        } else {
                            viewModel.dispatchMaintenanceTask(
                                review = rev,
                                assignedStaffName = staffName,
                                onSuccess = { showDispatchDialog = false }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Dispatch Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDispatchDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Resolve Review Dialog
    if (showResolveDialog && reviewToResolve != null) {
        val rev = reviewToResolve!!
        var resolutionRemarks by remember { mutableStateOf("Issue repaired and inspected OK.") }
        var remarksError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showResolveDialog = false },
            title = { Text("Resolve Review (Room ${rev.roomNumber})", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Issue: ${rev.issueCategory}")
                    Text("Comment: \"${rev.reviewComment}\"")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = resolutionRemarks,
                        onValueChange = {
                            resolutionRemarks = it
                            remarksError = if (it.isBlank()) "Resolution remarks are required." else null
                        },
                        label = { Text("Resolution Remarks *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    InlineErrorText(message = remarksError)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resolutionRemarks.isBlank()) {
                            remarksError = "Resolution remarks are required."
                        } else {
                            viewModel.resolveReview(
                                review = rev,
                                resolutionRemarks = resolutionRemarks,
                                onSuccess = { showResolveDialog = false }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Confirm Resolution")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResolveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
