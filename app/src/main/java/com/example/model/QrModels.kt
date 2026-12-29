package com.example.model

import android.graphics.Color as AndroidColor

enum class AppDestination {
    HOME,
    STUDIO,
    RESULTS_EDITOR,
    STORE,
    LIBRARY,
    SCAN_TESTER,
    SETTINGS,
    ACCOUNT,
    ADMIN,
}

enum class BusinessCategory(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val samplePromptAr: String,
    val samplePromptEn: String,
    val defaultMotif: CreativeMotif,
    val defaultPaletteId: String,
) {
    CUSTOM(
        id = "custom",
        labelAr = "نشاط آخر أو وصف مخصص",
        labelEn = "Custom Activity or Idea",
        samplePromptAr = "اكتب فكرتك الخاصة لدمج رمز QR مع نشاطك التجاري أو شعارك",
        samplePromptEn = "Describe your own idea to blend a real QR code with your brand or logo",
        defaultMotif = CreativeMotif.CUSTOM_GEOMETRIC,
        defaultPaletteId = "emerald_studio",
    ),
    REAL_ESTATE(
        id = "real_estate",
        labelAr = "مكتب عقارات",
        labelEn = "Real Estate",
        samplePromptAr = "أريد QR على شكل برج سكني حديث مع لمسة معمارية فاخرة",
        samplePromptEn = "Modern residential tower QR frame with architectural gold elegance",
        defaultMotif = CreativeMotif.TOWER,
        defaultPaletteId = "architect_gold",
    ),
    DENTAL(
        id = "dental",
        labelAr = "عيادة أسنان",
        labelEn = "Dental Clinic",
        samplePromptAr = "أريد QR بداخله إطار فني على شكل سن أبيض وأزرق طبي",
        samplePromptEn = "Clean medical tooth frame QR design in crisp white and azure blue",
        defaultMotif = CreativeMotif.TOOTH,
        defaultPaletteId = "medical_azure",
    ),
    HOSPITAL(
        id = "hospital",
        labelAr = "مستشفى ومركز طبي",
        labelEn = "Hospital & Medical",
        samplePromptAr = "أريد QR مدمجًا مع تصميم مستشفى حديث وألوان طبية موثوقة",
        samplePromptEn = "Modern hospital QR frame with trustworthy clinical blue accents",
        defaultMotif = CreativeMotif.HOSPITAL,
        defaultPaletteId = "medical_azure",
    ),
    AUTO_SHOWROOM(
        id = "auto",
        labelAr = "معرض سيارات",
        labelEn = "Auto Showroom",
        samplePromptAr = "أريد QR بتصميم سيارة رياضية ديناميكية وخطوط سرعة جريئة",
        samplePromptEn = "Dynamic sports car QR design with bold speed lines and dark contrast",
        defaultMotif = CreativeMotif.SPORTS_CAR,
        defaultPaletteId = "carbon_crimson",
    ),
    FLOWER_SHOP(
        id = "flowers",
        labelAr = "محل ورد وهدايا",
        labelEn = "Flower & Gift Shop",
        samplePromptAr = "أريد QR على شكل وردة ناعمة محاطة بأوراق خضراء طبيعية",
        samplePromptEn = "Soft rose QR design framed with botanical green leaves",
        defaultMotif = CreativeMotif.ROSE,
        defaultPaletteId = "botanical_rose",
    ),
    LAW_FIRM(
        id = "law",
        labelAr = "مكتب محاماة",
        labelEn = "Law Firm",
        samplePromptAr = "أريد QR فاخر مستوحى من ميزان العدالة والخطوط الكلاسيكية",
        samplePromptEn = "Refined scales of justice QR frame in navy and classic gold",
        defaultMotif = CreativeMotif.SCALES,
        defaultPaletteId = "royal_navy",
    ),
    TOURISM(
        id = "tourism",
        labelAr = "شركة سياحة",
        labelEn = "Travel & Tourism",
        samplePromptAr = "أريد QR مستوحى من بوصلة السفر وأقواس الأفق البحري",
        samplePromptEn = "Travel compass QR frame with warm oasis and teal horizon lines",
        defaultMotif = CreativeMotif.COMPASS,
        defaultPaletteId = "desert_oasis",
    ),
    CONTRACTING(
        id = "contracting",
        labelAr = "شركة مقاولات",
        labelEn = "Contracting",
        samplePromptAr = "أريد QR معماري قوي على شكل هيكل برج وإنشاءات هندسية",
        samplePromptEn = "Architectural construction tower QR frame with bold geometric lines",
        defaultMotif = CreativeMotif.TOWER,
        defaultPaletteId = "architect_gold",
    ),
    CAFE(
        id = "cafe",
        labelAr = "مقهى ومطعم",
        labelEn = "Cafe & Restaurant",
        samplePromptAr = "أريد QR دافئ محاط بفنجان قهوة وبخار عربي أنيق",
        samplePromptEn = "Warm cafe QR design framed with espresso tones and rising steam",
        defaultMotif = CreativeMotif.COFFEE,
        defaultPaletteId = "espresso_cream",
    ),
    PERSONAL(
        id = "personal",
        labelAr = "مشروع شخصي",
        labelEn = "Personal Brand",
        samplePromptAr = "أريد QR أنيق مستوحى من شعار علامتي الشخصية وألواني",
        samplePromptEn = "Minimalist personal brand QR frame inspired by your own colors",
        defaultMotif = CreativeMotif.ARABESQUE,
        defaultPaletteId = "emerald_studio",
    );

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
    fun samplePrompt(isEnglish: Boolean): String = if (isEnglish) samplePromptEn else samplePromptAr
}

