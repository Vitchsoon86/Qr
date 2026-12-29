package com.example.engine

import com.example.model.BackgroundStyle
import com.example.model.BusinessCategory
import com.example.model.ColorPalettePreset
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.PresetPalettes
import com.example.model.QrDesignSpec
import com.example.model.StudioInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Zero-cost, on-device Creative QR Studio engine.
 * Analyzes custom Arabic/English business names and creative prompts to produce
 * 3 distinct, vector-ready QR compositions with guaranteed quiet zones and scannability.
 */
class LocalCreativeStudioEngine : CreativeDesignEngine {
    override val isOfflineFreeEngine: Boolean = true

    override suspend fun generateThreeProposals(
        input: StudioInput,
        seedOffset: Int,
    ): List<QrDesignSpec> = withContext(Dispatchers.Default) {
        val payload = input.buildEncodedPayload().ifBlank { "https://qrart.studio" }
        val combinedText = "${input.businessName} ${input.creativePrompt} ${input.category.labelAr}".lowercase()
        val detectedMotif = detectMotif(combinedText, input.category)
        val alternateMotif = pickAlternateMotif(detectedMotif, seedOffset)
        val basePalette = resolveBasePalette(input, detectedMotif)
        val altPalette = pickAlternatePalette(basePalette, seedOffset)
        val businessLabel = input.businessName.trim().ifBlank { input.category.labelAr }

        val modesOrder = when (input.preferredMode) {
            IntegrationMode.INSIDE_SHAPE -> listOf(
                IntegrationMode.INSIDE_SHAPE,
                IntegrationMode.INTEGRATED_ART,
                IntegrationMode.BRAND_IDENTITY,
            )
            IntegrationMode.INTEGRATED_ART -> listOf(
                IntegrationMode.INTEGRATED_ART,
                IntegrationMode.INSIDE_SHAPE,
                IntegrationMode.BRAND_IDENTITY,
            )
            IntegrationMode.BRAND_IDENTITY -> listOf(
                IntegrationMode.BRAND_IDENTITY,
                IntegrationMode.INSIDE_SHAPE,
                IntegrationMode.INTEGRATED_ART,
            )
            null -> listOf(
                IntegrationMode.INSIDE_SHAPE,
                IntegrationMode.INTEGRATED_ART,
                IntegrationMode.BRAND_IDENTITY,
            )
        }

        val hasRefBackdrop = !input.referenceImagePath.isNullOrBlank() ||
            !input.productImagePath.isNullOrBlank() ||
            !input.sketchImagePath.isNullOrBlank()
        val refPath = input.referenceImagePath ?: input.productImagePath ?: input.sketchImagePath

        val bgStyles = listOf(
            BackgroundStyle.GRADIENT,
            if (hasRefBackdrop) BackgroundStyle.REFERENCE_TINT else BackgroundStyle.PATTERN,
            BackgroundStyle.SOLID,
        )

        val moduleChoices = listOf(
            ModuleStyle.ROUNDED,
            ModuleStyle.DOTS,
            ModuleStyle.DIAMOND,
            ModuleStyle.SQUARE,
        )

        listOf(0, 1, 2).map { index ->
            val mode = modesOrder[index]
            val palette = if (index == 2) altPalette else basePalette
            val motif = when (index) {
                0 -> detectedMotif
                1 -> if (seedOffset % 2 == 0) detectedMotif else alternateMotif
                else -> if (detectedMotif == CreativeMotif.CUSTOM_GEOMETRIC) CreativeMotif.ARABESQUE else alternateMotif
            }
            val moduleStyle = moduleChoices[(index + seedOffset) % moduleChoices.size]
            val bgStyle = bgStyles[(index + seedOffset) % bgStyles.size]
            val (titleAr, rationaleAr) = buildArabicCopy(
                index = index,
                mode = mode,
                motif = motif,
                businessLabel = businessLabel,
                userPrompt = input.creativePrompt,
            )

            QrDesignSpec(
                id = "prop_${UUID.randomUUID().toString().take(8)}",
                titleAr = titleAr,
                rationaleAr = rationaleAr,
                businessName = businessLabel,
                categoryId = input.category.id,
                creativePrompt = input.creativePrompt.trim(),
                contentPayload = payload,
                integrationMode = mode,
                motif = motif,
                moduleStyle = moduleStyle,
                backgroundStyle = bgStyle,
                primaryColor = input.customPrimaryHex ?: palette.primaryHex,
                secondaryColor = input.customSecondaryHex ?: palette.secondaryHex,
                backgroundColor = input.customBackgroundHex ?: palette.backgroundHex,
                cardAccentColor = palette.cardAccentHex,
                logoPath = input.logoPath,
                logoScale = if (!input.logoPath.isNullOrBlank()) 0.16f else 0f,
                referenceImagePath = refPath,
                referenceOpacity = if (bgStyle == BackgroundStyle.REFERENCE_TINT) 0.14f else 0.08f,
                errorCorrectionLevel = "H",
                quietZoneModules = 3,
                variantSeed = seedOffset + index,
                isFromStudio = true,
                isLocalTemplateEngine = true,
            )
        }
    }

