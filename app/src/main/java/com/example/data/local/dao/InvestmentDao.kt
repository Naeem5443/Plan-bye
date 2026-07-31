package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.ActiveUserPlan
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): com.example.data.local.entities.UserEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: com.example.data.local.entities.UserEntity)

    // Wallet operations
    @Query("SELECT * FROM wallet WHERE id = 1")
    fun getWalletFlow(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet WHERE id = 1")
    suspend fun getWalletDirect(): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWallet(wallet: WalletEntity)

    // User active plans operations
    @Query("SELECT * FROM active_user_plans ORDER BY purchaseTimestamp DESC")
    fun getAllUserPlansFlow(): Flow<List<ActiveUserPlan>>

    @Query("SELECT * FROM active_user_plans WHERE status = 'ACTIVE' ORDER BY purchaseTimestamp DESC")
    fun getActiveUserPlansFlow(): Flow<List<ActiveUserPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserPlan(plan: ActiveUserPlan): Long

    @Update
    suspend fun updateUserPlan(plan: ActiveUserPlan)

    // Transaction operations
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?

    @Query("UPDATE transactions SET status = :status WHERE id = :transactionId")
    suspend fun updateTransactionStatus(transactionId: Int, status: String)
}