enum class IntegrationMode(
    val id: String,
    val code: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
) {
    INSIDE_SHAPE(
        id = "inside_shape",
        code = "A",
        titleAr = "QR داخل شكل فني",
        titleEn = "QR Inside Art Frame",
        subtitleAr = "الرمز الحقيقي داخل إطار برج أو سن أو سيارة أو وردة",
        subtitleEn = "Real scannable QR framed inside a tower, tooth, car, or rose motif",
    ),
    INTEGRATED_ART(
        id = "integrated_art",
        code = "B",
        titleAr = "QR مدمج مع الرسم",
        titleEn = "Integrated Artwork QR",
        subtitleAr = "عناصر فنية موزعة حول الرمز بانسجام بصري",
        subtitleEn = "Balanced vector elements blended harmoniously around the code",
    ),
    BRAND_IDENTITY(
        id = "brand_identity",
        code = "C",
        titleAr = "QR بهوية بصرية",
        titleEn = "Brand Identity Card",
        subtitleAr = "ألوان وشعار النشاط مع إطار عرض احترافي",
        subtitleEn = "Clean showcase card matching your brand palette and center logo",
    );

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleAr
    fun subtitle(isEnglish: Boolean): String = if (isEnglish) subtitleEn else subtitleAr
}

enum class ModuleStyle(val id: String, val labelAr: String, val labelEn: String) {
    SQUARE("square", "مربع كلاسيكي", "Classic Square"),
    ROUNDED("rounded", "دائري ناعم", "Soft Rounded"),
    DOTS("dots", "نقاط فنية", "Artistic Dots"),
    DIAMOND("diamond", "ماسي أنيق", "Elegant Diamond");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
}

enum class BackgroundStyle(val id: String, val labelAr: String, val labelEn: String) {
    SOLID("solid", "سادة نقي", "Solid Clean"),
    GRADIENT("gradient", "تدرج ناعم", "Soft Gradient"),
    PATTERN("pattern", "نمط هندسي", "Geometric Pattern"),
    REFERENCE_TINT("reference_tint", "صورة مرجعية شفافة", "Tinted Reference");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
}

enum class CreativeMotif(val id: String, val labelAr: String, val labelEn: String) {
    TOWER("tower", "برج سكني ومعماري", "Architectural Tower"),
    TOOTH("tooth", "إطار سن طبي", "Dental Tooth"),
    HOSPITAL("hospital", "مستشفى حديث", "Modern Hospital"),
    SPORTS_CAR("sports_car", "سيارة رياضية", "Sports Car"),
    ROSE("rose", "وردة وأوراق", "Botanical Rose"),
    SCALES("scales", "ميزان العدالة", "Scales of Justice"),
    COMPASS("compass", "بوصلة سياحية", "Travel Compass"),
    COFFEE("coffee", "فنجان قهوة", "Coffee Cup"),
    TECH_CIRCUIT("tech_circuit", "خطوط تقنية", "Tech Circuit"),
    ARABESQUE("arabesque", "زخرفة عربية", "Arabesque Frame"),
    CUSTOM_GEOMETRIC("custom_geometric", "إطار هندسي فاخر", "Geometric Frame");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
}

