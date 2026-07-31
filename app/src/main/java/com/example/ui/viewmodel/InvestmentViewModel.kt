package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.database.AppDatabase
import com.example.data.local.entities.ActiveUserPlan
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.WalletEntity
import com.example.data.repository.InvestmentRepository
import com.example.model.PlanTier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvestmentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = InvestmentRepository(db.investmentDao())

    val wallet: StateFlow<WalletEntity?> = repository.walletFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userPlans: StateFlow<List<ActiveUserPlan>> = repository.userPlansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePlans: StateFlow<List<ActiveUserPlan>> = repository.activePlansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val planTiers = PlanTier.DEFAULT_PLANS

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.loginUser(email, pass)
            _isLoading.value = false
            result.onSuccess { name ->
                _userName.value = name
                _isLoggedIn.value = true
                _userMessage.emit("Welcome, $name!")
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.registerUser(name, email, pass)
            _isLoading.value = false
            result.onSuccess { n ->
                _userName.value = n
                _isLoggedIn.value = true
                _userMessage.emit("Registration successful!")
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _userName.value = ""
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureWalletInitialized()
        }
        viewModelScope.launch {
            while(true) {
                val msg = repository.autoProcessPendingReturns()
                if (msg != null) {
                    _userMessage.emit(msg)
                }
                kotlinx.coroutines.delay(5000)
            }
        }
    }

    fun purchasePlan(plan: PlanTier) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.purchasePlanWithWallet(plan)
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Failed to purchase plan")
            }
        }
    }

    fun submitDeposit(
        method: String,
        amount: Double,
        senderNumber: String,
        senderTitle: String,
        tid: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.submitDeposit(method, amount, senderNumber, senderTitle, tid)
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Deposit failed")
            }
        }
    }

    fun approveDeposit(transactionId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.approveDeposit(transactionId)
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Approval failed")
            }
        }
    }

    fun approveWithdrawal(transactionId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.approveWithdrawal(transactionId)
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Approval failed")
            }
        }
    }

    fun submitWithdrawal(
        method: String,
        amount: Double,
        accountNumber: String,
        accountTitle: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.submitWithdrawal(method, amount, accountNumber, accountTitle)
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Withdrawal failed")
            }
        }
    }

    fun fastForwardWeekForTesting() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.fastForwardOneWeekForDemo()
            _isLoading.value = false

            result.onSuccess { msg ->
                _userMessage.emit(msg)
            }.onFailure { err ->
                _userMessage.emit(err.message ?: "Demo fast forward failed")
            }
        }
    }
}
