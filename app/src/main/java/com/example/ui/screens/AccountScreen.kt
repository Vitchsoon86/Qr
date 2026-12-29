package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.UserAccountEntity
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonTint
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldTint
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenTint

@Composable
fun AccountScreen(
    currentUser: UserAccountEntity?,
    userOrders: List<OrderEntity>,
    authErrorAr: String?,
    onRegister: (String, String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
    onLogout: () -> Unit,
    onClearError: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "حساب العميل والطلبات",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "التسجيل اختياري بالكامل — يمكنك تصميم وتحميل QR القياسي مجانًا دون حساب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (currentUser == null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isRegisterMode,
                                onClick = {
                                    isRegisterMode = false
                                    onClearError()
                                },
                                label = { Text("تسجيل الدخول") },
                            )
                            FilterChip(
                                selected = isRegisterMode,
                                onClick = {
                                    isRegisterMode = true
                                    onClearError()
                                },
                                label = { Text("إنشاء حساب جديد") },
                            )
                        }

                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("الاسم الكامل") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("رقم الموبايل (اختياري)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("البريد الإلكتروني") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_email_input"),
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("كلمة المرور") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_password_input"),
                        )

                        if (!authErrorAr.isNullOrBlank()) {
                            Text(
                                text = authErrorAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorCrimson,
                            )
                        }

                        Button(
                            onClick = {
                                if (isRegisterMode) onRegister(fullName, email, phone, password)
                                else onLogin(email, password)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("account_submit_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Outlined.PersonOutline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isRegisterMode) "إنشاء حساب وحفظ مشاريعي" else "دخول إلى حسابي")
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp),
                                )
                                Column {
                                    Text(currentUser.fullName, style = MaterialTheme.typography.titleLarge)
                                    Text(currentUser.email, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            OutlinedButton(onClick = onLogout) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("خروج")
                            }
                        }
                        Text(
                            text = "بيانات ومشاريع هذا الحساب معزولة ومحمية محليًا بتشفير PBKDF2.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("طلباتي ومشترياتي (${userOrders.size})", style = MaterialTheme.typography.titleLarge)
                }
            }

            if (userOrders.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "لم تقم بتقديم أي طلب شراء بعد. تصفّح متجر التصاميم والباقات (دفع لمرة واحدة).",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(userOrders, key = { it.id }) { order ->
                    OrderStatusCard(order)
                }
            }
        }

        // Admin Panel Entry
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("لوحة الإدارة (صاحب المشروع)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "إدارة التصاميم المجانية والمدفوعة، الأسعار، الطلبات، الإيرادات، وأكواد الخصم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_admin_panel_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("فتح لوحة الإدارة")
                    }
                }
            }
        }

        // Functional vs External Integrations Clarity Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ما يعمل الآن vs ما يحتاج ربط خارجي", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "• يعمل محليًا مجانًا الآن: توليد QR حقيقي، الاستوديو المتجه، فحص المسح، التصدير (PNG/SVG/PDF)، حسابات العملاء المحلية المشفّرة، المتجر، العروض، ولوحة الإدارة.\n• يحتاج ربط خارجي عند الإطلاق التجاري الفعلي: مزامنة سحابية بين الأجهزة (مثل Firebase Spark أو خادم)، وبوابة دفع مصرية فعلية (Paymob / Fawry) لاستقبال المدفوعات وتأكيدها تلقائيًا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun OrderStatusCard(
    order: OrderEntity,
    modifier: Modifier = Modifier,
) {
    val (labelAr, bg, fg) = when (order.status) {
        "confirmed" -> Triple("مؤكد ومفتوح ✓", VerifiedGreenTint, VerifiedGreen)
        "rejected" -> Triple("ملغي/مرفوض", ErrorCrimsonTint, ErrorCrimson)
        "awaiting_transfer" -> Triple("بانتظار مراجعة التحويل", GoldTint, Color(0xFF92400E))
        else -> Triple("بانتظار تفعيل بوابة الدفع", GoldTint, GoldAccent)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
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
                Text(order.catalogItemTitle, style = MaterialTheme.typography.titleSmall)
                Surface(shape = RoundedCornerShape(50.dp), color = bg) {
                    Text(
                        text = labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                text = "المرجع: ${order.orderReference} • الوسيلة: ${order.paymentProvider} • ${formatEgp(order.finalPriceEgp)} ج.م",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!order.promoCode.isNullOrBlank()) {
                Text(
                    text = "كود خصم مطبّق: ${order.promoCode} (-${formatEgp(order.discountEgp)} ج.م)",
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen,
                )
            }
        }
    }
}