enum class QrContentType(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val hintAr: String,
    val hintEn: String,
) {
    URL("url", "رابط موقع", "Website", "https://example.com", "https://example.com"),
    WIFI("wifi", "واي فاي", "Wi-Fi", "WIFI:T:WPA;S:Network;P:Password;;", "Wi-Fi network"),
    WHATSAPP("whatsapp", "واتساب", "WhatsApp", "201001234567", "Country code + phone (e.g. 201001234567)"),
    CONTACT("contact", "جهة اتصال", "Contact", "vCard", "vCard contact"),
    SOCIAL("social", "تواصل اجتماعي", "Social", "@username", "@username or profile URL"),
    PHONE("phone", "هاتف", "Phone", "+201001234567", "+201001234567"),
    TEXT("text", "نص مخصص", "Text", "أدخل نصًا أو رسالة تظهر عند المسح", "Enter text or message shown on scan");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
    fun hint(isEnglish: Boolean): String = if (isEnglish) hintEn else hintAr
}

enum class SocialPlatform(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val baseUrl: String,
    val handleHint: String,
) {
    INSTAGRAM("instagram", "إنستجرام", "Instagram", "https://instagram.com/", "username"),
    TIKTOK("tiktok", "تيك توك", "TikTok", "https://www.tiktok.com/@", "username"),
    FACEBOOK("facebook", "فيسبوك", "Facebook", "https://facebook.com/", "page.name"),
    YOUTUBE("youtube", "يوتيوب", "YouTube", "https://youtube.com/@", "channel"),
    X("x", "إكس (X)", "X", "https://x.com/", "handle"),
    LINKEDIN("linkedin", "لينكدإن", "LinkedIn", "https://www.linkedin.com/in/", "profile"),
    SNAPCHAT("snapchat", "سناب شات", "Snapchat", "https://www.snapchat.com/add/", "username");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr

    fun buildUrl(rawHandleOrUrl: String): String {
        val cleaned = rawHandleOrUrl.trim()
        if (cleaned.isEmpty()) return ""
        if (cleaned.startsWith("http://", ignoreCase = true) ||
            cleaned.startsWith("https://", ignoreCase = true)
        ) {
            return cleaned
        }
        val handle = cleaned.removePrefix("@").trim('/')
        if (handle.isEmpty()) return ""
        return baseUrl + handle
    }
}

data class SocialPayloadInput(
    val platform: SocialPlatform = SocialPlatform.INSTAGRAM,
    val handleOrUrl: String = "",
) {
    fun buildPayload(): String = platform.buildUrl(handleOrUrl)
}

data class WifiPayloadInput(
    val ssid: String = "",
    val password: String = "",
    val encryption: String = "WPA", // WPA, WEP, nopass
    val hidden: Boolean = false,
) {
    fun buildPayload(): String {
        val cleanSsid = ssid.trim()
            .replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(":", "\\:")
            .replace(",", "\\,")
        if (cleanSsid.isEmpty()) return ""
        val cleanPass = if (encryption == "nopass") {
            ""
        } else {
            password
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(":", "\\:")
                .replace(",", "\\,")
        }
        return "WIFI:T:$encryption;S:$cleanSsid;P:$cleanPass;H:$hidden;;"
    }
}

data class ContactPayloadInput(
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val company: String = "",
    val website: String = "",
) {
    fun buildPayload(): String {
        if (fullName.isBlank() && phone.isBlank()) return ""
        return buildString {
            appendLine("BEGIN:VCARD")
            appendLine("VERSION:3.0")
            appendLine("FN:${fullName.trim()}")
            if (company.isNotBlank()) appendLine("ORG:${company.trim()}")
            if (phone.isNotBlank()) appendLine("TEL:${phone.trim()}")
            if (email.isNotBlank()) appendLine("EMAIL:${email.trim()}")
            if (website.isNotBlank()) appendLine("URL:${website.trim()}")
            append("END:VCARD")
        }
    }
}

