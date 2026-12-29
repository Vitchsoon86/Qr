package com.example.data

import com.example.model.QrDesignSpec
import kotlinx.coroutines.flow.Flow

class QrDesignRepository(private val dao: QrDesignDao) {
    val allDesigns: Flow<List<QrDesignEntity>> = dao.getAllDesigns()

    fun designsForOwner(ownerUserId: Long): Flow<List<QrDesignEntity>> =
        dao.getDesignsForOwner(ownerUserId)

    suspend fun saveDesign(spec: QrDesignSpec, isVerified: Boolean, ownerUserId: Long): Long {
        return dao.upsertDesign(QrDesignEntity.fromSpec(spec, isVerified, ownerUserId))
    }

    suspend fun deleteDesignForOwner(id: Long, ownerUserId: Long) {
        dao.deleteByIdForOwner(id, ownerUserId)
    }
}
