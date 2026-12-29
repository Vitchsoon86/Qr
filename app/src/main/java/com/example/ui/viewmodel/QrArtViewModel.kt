package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AuthResult
import com.example.data.CatalogItemEntity
import com.example.data.CommercialRepository
import com.example.data.OrderEntity
import com.example.data.PromoOfferEntity
import com.example.data.QrDesignEntity
import com.example.data.QrDesignRepository
import com.example.data.QrHistoryEntity
import com.example.data.UserAccountEntity
import com.example.engine.CreativeDesignEngine
import com.example.engine.LocalCreativeStudioEngine
import com.example.model.AppDestination
import com.example.model.BackgroundStyle
import com.example.model.BusinessCategory
import com.example.model.ColorPalettePreset
import com.example.model.ContactPayloadInput
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.PresetPalettes
import com.example.model.QrContentType
import com.example.model.QrDesignSpec
import com.example.model.ScanVerificationResult
import com.example.model.SocialPayloadInput
import com.example.model.StudioInput
import com.example.model.WifiPayloadInput
import com.example.payment.EgyptianPaymentProvider
import com.example.prefs.AppLanguage
import com.example.prefs.AppPreferences
import com.example.prefs.AppPrefsState
import com.example.qr.ArtisticQrRenderer
import com.example.qr.AssetStorageHelper
import com.example.qr.ExportOutcome
import com.example.qr.QrExportManager
import com.example.qr.QrScanVerifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RenderedProposal(
    val spec: QrDesignSpec,
    val bitmap: Bitmap?,
    val verification: ScanVerificationResult?,
    val isRendering: Boolean = false,
)

enum class AssetUploadSlot(val prefix: String, val labelAr: String, val labelEn: String) {
    LOGO("logo", "لوجو الشركة", "Company Logo"),
    REFERENCE("ref", "صورة مرجعية للشكل", "Reference Image"),
    PRODUCT("product", "صورة المنتج أو المبنى", "Product or Building"),
    SKETCH("sketch", "رسم توضيحي للفكرة", "Idea Sketch");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelAr
}

sealed interface ScanTesterState {
    data object Idle : ScanTesterState
    data object Scanning : ScanTesterState
    data class Decoded(val content: String, val bitmap: Bitmap) : ScanTesterState
    data class NotFound(val bitmap: Bitmap) : ScanTesterState
    data class Error(val messageAr: String) : ScanTesterState
}

data class QrArtUiState(
    val currentDestination: AppDestination = AppDestination.HOME,
    val studioInput: StudioInput = StudioInput(),
    val isGeneratingProposals: Boolean = false,
    val generationSeed: Int = 0,
    val proposals: List<RenderedProposal> = emptyList(),
    val selectedProposalIndex: Int = 0,
    val showPrintSizePreview: Boolean = false,
    val isExporting: Boolean = false,
    val lastExportOutcome: ExportOutcome.Success? = null,
    val libraryFilter: String = "all",
    val librarySearch: String = "",
    val scanTesterState: ScanTesterState = ScanTesterState.Idle,
    val validationErrorAr: String? = null,
) {
    val activeProposal: RenderedProposal?
        get() = proposals.getOrNull(selectedProposalIndex)
}

