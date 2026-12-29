package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogItemEntity
import com.example.data.PromoOfferEntity
import com.example.data.UserAccountEntity
import com.example.model.CreativeMotif
import com.example.model.PresetPalettes
import com.example.payment.EgyptianPaymentProvider
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldTint
import com.example.ui.theme.MidnightInk
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenTint
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun StoreScreen(
    catalogItems: List<CatalogItemEntity>,
    confirmedItemIds: Set<Long>,
    currentUser: UserAccountEntity?,
    checkoutItem: CatalogItemEntity?,
    lastOrderNotice: String?,
    onSelectCatalogItem: (CatalogItemEntity) -> Unit,
    onDismissCheckout: () -> Unit,
    onClearOrderNotice: () -> Unit,
    onLookupPromo: suspend (String) -> PromoOfferEntity?,
    onSubmitPendingOrder: (CatalogItemEntity, EgyptianPaymentProvider, String) -> Unit,
    onGoToAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf("all") }

    val filtered = catalogItems.filter { item ->
        when (filter) {
            "free" -> !item.isPremium
            "single" -> item.isPremium && item.itemType == "single"
            "pack" -> item.isPremium && item.itemType == "pack"
            else -> true
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MidnightInk,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBag,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "متجر التصاميم والباقات",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                    }
                    Text(
                        text = "بدون اشتراكات شهرية أو سنوية — الاستخدام القياسي مجاني، والتصاميم الفاخرة شراء لمرة واحدة فقط بالجنيه المصري.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f),
                    )
                }
            }
        }

        if (!lastOrderNotice.isNullOrBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = GoldTint,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = lastOrderNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onClearOrderNotice) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "إغلاق التنبيه",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            val filters = listOf(
                "all" to "الكل",
                "free" to "مجاني",
                "single" to "تصميم فردي",
                "pack" to "باقات",
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (id, label) ->
                    FilterChip(
                        selected = filter == id,
                        onClick = { filter = id },
                        label = { Text(label) },
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalOffer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "كود خصم الإطلاق المتاح للتجربة: LAUNCH20 (خصم 20%)",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val owned = !item.isPremium || confirmedItemIds.contains(item.id)
            StoreCatalogCard(
                item = item,
                isOwned = owned,
                onAction = { onSelectCatalogItem(item) },
            )
        }
    }

    if (checkoutItem != null) {
        EgyptianCheckoutDialog(
            item = checkoutItem,
            currentUser = currentUser,
            onDismiss = onDismissCheckout,
            onLookupPromo = onLookupPromo,
            onSubmit = { provider, promo -> onSubmitPendingOrder(checkoutItem, provider, promo) },
            onGoToAccount = {
                onDismissCheckout()
                onGoToAccount()
            },
        )
    }
}

@Composable
private fun StoreCatalogCard(
    item: CatalogItemEntity,
    isOwned: Boolean,
    onAction: () -> Unit,
) {
    val palette = PresetPalettes.find { it.id == item.paletteId } ?: PresetPalettes.first()
    val motifLabel = CreativeMotif.entries.find { it.id == item.motifId }?.labelAr ?: "تصميم فني"
    val isPack = item.itemType == "pack"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_item_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPack) 1.5.dp else 1.dp,
            color = if (isPack) GoldAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(palette.cardAccentHex)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPack) Icons.Outlined.Inventory2 else Icons.Outlined.QrCode2,
                        contentDescription = item.titleAr,
                        tint = Color(palette.primaryHex),
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = when {
                                !item.isPremium -> VerifiedGreenTint
                                isPack -> GoldTint
                                else -> MaterialTheme.colorScheme.primaryContainer
                            },
                        ) {
                            Text(
                                text = when {
                                    !item.isPremium -> "مجاني بالكامل"
                                    isPack -> "باقة • ${item.includedCount} تصاميم"
                                    else -> "تصميم فردي"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    !item.isPremium -> VerifiedGreen
                                    isPack -> Color(0xFF92400E)
                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = motifLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = item.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Text(
                text = item.descriptionAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (!item.isPremium) "0 ج.م" else "${formatEgp(item.oneTimePriceEgp)} ج.م",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (!item.isPremium) VerifiedGreen else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (!item.isPremium) "بدون تسجيل" else "شراء مرة واحدة • بدون اشتراك",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwned) MaterialTheme.colorScheme.primary else MidnightInk,
                    ),
                ) {
                    Icon(
                        imageVector = if (isOwned) Icons.Outlined.LockOpen else Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            !item.isPremium -> "افتح مجانًا"
                            isOwned -> "مملوك • افتح"
                            else -> "تجهيز طلب شراء"
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun EgyptianCheckoutDialog(
    item: CatalogItemEntity,
    currentUser: UserAccountEntity?,
    onDismiss: () -> Unit,
    onLookupPromo: suspend (String) -> PromoOfferEntity?,
    onSubmit: (EgyptianPaymentProvider, String) -> Unit,
    onGoToAccount: () -> Unit,
) {
    var selectedProvider by remember { mutableStateOf(EgyptianPaymentProvider.PAYMOB) }
    var promoInput by remember { mutableStateOf("") }
    var appliedPromo by remember { mutableStateOf<PromoOfferEntity?>(null) }
    var promoMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val discountPercent = appliedPromo?.discountPercent ?: 0
    val discountEgp = item.oneTimePriceEgp * (discountPercent / 100.0)
    val finalPrice = (item.oneTimePriceEgp - discountEgp).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تجهيز طلب شراء لمرة واحدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = item.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (currentUser == null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldTint,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "لربط مشترياتك وحفظها بأمان يلزم تسجيل الدخول أو إنشاء حساب عميل.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            TextButton(onClick = onGoToAccount) {
                                Text("الانتقال لصفحة الحساب")
                            }
                        }
                    }
                } else {
                    Text(
                        text = "اختر وسيلة الدفع المصرية (للتجهيز فقط — بدون خصم فعلي):",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    EgyptianPaymentProvider.entries.forEach { provider ->
                        val selected = selectedProvider == provider
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedProvider = provider },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.Payments,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(provider.labelAr, style = MaterialTheme.typography.labelMedium)
                                    Text(provider.subtitleAr, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it },
                            label = { Text("كود خصم (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val found = onLookupPromo(promoInput)
                                    appliedPromo = found
                                    promoMessage = if (found != null) {
                                        "تم تطبيق ${found.titleAr}"
                                    } else {
                                        "الكود غير صالح أو غير مفعّل"
                                    }
                                }
                            },
                        ) {
                            Text("تطبيق")
                        }
                    }
                    if (!promoMessage.isNullOrBlank()) {
                        Text(
                            text = promoMessage!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (appliedPromo != null) VerifiedGreen else MaterialTheme.colorScheme.error,
                        )
                    }

                    Text(
                        text = "الإجمالي بعد الخصم: ${formatEgp(finalPrice)} ج.م (دفعة واحدة)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = selectedProvider.integrationHintAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            if (currentUser != null) {
                Button(onClick = { onSubmit(selectedProvider, appliedPromo?.code.orEmpty()) }) {
                    Text("تسجيل طلب معلّق")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

fun formatEgp(amount: Double): String =
    if (amount % 1.0 == 0.0) amount.toInt().toString()
    else String.format(Locale.US, "%.2f", amount)
