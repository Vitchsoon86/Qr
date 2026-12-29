package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.localization.UiStrings
import com.example.model.BackgroundStyle
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.PresetPalettes
import com.example.ui.components.PaletteSwatchItem
import com.example.ui.components.ScanVerificationBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonTint
import com.example.ui.viewmodel.QrArtUiState
import com.example.ui.viewmodel.QrArtViewModel

@Composable
fun StudioResultsEditorScreen(
    uiState: QrArtUiState,
    viewModel: QrArtViewModel,
    strings: UiStrings,
    isEnglish: Boolean,
    personalizedAdsAllowed: Boolean = false,
    onAdImpression: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val activity = context as? Activity
    val active = uiState.activeProposal
    val isVerified = active?.verification?.isFullyVerified == true

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("results_back_button")) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = strings.backLabel)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) "Preview & Edit Designs" else "معاينة التصميمات والتحرير",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = if (isEnglish) {
                            "Pick your favorite proposal and fine-tune before exporting"
                        } else {
                            "اختر التصميم الأنسب وعدّله بحرية قبل التصدير"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { viewModel.generateThreeDesigns(incrementSeed = true) },
                    modifier = Modifier.testTag("regenerate_all_button"),
                ) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = if (isEnglish) "Regenerate 3 designs" else "توليد 3 اقتراحات جديدة",
                    )
                }
            }
        }

        // Proposal selector strip
        if (uiState.proposals.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(uiState.proposals) { index, proposal ->
                        val selected = index == uiState.selectedProposalIndex
                        Surface(
                            modifier = Modifier
                                .width(172.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { viewModel.selectProposal(index) }
                                .testTag("proposal_card_$index"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(6f / 7f)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (proposal.bitmap != null) {
                                        Image(
                                            bitmap = proposal.bitmap.asImageBitmap(),
                                            contentDescription = proposal.spec.motif.label(isEnglish),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                                Text(
                                    text = if (isEnglish) {
                                        "${proposal.spec.motif.labelEn} (${proposal.spec.integrationMode.code})"
                                    } else {
                                        proposal.spec.titleAr
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = proposal.spec.integrationMode.title(isEnglish),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Large Selected Design Preview + Real ZXing Scan Verification
        if (active != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ScanVerificationBadge(
                            verification = active.verification,
                            isRendering = active.isRendering,
                            isEnglish = isEnglish,
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (uiState.showPrintSizePreview) 82.dp else 8.dp)
                                .aspectRatio(6f / 7f),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (active.bitmap != null) {
                                Image(
                                    bitmap = active.bitmap.asImageBitmap(),
                                    contentDescription = active.spec.motif.label(isEnglish),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(16.dp)),
                                )
                            } else {
                                CircularProgressIndicator()
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEnglish) {
                                        "${active.spec.motif.labelEn} (${active.spec.integrationMode.code})"
                                    } else {
                                        active.spec.titleAr
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (isEnglish) {
                                        active.spec.integrationMode.subtitleEn
                                    } else {
                                        active.spec.rationaleAr
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(
                                onClick = viewModel::togglePrintSizePreview,
                                modifier = Modifier.testTag("print_size_toggle"),
                            ) {
                                Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (uiState.showPrintSizePreview) {
                                        if (isEnglish) "Large" else "حجم كبير"
                                    } else {
                                        if (isEnglish) "Print Size" else "حجم طباعة"
                                    },
                                )
                            }
                        }

                        // Decoded Payload Match Check
                        if (active.verification != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isVerified) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    ErrorCrimsonTint
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (isVerified) {
                                            if (isEnglish) {
                                                "Decoded payload verified by ZXing (exact match):"
                                            } else {
                                                "الرابط المستخرج من الفحص الفعلي (مطابق):"
                                            }
                                        } else {
                                            if (isEnglish) {
                                                "Scan verification failed — tap Auto-Fix Clarity below."
                                            } else {
                                                active.verification.errorReasonAr ?: "تعذر التحقق من صحة الرمز."
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isVerified) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            ErrorCrimson
                                        },
                                    )
                                    Text(
                                        text = active.verification.decodedText ?: "—",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (active.verification != null && !isVerified) {
                            Button(
                                onClick = viewModel::autoFixActiveDesign,
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auto_fix_clarity_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Outlined.AutoFixHigh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (isEnglish) "Auto-Fix Clarity & Re-Verify" else "تحسين الوضوح وإعادة اختبار المسح",
                                )
                            }
                        }
                    }
                }
            }

            // Export & Save Actions (Stats tracked strictly on real ExportOutcome.Success in ViewModel)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(
                            title = if (isEnglish) "Save & Export" else "الحفظ والتنزيل",
                            subtitle = if (isVerified) {
                                if (isEnglish) {
                                    "Verified — PNG, SVG, and print PDF exports unlocked"
                                } else {
                                    "تم التحقق — جميع صيغ التصدير متاحة الآن"
                                }
                            } else {
                                if (isEnglish) {
                                    "Exports stay paused until scan verification succeeds"
                                } else {
                                    "التنزيل متوقف لحين نجاح اختبار المسح الفعلي"
                                }
                            },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = viewModel::saveActiveDesign,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_design_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Save" else "حفظ التصميم")
                            }
                            if (uiState.lastExportOutcome != null) {
                                OutlinedButton(
                                    onClick = viewModel::shareLastExport,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_export_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEnglish) "Share File" else "مشاركة الملف")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.exportActivePng()
                                    AdManager.showInterstitialAtTransition(
                                        activity = activity,
                                        personalizedAdsAllowed = personalizedAdsAllowed,
                                        onAdImpression = onAdImpression,
                                    )
                                },
                                enabled = isVerified && !uiState.isExporting,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_png_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PNG")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.exportActiveSvg()
                                    AdManager.showInterstitialAtTransition(
                                        activity = activity,
                                        personalizedAdsAllowed = personalizedAdsAllowed,
                                        onAdImpression = onAdImpression,
                                    )
                                },
                                enabled = isVerified && !uiState.isExporting,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_svg_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SVG")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.exportActivePdf()
                                    AdManager.showInterstitialAtTransition(
                                        activity = activity,
                                        personalizedAdsAllowed = personalizedAdsAllowed,
                                        onAdImpression = onAdImpression,
                                    )
                                },
                                enabled = isVerified && !uiState.isExporting,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_pdf_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isEnglish) "PDF" else "PDF طباعة")
                            }
                        }

                        // Optional Rewarded Ad for bonus creative variations (disclosed clearly, never blocks free use)
                        OutlinedButton(
                            onClick = {
                                AdManager.showOptionalRewardedAd(
                                    activity = activity,
                                    personalizedAdsAllowed = personalizedAdsAllowed,
                                    onAdImpression = onAdImpression,
                                    onRewardEarned = { viewModel.recordRewardedBonusAndRegenerate() },
                                    onUnavailable = { viewModel.generateThreeDesigns(incrementSeed = true) },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rewarded_bonus_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.rewardButtonLabel)
                        }
                    }
                }
            }

            // Live Interactive Controls
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SectionHeader(
                            title = if (isEnglish) "Live Customization" else "أدوات التعديل المباشر",
                            trailing = {
                                Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                        )

                        OutlinedButton(
                            onClick = viewModel::cycleMotifForActiveDesign,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_new_shape_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isEnglish) {
                                    "Try another shape (Current: ${active.spec.motif.labelEn})"
                                } else {
                                    "طلب شكل فني جديد (الحالي: ${active.spec.motif.labelAr})"
                                },
                            )
                        }

                        Text(if (isEnglish) "Integration Style" else "أسلوب الدمج", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IntegrationMode.entries) { mode ->
                                FilterChip(
                                    selected = active.spec.integrationMode == mode,
                                    onClick = { viewModel.updateIntegrationMode(mode) },
                                    label = { Text("${mode.code}: ${mode.title(isEnglish)}") },
                                )
                            }
                        }

                        Text(if (isEnglish) "Color Palette" else "تغيير الألوان", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PresetPalettes) { palette ->
                                PaletteSwatchItem(
                                    preset = palette,
                                    isSelected = active.spec.primaryColor == palette.primaryHex &&
                                        active.spec.secondaryColor == palette.secondaryHex,
                                    onClick = { viewModel.applyPaletteToActive(palette) },
                                    isEnglish = isEnglish,
                                )
                            }
                        }

                        Text(if (isEnglish) "QR Module Shape" else "شكل وحدات QR", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ModuleStyle.entries) { style ->
                                FilterChip(
                                    selected = active.spec.moduleStyle == style,
                                    onClick = { viewModel.updateModuleStyle(style) },
                                    label = { Text(style.label(isEnglish)) },
                                )
                            }
                        }

                        Text(if (isEnglish) "Background Style" else "تغيير الخلفية", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BackgroundStyle.entries) { bg ->
                                FilterChip(
                                    selected = active.spec.backgroundStyle == bg,
                                    onClick = { viewModel.updateBackgroundStyle(bg) },
                                    label = { Text(bg.label(isEnglish)) },
                                )
                            }
                        }

                        if (!active.spec.logoPath.isNullOrBlank()) {
                            Column {
                                Text(
                                    text = if (isEnglish) {
                                        "Center Logo Size: ${(active.spec.logoScale * 100).toInt()}%"
                                    } else {
                                        "حجم اللوجو في المنتصف: ${(active.spec.logoScale * 100).toInt()}%"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Slider(
                                    value = active.spec.logoScale,
                                    onValueChange = viewModel::updateLogoScale,
                                    valueRange = 0f..0.22f,
                                    modifier = Modifier.testTag("logo_scale_slider"),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.studioInput.creativePrompt,
                            onValueChange = viewModel::updateCreativePrompt,
                            label = {
                                Text(
                                    if (isEnglish) {
                                        "Edit prompt & regenerate 3 fresh designs"
                                    } else {
                                        "عدّل الوصف وأعد توليد 3 تصميمات جديدة"
                                    },
                                )
                            },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        )
                        Button(
                            onClick = { viewModel.generateThreeDesigns(incrementSeed = true) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEnglish) "Regenerate With Updated Prompt" else "إعادة التوليد بالوصف المعدّل")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
