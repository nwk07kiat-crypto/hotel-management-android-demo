package com.example.miniproject.ui.screens.tasks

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
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.miniproject.data.local.model.RoomWithCategory
import com.example.miniproject.data.local.model.TaskWithDetails
import com.example.miniproject.ui.components.BlockedDeleteDialog
import com.example.miniproject.ui.components.ConfirmDeleteDialog
import com.example.miniproject.ui.components.InlineErrorText
import com.example.miniproject.ui.components.StatusPill
import com.example.miniproject.ui.components.SunnyDatePickerDialog
import com.example.miniproject.ui.theme.CardBorderGrey
import com.example.miniproject.ui.theme.RoyalBlue
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    appContainer: AppContainer,
    onNavigateToReviewTracker: () -> Unit = {},
    viewModel: TasksViewModel = viewModel(factory = TasksViewModel.factory(appContainer))
) {
    val uiState by viewModel.uiState.collectAsState()

    var showAddEditDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskWithDetails?>(null) }

    var taskToDelete by remember { mutableStateOf<TaskWithDetails?>(null) }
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
                    taskToEdit = null
                    showAddEditDialog = true
                },
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Housekeeping Task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Housekeeping Review Tracker Quick Action Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, CardBorderGrey)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Housekeeping & Maintenance Task Board",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue
                    )
                    TextButton(onClick = onNavigateToReviewTracker) {
                        Text("Problem Resolution Tracker →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    }
                }
            }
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
                placeholder = { Text("Search task room, staff, type...") },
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
                val filters = listOf("All", "Pending", "In Progress", "Completed", "Urgent", "High", "Low")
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

            if (uiState.tasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No housekeeping tasks found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.tasks) { task ->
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
                                            imageVector = Icons.AutoMirrored.Filled.Assignment,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Task #${task.taskId} · Room ${task.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusPill(status = task.roomStatus)
                                        StatusPill(status = task.taskStatus)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${task.branchName} · Type: ${task.taskType} | Assigned: ${task.assignedStaffName}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Scheduled: ${task.scheduledDate} | Priority: ${task.priorityLevel} | Remarks: ${task.remarks}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (task.reviewComment != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFFEF2F2),
                                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                                    ) {
                                        Text(
                                            text = "Linked Flagged Review (${task.issueCategory}): \"${task.reviewComment}\"",
                                            fontSize = 11.sp,
                                            color = Color(0xFF991B1B),
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!task.taskStatus.equals("Completed", ignoreCase = true)) {
                                        Button(
                                            onClick = { viewModel.completeTask(task) },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Mark Complete", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Row {
                                        IconButton(
                                            onClick = {
                                                taskToEdit = task
                                                showAddEditDialog = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Task",
                                                tint = RoyalBlue
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                viewModel.requestDeleteTask(
                                                    task = task,
                                                    onBlocked = { msg -> blockedDeleteMsg = msg },
                                                    onConfirmNeeded = { taskToDelete = task }
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Task",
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
    }

    // Add / Edit Task Dialog
    if (showAddEditDialog) {
        AddEditTaskDialog(
            existingTask = taskToEdit,
            rooms = uiState.allRooms.ifEmpty { uiState.rooms },
            initialBranchFilter = uiState.selectedBranchFilter,
            onDismiss = { showAddEditDialog = false },
            onSave = { roomId, taskType, priority, staff, date, status, remarks ->
                viewModel.saveTask(
                    taskId = taskToEdit?.taskId ?: 0L,
                    roomId = roomId,
                    taskType = taskType,
                    priorityLevel = priority,
                    assignedStaffName = staff,
                    scheduledDate = date,
                    taskStatus = status,
                    remarks = remarks,
                    onSuccess = { showAddEditDialog = false }
                )
            }
        )
    }

    // Confirm Delete Dialog
    taskToDelete?.let { task ->
        ConfirmDeleteDialog(
            title = "Delete Task #${task.taskId}?",
            message = "Are you sure you want to delete Task #${task.taskId} for Room ${task.roomNumber}?",
            onConfirm = {
                viewModel.confirmDeleteTask(task)
                taskToDelete = null
            },
            onDismiss = { taskToDelete = null }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditTaskDialog(
    existingTask: TaskWithDetails?,
    rooms: List<RoomWithCategory>,
    initialBranchFilter: String = "All Branches",
    onDismiss: () -> Unit,
    onSave: (
        roomId: Long,
        taskType: String,
        priorityLevel: String,
        assignedStaffName: String,
        scheduledDate: String,
        taskStatus: String,
        remarks: String
    ) -> Unit
) {
    val branches = listOf("Sunny Hotel Subang", "Sunny Hotel Puchong Jaya", "Sunny Hotel KL Sentral")
    val defaultBranch = existingTask?.branchName
        ?: if (branches.contains(initialBranchFilter)) initialBranchFilter else branches.first()

    var selectedBranch by remember { mutableStateOf(defaultBranch) }

    val filteredRoomsForBranch = remember(selectedBranch, rooms) {
        rooms.filter { it.branchName.trim().equals(selectedBranch.trim(), ignoreCase = true) }
    }

    val initialRoomId = existingTask?.roomId
        ?: filteredRoomsForBranch.firstOrNull()?.roomId
        ?: rooms.firstOrNull()?.roomId
        ?: 0L

    var selectedRoomId by remember { mutableLongStateOf(initialRoomId) }
    var taskType by remember { mutableStateOf(existingTask?.taskType ?: "Cleaning") }
    var priorityLevel by remember { mutableStateOf(existingTask?.priorityLevel ?: "Medium") }
    var assignedStaffName by remember { mutableStateOf(existingTask?.assignedStaffName ?: "Ahmad") }
    var scheduledDate by remember { mutableStateOf(existingTask?.scheduledDate ?: LocalDate.now().toString()) }
    var taskStatus by remember { mutableStateOf(existingTask?.taskStatus ?: "Pending") }
    var remarks by remember { mutableStateOf(existingTask?.remarks ?: "") }

    var branchExpanded by remember { mutableStateOf(false) }
    var roomExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var staffError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingTask == null) "Create Housekeeping Task" else "Edit Task #${existingTask.taskId}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Select Branch Dropdown
                ExposedDropdownMenuBox(
                    expanded = branchExpanded,
                    onExpandedChange = { branchExpanded = !branchExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBranch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hotel Branch *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = branchExpanded,
                        onDismissRequest = { branchExpanded = false }
                    ) {
                        branches.forEach { branch ->
                            DropdownMenuItem(
                                text = { Text(branch) },
                                onClick = {
                                    selectedBranch = branch
                                    branchExpanded = false
                                    val newRooms = rooms.filter { it.branchName.trim().equals(branch.trim(), ignoreCase = true) }
                                    selectedRoomId = newRooms.firstOrNull()?.roomId ?: 0L
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Select Room Dropdown
                ExposedDropdownMenuBox(
                    expanded = roomExpanded,
                    onExpandedChange = { roomExpanded = !roomExpanded }
                ) {
                    val r = filteredRoomsForBranch.find { it.roomId == selectedRoomId }
                    val display = if (r != null) "Room ${r.roomNumber} (${r.categoryName})" else "Select Room"
                    OutlinedTextField(
                        value = display,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Room *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = roomExpanded,
                        onDismissRequest = { roomExpanded = false }
                    ) {
                        filteredRoomsForBranch.forEach { room ->
                            DropdownMenuItem(
                                text = { Text("Room ${room.roomNumber} (${room.categoryName})") },
                                onClick = {
                                    selectedRoomId = room.roomId
                                    roomExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Task Type Chips
                Text("Task Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val typeOptions = listOf("Cleaning", "Maintenance Repair", "Routine Cleaning", "Deep Clean", "Inspection")
                    items(typeOptions) { opt ->
                        val isSelected = taskType.equals(opt, ignoreCase = true) || (opt == "Maintenance Repair" && taskType.equals("Maintenance", ignoreCase = true))
                        FilterChip(
                            selected = isSelected,
                            onClick = { taskType = opt },
                            label = {
                                Text(
                                    text = opt,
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

                // Priority Level Chips
                Text("Priority Level:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val priorityOptions = listOf("Low", "Medium", "High", "Urgent")
                    items(priorityOptions) { opt ->
                        val isSelected = priorityLevel.equals(opt, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { priorityLevel = opt },
                            label = {
                                Text(
                                    text = opt,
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

                OutlinedTextField(
                    value = assignedStaffName,
                    onValueChange = {
                        assignedStaffName = it
                        staffError = if (it.isBlank()) "Assigned staff name is required." else null
                    },
                    label = { Text("Assigned Staff Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                InlineErrorText(message = staffError)

                Spacer(modifier = Modifier.height(10.dp))

                // Scheduled Date with DatePicker Overlay
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = scheduledDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Scheduled Date *") },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(imageVector = Icons.Default.DateRange, contentDescription = "Select Date")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Task Status Chips
                Text("Task Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusOptions = listOf("Pending", "In Progress", "Completed")
                    items(statusOptions) { opt ->
                        val isSelected = taskStatus.equals(opt, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { taskStatus = opt },
                            label = {
                                Text(
                                    text = opt,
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

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (assignedStaffName.isBlank()) {
                        staffError = "Assigned staff name is required."
                    } else {
                        onSave(
                            selectedRoomId,
                            taskType,
                            priorityLevel,
                            assignedStaffName,
                            scheduledDate,
                            taskStatus,
                            remarks
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        SunnyDatePickerDialog(
            initialDateStr = scheduledDate.ifBlank { LocalDate.now().toString() },
            onDateSelected = { selectedDate ->
                scheduledDate = selectedDate
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
