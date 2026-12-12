package com.example.multiaccount.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.UUID

enum class AccountIconType(val label: String, val icon: ImageVector) {
    WORK("Kerja", Icons.Filled.BusinessCenter),
    PERSONAL("Pribadi", Icons.Filled.Person),
    SHOP("Toko Bisnis", Icons.Filled.ShoppingCart),
    VIP("VIP / Utama", Icons.Filled.Star),
    DEFAULT("Umum", Icons.Filled.AccountCircle)
}

data class AccountWorkspace(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconType: AccountIconType,
    val unreadCount: Int = 0,
    val isRunning: Boolean = true,
    val notes: String = "",
    val dbFileName: String = "room_${name.lowercase().replace(" ", "_")}.db"
)
