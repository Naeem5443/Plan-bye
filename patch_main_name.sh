sed -i 's/val transactions by viewModel.transactions.collectAsStateWithLifecycle()/val transactions by viewModel.transactions.collectAsStateWithLifecycle()\n    val userName by viewModel.userName.collectAsStateWithLifecycle()/' app/src/main/java/com/example/MainActivity.kt

sed -i 's/onLogoutClick = { viewModel.logout() }/onLogoutClick = { viewModel.logout() },\n                    userName = userName/' app/src/main/java/com/example/MainActivity.kt
