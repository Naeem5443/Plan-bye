package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "INVESTMENT", "WEEKLY_RETURN"
    val amountPkr: Double,
    val paymentMethod: String, // "JazzCash", "EasyPaisa", "Wallet"
    val accountNumber: String = "",
    val accountTitle: String = "",
    val transactionRefId: String = "",
    val status: String = "APPROVED", // "PENDING", "APPROVED", "COMPLETED", "REJECTED"
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
