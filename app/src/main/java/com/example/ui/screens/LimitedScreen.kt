package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.ui.components.ProductCard
import com.example.ui.theme.ArxtonThemeTokens

@Composable
fun LimitedScreen(
    limitedProducts: List<ProductEntity>,
    onOpenQuickView: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ArxtonThemeTokens.colors

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "limited_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.wine)
                    .padding(horizontal = 24.dp, vertical = 36.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arxton_monogram),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(tokens.ltdInk.copy(alpha = 0.08f)),
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 32.dp),
                )

                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.limited_title).uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        color = tokens.gold,
                    )
                    Text(
                        text = stringResource(id = R.string.limited_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.ltdInk.copy(alpha = 0.85f),
                    )
                    Text(
                        text = "${limitedProducts.size} NUMBERED PIECES",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.gold,
                    )
                }
            }
        }

        if (limitedProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No Limited Edition pieces available right now.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.mid,
                    )
                }
            }
        } else {
            items(
                items = limitedProducts,
                key = { it.id },
            ) { product ->
                ProductCard(
                    product = product,
                    onOpenQuickView = onOpenQuickView,
                    onAddToCart = onAddToCart,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}
