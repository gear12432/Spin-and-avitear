package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.firebase.FsUpiConfig
import java.util.Locale

/**
 * Admin Add UPI Screen:
 * Allows Admin to add/remove quick Deposit Amount buttons (single-line Amount input + Save button)
 * that appear live in the User App Deposit screen, and manage UPI Mobile Number, UPI ID, and Payee Name.
 * Saves live to Cloud Firestore [upi_config/singleton].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAddUpiScreen(
    upiConfig: FsUpiConfig,
    isAdminSignedIn: Boolean,
    isCloudLive: Boolean,
    onSignInClick: () -> Unit,
    onSaveUpiConfig: (upiId: String, mobileNumber: String, qrImageData: String, payeeName: String) -> Unit,
    onSaveQuickAmounts: (List<Long>) -> Unit = {},
    onShowError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var upiId by remember { mutableStateOf(upiConfig.upiId) }
    var mobileNumber by remember { mutableStateOf(upiConfig.mobileNumber) }
    var payeeName by remember { mutableStateOf(upiConfig.payeeName.ifBlank { "Spin 567" }) }
    var quickAmountInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    // Keep input boxes synced in real time when Cloud Firestore updates
    LaunchedEffect(upiConfig.upiId, upiConfig.mobileNumber, upiConfig.payeeName) {
        if (upiConfig.upiId.isNotBlank() || upiConfig.mobileNumber.isNotBlank()) {
            upiId = upiConfig.upiId
            mobileNumber = upiConfig.mobileNumber
            payeeName = upiConfig.payeeName.ifBlank { "Spin 567" }
        }
    }

    val savedAmounts = remember(upiConfig.quickAmounts) {
        upiConfig.quickAmounts.filter { it > 0L }.distinct().sorted()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Single-line Quick Deposit Amount Input + Save Button Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Deposit Amount Buttons",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = quickAmountInput,
                        onValueChange = {
                            quickAmountInput = it.filter { ch -> ch.isDigit() }.take(7)
                            amountError = null
                        },
                        label = { Text("Amount (₹)") },
                        placeholder = { Text("e.g. 500") },
                        leadingIcon = {
                            Icon(Icons.Rounded.CurrencyRupee, contentDescription = null, tint = AdminColors.Emerald)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = adminTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_quick_amount_input"),
                    )

                    Button(
                        onClick = {
                            if (!isAdminSignedIn) {
                                onShowError("Please sign in as Admin first.")
                                onSignInClick()
                                return@Button
                            }
                            val amt = quickAmountInput.toLongOrNull() ?: 0L
                            if (amt <= 0L) {
                                amountError = "Enter valid amount (> 0)."
                            } else if (amt in savedAmounts) {
                                amountError = "₹$amt already saved."
                            } else {
                                amountError = null
                                val updated = (savedAmounts + amt).distinct().sorted()
                                onSaveQuickAmounts(updated)
                                quickAmountInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("admin_quick_amount_save_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save", fontWeight = FontWeight.Black)
                    }
                }

                amountError?.let { err ->
                    Text(
                        text = err,
                        color = AdminColors.Danger,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                if (savedAmounts.isNotEmpty()) {
                    Text(
                        text = "Live Saved Amounts (tap × to remove)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AdminColors.TextSecondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_saved_amounts_list"),
                    ) {
                        savedAmounts.forEach { amt ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AdminColors.EmeraldSoft,
                                border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clickable {
                                            val updated = savedAmounts.filterNot { it == amt }
                                            onSaveQuickAmounts(updated)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "₹${String.format(Locale.US, "%,d", amt)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                        color = AdminColors.TextPrimary,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove ₹$amt",
                                        tint = AdminColors.Danger,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mobile Number, UPI ID & Update Button Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AdminColors.Surface,
            border = BorderStroke(1.dp, AdminColors.Border),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "UPI Account Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AdminColors.TextPrimary,
                )

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = {
                        mobileNumber = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(15)
                        validationError = null
                    },
                    label = { Text("Mobile Number (UPI Registered)") },
                    placeholder = { Text("e.g. 9876543210") },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = AdminColors.Emerald) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_upi_mobile_input"),
                )

                OutlinedTextField(
                    value = upiId,
                    onValueChange = {
                        upiId = it.trim().take(120)
                        validationError = null
                    },
                    label = { Text("UPI ID") },
                    placeholder = { Text("e.g. merchant@ybl") },
                    leadingIcon = { Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = AdminColors.Blue) },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_upi_id_input"),
                )

                OutlinedTextField(
                    value = payeeName,
                    onValueChange = { payeeName = it.take(80) },
                    label = { Text("Payee / Business Name") },
                    placeholder = { Text("Spin 567") },
                    singleLine = true,
                    colors = adminTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_upi_payee_input"),
                )

                validationError?.let { err ->
                    Text(err, color = AdminColors.Danger, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                // Live saved summary reflecting real-time Firestore state
                if (upiConfig.upiId.isNotBlank() || upiConfig.mobileNumber.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_upi_live_summary"),
                        shape = RoundedCornerShape(12.dp),
                        color = AdminColors.EmeraldSoft,
                        border = BorderStroke(1.dp, AdminColors.EmeraldBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "Live Saved UPI (Real-Time)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = AdminColors.Emerald,
                            )
                            Text(
                                text = "Mobile: ${upiConfig.mobileNumber.ifBlank { "Not set" }}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                            Text(
                                text = "UPI ID: ${upiConfig.upiId.ifBlank { "Not set" }}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminColors.TextPrimary,
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        when {
                            upiId.isBlank() || !upiId.contains("@") ->
                                validationError = "Please enter a valid UPI ID (example: name@ybl)."
                            mobileNumber.filter { it.isDigit() }.length < 10 ->
                                validationError = "Please enter a valid 10-digit mobile number."
                            else -> {
                                validationError = null
                                onSaveUpiConfig(
                                    upiId.trim(),
                                    mobileNumber.trim(),
                                    upiConfig.qrImageData,
                                    payeeName.trim().ifBlank { "Spin 567" },
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Emerald, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("admin_upi_update_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Update UPI Details", fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
