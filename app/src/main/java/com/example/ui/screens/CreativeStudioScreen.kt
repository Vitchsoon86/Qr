package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BusinessCategory
import com.example.model.IntegrationMode
import com.example.model.PresetPalettes
import com.example.model.PromptInspirationChips
import com.example.model.PromptInspirationChipsEn
import com.example.model.QrContentType
import com.example.model.SocialPlatform
import com.example.ui.components.PaletteSwatchItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.ZeroCostTransparencyBanner
import com.example.ui.viewmodel.AssetUploadSlot
import com.example.ui.viewmodel.QrArtUiState
import com.example.ui.viewmodel.QrArtViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreativeStudioScreen(
    uiState: QrArtUiState,
    viewModel: QrArtViewModel,
    isEnglish: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val input = uiState.studioInput
    var activePickerSlot by remember { mutableStateOf(AssetUploadSlot.LOGO) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.importAsset(activePickerSlot, uri)
        }
    }

    val inspirationChips = if (isEnglish) PromptInspirationChipsEn else PromptInspirationChips

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = if (isEnglish) "Back" else "رجوع",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI CREATIVE QR STUDIO",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isEnglish) {
                            "Create QR from imagination — 3 free vector proposals"
                        } else {
                            "اصنع QR من خيالك — 3 اقتراحات متجهة مجانية"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Zero-cost banner
        item {
            ZeroCostTransparencyBanner(isEnglish = isEnglish)
        }

        // 1. Target Content / Specialized Forms (URL, Wi-Fi, WhatsApp, Contact, Social, Phone, Text)
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "1" else "١",
                title = if (isEnglish) {
                    "Content to encode into QR"
                } else {
                    "الرابط أو المحتوى المطلوب تحويله إلى QR"
                },
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QrContentType.entries) { type ->
                        FilterChip(
                            selected = input.contentType == type,
                            onClick = { viewModel.updateContentType(type) },
                            label = { Text(type.label(isEnglish)) },
                            modifier = Modifier.testTag("content_type_${type.id}"),
                        )
                    }
                }

                when (input.contentType) {
                    QrContentType.WIFI -> {
                        val wifi = input.wifiInput
                        OutlinedTextField(
                            value = wifi.ssid,
                            onValueChange = { s -> viewModel.updateWifiInput { it.copy(ssid = s) } },
                            label = { Text(if (isEnglish) "Network Name (SSID)" else "اسم الشبكة (SSID)") },
                            leadingIcon = { Icon(Icons.Outlined.Wifi, contentDescription = null) },
                            singleLine = true,
                            isError = uiState.validationErrorAr != null && wifi.ssid.isBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wifi_ssid_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        if (wifi.encryption != "nopass") {
                            OutlinedTextField(
                                value = wifi.password,
                                onValueChange = { p -> viewModel.updateWifiInput { it.copy(password = p) } },
                                label = { Text(if (isEnglish) "Wi-Fi Password" else "كلمة مرور الواي فاي") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wifi_password_input"),
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val options = listOf(
                                "WPA" to (if (isEnglish) "WPA/WPA2" else "WPA/WPA2"),
                                "WEP" to "WEP",
                                "nopass" to (if (isEnglish) "Open (No Password)" else "مفتوحة بدون كلمة مرور"),
                            )
                            items(options) { (code, label) ->
                                FilterChip(
                                    selected = wifi.encryption == code,
                                    onClick = { viewModel.updateWifiInput { it.copy(encryption = code) } },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("wifi_enc_$code"),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isEnglish) "Hidden network" else "شبكة مخفية (Hidden)",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Switch(
                                checked = wifi.hidden,
                                onCheckedChange = { h -> viewModel.updateWifiInput { it.copy(hidden = h) } },
                                modifier = Modifier.testTag("wifi_hidden_switch"),
                            )
                        }
                        if (uiState.validationErrorAr != null) {
                            Text(
                                text = uiState.validationErrorAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    QrContentType.CONTACT -> {
                        val contact = input.contactInput
                        OutlinedTextField(
                            value = contact.fullName,
                            onValueChange = { v -> viewModel.updateContactInput { it.copy(fullName = v) } },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم الكامل") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_name_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        OutlinedTextField(
                            value = contact.phone,
                            onValueChange = { v -> viewModel.updateContactInput { it.copy(phone = v) } },
                            label = { Text(if (isEnglish) "Phone Number" else "رقم الهاتف") },
                            leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_phone_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        OutlinedTextField(
                            value = contact.email,
                            onValueChange = { v -> viewModel.updateContactInput { it.copy(email = v) } },
                            label = { Text(if (isEnglish) "Email (optional)" else "البريد الإلكتروني (اختياري)") },
                            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_email_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        OutlinedTextField(
                            value = contact.company,
                            onValueChange = { v -> viewModel.updateContactInput { it.copy(company = v) } },
                            label = { Text(if (isEnglish) "Company / Clinic (optional)" else "الشركة أو العيادة (اختياري)") },
                            leadingIcon = { Icon(Icons.Outlined.Storefront, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_company_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        OutlinedTextField(
                            value = contact.website,
                            onValueChange = { v -> viewModel.updateContactInput { it.copy(website = v) } },
                            label = { Text(if (isEnglish) "Website (optional)" else "الموقع الإلكتروني (اختياري)") },
                            leadingIcon = { Icon(Icons.Outlined.Public, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_website_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        if (uiState.validationErrorAr != null) {
                            Text(
                                text = uiState.validationErrorAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    QrContentType.SOCIAL -> {
                        val social = input.socialInput
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SocialPlatform.entries) { platform ->
                                FilterChip(
                                    selected = social.platform == platform,
                                    onClick = { viewModel.updateSocialInput { it.copy(platform = platform) } },
                                    label = { Text(platform.label(isEnglish)) },
                                    modifier = Modifier.testTag("social_platform_${platform.id}"),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = social.handleOrUrl,
                            onValueChange = { v -> viewModel.updateSocialInput { it.copy(handleOrUrl = v) } },
                            label = {
                                Text(
                                    if (isEnglish) {
                                        "${social.platform.labelEn} username or full URL"
                                    } else {
                                        "اسم المستخدم في ${social.platform.labelAr} أو الرابط الكامل"
                                    },
                                )
                            },
                            placeholder = { Text("@${social.platform.handleHint}") },
                            leadingIcon = { Icon(Icons.Outlined.Public, contentDescription = null) },
                            singleLine = true,
                            isError = uiState.validationErrorAr != null,
                            supportingText = {
                                val preview = social.buildPayload()
                                when {
                                    uiState.validationErrorAr != null -> Text(uiState.validationErrorAr)
                                    preview.isNotBlank() -> Text(preview)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_handle_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }

                    else -> {
                        OutlinedTextField(
                            value = input.rawContent,
                            onValueChange = viewModel::updateRawContent,
                            label = { Text(input.contentType.hint(isEnglish)) },
                            leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) },
                            singleLine = input.contentType != QrContentType.TEXT,
                            isError = uiState.validationErrorAr != null,
                            supportingText = uiState.validationErrorAr?.let { err -> { Text(err) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_url_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }
                }
            }
        }

        // 2. Business Name & Open Activity Category
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "2" else "٢",
                title = if (isEnglish) {
                    "Business Name & Category (Open to Any Field)"
                } else {
                    "اسم النشاط والتصنيف (مفتوح لأي مجال)"
                },
            ) {
                OutlinedTextField(
                    value = input.businessName,
                    onValueChange = viewModel::updateBusinessName,
                    label = {
                        Text(
                            if (isEnglish) {
                                "e.g., Elite Real Estate, Smile Dental, Rose Shop..."
                            } else {
                                "مثال: مكتب النخبة العقاري، عيادة ابتسامة، محل ورد..."
                            },
                        )
                    },
                    leadingIcon = { Icon(Icons.Outlined.Storefront, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_business_name_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BusinessCategory.entries) { cat ->
                        FilterChip(
                            selected = input.category == cat,
                            onClick = { viewModel.updateCategory(cat) },
                            label = { Text(cat.label(isEnglish)) },
                            modifier = Modifier.testTag("studio_cat_${cat.id}"),
                        )
                    }
                }
            }
        }

        // 3. Large Creative Idea Prompt Box
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "3" else "٣",
                title = if (isEnglish) {
                    "Imagine Your QR Shape & Describe Your Idea"
                } else {
                    "تخيل شكل QR الخاص بك واكتب فكرتك"
                },
            ) {
                OutlinedTextField(
                    value = input.creativePrompt,
                    onValueChange = viewModel::updateCreativePrompt,
                    label = {
                        Text(
                            if (isEnglish) {
                                "Describe the shape, style, and mood you want..."
                            } else {
                                "صف الشكل، الأسلوب، والإحساس الذي تريده..."
                            },
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_prompt_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                Text(
                    text = if (isEnglish) "Quick ideas (tap to insert):" else "أمثلة سريعة (اضغط للإضافة):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    inspirationChips.forEach { (shortLabel, fullPrompt) ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { viewModel.updateCreativePrompt(fullPrompt) },
                            shape = RoundedCornerShape(50.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }

        // 4. Logo & Reference Image Uploads (Zero-permission Photo Picker)
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "4" else "٤",
                title = if (isEnglish) {
                    "Upload Logo or Reference Images (Optional)"
                } else {
                    "رفع اللوجو أو الصور المرجعية (اختياري)"
                },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val slots = listOf(
                        Triple(AssetUploadSlot.LOGO, input.logoPath, Icons.Outlined.AddPhotoAlternate),
                        Triple(AssetUploadSlot.REFERENCE, input.referenceImagePath, Icons.Outlined.Image),
                        Triple(AssetUploadSlot.PRODUCT, input.productImagePath, Icons.Outlined.Storefront),
                        Triple(AssetUploadSlot.SKETCH, input.sketchImagePath, Icons.Outlined.Draw),
                    )
                    slots.chunked(2).forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowSlots.forEach { (slot, path, icon) ->
                                AssetUploadCard(
                                    slot = slot,
                                    attachedPath = path,
                                    icon = icon,
                                    isEnglish = isEnglish,
                                    onPick = {
                                        activePickerSlot = slot
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    onClear = { viewModel.clearAsset(slot) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                Text(
                    text = if (isEnglish) {
                        "Your logo sits inside a protected center medallion, and reference images blend softly without reducing scannability."
                    } else {
                        "يتم استخدام اللوجو داخل دائرة محمية في وسط الرمز، وتُستخدم الصورة المرجعية كخلفية خفيفة دون التأثير على قابلية المسح."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 5. Color Palettes
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "5" else "٥",
                title = if (isEnglish) "Color Palette" else "اختيار الألوان",
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(PresetPalettes) { palette ->
                        PaletteSwatchItem(
                            preset = palette,
                            isSelected = input.paletteId == palette.id,
                            onClick = { viewModel.selectPalette(palette) },
                            isEnglish = isEnglish,
                        )
                    }
                }
            }
        }

        // 6. Integration Mode Selector (A / B / C or Auto Mix)
        item {
            StudioStepCard(
                stepNumber = if (isEnglish) "6" else "٦",
                title = if (isEnglish) "QR Integration Style" else "أسلوب دمج QR مع التصميم",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = input.preferredMode == null,
                        onClick = { viewModel.updatePreferredMode(null) },
                        label = { Text(if (isEnglish) "Smart Mix (A+B+C)" else "مزيج ذكي (A+B+C)") },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IntegrationMode.entries.forEach { mode ->
                        val selected = input.preferredMode == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.updatePreferredMode(mode) }
                                .testTag("mode_${mode.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode.code,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.title(isEnglish),
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = mode.subtitle(isEnglish),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Primary Generate Button (Ad-free core flow!)
        item {
            Button(
                onClick = { viewModel.generateThreeDesigns(incrementSeed = false) },
                enabled = !uiState.isGeneratingProposals,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_three_designs_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                if (uiState.isGeneratingProposals) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(if (isEnglish) "Generating & verifying 3 designs..." else "جارٍ توليد وفحص 3 تصميمات...")
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Generate 3 Designs" else "إنشاء 3 تصميمات",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StudioStepCard(
    stepNumber: String,
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(title = "$stepNumber. $title")
            content()
        }
    }
}

@Composable
private fun AssetUploadCard(
    slot: AssetUploadSlot,
    attachedPath: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isEnglish: Boolean,
    onPick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasFile = !attachedPath.isNullOrBlank()
    val slotLabel = slot.label(isEnglish)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPick)
            .testTag("upload_${slot.prefix}"),
        shape = RoundedCornerShape(14.dp),
        color = if (hasFile) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            1.dp,
            if (hasFile) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (hasFile) Icons.Outlined.CheckCircle else icon,
                contentDescription = slotLabel,
                tint = if (hasFile) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = slotLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (hasFile) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (hasFile) {
                        if (isEnglish) "Attached ✓" else "تم الإرفاق ✓"
                    } else {
                        if (isEnglish) "Tap to pick" else "اضغط للاختيار"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (hasFile) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = if (isEnglish) "Remove $slotLabel" else "إزالة $slotLabel",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
