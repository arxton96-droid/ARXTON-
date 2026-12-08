package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val priceInr: Int,
    val gender: String,
    val shape: String,
    val editionSize: Int? = null,
    val imageUri: String? = null,
    val description: String? = null,
    val soldOut: Boolean = false,
    val sortOrder: Long = 0L,
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val productName: String,
    val priceInr: Int,
    val size: String,
    val shape: String,
    val editionSize: Int? = null,
    val imageUri: String? = null,
    val quantity: Int = 1,
)

@Entity(tableName = "subscribers")
data class SubscriberEntity(
    @PrimaryKey val email: String,
    val subscribedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "store_profile")
data class StoreProfileEntity(
    @PrimaryKey val id: Int = 1,
    val customerName: String = "Guest",
    val customerEmail: String = "",
    val isDarkTheme: Boolean = false,
    val whatsappNumber: String = "",
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val summaryText: String,
    val totalInr: Int,
    val itemCount: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

object ArxtonCatalogConstants {
    val CATEGORIES = listOf("All", "Shirts", "Outerwear", "Trousers", "Dresses", "Limited Edition")
    val ADMIN_CATEGORIES = listOf("Shirts", "Outerwear", "Trousers", "Dresses", "Limited Edition")
    val GENDERS = listOf("All", "Men", "Women")
    val ADMIN_GENDERS = listOf("Men", "Women", "Both")
    val SHAPES = listOf("shirt", "coat", "pants", "dress", "vase", "lamp", "cushion", "candle", "mirror", "bowl")
    val SIZED_SHAPES = setOf("shirt", "coat", "pants", "dress")
    val SIZES = listOf("S", "M", "L", "XL")
    const val FREE_SHIPPING_THRESHOLD_INR = 5000

    fun formatInr(amount: Int): String {
        val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }

    fun defaultDescriptionFor(shape: String): String = when (shape) {
        "shirt" -> "Cut from long-staple cotton with a soft hand and a clean collar. Machine wash cold, dry flat."
        "coat" -> "Structured outerwear with a lined interior and reinforced seams. Dry clean recommended."
        "pants" -> "Tailored with a clean drape and a comfortable rise. Dry clean or gentle wash."
        "dress" -> "A fluid cut with a lined bodice and a hem that holds its shape. Gentle wash, cool iron."
        "vase" -> "Hand-finished ceramic, glazed in small batches. No two pieces are exactly alike."
        "lamp" -> "Solid brass base with a linen shade. The brass ages to a warm patina."
        "cushion" -> "Merino wool cover with a removable insert. Spot clean only."
        "candle" -> "Solid brass holders in a set of three heights. Polish gently with a dry cloth."
        "mirror" -> "A round mirror in a slim brass frame, ready to hang. Wipe with a soft cloth."
        "bowl" -> "Hand-thrown stoneware with a matte glaze. Food safe and hand wash only."
        else -> "Cut in small batches from natural fibres and sewn to last."
    }

    val INITIAL_PRODUCTS = listOf(
        ProductEntity(name = "Oxford Shirt", category = "Shirts", priceInr = 3490, gender = "Men", shape = "shirt", sortOrder = 1),
        ProductEntity(name = "Merino Crew", category = "Shirts", priceInr = 4290, gender = "Men", shape = "shirt", sortOrder = 2),
        ProductEntity(name = "Field Jacket", category = "Outerwear", priceInr = 8990, gender = "Men", shape = "coat", sortOrder = 3),
        ProductEntity(name = "Wool Overcoat", category = "Outerwear", priceInr = 14500, gender = "Men", shape = "coat", sortOrder = 4),
        ProductEntity(name = "Pleated Trouser", category = "Trousers", priceInr = 4990, gender = "Men", shape = "pants", sortOrder = 5),
        ProductEntity(name = "Wide Chino", category = "Trousers", priceInr = 3990, gender = "Men", shape = "pants", sortOrder = 6),
        ProductEntity(name = "Cashmere Overcoat", category = "Limited Edition", priceInr = 24900, gender = "Men", shape = "coat", editionSize = 100, sortOrder = 7),
        ProductEntity(name = "Silk-Cotton Shirt", category = "Limited Edition", priceInr = 7990, gender = "Men", shape = "shirt", editionSize = 150, sortOrder = 8),
        ProductEntity(name = "Tailored Wool Trouser", category = "Limited Edition", priceInr = 9490, gender = "Men", shape = "pants", editionSize = 120, sortOrder = 9),
        ProductEntity(name = "Silk Blouse", category = "Shirts", priceInr = 3990, gender = "Women", shape = "shirt", sortOrder = 10),
        ProductEntity(name = "Merino Wrap Top", category = "Shirts", priceInr = 4590, gender = "Women", shape = "shirt", sortOrder = 11),
        ProductEntity(name = "Tailored Blazer", category = "Outerwear", priceInr = 9990, gender = "Women", shape = "coat", sortOrder = 12),
        ProductEntity(name = "Belted Trench", category = "Outerwear", priceInr = 12900, gender = "Women", shape = "coat", sortOrder = 13),
        ProductEntity(name = "High-Waist Trouser", category = "Trousers", priceInr = 4790, gender = "Women", shape = "pants", sortOrder = 14),
        ProductEntity(name = "Pleated Midi Dress", category = "Dresses", priceInr = 6990, gender = "Women", shape = "dress", sortOrder = 15),
        ProductEntity(name = "Cashmere Wrap Coat", category = "Limited Edition", priceInr = 22900, gender = "Women", shape = "coat", editionSize = 90, sortOrder = 16),
        ProductEntity(name = "Satin Evening Dress", category = "Limited Edition", priceInr = 13900, gender = "Women", shape = "dress", editionSize = 120, sortOrder = 17),
    )
}
