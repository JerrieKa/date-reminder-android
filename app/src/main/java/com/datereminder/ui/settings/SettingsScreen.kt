package com.datereminder.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datereminder.ui.components.ThemeItem
import com.datereminder.ui.components.ThemePickerGrid
import com.datereminder.ui.theme.AppTheme
import com.datereminder.ui.theme.AppThemeDef

@Composable
fun SettingsScreen(
    onThemeChanged: () -> Unit,
    viewModel: SettingsViewModel
) {
    val state by viewModel.state.collectAsState()
    val colors = AppTheme.colors

    LaunchedEffect(Unit) { viewModel.init() }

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
                "Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text("Theme", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.textSecondary)
            Spacer(Modifier.height(12.dp))

            ThemePickerGrid(
                themes = state.themeList.map {
                    ThemeItem(def = it, isActive = it.key == state.currentTheme)
                },
                onSelect = { def ->
                    viewModel.selectTheme(def.key)
                    onThemeChanged()
                }
            )

            Spacer(Modifier.height(24.dp))

            Text("Server URL", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.textSecondary)
            Spacer(Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = state.serverUrl,
                        onValueChange = { viewModel.setServerUrl(it) },
                        placeholder = { Text("http://127.0.0.1:3000") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.inputBorder
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.testConnection() },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBtn)
                        ) {
                            Text("Test", fontSize = 13.sp)
                        }
                        Button(
                            onClick = { viewModel.saveServerUrl() },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBtn)
                        ) {
                            Text("Save", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetServerUrl() },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reset", fontSize = 13.sp)
                        }
                    }
                    if (state.serverStatus.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(state.serverStatus, fontSize = 12.sp, color = colors.textSecondary)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("AI API Key", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.textSecondary)
            Spacer(Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = state.aiApiKey,
                        onValueChange = { viewModel.setAiApiKey(it) },
                        placeholder = { Text("sk-...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.inputBorder
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.saveAiApiKey() },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBtn)
                    ) {
                        Text("Save AI Key", fontSize = 13.sp)
                    }
                    if (state.aiApiKeyStatus.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(state.aiApiKeyStatus, fontSize = 12.sp, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
