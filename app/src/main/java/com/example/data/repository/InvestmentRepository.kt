package com.example.data.repository

import com.example.data.local.dao.InvestmentDao
import com.example.data.local.entities.ActiveUserPlan
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.WalletEntity
import com.example.model.PlanTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class InvestmentRepository(private val dao: InvestmentDao) {

    suspend fun registerUser(name: String, email: String, pass: String): Result<String> {
        val existing = dao.getUserByEmail(email)
        if (existing != null) return Result.failure(Exception("User with this email already exists"))
        dao.insertUser(com.example.data.local.entities.UserEntity(email, pass, name))
        return Result.success(name)
    }

    suspend fun loginUser(email: String, pass: String): Result<String> {
        val user = dao.getUserByEmail(email)
            ?: return Result.failure(Exception("Invalid email or password"))
        if (user.passwordHash != pass) return Result.failure(Exception("Invalid email or password"))
        return Result.success(user.name)
    }

    val walletFlow: Flow<WalletEntity?> = dao.getWalletFlow()
    val userPlansFlow: Flow<List<ActiveUserPlan>> = dao.getAllUserPlansFlow()
    val activePlansFlow: Flow<List<ActiveUserPlan>> = dao.getActiveUserPlansFlow()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.getAllTransactionsFlow()

    suspend fun ensureWalletInitialized() {
        val currentWallet = dao.getWalletDirect()
        if (currentWallet == null) {
            val initialWallet = WalletEntity(
                id = 1,
                balancePkr = 0.0,
                totalInvestedPkr = 0.0,
                totalEarnedPkr = 0.0,
                totalWithdrawnPkr = 0.0
            )
            dao.insertOrUpdateWallet(initialWallet)
        }
    }

    suspend fun purchasePlanWithWallet(plan: PlanTier): Result<String> {
        val wallet = dao.getWalletDirect() ?: return Result.failure(Exception("Wallet not found"))
        
        if (wallet.balancePkr < plan.pricePkr) {
            return Result.failure(Exception("Insufficient balance! Please deposit funds via JazzCash or EasyPaisa."))
        }

        val updatedWallet = wallet.copy(
            balancePkr = wallet.balancePkr - plan.pricePkr,
            totalInvestedPkr = wallet.totalInvestedPkr + plan.pricePkr
        )
        dao.insertOrUpdateWallet(updatedWallet)

        val newPlan = ActiveUserPlan(
            planId = plan.id,
            planName = plan.name,
            pricePkr = plan.pricePkr,
            weeklyReturnPkr = plan.weeklyReturnPkr,
            purchaseTimestamp = System.currentTimeMillis(),
            lastClaimTimestamp = System.currentTimeMillis(),
            weeksClaimed = 0,
            totalWeeks = plan.totalWeeks,
            paymentMethod = "Wallet Balance",
            status = "ACTIVE"
        )
        dao.insertUserPlan(newPlan)

        dao.insertTransaction(
            TransactionEntity(
                type = "INVESTMENT",
                amountPkr = plan.pricePkr,
                paymentMethod = "Wallet Balance",
                accountNumber = wallet.userPhone,
                accountTitle = wallet.userName,
                transactionRefId = "INV_${System.currentTimeMillis().toString().takeLast(8)}",
                status = "APPROVED",
                note = "Purchased ${plan.name} (Earns ${plan.weeklyReturnPkr} PKR/wk)"
            )
        )

        return Result.success("Successfully purchased ${plan.name}! Weekly earnings started.")
    }

    suspend fun submitDeposit(
        method: String,
        amount: Double,
        senderNumber: String,
        senderTitle: String,
        tid: String
    ): Result<String> {
        val wallet = dao.getWalletDirect() ?: return Result.failure(Exception("Wallet not found"))

        if (amount < 300) {
            return Result.failure(Exception("Minimum deposit amount is PKR 300."))
        }

        // Keep as pending, do not update wallet balance yet
        val transactionId = dao.insertTransaction(
            TransactionEntity(
                type = "DEPOSIT",
                amountPkr = amount,
                paymentMethod = method,
                accountNumber = senderNumber,
                accountTitle = senderTitle,
                transactionRefId = tid,
                status = "PENDING",
                note = "Pending admin approval"
            )
        )

        // Send email in background using FormSubmit.co
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = OkHttpClient()
                val json = JSONObject().apply {
                    put("_subject", "New Deposit Request from $senderTitle")
                    put("_captcha", "false")
                    put("Payment Method", method)
                    put("Amount", "PKR $amount")
                    put("Sender Number", senderNumber)
                    put("Sender Name", senderTitle)
                    put("Transaction ID", tid)
                    put("Approve Link", "https://app.weeklyinvest.com/approve?tid=$transactionId")
                    put("Action Required", "Please click the link above on your phone to approve the deposit.")
                }
                
                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url("https://formsubmit.co/ajax/chn09082@gmail.com")
                    .addHeader("Origin", "https://android.app")
                    .addHeader("Referer", "https://android.app")
                    .post(body)
                    .build()
                
                client.newCall(request).execute().use { response ->
                    val responseStr = response.body?.string()
                    println("FormSubmit response code: ${response.code}, body: $responseStr")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return Result.success("Deposit request submitted successfully. Waiting for admin approval.")
    }

    suspend fun approveDeposit(transactionId: Int): Result<String> {
        val transaction = dao.getTransactionById(transactionId) ?: return Result.failure(Exception("Transaction not found"))
        if (transaction.status == "APPROVED") return Result.failure(Exception("Already approved"))
        
        val wallet = dao.getWalletDirect() ?: return Result.failure(Exception("Wallet not found"))
        
        val updatedWallet = wallet.copy(
            balancePkr = wallet.balancePkr + transaction.amountPkr
        )
        dao.insertOrUpdateWallet(updatedWallet)
        
        dao.updateTransaction(
            transaction.copy(
                status = "APPROVED",
                note = "${transaction.paymentMethod} Deposit Approved"
            )
        )
        return Result.success("Deposit approved and wallet updated.")
    }

    suspend fun submitWithdrawal(
        method: String,
        amount: Double,
        accountNumber: String,
        accountTitle: String
    ): Result<String> {
        val wallet = dao.getWalletDirect() ?: return Result.failure(Exception("Wallet not found"))

        if (amount < 200) {
            return Result.failure(Exception("Minimum withdrawal limit is PKR 200."))
        }
        if (wallet.balancePkr < amount) {
            return Result.failure(Exception("Insufficient wallet balance for withdrawal."))
        }

        val updatedWallet = wallet.copy(
            balancePkr = wallet.balancePkr - amount
        )
        dao.insertOrUpdateWallet(updatedWallet)

        val transactionId = dao.insertTransaction(
            TransactionEntity(
                type = "WITHDRAWAL",
                amountPkr = amount,
                paymentMethod = method,
                accountNumber = accountNumber,
                accountTitle = accountTitle,
                transactionRefId = "WD_${System.currentTimeMillis().toString().takeLast(8)}",
                status = "PENDING",
                note = "Pending admin approval"
            )
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = OkHttpClient()
                val json = JSONObject().apply {
                    put("_subject", "New Withdrawal Request from $accountTitle")
                    put("_captcha", "false")
                    put("Payment Method", method)
                    put("Amount", "PKR $amount")
                    put("Account Number", accountNumber)
                    put("Account Name", accountTitle)
                    put("Approve Link", "https://app.weeklyinvest.com/approve_withdrawal?tid=$transactionId")
                    put("Action Required", "Please click the link above on your phone to approve the withdrawal.")
                }
                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url("https://formsubmit.co/ajax/chn09082@gmail.com")
                    .addHeader("Origin", "https://android.app")
                    .addHeader("Referer", "https://android.app")
                    .post(body)
                    .build()
                client.newCall(request).execute().close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return Result.success("Withdrawal request of PKR ${amount.toInt()} sent for approval!")
    }

    suspend fun approveWithdrawal(transactionId: Int): Result<String> {
        val tx = dao.getTransactionById(transactionId)
            ?: return Result.failure(Exception("Transaction not found."))

        if (tx.type != "WITHDRAWAL") return Result.failure(Exception("Not a withdrawal transaction."))
        if (tx.status == "APPROVED") return Result.failure(Exception("Already approved."))

        dao.updateTransaction(tx.copy(status = "APPROVED", note = "Withdrawal to ${tx.paymentMethod} processed"))

        val wallet = dao.getWalletDirect()
        if (wallet != null) {
            dao.insertOrUpdateWallet(wallet.copy(totalWithdrawnPkr = wallet.totalWithdrawnPkr + tx.amountPkr))
        }

        return Result.success("Withdrawal approved successfully!")
    }


    suspend fun autoProcessPendingReturns(): String? {
        val activePlans = dao.getActiveUserPlansFlow().firstOrNull() ?: emptyList()
        val now = System.currentTimeMillis()
        val oneWeekMs = 7 * 24 * 60 * 60 * 1000L
        
        var totalClaimed = 0.0
        var plansUpdated = 0
        
        activePlans.forEach { plan ->
            if (!plan.isCompleted) {
                val timePassed = now - plan.lastClaimTimestamp
                val weeksPassed = (timePassed / oneWeekMs).toInt()
                
                if (weeksPassed > 0) {
                    val remainingWeeks = plan.totalWeeks - plan.weeksClaimed
                    val weeksToClaim = minOf(weeksPassed, remainingWeeks)
                    
                    if (weeksToClaim > 0) {
                        val returnAmount = plan.weeklyReturnPkr * weeksToClaim
                        val newWeeksClaimed = plan.weeksClaimed + weeksToClaim
                        val isNowCompleted = newWeeksClaimed >= plan.totalWeeks
                        
                        val updatedPlan = plan.copy(
                            weeksClaimed = newWeeksClaimed,
                            lastClaimTimestamp = plan.lastClaimTimestamp + (weeksToClaim * oneWeekMs),
                            status = if (isNowCompleted) "COMPLETED" else "ACTIVE"
                        )
                        dao.updateUserPlan(updatedPlan)
                        
                        val wallet = dao.getWalletDirect()
                        if (wallet != null) {
                            val updatedWallet = wallet.copy(
                                balancePkr = wallet.balancePkr + returnAmount,
                                totalEarnedPkr = wallet.totalEarnedPkr + returnAmount
                            )
                            dao.insertOrUpdateWallet(updatedWallet)
                        }
                        
                        for (i in 1..weeksToClaim) {
                            dao.insertTransaction(
                                TransactionEntity(
                                    type = "WEEKLY_RETURN",
                                    amountPkr = plan.weeklyReturnPkr,
                                    paymentMethod = "Plan ROI (Auto)",
                                    accountNumber = "System",
                                    accountTitle = plan.planName,
                                    transactionRefId = "ROI_${System.currentTimeMillis().toString().takeLast(8)}",
                                    status = "APPROVED",
                                    note = "Auto Weekly Return (Week ${plan.weeksClaimed + i} of ${plan.totalWeeks}) for ${plan.planName}"
                                )
                            )
                        }
                        
                        totalClaimed += returnAmount
                        plansUpdated++
                    }
                }
            }
        }
        
        if (plansUpdated > 0) {
            return "Automatically collected PKR ${totalClaimed.toInt()} weekly profits across $plansUpdated active plan(s)."
        }
        return null
    }

    suspend fun fastForwardOneWeekForDemo(): Result<String> {
        val activePlans = dao.getActiveUserPlansFlow().firstOrNull() ?: emptyList()
        if (activePlans.isEmpty()) {
            return Result.failure(Exception("No active investment plans found. Buy a plan first!"))
        }

        val oneWeekMs = 7 * 24 * 60 * 60 * 1000L
        activePlans.forEach { plan ->
            if (!plan.isCompleted) {
                dao.updateUserPlan(plan.copy(
                    lastClaimTimestamp = plan.lastClaimTimestamp - oneWeekMs
                ))
            }
        }
        
        val msg = autoProcessPendingReturns()
        if (msg != null) {
            return Result.success("Fast forwarded 1 week! $msg")
        } else {
            return Result.failure(Exception("Could not fast forward."))
        }
    }
}
