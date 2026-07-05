package com.datereminder.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.datereminder.data.local.DateEntity
import com.datereminder.ui.components.AvatarCircle
import com.datereminder.ui.components.CountdownCard
import com.datereminder.ui.components.DateCard
import com.datereminder.ui.theme.AppTheme

@Composable
fun HomeScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAi: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()
    val colors = AppTheme.colors
    var showLogoutDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<DateEntity?>(null) }

    LaunchedEffect(Unit) { viewModel.init() }
    LaunchedEffect(state.isLoggedOut) { if (state.isLoggedOut) onLogout() }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; viewModel.logout() }) {
                    Text("Logout", color = colors.dangerText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete") },
            text = { Text("Delete \"${target.title}\"?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteDate(target.id); deleteTarget = null }) {
                    Text("Delete", color = colors.dangerText)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarCircle(initial = state.userInitial, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(state.username, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colors.text)
                    }
                    Row {
                        IconButton(onClick = onNavigateToAi) {
                            Icon(Icons.Default.AutoAwesome, "AI Assistant", tint = colors.primary)
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.Settings, "Settings", tint = colors.textSecondary)
                        }
                        IconButton(onClick = { showLogoutDialog = true }) {
                            Icon(Icons.Default.Logout, "Logout", tint = colors.textSecondary)
                        }
                    }
                }
            }

            item {
                CountdownCard(nextTitle = state.nextTitle, nextText = state.nextText)
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search dates...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = colors.textSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.border,
                        cursorColor = colors.primary
                    )
                )
            }

            if (state.filteredDates.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (state.searchQuery.isNotBlank()) "No matching dates"
                            else "No dates yet. Tap + to add one",
                            color = colors.textSecondary, fontSize = 15.sp
                        )
                    }
                }
            } else {
                items(state.filteredDates, key = { it.id }) { date ->
                    DateCard(
                        date = date,
                        onTap = { onNavigateToEdit(date.id) },
                        onEdit = { onNavigateToEdit(date.id) },
                        onDelete = { deleteTarget = date }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = onNavigateToAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = colors.primaryBtn,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, "Add", tint = Color.White)
        }
    }
}