data class ColorPalettePreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val primaryHex: Int,
    val secondaryHex: Int,
    val backgroundHex: Int,
    val cardAccentHex: Int,
) {
    fun name(isEnglish: Boolean): String = if (isEnglish) nameEn else nameAr
}

val PresetPalettes: List<ColorPalettePreset> = listOf(
    ColorPalettePreset(
        id = "emerald_studio",
        nameAr = "زمرد الاستوديو",
        nameEn = "Studio Emerald",
        primaryHex = AndroidColor.parseColor("#0F172A"),
        secondaryHex = AndroidColor.parseColor("#0D9488"),
        backgroundHex = AndroidColor.parseColor("#FFFFFF"),
        cardAccentHex = AndroidColor.parseColor("#E6F7F5"),
    ),
    ColorPalettePreset(
        id = "architect_gold",
        nameAr = "ذهبي معماري",
        nameEn = "Architect Gold",
        primaryHex = AndroidColor.parseColor("#1C1917"),
        secondaryHex = AndroidColor.parseColor("#B45309"),
        backgroundHex = AndroidColor.parseColor("#FFFCF7"),
        cardAccentHex = AndroidColor.parseColor("#FEF3C7"),
    ),
    ColorPalettePreset(
        id = "medical_azure",
        nameAr = "أزرق طبي",
        nameEn = "Medical Azure",
        primaryHex = AndroidColor.parseColor("#0C4A6E"),
        secondaryHex = AndroidColor.parseColor("#0284C7"),
        backgroundHex = AndroidColor.parseColor("#FFFFFF"),
        cardAccentHex = AndroidColor.parseColor("#E0F2FE"),
    ),
    ColorPalettePreset(
        id = "carbon_crimson",
        nameAr = "رياضي جريء",
        nameEn = "Carbon Crimson",
        primaryHex = AndroidColor.parseColor("#111827"),
        secondaryHex = AndroidColor.parseColor("#DC2626"),
        backgroundHex = AndroidColor.parseColor("#FFFFFF"),
        cardAccentHex = AndroidColor.parseColor("#FEE2E2"),
    ),
    ColorPalettePreset(
        id = "botanical_rose",
        nameAr = "وردي نباتي",
        nameEn = "Botanical Rose",
        primaryHex = AndroidColor.parseColor("#881337"),
        secondaryHex = AndroidColor.parseColor("#15803D"),
        backgroundHex = AndroidColor.parseColor("#FFFBFD"),
        cardAccentHex = AndroidColor.parseColor("#FCE7F3"),
    ),
    ColorPalettePreset(
        id = "royal_navy",
        nameAr = "كحلي ملكي",
        nameEn = "Royal Navy",
        primaryHex = AndroidColor.parseColor("#172554"),
        secondaryHex = AndroidColor.parseColor("#A16207"),
        backgroundHex = AndroidColor.parseColor("#FFFFFF"),
        cardAccentHex = AndroidColor.parseColor("#EFF6FF"),
    ),
    ColorPalettePreset(
        id = "desert_oasis",
        nameAr = "واحة السفر",
        nameEn = "Desert Oasis",
        primaryHex = AndroidColor.parseColor("#134E4A"),
        secondaryHex = AndroidColor.parseColor("#D97706"),
        backgroundHex = AndroidColor.parseColor("#FFFDF9"),
        cardAccentHex = AndroidColor.parseColor("#CCFBF1"),
    ),
    ColorPalettePreset(
        id = "espresso_cream",
        nameAr = "إسبريسو دافئ",
        nameEn = "Warm Espresso",
        primaryHex = AndroidColor.parseColor("#3E2723"),
        secondaryHex = AndroidColor.parseColor("#A16207"),
        backgroundHex = AndroidColor.parseColor("#FFFBF5"),
        cardAccentHex = AndroidColor.parseColor("#F5EBE0"),
    ),
)

