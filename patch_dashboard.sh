sed -i 's/onApproveDeposit: (Int) -> Unit = {}/onApproveTransaction: (Int, String) -> Unit = { _, _ -> }/' app/src/main/java/com/example/ui/screens/DashboardScreen.kt
sed -i 's/onApprove = { onApproveDeposit(tx.id) }/onApprove = { onApproveTransaction(tx.id, tx.type) }/' app/src/main/java/com/example/ui/screens/DashboardScreen.kt
