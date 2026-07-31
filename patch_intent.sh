sed -i '80,91c \
    private fun handleIntent(intent: Intent?) {\
        if (intent?.action == android.content.Intent.ACTION_VIEW) {\
            val uri = intent.data\
            val path = uri?.path ?: ""\
            val host = uri?.host ?: ""\
            val scheme = uri?.scheme ?: ""\
            val tidStr = uri?.getQueryParameter("tid")\
            val tid = tidStr?.toIntOrNull()\
            \
            if (tid != null) {\
                if ((scheme == "investmentapp" && host == "approve") ||\
                    (scheme == "https" && host == "app.weeklyinvest.com" && path.startsWith("/approve") && !path.startsWith("/approve_withdrawal"))) {\
                    viewModel.approveDeposit(tid)\
                } else if ((scheme == "investmentapp" && host == "approve_withdrawal") ||\
                    (scheme == "https" && host == "app.weeklyinvest.com" && path.startsWith("/approve_withdrawal"))) {\
                    viewModel.approveWithdrawal(tid)\
                }\
            }\
        }\
    }\
' app/src/main/java/com/example/MainActivity.kt
