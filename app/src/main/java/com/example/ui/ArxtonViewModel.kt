package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArxtonCatalogConstants
import com.example.data.ArxtonRepository
import com.example.data.CartItemEntity
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.data.StoreProfileEntity
import com.example.data.SubscriberEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    SHOP("Shop"),
    LIMITED("Limited"),
    ATELIER("Atelier"),
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_ASC("Price: low to high"),
    PRICE_DESC("Price: high to low"),
}

data class StorefrontUiState(
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val limitedProducts: List<ProductEntity> = emptyList(),
    val selectedGender: String = "All",
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
    val cartItems: List<CartItemEntity> = emptyList(),
    val cartCount: Int = 0,
    val cartTotalInr: Int = 0,
    val freeShippingRemainingInr: Int = ArxtonCatalogConstants.FREE_SHIPPING_THRESHOLD_INR,
    val profile: StoreProfileEntity = StoreProfileEntity(),
    val subscribers: List<SubscriberEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val activeTab: AppTab = AppTab.SHOP,
    val quickViewProduct: ProductEntity? = null,
    val isCartOpen: Boolean = false,
    val isAccountOpen: Boolean = false,
    val isAdminOpen: Boolean = false,
    val newsletterFeedback: String? = null,
)

private data class FilterState(
    val gender: String = "All",
    val category: String = "All",
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
)

private data class NavigationModalState(
    val activeTab: AppTab = AppTab.SHOP,
    val quickViewProduct: ProductEntity? = null,
    val isCartOpen: Boolean = false,
    val isAccountOpen: Boolean = false,
    val isAdminOpen: Boolean = false,
    val newsletterFeedback: String? = null,
)

