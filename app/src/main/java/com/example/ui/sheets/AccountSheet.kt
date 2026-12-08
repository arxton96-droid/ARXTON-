package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ArxtonCatalogConstants
import com.example.data.OrderEntity
import com.example.data.StoreProfileEntity
import com.example.ui.theme.ArxtonThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSheet(
    profile: StoreProfileEntity,
    cartCount: Int,
    orders: List<OrderEntity>,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onViewCart: () -> Unit,
    onOpenManageProducts: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = ArxtonThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable(profile.customerName) { mutableStateOf(profile.customerName) }
    var email by rememberSaveable(profile.customerEmail) { mutableStateOf(profile.customerEmail) }
    var whatsapp by rememberSaveable(profile.whatsappNumber) { mutableStateOf(profile.whatsappNumber) }
    var savedMsg by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.small,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ACCOUNT & STORE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_account_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close account",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            HorizontalDivider(color = tokens.line)

            // Cart Summary Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, tokens.line))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = name.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (cartCount == 0) {
                        "Your cart is empty. Anything you add is saved on this device."
                    } else {
                        "Saved cart: $cartCount ${if (cartCount == 1) "piece" else "pieces"}."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.mid,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onViewCart,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("account_view_cart_button"),
                ) {
                    Text("VIEW CART", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Dark Mode Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, tokens.line))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dark editorial mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Switch between white gallery and charcoal dark",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.mid,
                    )
                }
                Switch(
                    checked = profile.isDarkTheme,
                    onCheckedChange = onToggleDarkTheme,
                    modifier = Modifier.testTag("dark_theme_switch"),
                )
            }

            // Local Customer & Shop WhatsApp Settings
            Text(
                text = "PROFILE & ORDER SETTINGS",
                style = MaterialTheme.typography.labelMedium,
                color = tokens.mid,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; savedMsg = null },
                label = { Text("Your name") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; savedMsg = null },
                label = { Text("Email address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it; savedMsg = null },
                label = { Text("Shop WhatsApp number (optional, with country code)") },
                placeholder = { Text("e.g. 9198XXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = {
                    onSaveProfile(name, email, whatsapp)
                    savedMsg = "Preferences saved."
                },
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_profile_button"),
            ) {
                Text(
                    text = "SAVE PREFERENCES",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (!savedMsg.isNullOrBlank()) {
                Text(
                    text = savedMsg!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Recent Orders
            if (orders.isNotEmpty()) {
                HorizontalDivider(color = tokens.line)
                Text(
                    text = "RECENT ORDERS",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mid,
                )
                orders.take(3).forEach { order ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, tokens.line))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Order #${order.id} · ${order.itemCount} items",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = ArxtonCatalogConstants.formatInr(order.totalInr),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        Text(
                            text = order.summaryText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.mid,
                        )
                    }
                }
            }

            HorizontalDivider(color = tokens.line)

            Button(
                onClick = onOpenManageProducts,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("account_open_admin_button"),
            ) {
                Text(
                    text = "OPEN PRODUCT MANAGER",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