val PromptInspirationChips: List<Pair<String, String>> = listOf(
    "برج سكني حديث" to "أريد QR على شكل برج سكني حديث لمكتب عقارات",
    "رسمة سن طبية" to "أريد QR بداخله رسمة سن مناسبة لعيادة أسنان",
    "مستشفى حديث" to "أريد QR مدمجًا مع صورة مستشفى حديث بألوان طبية هادئة",
    "سيارة رياضية" to "أريد QR بتصميم سيارة رياضية وخطوط ديناميكية سريعة",
    "وردة طبيعية" to "أريد QR على شكل وردة ناعمة لمحل ورد وهدايا",
    "مستوحى من شعاري" to "أريد QR فاخر مستوحى من شعار شركتي وهويتها البصرية",
)

val PromptInspirationChipsEn: List<Pair<String, String>> = listOf(
    "Modern Tower" to "Modern residential tower QR frame for a real estate office",
    "Dental Tooth" to "Clean tooth illustration QR frame for a dental clinic",
    "Modern Hospital" to "Hospital QR design with calm trustworthy clinical blue colors",
    "Sports Car" to "Dynamic sports car QR style with bold speed lines",
    "Natural Rose" to "Soft rose QR frame for a flower and gift shop",
    "From My Logo" to "Luxury QR design inspired by my company logo and brand colors",
)

data class StudioInput(
    val contentType: QrContentType = QrContentType.URL,
    val rawContent: String = "https://qrart.studio",
    val businessName: String = "",
    val category: BusinessCategory = BusinessCategory.CUSTOM,
    val creativePrompt: String = "",
    val paletteId: String = "emerald_studio",
    val customPrimaryHex: Int? = null,
    val customSecondaryHex: Int? = null,
    val customBackgroundHex: Int? = null,
    val preferredMode: IntegrationMode? = null,
    val logoPath: String? = null,
    val referenceImagePath: String? = null,
    val productImagePath: String? = null,
    val sketchImagePath: String? = null,
    val wifiInput: WifiPayloadInput = WifiPayloadInput(),
    val contactInput: ContactPayloadInput = ContactPayloadInput(),
    val socialInput: SocialPayloadInput = SocialPayloadInput(),
) {
    fun buildEncodedPayload(): String {
        val trimmed = rawContent.trim()
        return when (contentType) {
            QrContentType.URL -> {
                if (trimmed.isEmpty()) ""
                else if (trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true)
                ) trimmed
                else "https://$trimmed"
            }
            QrContentType.WIFI -> wifiInput.buildPayload()
            QrContentType.WHATSAPP -> {
                val digits = trimmed.filter { it.isDigit() }
                if (digits.isEmpty()) "" else "https://wa.me/$digits"
            }
            QrContentType.CONTACT -> contactInput.buildPayload()
            QrContentType.SOCIAL -> socialInput.buildPayload()
            QrContentType.PHONE -> {
                val clean = trimmed.filter { it.isDigit() || it == '+' }
                if (clean.isEmpty()) "" else "tel:$clean"
            }
            QrContentType.TEXT -> trimmed
        }
    }
}

data class ScanVerificationResult(
    val isFullSizeVerified: Boolean,
    val isPrintSizeVerified: Boolean,
    val decodedText: String?,
    val expectedText: String,
    val errorReasonAr: String? = null,
) {
    val isFullyVerified: Boolean
        get() = isFullSizeVerified && isPrintSizeVerified && decodedText == expectedText
}

data class QrDesignSpec(
    val id: String,
    val titleAr: String,
    val rationaleAr: String,
    val businessName: String,
    val categoryId: String,
    val creativePrompt: String,
    val contentPayload: String,
    val integrationMode: IntegrationMode,
    val motif: CreativeMotif,
    val moduleStyle: ModuleStyle,
    val backgroundStyle: BackgroundStyle,
    val primaryColor: Int,
    val secondaryColor: Int,
    val backgroundColor: Int,
    val cardAccentColor: Int,
    val logoPath: String? = null,
    val logoScale: Float = 0.16f,
    val referenceImagePath: String? = null,
    val referenceOpacity: Float = 0.14f,
    val errorCorrectionLevel: String = "H",
    val quietZoneModules: Int = 3,
    val variantSeed: Int = 0,
    val isFromStudio: Boolean = true,
    val isLocalTemplateEngine: Boolean = true,
    val savedDbId: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
)
