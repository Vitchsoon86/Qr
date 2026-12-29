package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BackgroundStyle
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.QrDesignSpec

@Entity(tableName = "qr_designs")
data class QrDesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleAr: String,
    val rationaleAr: String,
    val businessName: String,
    val categoryId: String,
    val creativePrompt: String,
    val contentPayload: String,
    val integrationModeId: String,
    val motifId: String,
    val moduleStyleId: String,
    val backgroundStyleId: String,
    val primaryColor: Int,
    val secondaryColor: Int,
    val backgroundColor: Int,
    val cardAccentColor: Int,
    val logoPath: String?,
    val logoScale: Float,
    val referenceImagePath: String?,
    val referenceOpacity: Float,
    val errorCorrectionLevel: String,
    val quietZoneModules: Int,
    val isVerified: Boolean,
    val isFromStudio: Boolean,
    val createdAt: Long,
    val ownerUserId: Long = 0L,
) {
    fun toSpec(): QrDesignSpec = QrDesignSpec(
        id = "saved_$id",
        titleAr = titleAr,
        rationaleAr = rationaleAr,
        businessName = businessName,
        categoryId = categoryId,
        creativePrompt = creativePrompt,
        contentPayload = contentPayload,
        integrationMode = IntegrationMode.entries.find { it.id == integrationModeId } ?: IntegrationMode.BRAND_IDENTITY,
        motif = CreativeMotif.entries.find { it.id == motifId } ?: CreativeMotif.CUSTOM_GEOMETRIC,
        moduleStyle = ModuleStyle.entries.find { it.id == moduleStyleId } ?: ModuleStyle.ROUNDED,
        backgroundStyle = BackgroundStyle.entries.find { it.id == backgroundStyleId } ?: BackgroundStyle.GRADIENT,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        backgroundColor = backgroundColor,
        cardAccentColor = cardAccentColor,
        logoPath = logoPath,
        logoScale = logoScale,
        referenceImagePath = referenceImagePath,
        referenceOpacity = referenceOpacity,
        errorCorrectionLevel = errorCorrectionLevel,
        quietZoneModules = quietZoneModules,
        isFromStudio = isFromStudio,
        isLocalTemplateEngine = true,
        savedDbId = id,
        createdAt = createdAt,
    )

    companion object {
        fun fromSpec(spec: QrDesignSpec, isVerified: Boolean, ownerUserId: Long = 0L): QrDesignEntity = QrDesignEntity(
            id = spec.savedDbId,
            titleAr = spec.titleAr,
            rationaleAr = spec.rationaleAr,
            businessName = spec.businessName,
            categoryId = spec.categoryId,
            creativePrompt = spec.creativePrompt,
            contentPayload = spec.contentPayload,
            integrationModeId = spec.integrationMode.id,
            motifId = spec.motif.id,
            moduleStyleId = spec.moduleStyle.id,
            backgroundStyleId = spec.backgroundStyle.id,
            primaryColor = spec.primaryColor,
            secondaryColor = spec.secondaryColor,
            backgroundColor = spec.backgroundColor,
            cardAccentColor = spec.cardAccentColor,
            logoPath = spec.logoPath,
            logoScale = spec.logoScale,
            referenceImagePath = spec.referenceImagePath,
            referenceOpacity = spec.referenceOpacity,
            errorCorrectionLevel = spec.errorCorrectionLevel,
            quietZoneModules = spec.quietZoneModules,
            isVerified = isVerified,
            isFromStudio = spec.isFromStudio,
            createdAt = System.currentTimeMillis(),
            ownerUserId = ownerUserId,
        )
    }
}
