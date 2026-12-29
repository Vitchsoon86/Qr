package com.example.data

import com.example.model.BackgroundStyle
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.payment.EgyptianPaymentGateway
import com.example.payment.EgyptianPaymentProvider
import com.example.payment.PaymentPrepRequest
import com.example.payment.PaymentPrepResult
import com.example.payment.PendingEgyptianPaymentGateway
import com.example.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data class Success(val user: UserAccountEntity) : AuthResult
    data class Error(val messageAr: String) : AuthResult
}

data class SalesSummary(
    val confirmedRevenueEgp: Double,
    val pendingRevenueEgp: Double,
    val confirmedOrdersCount: Int,
    val pendingOrdersCount: Int,
    val totalCustomersCount: Int,
)

class CommercialRepository(
    private val userDao: UserAccountDao,
    private val catalogDao: CatalogDao,
    private val orderDao: OrderDao,
    private val promoDao: PromoDao,
    private val paymentGateway: EgyptianPaymentGateway = PendingEgyptianPaymentGateway(),
) {
    val activeCatalog: Flow<List<CatalogItemEntity>> = catalogDao.getActiveItems()
    val allCatalog: Flow<List<CatalogItemEntity>> = catalogDao.getAllItems()
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val allUsers: Flow<List<UserAccountEntity>> = userDao.getAllUsers()
    val allPromos: Flow<List<PromoOfferEntity>> = promoDao.getAllPromos()

    fun ordersForUser(userId: Long): Flow<List<OrderEntity>> = orderDao.getOrdersForUser(userId)

    fun confirmedItemIdsForUser(userId: Long): Flow<List<Long>> =
        orderDao.getConfirmedItemIdsForUser(userId)

    suspend fun ensureSeedCatalogAndPromos() {
        if (catalogDao.countItems() == 0) {
            val defaults = listOf(
                CatalogItemEntity(
                    titleAr = "QR قياسي مجاني",
                    descriptionAr = "تصميم QR أساسي نقي بألوان مخصصة وتحميل PNG وSVG مجانًا بدون تسجيل.",
                    itemType = "single",
                    isPremium = false,
                    oneTimePriceEgp = 0.0,
                    motifId = CreativeMotif.CUSTOM_GEOMETRIC.id,
                    integrationModeId = IntegrationMode.BRAND_IDENTITY.id,
                    paletteId = "emerald_studio",
                    moduleStyleId = ModuleStyle.SQUARE.id,
                    backgroundStyleId = BackgroundStyle.SOLID.id,
                    includedCount = 1,
                ),
                CatalogItemEntity(
                    titleAr = "برج العقارات الفاخر",
                    descriptionAr = "تصميم فني معماري على شكل برج سكني حديث مناسب لمكاتب العقارات والمقاولات.",
                    itemType = "single",
                    isPremium = true,
                    oneTimePriceEgp = 79.0,
                    motifId = CreativeMotif.TOWER.id,
                    integrationModeId = IntegrationMode.INSIDE_SHAPE.id,
                    paletteId = "architect_gold",
                    moduleStyleId = ModuleStyle.ROUNDED.id,
                    backgroundStyleId = BackgroundStyle.GRADIENT.id,
                    includedCount = 1,
                ),
                CatalogItemEntity(
                    titleAr = "إطار عيادة الأسنان الطبي",
                    descriptionAr = "رمز QR حقيقي داخل رسمة سن طبية بألوان بيضاء وزرقاء موثوقة للطباعة.",
                    itemType = "single",
                    isPremium = true,
                    oneTimePriceEgp = 69.0,
                    motifId = CreativeMotif.TOOTH.id,
                    integrationModeId = IntegrationMode.INSIDE_SHAPE.id,
                    paletteId = "medical_azure",
                    moduleStyleId = ModuleStyle.ROUNDED.id,
                    backgroundStyleId = BackgroundStyle.GRADIENT.id,
                    includedCount = 1,
                ),
                CatalogItemEntity(
                    titleAr = "سيارة رياضية ديناميكية",
                    descriptionAr = "تصميم جريء لمعارض السيارات ومراكز العناية بالسيارات بخطوط سرعة متجهة.",
                    itemType = "single",
                    isPremium = true,
                    oneTimePriceEgp = 89.0,
                    motifId = CreativeMotif.SPORTS_CAR.id,
                    integrationModeId = IntegrationMode.INTEGRATED_ART.id,
                    paletteId = "carbon_crimson",
                    moduleStyleId = ModuleStyle.DIAMOND.id,
                    backgroundStyleId = BackgroundStyle.PATTERN.id,
                    includedCount = 1,
                ),
                CatalogItemEntity(
                    titleAr = "باقة ورد وهدايا ملكية",
                    descriptionAr = "تصميم ناعم مزين ببتلات الورد وأوراق طبيعية لمحلات الورود والمناسبات.",
                    itemType = "single",
                    isPremium = true,
                    oneTimePriceEgp = 59.0,
                    motifId = CreativeMotif.ROSE.id,
                    integrationModeId = IntegrationMode.INTEGRATED_ART.id,
                    paletteId = "botanical_rose",
                    moduleStyleId = ModuleStyle.DOTS.id,
                    backgroundStyleId = BackgroundStyle.GRADIENT.id,
                    includedCount = 1,
                ),
                CatalogItemEntity(
                    titleAr = "باقة الأعمال والعقارات (5 تصاميم)",
                    descriptionAr = "شراء لمرة واحدة يمنحك مجموعة معمارية وتجارية فاخرة — بدون أي اشتراك شهري.",
                    itemType = "pack",
                    isPremium = true,
                    oneTimePriceEgp = 249.0,
                    motifId = CreativeMotif.TOWER.id,
                    integrationModeId = IntegrationMode.BRAND_IDENTITY.id,
                    paletteId = "royal_navy",
                    moduleStyleId = ModuleStyle.ROUNDED.id,
                    backgroundStyleId = BackgroundStyle.PATTERN.id,
                    includedCount = 5,
                ),
                CatalogItemEntity(
                    titleAr = "باقة العيادات والصحة (4 تصاميم)",
                    descriptionAr = "تشمل تصاميم الأسنان والمستشفيات والهوية الطبية الجاهزة للطباعة (دفع مرة واحدة).",
                    itemType = "pack",
                    isPremium = true,
                    oneTimePriceEgp = 199.0,
                    motifId = CreativeMotif.HOSPITAL.id,
                    integrationModeId = IntegrationMode.INSIDE_SHAPE.id,
                    paletteId = "medical_azure",
                    moduleStyleId = ModuleStyle.ROUNDED.id,
                    backgroundStyleId = BackgroundStyle.GRADIENT.id,
                    includedCount = 4,
                ),
            )
            defaults.forEach { catalogDao.upsertItem(it) }
        }

        if (promoDao.countPromos() == 0) {
            promoDao.upsertPromo(
                PromoOfferEntity(
                    code = "LAUNCH20",
                    titleAr = "خصم إطلاق المتجر 20%",
                    discountPercent = 20,
                    isActive = true,
                ),
            )
        }
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return AuthResult.Error("يرجى إدخال الاسم بالكامل.")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthResult.Error("يرجى إدخال بريد إلكتروني صحيح.")
        }
        if (password.length < 6) {
            return AuthResult.Error("كلمة المرور يجب أن تكون 6 أحرف على الأقل.")
        }
        if (userDao.findByEmail(cleanEmail) != null) {
            return AuthResult.Error("هذا البريد الإلكتروني مسجل بالفعل.")
        }

        val hashed = PasswordHasher.hashNew(password)
        val user = UserAccountEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = phone.trim(),
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = "customer",
        )
        val id = userDao.insertUser(user)
        return AuthResult.Success(user.copy(id = id))
    }

    suspend fun loginCustomer(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("يرجى إدخال البريد الإلكتروني وكلمة المرور.")
        }
        val user = userDao.findByEmail(cleanEmail)
            ?: return AuthResult.Error("لا يوجد حساب مسجل بهذا البريد الإلكتروني.")
        val ok = PasswordHasher.verify(password, user.passwordHash, user.passwordSalt)
        return if (ok) AuthResult.Success(user)
        else AuthResult.Error("كلمة المرور غير صحيحة.")
    }

    suspend fun findActivePromo(code: String): PromoOfferEntity? {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return null
        return promoDao.findActiveByCode(trimmed)
    }

    suspend fun createPendingOrder(
        user: UserAccountEntity,
        item: CatalogItemEntity,
        provider: EgyptianPaymentProvider,
        promoCodeInput: String,
    ): Pair<OrderEntity, PaymentPrepResult> {
        val promo = findActivePromo(promoCodeInput)
        val discountPercent = promo?.discountPercent?.coerceIn(0, 90) ?: 0
        val discountEgp = item.oneTimePriceEgp * (discountPercent / 100.0)
        val finalPrice = (item.oneTimePriceEgp - discountEgp).coerceAtLeast(0.0)

        val prep = paymentGateway.prepareOrder(
            PaymentPrepRequest(
                itemTitle = item.titleAr,
                finalPriceEgp = finalPrice,
                provider = provider,
                customerEmail = user.email,
            ),
        )

        val entity = OrderEntity(
            orderReference = prep.orderReference,
            userId = user.id,
            customerName = user.fullName,
            customerEmail = user.email,
            catalogItemId = item.id,
            catalogItemTitle = item.titleAr,
            itemType = item.itemType,
            originalPriceEgp = item.oneTimePriceEgp,
            discountEgp = discountEgp,
            finalPriceEgp = finalPrice,
            promoCode = promo?.code,
            paymentProvider = provider.id,
            status = prep.initialStatus,
            notes = prep.statusMessageAr,
        )
        val orderId = orderDao.insertOrder(entity)
        return Pair(entity.copy(id = orderId), prep)
    }

    // Admin mutations
    suspend fun addCatalogItem(item: CatalogItemEntity) = catalogDao.upsertItem(item)
    suspend fun updateCatalogItem(item: CatalogItemEntity) = catalogDao.updateItem(item)
    suspend fun deleteCatalogItem(id: Long) = catalogDao.deleteById(id)

    suspend fun updateOrderStatus(orderId: Long, status: String, notes: String) {
        orderDao.updateOrderStatus(orderId, status, notes, System.currentTimeMillis())
    }

    suspend fun addPromoOffer(code: String, titleAr: String, discountPercent: Int) {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.isEmpty() || titleAr.isBlank()) return
        promoDao.upsertPromo(
            PromoOfferEntity(
                code = cleanCode,
                titleAr = titleAr.trim(),
                discountPercent = discountPercent.coerceIn(1, 90),
                isActive = true,
            ),
        )
    }

    suspend fun togglePromoActive(id: Long, isActive: Boolean) = promoDao.setActive(id, isActive)
    suspend fun deletePromo(id: Long) = promoDao.deleteById(id)

    companion object {
        fun computeSalesSummary(
            orders: List<OrderEntity>,
            users: List<UserAccountEntity>,
        ): SalesSummary {
            val confirmed = orders.filter { it.status == "confirmed" }
            val pending = orders.filter { it.status == "pending_gateway" || it.status == "awaiting_transfer" }
            return SalesSummary(
                confirmedRevenueEgp = confirmed.sumOf { it.finalPriceEgp },
                pendingRevenueEgp = pending.sumOf { it.finalPriceEgp },
                confirmedOrdersCount = confirmed.size,
                pendingOrdersCount = pending.size,
                totalCustomersCount = users.size,
            )
        }
    }
}
