package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ArxtonCatalogConstants
import com.example.data.ProductEntity
import com.example.ui.theme.ArxtonThemeTokens

@Composable
fun ProductCard(
    product: ProductEntity,
    onOpenQuickView: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ArxtonThemeTokens.colors
    val hasSizes = product.shape in ArxtonCatalogConstants.SIZED_SHAPES
    var selectedSize by rememberSaveable(product.id) { mutableStateOf("S") }
    var sizeMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
    ) {
        GarmentVisualFrame(
            shape = product.shape,
            editionSize = product.editionSize,
            imageUri = product.imageUri,
            contentDescription = product.name,
            soldOut = product.soldOut,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { onOpenQuickView(product) })
                .testTag("product_image_${product.id}"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { onOpenQuickView(product) }),
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = product.category,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.mid,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = ArxtonCatalogConstants.formatInr(product.priceInr),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (hasSizes) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .border(BorderStroke(1.dp, tokens.line))
                        .clickable { sizeMenuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("size_selector_${product.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Size $selectedSize",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Choose size",
                        tint = tokens.mid,
                    )
                }

                DropdownMenu(
                    expanded = sizeMenuExpanded,
                    onDismissRequest = { sizeMenuExpanded = false },
                ) {
                    ArxtonCatalogConstants.SIZES.forEach { sz ->
                        DropdownMenuItem(
                            text = { Text(sz, style = MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                selectedSize = sz
                                sizeMenuExpanded = false
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { onAddToCart(product, if (hasSizes) selectedSize else "") },
            enabled = !product.soldOut,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(
                width = 1.dp,
                color = if (product.soldOut) tokens.line else MaterialTheme.colorScheme.onBackground,
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
                disabledContentColor = tokens.mid,
            ),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("add_to_cart_${product.id}"),
        ) {
            Text(
                text = if (product.soldOut) "SOLD OUT" else "ADD TO CART",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
