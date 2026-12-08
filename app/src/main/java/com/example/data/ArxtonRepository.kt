package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArxtonRepository(
    private val database: ArxtonDatabase,
) {
    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val subscriberDao = database.subscriberDao()
    private val profileDao = database.storeProfileDao()
    private val orderDao = database.orderDao()

    val products: Flow<List<ProductEntity>> = productDao.observeAll()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeAll()
    val subscribers: Flow<List<SubscriberEntity>> = subscriberDao.observeAll()
    val orders: Flow<List<OrderEntity>> = orderDao.observeAll()
    val profile: Flow<StoreProfileEntity> = profileDao.observeProfile().map { it ?: StoreProfileEntity() }

    suspend fun ensureInitialized() {
        if (productDao.count() == 0) {
            productDao.insertAll(ArxtonCatalogConstants.INITIAL_PRODUCTS)
        }
        if (profileDao.getProfile() == null) {
            profileDao.upsert(StoreProfileEntity())
        }
    }

    suspend fun upsertProduct(product: ProductEntity) {
        if (product.id == 0L) {
            productDao.insert(product)
        } else {
            productDao.update(product)
        }
    }

    suspend fun deleteProduct(id: Long) {
        productDao.deleteById(id)
    }

    suspend fun resetCatalogToDefaults() {
        productDao.deleteAll()
        productDao.insertAll(ArxtonCatalogConstants.INITIAL_PRODUCTS)
    }

    suspend fun addToCart(product: ProductEntity, selectedSize: String) {
        val existing = cartDao.findByProductAndSize(product.id, selectedSize)
        if (existing != null) {
            cartDao.update(existing.copy(quantity = existing.quantity + 1))
        } else {
            cartDao.insert(
                CartItemEntity(
                    productId = product.id,
                    productName = product.name,
                    priceInr = product.priceInr,
                    size = selectedSize,
                    shape = product.shape,
                    editionSize = product.editionSize,
                    imageUri = product.imageUri,
                    quantity = 1,
                )
            )
        }
    }

    suspend fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        val newQty = item.quantity + delta
        if (newQty <= 0) {
            cartDao.deleteById(item.id)
        } else {
            cartDao.update(item.copy(quantity = newQty))
        }
    }

    suspend fun removeCartItem(id: Long) {
        cartDao.deleteById(id)
    }

    suspend fun clearCart() {
        cartDao.clear()
    }

    suspend fun subscribeEmail(email: String) {
        subscriberDao.insert(SubscriberEntity(email = email.trim()))
    }

    suspend fun saveProfile(profile: StoreProfileEntity) {
        profileDao.upsert(profile)
    }

    suspend fun recordOrder(summaryText: String, totalInr: Int, itemCount: Int) {
        orderDao.insert(
            OrderEntity(
                summaryText = summaryText,
                totalInr = totalInr,
                itemCount = itemCount,
            )
        )
    }
}
