package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ArxtonCatalogConstants
import com.example.data.ProductEntity
import com.example.ui.theme.ArxtonThemeTokens
import java.io.File
import java.util.UUID

@Composable
fun ManageProductsScreen(
    products: List<ProductEntity>,
    onSaveProduct: (
        editingId: Long?,
        name: String,
        priceInr: Int,
        category: String,
        gender: String,
        shape: String,
        editionSize: Int?,
        imageUri: String?,
        description: String?,
        soldOut: Boolean,
    ) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onResetCatalog: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val tokens = ArxtonThemeTokens.colors

    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Shirts") }
    var gender by rememberSaveable { mutableStateOf("Men") }
    var shape by rememberSaveable { mutableStateOf("shirt") }
    var editionText by rememberSaveable { mutableStateOf("") }
    var imageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var description by rememberSaveable { mutableStateOf("") }
    var soldOut by rememberSaveable { mutableStateOf(false) }
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var armedDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val savedPath = runCatching {
                val dir = File(context.filesDir, "product_photos").apply { mkdirs() }
                val dest = File(dir, "${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                dest.toURI().toString()
            }.getOrNull()
            imageUri = savedPath ?: uri.toString()
            statusMessage = "Photo attached."
        }
    }

    fun clearForm() {
        editingId = null
        name = ""
        priceText = ""
        category = "Shirts"
        gender = "Men"
        shape = "shirt"
        editionText = ""
        imageUri = null
        description = ""
        soldOut = false
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editingId == null) "MANAGE PRODUCTS" else "EDIT PRODUCT",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_admin_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close product manager",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            HorizontalDivider(color = tokens.line)
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60); statusMessage = null },
                label = { Text("Name") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_name_input"),
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() }; statusMessage = null },
                    label = { Text("Price (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_price_input"),
                )
                OutlinedTextField(
                    value = editionText,
                    onValueChange = { editionText = it.filter { ch -> ch.isDigit() }; statusMessage = null },
                    label = { Text("Edition size (opt.)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminDropdownField(
                    label = "Category",
                    selected = category,
                    options = ArxtonCatalogConstants.ADMIN_CATEGORIES,
                    onSelect = { selected ->
                        category = selected
                        if (selected == "Dresses") {
                            gender = "Women"
                            shape = "dress"
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                AdminDropdownField(
                    label = "For",
                    selected = gender,
                    options = ArxtonCatalogConstants.ADMIN_GENDERS,
                    onSelect = { gender = it },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdminDropdownField(
                    label = "Shape",
                    selected = shape,
                    options = ArxtonCatalogConstants.SHAPES,
                    onSelect = { shape = it },
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, tokens.line),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = if (imageUri != null) "Photo set" else "Pick photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(240) },
                label = { Text("Description (optional)") },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, tokens.line))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Sold out",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Switch(
                    checked = soldOut,
                    onCheckedChange = { soldOut = it },
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val price = priceText.toIntOrNull()
                        if (trimmedName.isEmpty() || price == null || price <= 0) {
                            statusMessage = "Enter a product name and a valid price."
                            return@Button
                        }
                        onSaveProduct(
                            editingId,
                            trimmedName,
                            price,
                            category,
                            gender,
                            shape,
                            editionText.toIntOrNull()?.takeIf { it > 0 },
                            imageUri,
                            description,
                            soldOut,
                        )
                        clearForm()
                        statusMessage = "Saved. The shop is updated."
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_save_product_button"),
                ) {
                    Text(
                        text = if (editingId == null) "ADD PRODUCT" else "SAVE CHANGES",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = {
                        clearForm()
                        statusMessage = null
                    },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, tokens.line),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "CLEAR",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            item {
                Text(
                    text = statusMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("admin_status_message"),
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CATALOG (${products.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mid,
                )
                Text(
                    text = "Reset defaults",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable {
                            onResetCatalog()
                            clearForm()
                            statusMessage = "Default Arxton catalog restored."
                        }
                        .padding(vertical = 8.dp),
                )
            }
            HorizontalDivider(color = tokens.line)
        }

        items(products, key = { it.id }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = buildString {
                            append("${item.category} · ${ArxtonCatalogConstants.formatInr(item.priceInr)}")
                            if (item.editionSize != null) append(" · edition of ${item.editionSize}")
                            if (item.soldOut) append(" · Sold out")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.mid,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .clickable {
                                editingId = item.id
                                name = item.name
                                priceText = item.priceInr.toString()
                                category = item.category
                                gender = item.gender
                                shape = item.shape
                                editionText = item.editionSize?.toString().orEmpty()
                                imageUri = item.imageUri
                                description = item.description.orEmpty()
                                soldOut = item.soldOut
                                armedDeleteId = null
                                statusMessage = "Editing ${item.name}"
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    )

                    val isArmed = armedDeleteId == item.id
                    Text(
                        text = if (isArmed) "Confirm delete" else "Delete",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (isArmed) MaterialTheme.colorScheme.primary else tokens.mid,
                        modifier = Modifier
                            .clickable {
                                if (isArmed) {
                                    onDeleteProduct(item.id)
                                    if (editingId == item.id) clearForm()
                                    armedDeleteId = null
                                    statusMessage = "Product deleted."
                                } else {
                                    armedDeleteId = item.id
                                }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    )
                }
            }
            HorizontalDivider(color = tokens.line)
        }
    }
}

@Composable
private fun AdminDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ArxtonThemeTokens.colors
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .border(BorderStroke(1.dp, tokens.line))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mid,
                )
                Text(
                    text = selected,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Select $label",
                tint = tokens.mid,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
