sed -i 's/onApproveTransaction: (Int, String) -> Unit = { _, _ -> }/onApproveTransaction: (Int, String) -> Unit = { _, _ -> },\n    onLogoutClick: () -> Unit = {}/' app/src/main/java/com/example/ui/screens/DashboardScreen.kt

sed -i '109a \
                }\n\
                IconButton(onClick = onLogoutClick) {\n\
                    Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout", tint = AppPrimary)\n\
                }' app/src/main/java/com/example/ui/screens/DashboardScreen.kt
