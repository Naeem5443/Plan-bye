package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PlanTier
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DepositScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PlanDetailDialog
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.AppDark
import com.example.ui.theme.AppPrimary
import com.example.ui.theme.AppSuccess
import com.example.ui.theme.WeeklyInvestTheme
import com.example.ui.viewmodel.InvestmentViewModel
import kotlinx.coroutines.flow.collectLatest

import android.content.Intent

class MainActivity : ComponentActivity() {

    private val viewModel: InvestmentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)

        setContent {
            WeeklyInvestTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == android.content.Intent.ACTION_VIEW) {
            val uri = intent.data
            val path = uri?.path ?: ""
            val host = uri?.host ?: ""
            val scheme = uri?.scheme ?: ""
            val tidStr = uri?.getQueryParameter("tid")
            val tid = tidStr?.toIntOrNull()
            
            if (tid != null) {
                if ((scheme == "investmentapp" && host == "approve") ||
                    (scheme == "https" && host == "app.weeklyinvest.com" && path.startsWith("/approve") && !path.startsWith("/approve_withdrawal"))) {
                    viewModel.approveDeposit(tid)
                } else if ((scheme == "investmentapp" && host == "approve_withdrawal") ||
                    (scheme == "https" && host == "app.weeklyinvest.com" && path.startsWith("/approve_withdrawal"))) {
                    viewModel.approveWithdrawal(tid)
                }
            }
        }
    }

}

@Composable
fun MainAppScreen(viewModel: InvestmentViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    if (!isLoggedIn) {
        com.example.ui.screens.LoginScreen(
            onLogin = { email, pass -> viewModel.login(email, pass) },
            onRegister = { name, email, pass -> viewModel.register(name, email, pass) },
            isLoading = isLoading
        )
        return
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPlanForDialog by remember { mutableStateOf<PlanTier?>(null) }

    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val userPlans by viewModel.userPlans.collectAsStateWithLifecycle()
    val activePlans by viewModel.activePlans.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    val isNetworkAvailable by com.example.util.NetworkConnectivityObserver(context).observe().collectAsStateWithLifecycle(initialValue = true)

    val snackbarHostState = remember { SnackbarHostState() }
    
    if (!isNetworkAvailable) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    text = "No Internet Connection",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(4.dp))
                Text(
                    text = "Please check your network settings and try again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LaunchedEffect(Unit) {
        viewModel.userMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AppPrimary,
                tonalElevation = 8.dp
            ) {
                val navItems = listOf(
                    NavItem("Home", Icons.Default.Home, "nav_home"),
                    NavItem("Plans", Icons.Default.TrendingUp, "nav_plans"),
                    NavItem("Deposit", Icons.Default.AddCircle, "nav_deposit"),
                    NavItem("Withdraw", Icons.Default.ArrowUpward, "nav_withdraw"),
                    NavItem("History", Icons.Default.History, "nav_history")
                )

                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AppPrimary,
                            selectedTextColor = AppPrimary,
                            indicatorColor = AppPrimary.copy(alpha = 0.15f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    wallet = wallet,
                    activePlans = activePlans,
                    recentTransactions = transactions,
                    planTiers = viewModel.planTiers,
                    onDepositClick = { selectedTab = 2 },
                    onWithdrawClick = { selectedTab = 3 },
                    onViewAllPlansClick = { selectedTab = 1 },
                    onSelectPlan = { plan -> selectedPlanForDialog = plan },
                    onFastForwardWeek = { viewModel.fastForwardWeekForTesting() },
                    onViewHistoryClick = { selectedTab = 4 },
                    onApproveTransaction = { txId, type -> if (type == "WITHDRAWAL") viewModel.approveWithdrawal(txId) else viewModel.approveDeposit(txId) },
                    onLogoutClick = { viewModel.logout() },
                    userName = userName
                )

                1 -> PlansScreen(
                    planTiers = viewModel.planTiers,
                    onSelectPlan = { plan -> selectedPlanForDialog = plan }
                )

                2 -> DepositScreen(
                    onSubmitDeposit = { method, amount, number, title, tid ->
                        viewModel.submitDeposit(method, amount, number, title, tid)
                        selectedTab = 0
                    }
                )

                3 -> WithdrawScreen(
                    wallet = wallet,
                    onSubmitWithdrawal = { method, amount, number, title ->
                        viewModel.submitWithdrawal(method, amount, number, title)
                        selectedTab = 0
                    }
                )

                4 -> HistoryScreen(
                    userPlans = userPlans,
                    transactions = transactions,
                    onApproveTransaction = { txId, type -> if (type == "WITHDRAWAL") viewModel.approveWithdrawal(txId) else viewModel.approveDeposit(txId) },
                )
            }

            // Plan Purchase Confirmation Dialog
            selectedPlanForDialog?.let { plan ->
                PlanDetailDialog(
                    plan = plan,
                    walletBalancePkr = wallet?.balancePkr ?: 0.0,
                    onConfirmWalletPurchase = {
                        viewModel.purchasePlan(plan)
                        selectedPlanForDialog = null
                    },
                    onNavigateDeposit = {
                        selectedPlanForDialog = null
                        selectedTab = 2 // Navigate to Deposit
                    },
                    onDismiss = { selectedPlanForDialog = null }
                )
            }
        }
    }
}

data class NavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
