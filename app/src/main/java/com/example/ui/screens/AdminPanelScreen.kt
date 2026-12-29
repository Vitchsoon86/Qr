package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogItemEntity
import com.example.data.CommercialRepository
import com.example.data.OrderEntity
import com.example.data.PromoOfferEntity
import com.example.data.UserAccountEntity
import com.example.model.CreativeMotif
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.VerifiedGreen

@Composable
fun AdminPanelScreen(
    catalogItems: List<CatalogItemEntity>,
    orders: List<OrderEntity>,
    users: List<UserAccountEntity>,
    promos: List<PromoOfferEntity>,
    onBack: () -> Unit,
    onAddCatalogItem: (String, String, Boolean, Boolean, Double, CreativeMotif) -> Unit,
    onUpdateItemPricing: (CatalogItemEntity, Boolean, Double) -> Unit,
    onDeleteCatalogItem: (Long) -> Unit,
    onConfirmOrder: (OrderEntity) -> Unit,
    onRejectOrder: (OrderEntity) -> Unit,
    onAddPromo: (String, String, Int) -> Unit,
    onTogglePromo: (PromoOfferEntity) -> Unit,
    onDeletePromo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf("overview") }
    val summary = remember(orders, users) {
        CommercialRepository.computeSalesSummary(orders, users)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("لوحة الإدارة التجارية", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "إدارة محلية حقيقية (Room) — صفر تكلفة تشغيل",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item {
            val tabs = listOf(
                "overview" to "الإيرادات",
                "catalog" to "التصاميم والأسعار",
                "orders" to "الطلبات والعملاء",
                "promos" to "العروض",
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs) { (id, label) ->
                    FilterChip(
                        selected = selectedTab == id,
                        onClick = { selectedTab = id },
                        label = { Text(label) },
                    )
                }
            }
        }

        when (selectedTab) {
            "overview" -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AdminMetricCard(
                            label = "إيرادات مؤكدة",
                            value = "${formatEgp(summary.confirmedRevenueEgp)} ج.م",
                            color = VerifiedGreen,
                            modifier = Modifier.weight(1f),
                        )
                        AdminMetricCard(
                            label = "طلبات معلّقة",
                            value = "${formatEgp(summary.pendingRevenueEgp)} ج.م",
                            color = GoldAccent,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AdminMetricCard(
                            label = "الطلبات المؤكدة",
                            value = "${summary.confirmedOrdersCount}",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        AdminMetricCard(
                            label = "عدد العملاء المسجلين",
                            value = "${summary.totalCustomersCount}",
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "الإيرادات المؤكدة تُحسب فقط من الطلبات التي أكّدت الإدارة استلام قيمتها فعليًا — لا يتم احتساب الطلبات المعلّقة أو محاكاة مبيعات وهمية.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            "catalog" -> {
                item {
                    AddCatalogItemCard(onAdd = onAddCatalogItem)
                }
                items(catalogItems, key = { it.id }) { item ->
                    AdminCatalogRow(
                        item = item,
                        onSavePricing = { isPrem, price -> onUpdateItemPricing(item, isPrem, price) },
                        onDelete = { onDeleteCatalogItem(item.id) },
                    )
                }
            }

            "orders" -> {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Outlined.PeopleOutline, contentDescription = null)
                        Text("العملاء المسجلون (${users.size})", style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (users.isEmpty()) {
                    item {
                        Text("لا يوجد عملاء مسجلون بعد.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    items(users, key = { it.id }) { user ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(user.fullName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${user.email}${if (user.phone.isNotBlank()) " • ${user.phone}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("الطلبات (${orders.size})", style = MaterialTheme.typography.titleMedium)
                }
                if (orders.isEmpty()) {
                    item {
                        Text("لا توجد طلبات حتى الآن.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OrderStatusCard(order)
                            if (order.status != "confirmed" && order.status != "rejected") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { onConfirmOrder(order) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تأكيد استلام المبلغ")
                                    }
                                    OutlinedButton(
                                        onClick = { onRejectOrder(order) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("رفض")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "promos" -> {
                item {
                    AddPromoCard(onAdd = onAddPromo)
                }
                items(promos, key = { it.id }) { promo ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${promo.code} — خصم ${promo.discountPercent}%", style = MaterialTheme.typography.titleSmall)
                                Text(promo.titleAr, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = promo.isActive,
                                onCheckedChange = { onTogglePromo(promo) },
                            )
                            IconButton(onClick = { onDeletePromo(promo.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف العرض")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddCatalogItemCard(
    onAdd: (String, String, Boolean, Boolean, Double, CreativeMotif) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("99") }
    var isPack by remember { mutableStateOf(false) }
    var isPremium by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("إضافة تصميم أو باقة جديدة", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان التصميم أو الباقة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("وصف مختصر") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = !isPack, onClick = { isPack = false }, label = { Text("تصميم فردي") })
                FilterChip(selected = isPack, onClick = { isPack = true }, label = { Text("باقة") })
                FilterChip(selected = isPremium, onClick = { isPremium = !isPremium }, label = { Text(if (isPremium) "مدفوع" else "مجاني") })
            }
            if (isPremium) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("السعر لمرة واحدة (ج.م)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull() ?: 99.0
                    onAdd(title, desc, isPack, isPremium, price, CreativeMotif.CUSTOM_GEOMETRIC)
                    title = ""
                    desc = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة للمتجر")
            }
        }
    }
}

@Composable
private fun AdminCatalogRow(
    item: CatalogItemEntity,
    onSavePricing: (Boolean, Double) -> Unit,
    onDelete: () -> Unit,
) {
    var priceText by remember(item.id, item.oneTimePriceEgp) {
        mutableStateOf(formatEgp(item.oneTimePriceEgp))
    }
    var isPremium by remember(item.id, item.isPremium) {
        mutableStateOf(item.isPremium)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(item.titleAr, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = ErrorCrimson)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = isPremium,
                    onClick = { isPremium = !isPremium },
                    label = { Text(if (isPremium) "مدفوع" else "مجاني") },
                )
                if (isPremium) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("ج.م") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                OutlinedButton(
                    onClick = { onSavePricing(isPremium, priceText.toDoubleOrNull() ?: 0.0) },
                ) {
                    Text("حفظ")
                }
            }
        }
    }
}

@Composable
private fun AddPromoCard(
    onAdd: (String, String, Int) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var pct by remember { mutableStateOf("15") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("إضافة عرض ترويجي / كود خصم", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("الكود") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = pct,
                    onValueChange = { pct = it },
                    label = { Text("النسبة %") },
                    singleLine = true,
                    modifier = Modifier.width(108.dp),
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان العرض") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    onAdd(code, title, pct.toIntOrNull() ?: 10)
                    code = ""
                    title = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("حفظ العرض")
            }
        }
    }
}
