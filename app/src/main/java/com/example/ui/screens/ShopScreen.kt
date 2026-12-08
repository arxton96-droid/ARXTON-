package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArxtonCatalogConstants
import com.example.data.ProductEntity
import com.example.ui.SortOption
import com.example.ui.StorefrontUiState
import com.example.ui.components.ProductCard
import com.example.ui.theme.ArxtonThemeTokens
import kotlinx.coroutines.launch

@Composable
fun ShopScreen(
    uiState: StorefrontUiState,
    onSelectGender: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onOpenQuickView: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity, String) -> Unit,
    onViewLimited: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ArxtonThemeTokens.colors
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    var heroVisible by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        heroVisible = true
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        state = gridState,
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 1. Editorial Hero Showcase
        item(span = { GridItemSpan(maxLineSpan) }, key = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.heroBg)
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                AnimatedVisibility(
                    visible = heroVisible,
                    enter = fadeIn(tween(700)) + slideInHorizontally(tween(700)) { -it / 6 },
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arxton_hero_logo),
                        contentDescription = stringResource(id = R.string.brand_wordmark),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .widthIn(max = 420.dp)
                            .heightIn(max = 260.dp),
                    )
                }

                Text(
                    text = stringResource(id = R.string.hero_tagline),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                    color = tokens.mid,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 340.dp),
                )

                Button(
                    onClick = {
                        scope.launch {
                            gridState.animateScrollToItem(1)
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 15.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hero_shop_cta"),
                ) {
                    Text(
                        text = stringResource(id = R.string.hero_cta).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            HorizontalDivider(color = tokens.line)
        }

        // 2. Collection Header, Gender Tabs, Category Filters, Search & Sort
        item(span = { GridItemSpan(maxLineSpan) }, key = "controls") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp),
            ) {
                // Gender Tabs (ALL / MEN / WOMEN)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    ArxtonCatalogConstants.GENDERS.forEach { gender ->
                        val active = uiState.selectedGender == gender
                        Column(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onSelectGender(gender) }
                                .padding(top = 12.dp)
                                .testTag("gender_tab_${gender.lowercase()}"),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = gender.uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (active) MaterialTheme.colorScheme.primary else tokens.mid,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 36.dp)
                                    .height(2.dp)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
                                    ),
                            )
                        }
                    }
                }
                HorizontalDivider(color = tokens.line)

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(id = R.string.collection_title).uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArxtonCatalogConstants.CATEGORIES.forEach { category ->
                        val selected = uiState.selectedCategory == category
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else tokens.line,
                                    )
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Search & Sort row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = "Search products",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.mid,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = tokens.mid,
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = tokens.mid,
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedBorderColor = tokens.line,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_products_input"),
                    )

                    Box {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .border(BorderStroke(1.dp, tokens.line))
                                .clickable { sortMenuOpen = true }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = when (uiState.sortOption) {
                                    SortOption.FEATURED -> "Featured"
                                    SortOption.PRICE_ASC -> "Price ↑"
                                    SortOption.PRICE_DESC -> "Price ↓"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Sort products",
                                tint = tokens.mid,
                            )
                        }

                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false },
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label, style = MaterialTheme.typography.bodyMedium) },
                                    onClick = {
                                        onSelectSort(option)
                                        sortMenuOpen = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Product Grid or Empty State
        if (uiState.filteredProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No pieces in this selection yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.mid,
                    )
                }
            }
        } else {
            items(
                items = uiState.filteredProducts,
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

        // 4. Limited Edition Feature Band
        item(span = { GridItemSpan(maxLineSpan) }, key = "limited_band") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(tokens.wine)
                    .padding(horizontal = 24.dp, vertical = 36.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arxton_monogram),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(tokens.ltdInk.copy(alpha = 0.08f)),
                    modifier = Modifier
                        .size(210.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 36.dp),
                )

                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.limited_title).uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        color = tokens.gold,
                    )
                    Text(
                        text = stringResource(id = R.string.limited_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.ltdInk.copy(alpha = 0.8f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onViewLimited,
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.ltdInk,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("view_limited_band_button"),
                    ) {
                        Text(
                            text = "VIEW LIMITED PIECES",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
