package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QrDesignDao {
    @Query("SELECT * FROM qr_designs ORDER BY createdAt DESC")
    fun getAllDesigns(): Flow<List<QrDesignEntity>>

    @Query("SELECT * FROM qr_designs WHERE ownerUserId = :ownerUserId ORDER BY createdAt DESC")
    fun getDesignsForOwner(ownerUserId: Long): Flow<List<QrDesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDesign(design: QrDesignEntity): Long

    @Query("DELETE FROM qr_designs WHERE id = :id AND ownerUserId = :ownerUserId")
    suspend fun deleteByIdForOwner(id: Long, ownerUserId: Long)
}
