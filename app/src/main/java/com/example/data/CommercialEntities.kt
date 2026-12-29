package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val passwordHash: String,
    val passwordSalt: String,
    val role: String = "customer", // "customer" or "admin"
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "catalog_items")
data class CatalogItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleAr: String,
    val descriptionAr: String,
    val itemType: String, // "single" or "pack"
    val isPremium: Boolean,
    val oneTimePriceEgp: Double,
    val motifId: String,
    val integrationModeId: String,
    val paletteId: String,
    val moduleStyleId: String,
    val backgroundStyleId: String,
    val includedCount: Int = 1,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderReference: String,
    val userId: Long,
    val customerName: String,
    val customerEmail: String,
    val catalogItemId: Long,
    val catalogItemTitle: String,
    val itemType: String,
    val originalPriceEgp: Double,
    val discountEgp: Double,
    val finalPriceEgp: Double,
    val promoCode: String? = null,
    val paymentProvider: String, // "paymob", "fawry", "instapay", "vodafone_cash"
    val status: String, // "pending_gateway", "awaiting_transfer", "confirmed", "rejected"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "promo_offers",
    indices = [Index(value = ["code"], unique = true)],
)
data class PromoOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val titleAr: String,
    val discountPercent: Int,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)
