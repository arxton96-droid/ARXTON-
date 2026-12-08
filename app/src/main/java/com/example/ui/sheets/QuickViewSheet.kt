package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArxtonCatalogConstants
import com.example.data.ProductEntity
import com.example.ui.components.GarmentVisualFrame
import com.example.ui.theme.ArxtonThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickViewSheet(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onAddToCart: (ProductEntity, String) -> Unit,
) {
    val tokens = ArxtonThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasSizes = product.shape in ArxtonCatalogConstants.SIZED_SHAPES
    var selectedSize by rememberSaveable(product.id) { mutableStateOf("M") }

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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = product.gender.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.mid,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_quick_view_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close product details",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            GarmentVisualFrame(
                shape = product.shape,
                editionSize = product.editionSize,
                imageUri = product.imageUri,
                contentDescription = product.name,
                soldOut = product.soldOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = product.name.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.category,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.mid,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = ArxtonCatalogConstants.formatInr(product.priceInr),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = product.description?.takeIf { it.isNotBlank() }
                    ?: ArxtonCatalogConstants.defaultDescriptionFor(product.shape),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = tokens.line)
            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PromiseBullet("Free shipping over ₹5,000")
                PromiseBullet("Free returns within 14 days")
                PromiseBullet("Free repairs for life")
            }

            if (hasSizes) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "SELECT SIZE",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mid,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArxtonCatalogConstants.SIZES.forEach { size ->
                        val isSelected = selectedSize == size
                        val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background
                        val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
                        val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else tokens.line
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .background(bg)
                                .border(BorderStroke(1.dp, borderColor))
                                .clickable { selectedSize = size }
                                .testTag("quick_view_size_$size"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = size,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onAddToCart(product, if (hasSizes) selectedSize else "") },
                enabled = !product.soldOut,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quick_view_add_to_cart"),
            ) {
                Text(
                    text = if (product.soldOut) "SOLD OUT" else "ADD TO CART",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PromiseBullet(text: String) {
    val tokens = ArxtonThemeTokens.colors
    Text(
        text = "·  $text",
        style = MaterialTheme.typography.bodyMedium,
        color = tokens.mid,
    )
}
