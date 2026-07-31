sed -i '109a \
    fun approveWithdrawal(transactionId: Int) {\
        viewModelScope.launch {\
            _isLoading.value = true\
            val result = repository.approveWithdrawal(transactionId)\
            _isLoading.value = false\
\
            result.onSuccess { msg ->\
                _userMessage.emit(msg)\
            }.onFailure { err ->\
                _userMessage.emit(err.message ?: "Approval failed")\
            }\
        }\
    }\
' app/src/main/java/com/example/ui/viewmodel/InvestmentViewModel.kt