    private fun detectMotif(text: String, category: BusinessCategory): CreativeMotif = when {
        hasAny(text, "برج", "عقار", "عقارات", "مبنى", "عمارة", "مقاولات", "بناء", "tower", "building", "real estate", "villa") ->
            CreativeMotif.TOWER
        hasAny(text, "سن", "أسنان", "اسنان", "ضرس", "ابتسامة", "dental", "dentist", "tooth") ->
            CreativeMotif.TOOTH
        hasAny(text, "مستشفى", "مستوصف", "طبيب", "صحة", "صيدلية", "مركز طبي", "hospital", "medical", "clinic") ->
            CreativeMotif.HOSPITAL
        hasAny(text, "سيارة", "سيارات", "معرض", "رياضية", "موتور", "car", "auto", "motor", "racing") ->
            CreativeMotif.SPORTS_CAR
        hasAny(text, "ورد", "وردة", "زهرة", "زهور", "بوكيه", "هدايا", "flower", "rose", "floral") ->
            CreativeMotif.ROSE
        hasAny(text, "محام", "قانون", "عدل", "ميزان", "قضاء", "law", "legal", "justice") ->
            CreativeMotif.SCALES
        hasAny(text, "سياحة", "سفر", "رحلات", "فندق", "طيران", "شاطئ", "travel", "tour", "compass") ->
            CreativeMotif.COMPASS
        hasAny(text, "قهوة", "كافيه", "مقهى", "مطعم", "كوفي", "بن", "coffee", "cafe", "restaurant") ->
            CreativeMotif.COFFEE
        hasAny(text, "تقنية", "برمجة", "تطبيق", "شركة تقنية", "ذكاء", "tech", "software", "digital") ->
            CreativeMotif.TECH_CIRCUIT
        hasAny(text, "عربي", "شرقي", "فخم", "فاخر", "شخصي", "ذهب", "arabesque", "luxury") ->
            CreativeMotif.ARABESQUE
        else -> category.defaultMotif
    }

    private fun pickAlternateMotif(primary: CreativeMotif, seed: Int): CreativeMotif {
        val pool = when (primary) {
            CreativeMotif.TOWER -> listOf(CreativeMotif.CUSTOM_GEOMETRIC, CreativeMotif.ARABESQUE)
            CreativeMotif.TOOTH -> listOf(CreativeMotif.HOSPITAL, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.HOSPITAL -> listOf(CreativeMotif.TOOTH, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.SPORTS_CAR -> listOf(CreativeMotif.TECH_CIRCUIT, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.ROSE -> listOf(CreativeMotif.ARABESQUE, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.SCALES -> listOf(CreativeMotif.ARABESQUE, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.COMPASS -> listOf(CreativeMotif.ARABESQUE, CreativeMotif.CUSTOM_GEOMETRIC)
            CreativeMotif.COFFEE -> listOf(CreativeMotif.ARABESQUE, CreativeMotif.ROSE)
            else -> listOf(CreativeMotif.ARABESQUE, CreativeMotif.TECH_CIRCUIT, CreativeMotif.CUSTOM_GEOMETRIC)
        }
        return pool[kotlin.math.abs(seed) % pool.size]
    }

    private fun resolveBasePalette(input: StudioInput, motif: CreativeMotif): ColorPalettePreset {
        val byId = PresetPalettes.find { it.id == input.paletteId }
        if (byId != null && input.paletteId != "emerald_studio") return byId
        val suggestedId = when (motif) {
            CreativeMotif.TOWER -> "architect_gold"
            CreativeMotif.TOOTH, CreativeMotif.HOSPITAL -> "medical_azure"
            CreativeMotif.SPORTS_CAR -> "carbon_crimson"
            CreativeMotif.ROSE -> "botanical_rose"
            CreativeMotif.SCALES -> "royal_navy"
            CreativeMotif.COMPASS -> "desert_oasis"
            CreativeMotif.COFFEE -> "espresso_cream"
            else -> input.category.defaultPaletteId
        }
        return PresetPalettes.find { it.id == suggestedId } ?: PresetPalettes.first()
    }

    private fun pickAlternatePalette(base: ColorPalettePreset, seed: Int): ColorPalettePreset {
        val idx = PresetPalettes.indexOfFirst { it.id == base.id }.coerceAtLeast(0)
        return PresetPalettes[(idx + 1 + kotlin.math.abs(seed)) % PresetPalettes.size]
    }

    private fun buildArabicCopy(
        index: Int,
        mode: IntegrationMode,
        motif: CreativeMotif,
        businessLabel: String,
        userPrompt: String,
    ): Pair<String, String> {
        val promptNote = if (userPrompt.isNotBlank()) " — متوافق مع وصفك" else ""
        return when (index) {
            0 -> Pair(
                "اقتراح ١: ${motif.labelAr} (${mode.code})",
                "QR حقيقي داخل إطار ${motif.labelAr} مصمم خصيصًا لـ $businessLabel$promptNote.",
            )
            1 -> Pair(
                "اقتراح ٢: دمج فني متناغم (${mode.code})",
                "توزيع بصري متوازن لعناصر ${motif.labelAr} حول رمز QR مع الحفاظ التام على منطقة القراءة.",
            )
            else -> Pair(
                "اقتراح ٣: هوية بصرية فاخرة (${mode.code})",
                "تصميم رسمي يبرز اسم $businessLabel وشعارك بألوان متباينة مناسبة للطباعة والعرض.",
            )
        }
    }

    private fun hasAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
