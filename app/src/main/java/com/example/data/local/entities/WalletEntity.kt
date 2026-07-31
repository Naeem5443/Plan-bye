package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 1,
    val balancePkr: Double = 0.0,
    val totalInvestedPkr: Double = 0.0,
    val totalEarnedPkr: Double = 0.0,
    val totalWithdrawnPkr: Double = 0.0,
    val userName: String = "Investor",
    val userPhone: String = "03001234567"
)
