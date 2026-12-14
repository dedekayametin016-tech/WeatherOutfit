package com.example.weatheroutfit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

@Composable
fun ProfileMenu(
    userName: String,
    onChangeName: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(userName) }

    Box(modifier = modifier) {
        Text(
            text = "Merhaba $userName 👋 ▾",
            fontSize = 22.sp,
            modifier = Modifier.clickable { menuOpen = true }
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text("Adımı değiştir") },
                onClick = {
                    menuOpen = false
                    newName = userName
                    showNameDialog = true
                }
            )
            DropdownMenuItem(
                text = { Text("Çıkış yap") },
                onClick = {
                    menuOpen = false
                    showLogoutDialog = true
                }
            )
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Adını değiştir") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Adın") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onChangeName(newName.trim())
                            showNameDialog = false
                        }
                    }
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Vazgeç") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Çıkış yapılsın mı?") },
            text = { Text("Adın ve kıyafet listen silinecek. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) { Text("Çıkış yap") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}