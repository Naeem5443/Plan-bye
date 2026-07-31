package com.example.ui.screens

import android.widget.Toast
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PaymentMethodSelector
import com.example.ui.theme.EasyPaisaGreen
import com.example.ui.theme.AppContainer
import com.example.ui.theme.AppDark
import com.example.ui.theme.AppPrimary
import com.example.ui.theme.JazzCashRed

@Composable
fun DepositScreen(
    onSubmitDeposit: (method: String, amount: Double, number: String, title: String, tid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMethod by remember { mutableStateOf("JazzCash") }
    var amountText by remember { mutableStateOf("300") }
    var senderNumber by remember { mutableStateOf("") }
    var senderTitle by remember { mutableStateOf("") }
    var transactionId by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val officialAccount = if (selectedMethod == "JazzCash") "0309-1122334" else "0301-8877665"
    val officialTitle = "Weekly Invest Official"
    val brandColor = if (selectedMethod == "JazzCash") JazzCashRed else EasyPaisaGreen

    val presetAmounts = listOf("300", "600", "1200", "2500", "5000", "8000", "12000")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("deposit_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Deposit Funds",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Transfer investment money using JazzCash or EasyPaisa mobile account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Method Selector
        item {
            PaymentMethodSelector(
                selectedMethod = selectedMethod,
                onMethodSelected = { selectedMethod = it }
            )
        }

        // Official Transfer Details Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("official_account_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == "JazzCash") Color(0xFFFFD500) else EasyPaisaGreen
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (selectedMethod == "JazzCash") "JazzCash & Raast" else "EasyPaisa & Raast",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selectedMethod == "JazzCash") Color.Black else Color.White
                    )
                    Text(
                        text = "NAEEM Shop",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selectedMethod == "JazzCash") Color.Black else Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.size(180.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(id = com.example.R.drawable.jazzcash_qr_1785346485730),
                            contentDescription = "QR Code",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "TILL ID",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold, 
                            color = if (selectedMethod == "JazzCash") Color(0xFFC4161C) else Color.White
                        )
                    )
                    
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "9 8 3 9 8 2 3 9 3",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp),
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    
                    Text(
                        text = if (selectedMethod == "JazzCash") "Dial *786*10# and enter TILL ID to pay via JazzCash." else "Scan QR code or use TILL ID to pay via EasyPaisa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedMethod == "JazzCash") Color.Black else Color.White,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "QR PAYMENTS ACCEPTED HERE",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selectedMethod == "JazzCash") Color.Black else Color.White
                    )
                }
            }
        }

        // Amount Input & Presets
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_form_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Deposit Details Form",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Select or Enter Deposit Amount (Min PKR 300)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(presetAmounts) { preset ->
                            val isSelected = amountText == preset
                            SuggestionChip(
                                onClick = { amountText = preset },
                                label = { Text("PKR $preset", fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                modifier = Modifier.testTag("preset_$preset")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount (PKR)") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = AppPrimary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_deposit_amount"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppPrimary,
                            focusedLabelColor = AppPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it },
                        label = { Text("Sender Mobile Number") },
                        placeholder = { Text("e.g. 03001234567") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.PhoneAndroid, contentDescription = null, tint = AppPrimary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_sender_number")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = senderTitle,
                        onValueChange = { senderTitle = it },
                        label = { Text("Name") },
                        placeholder = { Text("Name on $selectedMethod Account") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_sender_title")
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
                    val isFormValid = parsedAmount >= 300 && senderNumber.isNotBlank() && senderTitle.isNotBlank()

                    Button(
                        onClick = {
                            onSubmitDeposit(
                                selectedMethod,
                                parsedAmount,
                                senderNumber,
                                senderTitle.ifBlank { "Investor Account" },
                                "N/A"
                            )
                        },
                        enabled = isFormValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_submit_deposit"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Submit PKR ${parsedAmount.toInt()} Deposit",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
