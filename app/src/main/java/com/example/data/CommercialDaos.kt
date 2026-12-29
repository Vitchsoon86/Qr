package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity): Long
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items ORDER BY isPremium ASC, id ASC")
    fun getAllItems(): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM catalog_items WHERE isActive = 1 ORDER BY isPremium ASC, id ASC")
    fun getActiveItems(): Flow<List<CatalogItemEntity>>

    @Query("SELECT COUNT(*) FROM catalog_items")
    suspend fun countItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: CatalogItemEntity): Long

    @Update
    suspend fun updateItem(item: CatalogItemEntity)

    @Query("DELETE FROM catalog_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT catalogItemId FROM orders WHERE userId = :userId AND status = 'confirmed'")
    fun getConfirmedItemIdsForUser(userId: Long): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status, notes = :notes, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, notes: String, updatedAt: Long)
}

@Dao
interface PromoDao {
    @Query("SELECT * FROM promo_offers ORDER BY createdAt DESC")
    fun getAllPromos(): Flow<List<PromoOfferEntity>>

    @Query("SELECT * FROM promo_offers WHERE UPPER(code) = UPPER(:code) AND isActive = 1 LIMIT 1")
    suspend fun findActiveByCode(code: String): PromoOfferEntity?

    @Query("SELECT COUNT(*) FROM promo_offers")
    suspend fun countPromos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPromo(promo: PromoOfferEntity): Long

    @Query("UPDATE promo_offers SET isActive = :isActive WHERE id = :id")
    suspend fun setActive(id: Long, isActive: Boolean)

    @Query("DELETE FROM promo_offers WHERE id = :id")
    suspend fun deleteById(id: Long)
}
