package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdNativeCardSlot
import com.example.data.QrDesignEntity
import com.example.localization.UiStrings
import com.example.model.AppDestination
import com.example.model.BusinessCategory
import com.example.model.QrContentType
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioBadgePill
import com.example.ui.components.ZeroCostTransparencyBanner
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.VerifiedGreen

@Composable
fun HomeScreen(
    savedDesigns: List<QrDesignEntity>,
    strings: UiStrings,
    isEnglish: Boolean,
    personalizedAdsAllowed: Boolean,
    onAdImpression: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenQuickGenerator: (QrContentType) -> Unit,
    onSelectCategory: (BusinessCategory) -> Unit,
    onOpenSavedDesign: (QrDesignEntity) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val verifiedCount = savedDesigns.count { it.isVerified }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightInk,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode2,
                                contentDescription = "QR Art AI",
                                tint = EmeraldBright,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "QR ART AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.brandTagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StudioBadgePill(label = strings.freeModelBadge)
            }
        }

        // Hero Banner Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MidnightInk,
                tonalElevation = 4.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.studio_hero_banner_1798576021773),
                        contentDescription = strings.brandTagline,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(248.dp),
                        alpha = 0.42f,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(248.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MidnightInk.copy(alpha = 0.35f),
                                        MidnightInk.copy(alpha = 0.88f),
                                        MidnightInk.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = EmeraldPrimary.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "AI CREATIVE QR STUDIO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Text(
                            text = strings.heroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = strings.heroSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.84f),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onOpenStudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("create_qr_from_imagination_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.createFromImagination,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        // Quick Stats & Scan Tester Shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard(
                    label = strings.savedDesignsTitle,
                    value = "${savedDesigns.size}",
                    icon = Icons.Outlined.QrCode2,
                    tint = EmeraldPrimary,
                    onClick = { onNavigate(AppDestination.LIBRARY) },
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = strings.verifiedStatLabel,
                    value = "$verifiedCount",
                    icon = Icons.Outlined.Verified,
                    tint = VerifiedGreen,
                    onClick = { onNavigate(AppDestination.LIBRARY) },
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = strings.cameraScanTitle,
                    value = "QR",
                    icon = Icons.Outlined.QrCodeScanner,
                    tint = GoldAccent,
                    onClick = { onNavigate(AppDestination.SCAN_TESTER) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Everyday Generators (Wi-Fi, WhatsApp, Contact, Social, Website)
        item {
            SectionHeader(title = strings.quickGeneratorsTitle)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val quickTypes = listOf(
                    Triple(QrContentType.WIFI, strings.wifiTitle, Icons.Outlined.Wifi),
                    Triple(QrContentType.WHATSAPP, strings.whatsappTitle, Icons.Outlined.Chat),
                    Triple(QrContentType.CONTACT, strings.contactTitle, Icons.Outlined.ContactPhone),
                    Triple(QrContentType.SOCIAL, strings.socialTitle, Icons.Outlined.Public),
                    Triple(QrContentType.URL, strings.urlTitle, Icons.Outlined.Link),
                )
                items(quickTypes) { (type, label, icon) ->
                    Surface(
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenQuickGenerator(type) }
                            .testTag("quick_gen_${type.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Policy-compliant Native Ad Card (never simulates clicks, clear Ad badge)
        item {
            AdNativeCardSlot(
                personalizedAdsAllowed = personalizedAdsAllowed,
                labelAd = strings.adLabel,
                onAdImpression = onAdImpression,
            )
        }

        // Featured Custom Open Activity Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectCategory(BusinessCategory.CUSTOM) }
                    .testTag("custom_activity_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = strings.customActivityTitle,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.customActivityTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.customActivitySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Existing Categories Grid
        item {
            SectionHeader(
                title = strings.categoriesSectionTitle,
                subtitle = strings.categoriesSectionSubtitle,
            )
        }

        item {
            val quickCategories = BusinessCategory.entries.filter { it != BusinessCategory.CUSTOM }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickCategories.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { cat ->
                            CategoryQuickCard(
                                category = cat,
                                isEnglish = isEnglish,
                                onClick = { onSelectCategory(cat) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Recent Saved Designs
        if (savedDesigns.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.recentDesignsTitle,
                    trailing = {
                        TextButton(onClick = { onNavigate(AppDestination.LIBRARY) }) {
                            Text(strings.viewAllLabel)
                        }
                    },
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(savedDesigns.take(6), key = { it.id }) { item ->
                        RecentDesignCard(
                            entity = item,
                            onClick = { onOpenSavedDesign(item) },
                        )
                    }
                }
            }
        }

        // Zero-cost transparent notice
        item {
            ZeroCostTransparencyBanner(isEnglish = isEnglish)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = tint.copy(alpha = 0.14f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryQuickCard(
    category: BusinessCategory,
    isEnglish: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = category.label(isEnglish)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentDesignCard(
    entity: QrDesignEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(entity.secondaryColor)),
                )
                Icon(
                    imageVector = if (entity.isVerified) Icons.Outlined.Verified else Icons.Outlined.QrCode2,
                    contentDescription = null,
                    tint = if (entity.isVerified) VerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = entity.businessName.ifBlank { entity.titleAr },
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entity.contentPayload,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun categoryIcon(category: BusinessCategory): ImageVector = when (category) {
    BusinessCategory.CUSTOM -> Icons.Outlined.EditNote
    BusinessCategory.REAL_ESTATE, BusinessCategory.CONTRACTING -> Icons.Outlined.Apartment
    BusinessCategory.DENTAL -> Icons.Outlined.MedicalServices
    BusinessCategory.HOSPITAL -> Icons.Outlined.LocalHospital
    BusinessCategory.AUTO_SHOWROOM -> Icons.Outlined.DirectionsCar
    BusinessCategory.FLOWER_SHOP -> Icons.Outlined.LocalFlorist
    BusinessCategory.LAW_FIRM -> Icons.Outlined.Gavel
    BusinessCategory.TOURISM -> Icons.Outlined.FlightTakeoff
    BusinessCategory.CAFE -> Icons.Outlined.LocalCafe
    BusinessCategory.PERSONAL -> Icons.Outlined.PersonOutline
}
