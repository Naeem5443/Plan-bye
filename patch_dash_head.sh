sed -i '91,134c \
        item {\
            Row(\
                modifier = Modifier\
                    .fillMaxWidth()\
                    .padding(horizontal = 24.dp, vertical = 24.dp),\
                horizontalArrangement = Arrangement.SpaceBetween,\
                verticalAlignment = Alignment.CenterVertically\
            ) {\
                Column {\
                    Text(\
                        text = "CapitalFlow",\
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),\
                        color = AppDark\
                    )\
                    Text(\
                        text = "Investment Dashboard",\
                        style = MaterialTheme.typography.bodySmall,\
                        color = MaterialTheme.colorScheme.onSurfaceVariant\
                    )\
                }\
                Row(verticalAlignment = Alignment.CenterVertically) {\
                    IconButton(onClick = onLogoutClick) {\
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout", tint = AppPrimary)\
                    }\
                    Box(\
                        modifier = Modifier\
                            .size(40.dp)\
                            .clip(CircleShape)\
                            .background(AppContainer),\
                        contentAlignment = Alignment.Center\
                    ) {\
                        Text(\
                            text = "CF",\
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),\
                            color = AppDark\
                        )\
                    }\
                }\
            }\
        }' app/src/main/java/com/example/ui/screens/DashboardScreen.kt
