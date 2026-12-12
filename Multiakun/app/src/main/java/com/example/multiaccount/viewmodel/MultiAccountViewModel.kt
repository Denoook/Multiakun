package com.example.multiaccount.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.multiaccount.model.AccountIconType
import com.example.multiaccount.model.AccountWorkspace

class MultiAccountViewModel : ViewModel() {

    val workspaces = mutableStateListOf(
        AccountWorkspace(
            id = "acc_1",
            name = "Kerja (Andi Saputra)",
            iconType = AccountIconType.WORK,
            unreadCount = 3,
            isRunning = true,
            notes = "Catatan proyek kantor & jadwal meeting hari ini."
        ),
        AccountWorkspace(
            id = "acc_2",
            name = "Pribadi (Andi S.)",
            iconType = AccountIconType.PERSONAL,
            unreadCount = 1,
            isRunning = true,
            notes = "Daftar belanja pribadi & pengingat tagihan."
        ),
        AccountWorkspace(
            id = "acc_3",
            name = "Toko Bisnis",
            iconType = AccountIconType.SHOP,
            unreadCount = 5,
            isRunning = true,
            notes = "Rekap pesanan masuk & stok barang gudang."
        )
    )

    var activeAccountId = mutableStateOf("acc_1")
        private set

    var isDropdownExpanded = mutableStateOf(false)
        private set

    var editingAccount = mutableStateOf<AccountWorkspace?>(null)
        private set

    fun getActiveWorkspace(): AccountWorkspace? {
        return workspaces.find { it.id == activeAccountId.value }
    }

    fun toggleDropdown(expanded: Boolean? = null) {
        isDropdownExpanded.value = expanded ?: !isDropdownExpanded.value
    }

    fun switchAccount(accountId: String) {
        val index = workspaces.indexOfFirst { it.id == accountId }
        if (index != -1) {
            // Hidupkan kembali sesi jika sebelumnya sempat ditutup
            workspaces[index] = workspaces[index].copy(isRunning = true)
            activeAccountId.value = accountId
        }
        isDropdownExpanded.value = false
    }

    fun addNewAccount(name: String, iconType: AccountIconType) {
        val newAcc = AccountWorkspace(
            name = name.ifBlank { "Akun Baru ${workspaces.size + 1}" },
            iconType = iconType,
            unreadCount = 0,
            isRunning = true,
            notes = "Workspace baru terisolasi untuk $name"
        )
        workspaces.add(newAcc)
        activeAccountId.value = newAcc.id
        isDropdownExpanded.value = false
    }

    fun openEditDialog(account: AccountWorkspace) {
        editingAccount.value = account
    }

    fun closeEditDialog() {
        editingAccount.value = null
    }

    fun updateAccountProfile(accountId: String, newName: String, newIcon: AccountIconType) {
        val index = workspaces.indexOfFirst { it.id == accountId }
        if (index != -1 && newName.isNotBlank()) {
            workspaces[index] = workspaces[index].copy(
                name = newName,
                iconType = newIcon
            )
        }
        editingAccount.value = null
    }

    fun closeSession(accountId: String) {
        val index = workspaces.indexOfFirst { it.id == accountId }
        if (index != -1) {
            // Hentikan sesi background (bebaskan memori), tapi simpan data lokalnya
            workspaces[index] = workspaces[index].copy(isRunning = false)

            // Jika akun yang ditutup sedang aktif, pindah otomatis ke sesi lain yang masih jalan
            if (activeAccountId.value == accountId) {
                val nextRunning = workspaces.firstOrNull { it.isRunning && it.id != accountId }
                if (nextRunning != null) {
                    activeAccountId.value = nextRunning.id
                }
            }
        }
    }

    fun updateWorkspaceNotes(accountId: String, newNotes: String) {
        val index = workspaces.indexOfFirst { it.id == accountId }
        if (index != -1) {
            workspaces[index] = workspaces[index].copy(notes = newNotes)
        }
    }
}
