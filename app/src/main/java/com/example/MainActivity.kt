package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ArxtonDatabase
import com.example.data.ArxtonRepository
import com.example.ui.AppTab
import com.example.ui.ArxtonViewModel
import com.example.ui.StorefrontUiState
import com.example.ui.screens.AtelierScreen
import com.example.ui.screens.LimitedScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.sheets.AccountSheet
import com.example.ui.sheets.CartSheet
import com.example.ui.sheets.ManageProductsScreen
import com.example.ui.sheets.QuickViewSheet
import com.example.ui.theme.ArxtonTheme
import com.example.ui.theme.ArxtonThemeTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ArxtonViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = ArxtonDatabase.getInstance(app)
                        ArxtonViewModel(ArxtonRepository(db))
                    }
                }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ArxtonTheme(darkTheme = uiState.profile.isDarkTheme) {
                ArxtonStorefrontApp(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }
}

@Composable
fun ArxtonStorefrontApp(
    uiState: StorefrontUiState,
    viewModel: ArxtonViewModel,
) {
    val tokens = ArxtonThemeTokens.colors

    if (uiState.activeTab != AppTab.SHOP && !uiState.isAdminOpen) {
        BackHandler {
            viewModel.selectTab(AppTab.SHOP)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                ArxtonHeaderBar(
                    cartCount = uiState.cartCount,
                    onBrandClick = { viewModel.selectTab(AppTab.SHOP) },
                    onAccountClick = { viewModel.setAccountOpen(true) },
                    onCartClick = { viewModel.setCartOpen(true) },
                )
            },
            bottomBar = {
                if (!useRail) {
                    ArxtonBottomBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, selected = selected) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = tokens.mid,
                                    unselectedTextColor = tokens.mid,
                                    indicatorColor = tokens.stone,
                                ),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(tokens.line),
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.activeTab) {
                        AppTab.SHOP -> ShopScreen(
                            uiState = uiState,
                            onSelectGender = viewModel::selectGender,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectSort = viewModel::updateSortOption,
                            onOpenQuickView = viewModel::openQuickView,
                            onAddToCart = { product, size ->
                                viewModel.addToCart(product, size, openCartAfter = true)
                            },
                            onViewLimited = viewModel::viewLimitedCollection,
                        )

                        AppTab.LIMITED -> LimitedScreen(
                            limitedProducts = uiState.limitedProducts,
                            onOpenQuickView = viewModel::openQuickView,
                            onAddToCart = { product, size ->
                                viewModel.addToCart(product, size, openCartAfter = true)
                            },
                        )

                        AppTab.ATELIER -> AtelierScreen(
                            newsletterFeedback = uiState.newsletterFeedback,
                            onSubscribeEmail = viewModel::subscribeToDropList,
                            onClearNewsletterFeedback = viewModel::clearNewsletterFeedback,
                            onOpenManageProducts = { viewModel.setAdminOpen(true) },
                        )
                    }
                }
            }
        }

        uiState.quickViewProduct?.let { product ->
            QuickViewSheet(
                product = product,
                onDismiss = viewModel::closeQuickView,
                onAddToCart = { p, size ->
                    viewModel.addToCart(p, size, openCartAfter = true)
                },
            )
        }

        if (uiState.isCartOpen) {
            CartSheet(
                cartItems = uiState.cartItems,
                cartTotalInr = uiState.cartTotalInr,
                freeShippingRemainingInr = uiState.freeShippingRemainingInr,
                whatsappNumber = uiState.profile.whatsappNumber,
                buildOrderMessage = viewModel::buildOrderMessage,
                onUpdateQuantity = viewModel::updateCartQuantity,
                onRemoveItem = viewModel::removeCartItem,
                onRecordOrderAndClear = viewModel::recordOrderAndClearCart,
                onDismiss = { viewModel.setCartOpen(false) },
            )
        }

        if (uiState.isAccountOpen) {
            AccountSheet(
                profile = uiState.profile,
                cartCount = uiState.cartCount,
                orders = uiState.orders,
                onToggleDarkTheme = viewModel::toggleDarkTheme,
                onSaveProfile = viewModel::updateCustomerProfile,
                onViewCart = {
                    viewModel.setAccountOpen(false)
                    viewModel.setCartOpen(true)
                },
                onOpenManageProducts = {
                    viewModel.setAccountOpen(false)
                    viewModel.setAdminOpen(true)
                },
                onDismiss = { viewModel.setAccountOpen(false) },
            )
        }

        if (uiState.isAdminOpen) {
            ManageProductsScreen(
                products = uiState.allProducts,
                onSaveProduct = viewModel::saveProduct,
                onDeleteProduct = viewModel::deleteProduct,
                onResetCatalog = viewModel::resetCatalogToDefaults,
                onClose = { viewModel.setAdminOpen(false) },
            )
        }
    }
}

@Composable
private fun ArxtonHeaderBar(
    cartCount: Int,
    onBrandClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCartClick: () -> Unit,
) {
    val tokens = ArxtonThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Announcement strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(id = R.string.announcement_banner).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Sticky Brand & Utility Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onBrandClick)
                    .testTag("brand_home_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arxton_monogram),
                    contentDescription = "Arxton home",
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(28.dp),
                )
                Text(
                    text = stringResource(id = R.string.brand_wordmark),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onAccountClick,
                    modifier = Modifier
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground))
                        .testTag("header_account_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = "Account and settings",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground))
                        .clickable(onClick = onCartClick)
                        .padding(horizontal = 14.dp)
                        .testTag("header_cart_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "CART ($cartCount)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
        HorizontalDivider(color = tokens.line)
    }
}

@Composable
private fun ArxtonBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    val tokens = ArxtonThemeTokens.colors
    Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
        HorizontalDivider(color = tokens.line)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.background,
            windowInsets = WindowInsets.navigationBars,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = activeTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = { TabIcon(tab = tab, selected = selected) },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = tokens.mid,
                        unselectedTextColor = tokens.mid,
                        indicatorColor = tokens.stone,
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.SHOP -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
        AppTab.LIMITED -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        AppTab.ATELIER -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
    }
    Icon(
        imageVector = icon,
        contentDescription = tab.label,
    )
}