class ArxtonViewModel(
    private val repository: ArxtonRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private val modalState = MutableStateFlow(NavigationModalState())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private val coreDataFlow = combine(
        repository.products,
        repository.cartItems,
        repository.profile,
        repository.subscribers,
        repository.orders,
    ) { products, cart, profile, subscribers, orders ->
        DataBundle(products, cart, profile, subscribers, orders)
    }

    val uiState: StateFlow<StorefrontUiState> = combine(
        coreDataFlow,
        filterState,
        modalState,
    ) { data, filter, modal ->
        val sq = filter.searchQuery.trim().lowercase()
        val filtered = data.products.filter { p ->
            val genderOk = filter.gender == "All" || p.gender == "Both" || p.gender == filter.gender
            val catOk = filter.category == "All" ||
                p.category == filter.category ||
                (filter.category == "Limited Edition" && p.editionSize != null)
            val searchOk = sq.isEmpty() || p.name.lowercase().contains(sq) || p.category.lowercase().contains(sq)
            genderOk && catOk && searchOk
        }.let { list ->
            when (filter.sortOption) {
                SortOption.FEATURED -> list
                SortOption.PRICE_ASC -> list.sortedBy { it.priceInr }
                SortOption.PRICE_DESC -> list.sortedByDescending { it.priceInr }
            }
        }

        val limited = data.products.filter { it.editionSize != null || it.category == "Limited Edition" }
        val cartCount = data.cart.sumOf { it.quantity }
        val cartTotal = data.cart.sumOf { it.priceInr * it.quantity }
        val remaining = (ArxtonCatalogConstants.FREE_SHIPPING_THRESHOLD_INR - cartTotal).coerceAtLeast(0)

        StorefrontUiState(
            allProducts = data.products,
            filteredProducts = filtered,
            limitedProducts = limited,
            selectedGender = filter.gender,
            selectedCategory = filter.category,
            searchQuery = filter.searchQuery,
            sortOption = filter.sortOption,
            cartItems = data.cart,
            cartCount = cartCount,
            cartTotalInr = cartTotal,
            freeShippingRemainingInr = remaining,
            profile = data.profile,
            subscribers = data.subscribers,
            orders = data.orders,
            activeTab = modal.activeTab,
            quickViewProduct = modal.quickViewProduct,
            isCartOpen = modal.isCartOpen,
            isAccountOpen = modal.isAccountOpen,
            isAdminOpen = modal.isAdminOpen,
            newsletterFeedback = modal.newsletterFeedback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StorefrontUiState(),
    )

    fun selectTab(tab: AppTab) {
        modalState.value = modalState.value.copy(activeTab = tab)
    }

    fun selectGender(gender: String) {
        filterState.value = filterState.value.copy(gender = gender)
    }

    fun selectCategory(category: String) {
        filterState.value = filterState.value.copy(category = category)
    }

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun updateSortOption(option: SortOption) {
        filterState.value = filterState.value.copy(sortOption = option)
    }

    fun viewLimitedCollection() {
        filterState.value = filterState.value.copy(gender = "All", category = "Limited Edition")
        modalState.value = modalState.value.copy(activeTab = AppTab.LIMITED)
    }

    fun openQuickView(product: ProductEntity) {
        modalState.value = modalState.value.copy(quickViewProduct = product)
    }

    fun closeQuickView() {
        modalState.value = modalState.value.copy(quickViewProduct = null)
    }

    fun setCartOpen(open: Boolean) {
        modalState.value = modalState.value.copy(isCartOpen = open)
    }

    fun setAccountOpen(open: Boolean) {
        modalState.value = modalState.value.copy(isAccountOpen = open)
    }

    fun setAdminOpen(open: Boolean) {
        modalState.value = modalState.value.copy(isAdminOpen = open)
    }

    fun addToCart(product: ProductEntity, selectedSize: String, openCartAfter: Boolean = true) {
        if (product.soldOut) return
        val sizeToUse = if (product.shape in ArxtonCatalogConstants.SIZED_SHAPES) {
            selectedSize.ifBlank { "M" }
        } else {
            ""
        }
        viewModelScope.launch {
            repository.addToCart(product, sizeToUse)
            modalState.value = modalState.value.copy(
                quickViewProduct = null,
                isCartOpen = openCartAfter,
            )
        }
    }

    fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, delta)
        }
    }

    fun removeCartItem(id: Long) {
        viewModelScope.launch {
            repository.removeCartItem(id)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun buildOrderMessage(items: List<CartItemEntity>, totalInr: Int): String {
        val lines = items.joinToString("\n") { item ->
            val sizePart = if (item.size.isNotBlank()) " (${item.size})" else ""
            val qtyPart = if (item.quantity > 1) " x${item.quantity}" else ""
            "- ${item.productName}$sizePart$qtyPart ${ArxtonCatalogConstants.formatInr(item.priceInr * item.quantity)}"
        }
        return "Hello Arxton, I would like to order:\n$lines\nTotal: ${ArxtonCatalogConstants.formatInr(totalInr)}"
    }

    fun recordOrderAndClearCart(items: List<CartItemEntity>, totalInr: Int) {
        if (items.isEmpty()) return
        val summary = buildOrderMessage(items, totalInr)
        val count = items.sumOf { it.quantity }
        viewModelScope.launch {
            repository.recordOrder(summary, totalInr, count)
            repository.clearCart()
        }
    }

    fun subscribeToDropList(email: String) {
        val trimmed = email.trim()
        if (trimmed.isEmpty() || !trimmed.contains("@") || !trimmed.contains(".")) {
            modalState.value = modalState.value.copy(
                newsletterFeedback = "Please enter a valid email address."
            )
            return
        }
        viewModelScope.launch {
            repository.subscribeEmail(trimmed)
            modalState.value = modalState.value.copy(
                newsletterFeedback = "You are on the list. We will email $trimmed at the next launch."
            )
        }
    }

    fun clearNewsletterFeedback() {
        modalState.value = modalState.value.copy(newsletterFeedback = null)
    }

    fun toggleDarkTheme(isDark: Boolean) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(isDarkTheme = isDark))
        }
    }

    fun updateCustomerProfile(name: String, email: String, whatsappNumber: String) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    customerName = name.trim().ifBlank { "Guest" },
                    customerEmail = email.trim(),
                    whatsappNumber = whatsappNumber.trim().filter { it.isDigit() },
                )
            )
        }
    }

    fun saveProduct(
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
    ) {
        val existingSort = uiState.value.allProducts.firstOrNull { it.id == editingId }?.sortOrder
            ?: ((uiState.value.allProducts.maxOfOrNull { it.sortOrder } ?: 0L) + 1L)
        viewModelScope.launch {
            repository.upsertProduct(
                ProductEntity(
                    id = editingId ?: 0L,
                    name = name.trim(),
                    category = category,
                    priceInr = priceInr,
                    gender = gender,
                    shape = shape,
                    editionSize = editionSize,
                    imageUri = imageUri?.takeIf { it.isNotBlank() },
                    description = description?.trim()?.takeIf { it.isNotBlank() },
                    soldOut = soldOut,
                    sortOrder = existingSort,
                )
            )
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            repository.deleteProduct(id)
        }
    }

    fun resetCatalogToDefaults() {
        viewModelScope.launch {
            repository.resetCatalogToDefaults()
        }
    }
}

private data class DataBundle(
    val products: List<ProductEntity>,
    val cart: List<CartItemEntity>,
    val profile: StoreProfileEntity,
    val subscribers: List<SubscriberEntity>,
    val orders: List<OrderEntity>,
)
