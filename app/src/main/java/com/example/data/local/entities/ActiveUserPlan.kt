package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_user_plans")
data class ActiveUserPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planId: Int,
    val planName: String,
    val pricePkr: Double,
    val weeklyReturnPkr: Double,
    val purchaseTimestamp: Long = System.currentTimeMillis(),
    val lastClaimTimestamp: Long = System.currentTimeMillis(),
    val weeksClaimed: Int = 0,
    val totalWeeks: Int = 6,
    val paymentMethod: String = "Wallet",
    val status: String = "ACTIVE" // ACTIVE, COMPLETED
) {
    val totalEarnedSoFar: Double get() = weeksClaimed * weeklyReturnPkr
    val remainingWeeks: Int get() = totalWeeks - weeksClaimed
    val isCompleted: Boolean get() = weeksClaimed >= totalWeeks
}
