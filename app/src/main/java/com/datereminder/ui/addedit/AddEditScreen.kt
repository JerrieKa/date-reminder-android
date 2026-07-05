package com.datereminder.ui.addedit

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.datereminder.ui.theme.AppTheme
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    dateId: String?,
    onBack: () -> Unit,
    viewModel: AddEditViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val colors = AppTheme.colors
    val context = LocalContext.current

    LaunchedEffect(dateId) {
        if (!dateId.isNullOrBlank()) viewModel.loadDate(dateId)
    }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = if (state.isEdit) "Edit Date" else "Add Date",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { viewModel.setTitle(it) },
                        label = { Text("Title *") },
                        placeholder = { Text("e.g. Mom's birthday") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.inputBorder
                        )
                    )

                    Spacer(Modifier.height(16.dp))

                    val dateDisplay = if (state.date.isNotBlank()) state.date else "Select date"
                    OutlinedTextField(
                        value = dateDisplay,
                        onValueChange = {},
                        label = { Text("Date *") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = colors.inputBorder,
                            disabledTextColor = colors.text,
                            disabledLabelColor = colors.textSecondary
                        ),
                        trailingIcon = {
                            TextButton(onClick = {
                                val cal = Calendar.getInstance()
                                if (state.date.isNotBlank()) {
                                    val p = state.date.split("-")
                                    if (p.size == 3) {
                                        cal.set(Calendar.YEAR, p[0].toIntOrNull() ?: cal.get(Calendar.YEAR))
                                        cal.set(Calendar.MONTH, (p[1].toIntOrNull() ?: 1) - 1)
                                        cal.set(Calendar.DAY_OF_MONTH, p[2].toIntOrNull() ?: 1)
                                    }
                                }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        viewModel.setDate(
                                            "${year}-${(month + 1).toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                                        )
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Text("\uD83D\uDCC5", color = colors.primary)
                            }
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = state.types[state.typeIndex].name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.inputBorder
                            )
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            state.types.forEachIndexed { i, type ->
                                DropdownMenuItem(
                                    text = { Text(type.name) },
                                    onClick = { viewModel.setTypeIndex(i); expanded = false }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { viewModel.setNotes(it) },
                        label = { Text("Notes") },
                        placeholder = { Text("Add notes...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.inputBorder
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            state.error?.let {
                Text(it, color = colors.dangerText, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            Button(
                onClick = { viewModel.save() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !state.isLoading,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBtn)
            ) {
                if (state.isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.height(20.dp))
                else Text(if (state.isEdit) "Update" else "Add", fontSize = 16.sp)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel", fontSize = 16.sp)
            }
        }
    }
}
