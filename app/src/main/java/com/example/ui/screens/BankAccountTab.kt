package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BankAccountEntity
import com.example.data.CoinPayRepository
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviPlum
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.SurfaceWhite

@Composable
fun BankAccountCardContent(
    bankAccount: BankAccountEntity?,
    isProcessing: Boolean,
    onSaveBankAccount: (
        accountHolderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        phoneNumber: String,
        onSaved: () -> Unit
    ) -> Unit,
    onLinkedSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    var holderName by remember { mutableStateOf(bankAccount?.accountHolderName.orEmpty()) }
    var phoneNumber by remember { mutableStateOf(bankAccount?.phoneNumber.orEmpty()) }
    var bankName by remember { mutableStateOf(bankAccount?.bankName.orEmpty()) }
    var accountNumber by remember { mutableStateOf(bankAccount?.accountNumber.orEmpty()) }
    var ifscCode by remember { mutableStateOf(bankAccount?.ifscCode.orEmpty()) }
    var upiId by remember { mutableStateOf(bankAccount?.upiId.orEmpty()) }

    LaunchedEffect(bankAccount?.accountNumber, bankAccount?.ifscCode, bankAccount?.updatedAt) {
        if (bankAccount != null) {
            if (holderName.isBlank()) holderName = bankAccount.accountHolderName
            if (phoneNumber.isBlank()) phoneNumber = bankAccount.phoneNumber
            if (bankName.isBlank()) bankName = bankAccount.bankName
            if (accountNumber.isBlank()) accountNumber = bankAccount.accountNumber
            if (ifscCode.isBlank()) ifscCode = bankAccount.ifscCode
            if (upiId.isBlank()) upiId = bankAccount.upiId
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (bankAccount != null && bankAccount.accountNumber.isNotBlank()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NaviPlum),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("linked_bank_summary_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = "Linked bank",
                                    tint = NaviEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = bankAccount.bankName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bankAccount.accountHolderName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Surface(
                            color = NaviEmeraldSoft,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = NaviEmeraldDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Linked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NaviEmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Account Number",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                            Text(
                                text = bankAccount.maskedAccount,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "IFSC Code",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                            Text(
                                text = bankAccount.ifscCode,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (bankAccount.upiId.isNotBlank()) {
                        Text(
                            text = "UPI ID: ${bankAccount.upiId}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (bankAccount != null) "Update Bank Account" else "Add Bank Account",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Link your bank account once before submitting Shop Payments or Recharges to earn Coins from Admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Surface(
                    color = NaviEmeraldSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NaviEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = NaviEmeraldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Safe & Private: We never ask for ATM PIN, CVV, OTP, or netbanking password.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NaviEmeraldDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                OutlinedTextField(
                    value = holderName,
                    onValueChange = { if (it.length <= 60) holderName = it },
                    label = { Text("Account Holder Name") },
                    placeholder = { Text("e.g. Jignesh Chauhan") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NaviPurple
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_holder_input")
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { next ->
                        if (next.length <= 10 && next.all { it.isDigit() }) phoneNumber = next
                    },
                    label = { Text("Mobile Number (+91, optional)") },
                    placeholder = { Text("10-digit number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_phone_input")
                )

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { if (it.length <= 60) bankName = it },
                    label = { Text("Bank Name") },
                    placeholder = { Text("e.g. SBI, HDFC, BOB, ICICI") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = NaviPurple
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_name_input")
                )

                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { next ->
                        if (next.length <= 18 && next.all { it.isDigit() }) {
                            accountNumber = next
                        }
                    },
                    label = { Text("Bank Account Number") },
                    placeholder = { Text("9–18 digits") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_account_number_input")
                )

                OutlinedTextField(
                    value = ifscCode,
                    onValueChange = { next ->
                        val cleaned = next.uppercase().filter { it.isLetterOrDigit() }.take(11)
                        ifscCode = cleaned
                    },
                    label = { Text("IFSC Code") },
                    placeholder = { Text("e.g. SBIN0001234") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_ifsc_input")
                )

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { if (it.length <= 64) upiId = it.trim() },
                    label = { Text("UPI ID (optional)") },
                    placeholder = { Text("yourname@okicici") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = NaviEmeraldDark
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_upi_id_input")
                )

                Button(
                    onClick = {
                        val cleanHolder = holderName.trim()
                        val cleanBank = bankName.trim()
                        val cleanAcc = accountNumber.trim()
                        val cleanIfsc = ifscCode.trim().uppercase()
                        val cleanUpi = upiId.trim().lowercase()

                        when {
                            cleanHolder.length < 2 -> {
                                Toast.makeText(context, "Enter account holder name", Toast.LENGTH_SHORT).show()
                            }
                            cleanBank.length < 2 -> {
                                Toast.makeText(context, "Enter bank name", Toast.LENGTH_SHORT).show()
                            }
                            !cleanAcc.matches(Regex("^[0-9]{9,18}$")) -> {
                                Toast.makeText(context, "Account number must be 9–18 digits", Toast.LENGTH_SHORT).show()
                            }
                            !cleanIfsc.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$")) -> {
                                Toast.makeText(context, "Enter valid 11-char IFSC (e.g. SBIN0001234)", Toast.LENGTH_SHORT).show()
                            }
                            cleanUpi.isNotEmpty() && !CoinPayRepository.isValidUpiId(cleanUpi) -> {
                                Toast.makeText(context, "Enter valid UPI ID or leave blank", Toast.LENGTH_SHORT).show()
                            }
                            else -> {
                                onSaveBankAccount(cleanHolder, cleanBank, cleanAcc, cleanIfsc, cleanUpi, phoneNumber.trim(), onLinkedSuccess)
                            }
                        }
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaviEmerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_bank_account_btn")
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Saving...")
                    } else {
                        Text(
                            text = if (bankAccount != null) "Update Bank Account" else "Save Bank Account",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Surface(
            color = NaviPurpleSoft,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "How Coins work: 1) Link your Bank Account  •  2) Complete Shop Payment or Recharge  •  3) Admin verifies & adds Coins to your wallet!",
                style = MaterialTheme.typography.bodySmall,
                color = NaviPlum,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