@OptIn(ExperimentalCoroutinesApi::class)
class QrArtViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = QrDesignRepository(db.qrDesignDao())
    private val historyDao = db.qrHistoryDao()
    private val appPrefs = AppPreferences(application)
    private val commercialRepository = CommercialRepository(
        userDao = db.userAccountDao(),
        catalogDao = db.catalogDao(),
        orderDao = db.orderDao(),
        promoDao = db.promoDao(),
    )
    private val designEngine: CreativeDesignEngine = LocalCreativeStudioEngine()

    private val _prefsState = MutableStateFlow(appPrefs.load())
    val prefsState: StateFlow<AppPrefsState> = _prefsState.asStateFlow()

    val historyItems: StateFlow<List<QrHistoryEntity>> = historyDao.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _lastCameraScannedPayload = MutableStateFlow<String?>(null)
    val lastCameraScannedPayload: StateFlow<String?> = _lastCameraScannedPayload.asStateFlow()

    private val _uiState = MutableStateFlow(QrArtUiState())
    val uiState: StateFlow<QrArtUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserAccountEntity?>(null)
    val currentUser: StateFlow<UserAccountEntity?> = _currentUser.asStateFlow()

    private val _authErrorAr = MutableStateFlow<String?>(null)
    val authErrorAr: StateFlow<String?> = _authErrorAr.asStateFlow()

    private val _checkoutItem = MutableStateFlow<CatalogItemEntity?>(null)
    val checkoutItem: StateFlow<CatalogItemEntity?> = _checkoutItem.asStateFlow()

    private val _lastOrderNotice = MutableStateFlow<String?>(null)
    val lastOrderNotice: StateFlow<String?> = _lastOrderNotice.asStateFlow()

    val savedDesigns: StateFlow<List<QrDesignEntity>> = _currentUser
        .flatMapLatest { user ->
            repository.designsForOwner(user?.id ?: 0L)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val catalogItems: StateFlow<List<CatalogItemEntity>> = commercialRepository.activeCatalog
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allCatalogForAdmin: StateFlow<List<CatalogItemEntity>> = commercialRepository.allCatalog
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allOrdersForAdmin: StateFlow<List<OrderEntity>> = commercialRepository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allUsersForAdmin: StateFlow<List<UserAccountEntity>> = commercialRepository.allUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allPromosForAdmin: StateFlow<List<PromoOfferEntity>> = commercialRepository.allPromos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val currentUserOrders: StateFlow<List<OrderEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else commercialRepository.ordersForUser(user.id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val confirmedItemIds: StateFlow<Set<Long>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else commercialRepository.confirmedItemIdsForUser(user.id)
        }
        .flatMapLatest { ids -> flowOf(ids.toSet()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet(),
        )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var activeUpdateJob: Job? = null

    init {
        appPrefs.recordActiveDay()
        _prefsState.value = appPrefs.load()
        viewModelScope.launch {
            commercialRepository.ensureSeedCatalogAndPromos()
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination, validationErrorAr = null) }
    }

    fun openStudioWithCategory(category: BusinessCategory, prefillPrompt: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                currentDestination = AppDestination.STUDIO,
                validationErrorAr = null,
                studioInput = state.studioInput.copy(
                    category = category,
                    creativePrompt = if (prefillPrompt && category != BusinessCategory.CUSTOM) {
                        category.samplePromptAr
                    } else if (state.studioInput.creativePrompt.isBlank() && category != BusinessCategory.CUSTOM) {
                        category.samplePromptAr
                    } else {
                        state.studioInput.creativePrompt
                    },
                    paletteId = category.defaultPaletteId,
                ),
            )
        }
    }

    fun openStudioFresh() {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.STUDIO,
                validationErrorAr = null,
            )
        }
    }

    fun updateContentType(type: QrContentType) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(contentType = type),
                validationErrorAr = null,
            )
        }
    }

    fun updateRawContent(value: String) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(rawContent = value),
                validationErrorAr = null,
            )
        }
    }

    fun updateWifiInput(transform: (WifiPayloadInput) -> WifiPayloadInput) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(wifiInput = transform(it.studioInput.wifiInput)),
                validationErrorAr = null,
            )
        }
    }

    fun updateContactInput(transform: (ContactPayloadInput) -> ContactPayloadInput) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(contactInput = transform(it.studioInput.contactInput)),
                validationErrorAr = null,
            )
        }
    }

    fun updateSocialInput(transform: (SocialPayloadInput) -> SocialPayloadInput) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(socialInput = transform(it.studioInput.socialInput)),
                validationErrorAr = null,
            )
        }
    }

    fun openStudioWithContentType(type: QrContentType) {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.STUDIO,
                validationErrorAr = null,
                studioInput = it.studioInput.copy(contentType = type),
            )
        }
    }

    fun updateBusinessName(value: String) {
        _uiState.update { it.copy(studioInput = it.studioInput.copy(businessName = value)) }
    }

    fun updateCategory(category: BusinessCategory) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(
                    category = category,
                    paletteId = category.defaultPaletteId,
                ),
            )
        }
    }

    fun updateCreativePrompt(prompt: String) {
        _uiState.update { it.copy(studioInput = it.studioInput.copy(creativePrompt = prompt)) }
    }

    fun selectPalette(preset: ColorPalettePreset) {
        _uiState.update {
            it.copy(
                studioInput = it.studioInput.copy(
                    paletteId = preset.id,
                    customPrimaryHex = null,
                    customSecondaryHex = null,
                    customBackgroundHex = null,
                ),
            )
        }
    }

    fun updatePreferredMode(mode: IntegrationMode?) {
        _uiState.update { it.copy(studioInput = it.studioInput.copy(preferredMode = mode)) }
    }

    fun importAsset(slot: AssetUploadSlot, uri: Uri) {
        viewModelScope.launch {
            val savedPath = AssetStorageHelper.importImageToInternalStorage(
                context = getApplication(),
                uri = uri,
                prefix = slot.prefix,
            )
            if (savedPath == null) {
                _messages.emit("تعذر قراءة الصورة المختارة. جرّب صورة أخرى.")
                return@launch
            }
            _uiState.update { state ->
                val input = state.studioInput
                val updated = when (slot) {
                    AssetUploadSlot.LOGO -> input.copy(logoPath = savedPath)
                    AssetUploadSlot.REFERENCE -> input.copy(referenceImagePath = savedPath)
                    AssetUploadSlot.PRODUCT -> input.copy(productImagePath = savedPath)
                    AssetUploadSlot.SKETCH -> input.copy(sketchImagePath = savedPath)
                }
                state.copy(studioInput = updated)
            }
            _messages.emit("تم إرفاق ${slot.labelAr} بنجاح")
        }
    }

    fun clearAsset(slot: AssetUploadSlot) {
        _uiState.update { state ->
            val input = state.studioInput
            val updated = when (slot) {
                AssetUploadSlot.LOGO -> input.copy(logoPath = null)
                AssetUploadSlot.REFERENCE -> input.copy(referenceImagePath = null)
                AssetUploadSlot.PRODUCT -> input.copy(productImagePath = null)
                AssetUploadSlot.SKETCH -> input.copy(sketchImagePath = null)
            }
            state.copy(studioInput = updated)
        }
    }

    fun generateThreeDesigns(incrementSeed: Boolean = false) {
        val currentInput = _uiState.value.studioInput
        val payload = currentInput.buildEncodedPayload()
        if (payload.isBlank()) {
            _uiState.update {
                it.copy(
                    validationErrorAr = if (languageIsEn()) {
                        "Please enter a valid URL, Wi-Fi name, contact, handle, phone, or text."
                    } else {
                        "يرجى إدخال رابط أو اسم شبكة أو رقم أو حساب أو نص صحيح لتحويله إلى QR."
                    },
                )
            }
            return
        }

        val nextSeed = if (incrementSeed) _uiState.value.generationSeed + 1 else _uiState.value.generationSeed
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingProposals = true,
                    generationSeed = nextSeed,
                    validationErrorAr = null,
                    lastExportOutcome = null,
                )
            }

            val specs = designEngine.generateThreeProposals(currentInput, nextSeed)
            val initialProposals = specs.map {
                RenderedProposal(spec = it, bitmap = null, verification = null, isRendering = true)
            }
            _uiState.update {
                it.copy(
                    proposals = initialProposals,
                    selectedProposalIndex = 0,
                    currentDestination = AppDestination.RESULTS_EDITOR,
                )
            }

            val renderedList = specs.map { spec ->
                val bmp = ArtisticQrRenderer.render(spec, widthPx = 900, heightPx = 1050)
                val verification = QrScanVerifier.verifyRenderedDesign(bmp, spec.contentPayload)
                RenderedProposal(
                    spec = spec,
                    bitmap = bmp,
                    verification = verification,
                    isRendering = false,
                )
            }

            _uiState.update {
                it.copy(
                    proposals = renderedList,
                    isGeneratingProposals = false,
                )
            }

            // Record free generation in local QR history + privacy-friendly aggregate counter
            appPrefs.incrementGenerated()
            _prefsState.value = appPrefs.load()
            historyDao.insertHistory(
                QrHistoryEntity(
                    direction = "generated",
                    contentType = currentInput.contentType.id,
                    title = currentInput.businessName.ifBlank { currentInput.category.labelAr },
                    payload = payload,
                    source = "studio",
                ),
            )
        }
    }

    fun selectProposal(index: Int) {
        if (index in _uiState.value.proposals.indices) {
            _uiState.update { it.copy(selectedProposalIndex = index, lastExportOutcome = null) }
        }
    }

    fun togglePrintSizePreview() {
        _uiState.update { it.copy(showPrintSizePreview = !it.showPrintSizePreview) }
    }

    fun updateActiveSpec(transform: (QrDesignSpec) -> QrDesignSpec) {
        val state = _uiState.value
        val index = state.selectedProposalIndex
        val current = state.proposals.getOrNull(index) ?: return
        val newSpec = transform(current.spec)

        activeUpdateJob?.cancel()
        activeUpdateJob = viewModelScope.launch {
            _uiState.update { s ->
                val updated = s.proposals.toMutableList()
                if (index in updated.indices) {
                    updated[index] = updated[index].copy(spec = newSpec, isRendering = true)
                }
                s.copy(proposals = updated, lastExportOutcome = null)
            }

            val bmp = ArtisticQrRenderer.render(newSpec, widthPx = 900, heightPx = 1050)
            val verification = QrScanVerifier.verifyRenderedDesign(bmp, newSpec.contentPayload)

            _uiState.update { s ->
                val updated = s.proposals.toMutableList()
                if (index in updated.indices) {
                    updated[index] = RenderedProposal(
                        spec = newSpec,
                        bitmap = bmp,
                        verification = verification,
                        isRendering = false,
                    )
                }
                s.copy(proposals = updated)
            }
        }
    }

    fun applyPaletteToActive(preset: ColorPalettePreset) {
        updateActiveSpec {
            it.copy(
                primaryColor = preset.primaryHex,
                secondaryColor = preset.secondaryHex,
                backgroundColor = preset.backgroundHex,
                cardAccentColor = preset.cardAccentHex,
            )
        }
    }

    fun cycleMotifForActiveDesign() {
        val all = CreativeMotif.entries
        updateActiveSpec { spec ->
            val next = all[(all.indexOf(spec.motif) + 1) % all.size]
            spec.copy(motif = next, titleAr = "${next.labelAr} (${spec.integrationMode.code})")
        }
    }

    fun updateModuleStyle(style: ModuleStyle) {
        updateActiveSpec { it.copy(moduleStyle = style) }
    }

    fun updateBackgroundStyle(style: BackgroundStyle) {
        updateActiveSpec { it.copy(backgroundStyle = style) }
    }

    fun updateIntegrationMode(mode: IntegrationMode) {
        updateActiveSpec { it.copy(integrationMode = mode) }
    }

    fun updateLogoScale(scale: Float) {
        updateActiveSpec { it.copy(logoScale = scale.coerceIn(0f, 0.22f)) }
    }

    fun autoFixActiveDesign() {
        updateActiveSpec { QrScanVerifier.buildAutoFixedSpec(it) }
        viewModelScope.launch {
            _messages.emit("تم تحسين التباين ومنطقة الأمان وإعادة اختبار المسح")
        }
    }

    fun saveActiveDesign() {
        val active = _uiState.value.activeProposal ?: return
        val ownerId = _currentUser.value?.id ?: 0L
        viewModelScope.launch {
            val isVerified = active.verification?.isFullyVerified == true
            val dbId = repository.saveDesign(active.spec, isVerified, ownerId)
            _uiState.update { state ->
                val idx = state.selectedProposalIndex
                val list = state.proposals.toMutableList()
                if (idx in list.indices) {
                    list[idx] = list[idx].copy(spec = list[idx].spec.copy(savedDbId = dbId))
                }
                state.copy(proposals = list)
            }
            val scopeLabel = if (ownerId == 0L) "في مساحة الضيف" else "في حسابك"
            _messages.emit(
                if (isVerified) "تم حفظ التصميم الموثّق $scopeLabel بنجاح"
                else "تم حفظ المسودة $scopeLabel (غير موثّقة للمسح بعد)",
            )
        }
    }

    fun openSavedDesignInEditor(entity: QrDesignEntity) {
        val spec = entity.toSpec()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentDestination = AppDestination.RESULTS_EDITOR,
                    selectedProposalIndex = 0,
                    lastExportOutcome = null,
                    proposals = listOf(
                        RenderedProposal(spec = spec, bitmap = null, verification = null, isRendering = true),
                    ),
                    studioInput = it.studioInput.copy(
                        rawContent = spec.contentPayload,
                        businessName = spec.businessName,
                        creativePrompt = spec.creativePrompt,
                        logoPath = spec.logoPath,
                        referenceImagePath = spec.referenceImagePath,
                    ),
                )
            }
            val bmp = ArtisticQrRenderer.render(spec, widthPx = 900, heightPx = 1050)
            val verification = QrScanVerifier.verifyRenderedDesign(bmp, spec.contentPayload)
            _uiState.update {
                it.copy(
                    proposals = listOf(
                        RenderedProposal(spec = spec, bitmap = bmp, verification = verification, isRendering = false),
                    ),
                )
            }
        }
    }

    fun deleteSavedDesign(id: Long) {
        val ownerId = _currentUser.value?.id ?: 0L
        viewModelScope.launch {
            repository.deleteDesignForOwner(id, ownerId)
            _messages.emit("تم حذف التصميم من المكتبة")
        }
    }

    fun exportActivePng() = runVerifiedExport { active ->
        val bmp = active.bitmap ?: return@runVerifiedExport ExportOutcome.Error("التصميم غير جاهز بعد.")
        QrExportManager.exportPng(getApplication(), active.spec, bmp)
    }

    fun exportActiveSvg() = runVerifiedExport { active ->
        QrExportManager.exportSvg(getApplication(), active.spec)
    }

    fun exportActivePdf() = runVerifiedExport { active ->
        val bmp = active.bitmap ?: return@runVerifiedExport ExportOutcome.Error("التصميم غير جاهز بعد.")
        QrExportManager.exportPrintPdf(getApplication(), active.spec, bmp)
    }

    private fun runVerifiedExport(action: suspend (RenderedProposal) -> ExportOutcome) {
        val active = _uiState.value.activeProposal ?: return
        val verification = active.verification
        if (verification == null || !verification.isFullyVerified) {
            viewModelScope.launch {
                _messages.emit("لا يمكن التنزيل كـ QR صالح قبل نجاح اختبار المسح. اضغط (تحسين الوضوح) أولًا.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val outcome = action(active)
            _uiState.update {
                it.copy(
                    isExporting = false,
                    lastExportOutcome = outcome as? ExportOutcome.Success,
                )
            }
            when (outcome) {
                is ExportOutcome.Success -> {
                    appPrefs.incrementExports()
                    _prefsState.value = appPrefs.load()
                    _messages.emit(outcome.messageAr)
                }
                is ExportOutcome.Error -> _messages.emit(outcome.messageAr)
            }
        }
    }

    fun shareLastExport() {
        val outcome = _uiState.value.lastExportOutcome ?: return
        val title = _uiState.value.activeProposal?.spec?.businessName.orEmpty().ifBlank { "تصميم QR Art AI" }
        runCatching {
            QrExportManager.launchShareSheet(
                context = getApplication(),
                file = outcome.shareFile,
                mimeType = outcome.mimeType,
                titleAr = title,
            )
        }.onFailure {
            viewModelScope.launch { _messages.emit("تعذر فتح نافذة المشاركة") }
        }
    }

    fun updateLibraryFilter(filter: String) {
        _uiState.update { it.copy(libraryFilter = filter) }
    }

    fun updateLibrarySearch(query: String) {
        _uiState.update { it.copy(librarySearch = query) }
    }

    fun scanExternalImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(scanTesterState = ScanTesterState.Scanning) }
            val bmp = AssetStorageHelper.decodeUriBitmap(getApplication(), uri, 1280)
            if (bmp == null) {
                _uiState.update {
                    it.copy(scanTesterState = ScanTesterState.Error("تعذر قراءة الصورة المختارة."))
                }
                return@launch
            }
            val decoded = QrScanVerifier.decodeAnyBitmap(bmp)
            _uiState.update {
                it.copy(
                    scanTesterState = if (!decoded.isNullOrEmpty()) {
                        ScanTesterState.Decoded(decoded, bmp)
                    } else {
                        ScanTesterState.NotFound(bmp)
                    },
                )
            }
        }
    }

    fun resetScanTester() {
        _uiState.update { it.copy(scanTesterState = ScanTesterState.Idle) }
    }

    // ---- Customer Accounts (Optional — never blocks basic free QR usage) ----
    fun clearAuthError() {
        _authErrorAr.value = null
    }

    fun registerCustomer(fullName: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            when (val result = commercialRepository.registerCustomer(fullName, email, phone, password)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _authErrorAr.value = null
                    _messages.emit("مرحبًا ${result.user.fullName}! تم إنشاء حسابك المحلي المنفصل بنجاح.")
                }
                is AuthResult.Error -> _authErrorAr.value = result.messageAr
            }
        }
    }

    fun loginCustomer(email: String, password: String) {
        viewModelScope.launch {
            when (val result = commercialRepository.loginCustomer(email, password)) {
                is AuthResult.Success -> {
                    _currentUser.value = result.user
                    _authErrorAr.value = null
                    _messages.emit("تم تسجيل الدخول إلى مساحة ${result.user.fullName}")
                }
                is AuthResult.Error -> _authErrorAr.value = result.messageAr
            }
        }
    }

    fun logoutCustomer() {
        _currentUser.value = null
        _lastOrderNotice.value = null
        viewModelScope.launch {
            _messages.emit("تم تسجيل الخروج — عدت إلى وضع الضيف المجاني")
        }
    }

    // ---- Store & One-Time Egyptian Payment Prep ----
    fun openCheckoutFor(item: CatalogItemEntity) {
        if (!item.isPremium || confirmedItemIds.value.contains(item.id)) {
            openCatalogItemInEditor(item)
            return
        }
        _lastOrderNotice.value = null
        _checkoutItem.value = item
    }

    fun dismissCheckout() {
        _checkoutItem.value = null
    }

    fun clearOrderNotice() {
        _lastOrderNotice.value = null
    }

    suspend fun previewPromoDiscount(code: String): PromoOfferEntity? =
        commercialRepository.findActivePromo(code)

    fun submitPendingOrder(
        item: CatalogItemEntity,
        provider: EgyptianPaymentProvider,
        promoCode: String,
    ) {
        val user = _currentUser.value
        if (user == null) {
            _checkoutItem.value = null
            navigateTo(AppDestination.ACCOUNT)
            viewModelScope.launch {
                _messages.emit("سجّل حسابًا أولًا لحفظ مشترياتك وطلباتك بأمان.")
            }
            return
        }
        viewModelScope.launch {
            val (_, prep) = commercialRepository.createPendingOrder(
                user = user,
                item = item,
                provider = provider,
                promoCodeInput = promoCode,
            )
            _checkoutItem.value = null
            _lastOrderNotice.value = prep.statusMessageAr
            _messages.emit("تم تسجيل الطلب المعلّق (${prep.orderReference}) دون محاكاة دفع")
        }
    }

    fun openCatalogItemInEditor(item: CatalogItemEntity) {
        val palette = PresetPalettes.find { it.id == item.paletteId } ?: PresetPalettes.first()
        val motif = CreativeMotif.entries.find { it.id == item.motifId } ?: CreativeMotif.CUSTOM_GEOMETRIC
        val mode = IntegrationMode.entries.find { it.id == item.integrationModeId } ?: IntegrationMode.BRAND_IDENTITY
        val moduleStyle = ModuleStyle.entries.find { it.id == item.moduleStyleId } ?: ModuleStyle.ROUNDED
        val bgStyle = BackgroundStyle.entries.find { it.id == item.backgroundStyleId } ?: BackgroundStyle.GRADIENT
        val payload = _uiState.value.studioInput.buildEncodedPayload().ifBlank { "https://qrart.studio" }
        val spec = QrDesignSpec(
            id = "cat_${item.id}",
            titleAr = item.titleAr,
            rationaleAr = item.descriptionAr,
            businessName = _uiState.value.studioInput.businessName.ifBlank { item.titleAr },
            categoryId = BusinessCategory.CUSTOM.id,
            creativePrompt = item.descriptionAr,
            contentPayload = payload,
            integrationMode = mode,
            motif = motif,
            moduleStyle = moduleStyle,
            backgroundStyle = bgStyle,
            primaryColor = palette.primaryHex,
            secondaryColor = palette.secondaryHex,
            backgroundColor = palette.backgroundHex,
            cardAccentColor = palette.cardAccentHex,
            errorCorrectionLevel = "H",
            quietZoneModules = 3,
            isFromStudio = true,
            isLocalTemplateEngine = true,
        )
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentDestination = AppDestination.RESULTS_EDITOR,
                    selectedProposalIndex = 0,
                    lastExportOutcome = null,
                    proposals = listOf(RenderedProposal(spec, null, null, isRendering = true)),
                )
            }
            val bmp = ArtisticQrRenderer.render(spec, 900, 1050)
            val verification = QrScanVerifier.verifyRenderedDesign(bmp, spec.contentPayload)
            _uiState.update {
                it.copy(proposals = listOf(RenderedProposal(spec, bmp, verification, isRendering = false)))
            }
        }
    }

    // ---- Admin Panel Actions ----
    fun adminAddCatalogItem(
        titleAr: String,
        descriptionAr: String,
        isPack: Boolean,
        isPremium: Boolean,
        priceEgp: Double,
        motif: CreativeMotif,
    ) {
        if (titleAr.isBlank()) return
        viewModelScope.launch {
            commercialRepository.addCatalogItem(
                CatalogItemEntity(
                    titleAr = titleAr.trim(),
                    descriptionAr = descriptionAr.trim().ifBlank { "تصميم QR فني متجه جاهز للطباعة." },
                    itemType = if (isPack) "pack" else "single",
                    isPremium = isPremium,
                    oneTimePriceEgp = if (isPremium) priceEgp.coerceAtLeast(1.0) else 0.0,
                    motifId = motif.id,
                    integrationModeId = IntegrationMode.INSIDE_SHAPE.id,
                    paletteId = "emerald_studio",
                    moduleStyleId = ModuleStyle.ROUNDED.id,
                    backgroundStyleId = BackgroundStyle.GRADIENT.id,
                    includedCount = if (isPack) 5 else 1,
                ),
            )
            _messages.emit("تمت إضافة العنصر إلى المتجر بنجاح")
        }
    }

    fun adminUpdateItemPricing(item: CatalogItemEntity, isPremium: Boolean, newPriceEgp: Double) {
        viewModelScope.launch {
            commercialRepository.updateCatalogItem(
                item.copy(
                    isPremium = isPremium,
                    oneTimePriceEgp = if (isPremium) newPriceEgp.coerceAtLeast(1.0) else 0.0,
                ),
            )
            _messages.emit("تم تحديث السعر ونوع التصميم")
        }
    }

    fun adminDeleteCatalogItem(id: Long) {
        viewModelScope.launch {
            commercialRepository.deleteCatalogItem(id)
            _messages.emit("تم حذف التصميم من المتجر")
        }
    }

    fun adminConfirmOrderManually(order: OrderEntity) {
        viewModelScope.launch {
            commercialRepository.updateOrderStatus(
                orderId = order.id,
                status = "confirmed",
                notes = "تم التأكيد اليدوي من الإدارة بعد استلام المبلغ الفعلي — تم فتح التصميم للعميل.",
            )
            _messages.emit("تم تأكيد الطلب ${order.orderReference} وفتح التصميم للعميل")
        }
    }

    fun adminRejectOrder(order: OrderEntity) {
        viewModelScope.launch {
            commercialRepository.updateOrderStatus(
                orderId = order.id,
                status = "rejected",
                notes = "تم رفض/إلغاء الطلب من الإدارة.",
            )
            _messages.emit("تم إلغاء الطلب ${order.orderReference}")
        }
    }

    fun adminAddPromo(code: String, titleAr: String, discountPercent: Int) {
        viewModelScope.launch {
            commercialRepository.addPromoOffer(code, titleAr, discountPercent)
            _messages.emit("تمت إضافة العرض الترويجي بنجاح")
        }
    }

    fun adminTogglePromo(promo: PromoOfferEntity) {
        viewModelScope.launch {
            commercialRepository.togglePromoActive(promo.id, !promo.isActive)
        }
    }

    fun adminDeletePromo(id: Long) {
        viewModelScope.launch {
            commercialRepository.deletePromo(id)
            _messages.emit("تم حذف العرض الترويجي")
        }
    }

    // ---- Bilingual Language, Privacy Consent, Local Analytics & Scan History ----
    fun setLanguage(language: AppLanguage) {
        appPrefs.setLanguage(language)
        _prefsState.value = appPrefs.load()
    }

    fun saveConsent(personalizedAds: Boolean) {
        appPrefs.setConsent(personalizedAds)
        _prefsState.value = appPrefs.load()
        viewModelScope.launch {
            _messages.emit(
                if (languageIsEn()) "Privacy & ad preference saved."
                else "تم حفظ تفضيلات الخصوصية والإعلانات.",
            )
        }
    }

    fun resetConsent() {
        appPrefs.resetConsent()
        _prefsState.value = appPrefs.load()
    }

    fun clearLocalAnalytics() {
        appPrefs.clearAnalytics()
        _prefsState.value = appPrefs.load()
        viewModelScope.launch {
            _messages.emit(
                if (languageIsEn()) "Local counters cleared."
                else "تم مسح الإحصائيات المحلية.",
            )
        }
    }

    fun recordExportStat() {
        appPrefs.incrementExports()
        _prefsState.value = appPrefs.load()
    }

    fun recordAdImpression() {
        appPrefs.incrementAdImpressions()
        _prefsState.value = appPrefs.load()
    }

    fun clearCrashLogs() {
        appPrefs.clearCrashLogs()
        _prefsState.value = appPrefs.load()
        viewModelScope.launch {
            _messages.emit(
                if (languageIsEn()) "Local crash log cleared."
                else "تم مسح سجل الأعطال المحلي.",
            )
        }
    }

    fun recordRewardedBonusAndRegenerate() {
        appPrefs.incrementRewardedBonus()
        _prefsState.value = appPrefs.load()
        generateThreeDesigns(incrementSeed = true)
    }

    fun onCameraQrScanned(rawValue: String) {
        val cleaned = rawValue.trim()
        if (cleaned.isEmpty() || cleaned == _lastCameraScannedPayload.value) return
        _lastCameraScannedPayload.value = cleaned
        viewModelScope.launch {
            val lower = cleaned.lowercase()
            val type = when {
                lower.startsWith("wifi:") -> "wifi"
                lower.startsWith("begin:vcard") -> "contact"
                lower.startsWith("https://wa.me/") -> "whatsapp"
                lower.startsWith("tel:") -> "phone"
                listOf(
                    "instagram.com",
                    "tiktok.com",
                    "facebook.com",
                    "youtube.com",
                    "youtu.be",
                    "x.com",
                    "twitter.com",
                    "linkedin.com",
                    "snapchat.com",
                ).any { lower.contains(it) } -> "social"
                lower.startsWith("http://") || lower.startsWith("https://") -> "url"
                else -> "text"
            }
            historyDao.insertHistory(
                QrHistoryEntity(
                    direction = "scanned",
                    contentType = type,
                    title = if (languageIsEn()) "Camera Scan ($type)" else "مسح بالكاميرا ($type)",
                    payload = cleaned,
                    source = "camera",
                ),
            )
            appPrefs.incrementScans()
            _prefsState.value = appPrefs.load()
        }
    }

    fun clearCameraScannedResult() {
        _lastCameraScannedPayload.value = null
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyDao.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyDao.clearAll()
            _messages.emit(
                if (languageIsEn()) "QR history cleared."
                else "تم مسح سجل QR بالكامل.",
            )
        }
    }

    fun openPayloadInStudio(payload: String) {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.STUDIO,
                studioInput = it.studioInput.copy(
                    contentType = QrContentType.TEXT,
                    rawContent = payload,
                ),
            )
        }
    }

    private fun languageIsEn(): Boolean = _prefsState.value.language == AppLanguage.EN
}
