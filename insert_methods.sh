sed -i '179a \
    suspend fun submitWithdrawal(\
        method: String,\
        amount: Double,\
        accountNumber: String,\
        accountTitle: String\
    ): Result<String> {\
        val wallet = dao.getWalletDirect() ?: return Result.failure(Exception("Wallet not found"))\
\
        if (amount < 200) {\
            return Result.failure(Exception("Minimum withdrawal limit is PKR 200."))\
        }\
        if (wallet.balancePkr < amount) {\
            return Result.failure(Exception("Insufficient wallet balance for withdrawal."))\
        }\
\
        val updatedWallet = wallet.copy(\
            balancePkr = wallet.balancePkr - amount\
        )\
        dao.insertOrUpdateWallet(updatedWallet)\
\
        val transactionId = dao.insertTransaction(\
            TransactionEntity(\
                type = "WITHDRAWAL",\
                amountPkr = amount,\
                paymentMethod = method,\
                accountNumber = accountNumber,\
                accountTitle = accountTitle,\
                transactionRefId = "WD_${System.currentTimeMillis().toString().takeLast(8)}",\
                status = "PENDING",\
                note = "Pending admin approval"\
            )\
        )\
\
        CoroutineScope(Dispatchers.IO).launch {\
            try {\
                val client = OkHttpClient()\
                val json = JSONObject().apply {\
                    put("_subject", "New Withdrawal Request from $accountTitle")\
                    put("_captcha", "false")\
                    put("Payment Method", method)\
                    put("Amount", "PKR $amount")\
                    put("Account Number", accountNumber)\
                    put("Account Name", accountTitle)\
                    put("Approve Link", "https://app.weeklyinvest.com/approve_withdrawal?tid=$transactionId")\
                    put("Action Required", "Please click the link above on your phone to approve the withdrawal.")\
                }\
                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())\
                val request = Request.Builder()\
                    .url("https://formsubmit.co/ajax/chn09082@gmail.com")\
                    .addHeader("Origin", "https://android.app")\
                    .addHeader("Referer", "https://android.app")\
                    .post(body)\
                    .build()\
                client.newCall(request).execute().close()\
            } catch (e: Exception) {\
                e.printStackTrace()\
            }\
        }\
\
        return Result.success("Withdrawal request of PKR ${amount.toInt()} sent for approval!")\
    }\
\
    suspend fun approveWithdrawal(transactionId: Int): Result<String> {\
        val tx = dao.getTransactionById(transactionId)\
            ?: return Result.failure(Exception("Transaction not found."))\
\
        if (tx.type != "WITHDRAWAL") return Result.failure(Exception("Not a withdrawal transaction."))\
        if (tx.status == "APPROVED") return Result.failure(Exception("Already approved."))\
\
        dao.updateTransaction(tx.copy(status = "APPROVED", note = "Withdrawal to ${tx.paymentMethod} processed"))\
\
        val wallet = dao.getWalletDirect()\
        if (wallet != null) {\
            dao.insertOrUpdateWallet(wallet.copy(totalWithdrawnPkr = wallet.totalWithdrawnPkr + tx.amountPkr))\
        }\
\
        return Result.success("Withdrawal approved successfully!")\
    }\
' app/src/main/java/com/example/data/repository/InvestmentRepository.kt
