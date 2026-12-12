package com.example.multiaccount

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.multiaccount.model.AccountIconType
import com.example.multiaccount.model.AccountWorkspace
import com.example.multiaccount.viewmodel.MultiAccountViewModel

val DarkBg = Color(0xFF0E151B)
val CardBg = Color(0xFF17222B)
val TealAccent = Color(0xFF2DD4BF)
val RedClose = Color(0xFFEF4444)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = DarkBg,
                    surface = CardBg,
                    primary = TealAccent
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBg
                ) {
                    MultiAccountAppScreen()
                }
            }
        }
    }
}

@Composable
fun MultiAccountAppScreen(vm: MultiAccountViewModel = viewModel()) {
    val activeWorkspace = vm.getActiveWorkspace()
    val isExpanded by vm.isDropdownExpanded
    val editingAccount by vm.editingAccount
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // HEADER DROPDOWN SWITCHER
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBg)
                    .border(1.dp, TealAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { vm.toggleDropdown() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = activeWorkspace?.iconType?.icon ?: Icons.Filled.AccountCircle,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeWorkspace?.name ?: "Tidak ada sesi aktif",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (activeWorkspace?.isRunning == true) "Sesi Aktif • Isolasi DB Mandiri" else "Sesi Dihentikan",
                        color = TealAccent,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Buka Switcher",
                    tint = Color.White
                )
            }

            // DROPDOWN MENU LIST
            DropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { vm.toggleDropdown(false) },
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .background(Color(0xFF1C2934))
            ) {
                Text(
                    text = "PILIH & KELOLA AKUN",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                vm.workspaces.forEach { account ->
                    val isSelected = account.id == activeWorkspace?.id && account.isRunning
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) TealAccent.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { vm.switchAccount(account.id) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = account.iconType.icon,
                            contentDescription = null,
                            tint = if (account.isRunning) TealAccent else Color.Gray,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.name,
                                color = if (account.isRunning) Color.White else Color.Gray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                            val statusText = when {
                                isSelected -> "Aktif sekarang • ${account.unreadCount} Notifikasi"
                                account.isRunning -> "Latar Belakang • ${account.unreadCount} Notifikasi"
                                else -> "Sesi Ditutup (Hemat RAM)"
                            }
                            Text(
                                text = statusText,
                                color = if (account.isRunning) Color.LightGray else Color.Gray,
                                fontSize = 11.sp
                            )
                        }

                        // IKON PENSIL: Edit Nama & Ikon Akun
                        IconButton(
                            onClick = { vm.openEditDialog(account) },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(TealAccent.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Akun",
                                tint = TealAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // IKON SILANG [X]: Tutup Sesi (Hemat RAM)
                        if (account.isRunning) {
                            IconButton(
                                onClick = { vm.closeSession(account.id) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(RedClose.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Tutup Sesi",
                                    tint = RedClose,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 4.dp))

                // TOMBOL TAMBAH AKUN BARU
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.toggleDropdown(false)
                            showAddDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = TealAccent)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Tambah Akun Baru", color = TealAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // KONTEN WORKSPACE AKTIF
        if (activeWorkspace != null && activeWorkspace.isRunning) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(activeWorkspace.iconType.icon, contentDescription = null, tint = TealAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Workspace: ${activeWorkspace.name}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Database Terisolasi: ${activeWorkspace.dbFileName}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = activeWorkspace.notes,
                        onValueChange = { vm.updateWorkspaceNotes(activeWorkspace.id, it) },
                        label = { Text("Catatan Khusus Sesi Ini (Tersimpan Terpisah)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Semua sesi ditutup. Pilih akun dari dropdown di atas untuk mengaktifkan kembali.",
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // MONITOR STATUS MEMORI SESI
        Text(
            text = "STATUS WORKSPACE DI MEMORI",
            color = Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.workspaces) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.iconType.icon,
                        contentDescription = null,
                        tint = if (item.isRunning) TealAccent else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = Color.White, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (item.isRunning) "Running in memory" else "Stopped • RAM dibebaskan",
                            color = if (item.isRunning) TealAccent else Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                    if (item.isRunning) {
                        TextButton(onClick = { vm.closeSession(item.id) }) {
                            Text("Tutup Sesi", color = RedClose, fontSize = 12.sp)
                        }
                    } else {
                        TextButton(onClick = { vm.switchAccount(item.id) }) {
                            Text("Buka", color = TealAccent, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // DIALOG EDIT NAMA & IKON AKUN (DARI IKON PENSIL)
    editingAccount?.let { acc ->
        AccountFormDialog(
            title = "Edit Profil Akun",
            initialName = acc.name,
            initialIcon = acc.iconType,
            onDismiss = { vm.closeEditDialog() },
            onConfirm = { newName, newIcon ->
                vm.updateAccountProfile(acc.id, newName, newIcon)
            }
        )
    }

    // DIALOG TAMBAH AKUN BARU
    if (showAddDialog) {
        AccountFormDialog(
            title = "Tambah Workspace Akun",
            initialName = "",
            initialIcon = AccountIconType.PERSONAL,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, icon ->
                vm.addNewAccount(name, icon)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AccountFormDialog(
    title: String,
    initialName: String,
    initialIcon: AccountIconType,
    onDismiss: () -> Unit,
    onConfirm: (String, AccountIconType) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIcon) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Akun / Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text("Pilih Ikon Akun:", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AccountIconType.values().forEach { type ->
                        val active = type == selectedIcon
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (active) TealAccent.copy(alpha = 0.25f) else Color.DarkGray.copy(alpha = 0.4f))
                                .border(
                                    width = if (active) 1.5.dp else 0.dp,
                                    color = if (active) TealAccent else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedIcon = type },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = type.icon,
                                contentDescription = type.label,
                                tint = if (active) TealAccent else Color.White
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, selectedIcon) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
