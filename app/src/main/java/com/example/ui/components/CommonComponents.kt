package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ColorPalettePreset
import com.example.model.ScanVerificationResult
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonTint
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldTint
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenTint

/** Transparent notice explaining the 100% free local engine vs paid cloud AI raster generation. */
@Composable
fun ZeroCostTransparencyBanner(
    isEnglish: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = if (isEnglish) "Zero-cost info" else "معلومات التكلفة",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (isEnglish) {
                        "Free Local Studio • Zero Cost (No Firebase or Paid APIs)"
                    } else {
                        "وضع التصميم المجاني • صفر تكلفة (بدون Firebase أو API مدفوع)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = if (isEnglish) {
                        "The on-device engine generates 3 real scannable vector QR designs (SVG / PNG / PDF) for free. Cloud raster AI image generation needs paid billing and remains disabled."
                    } else {
                        "ينشئ المحرك المحلي 3 تصاميم متجهة حقيقية (SVG / PNG / PDF) قابلة للمسح مجانًا بالكامل. توليد خلفيات نقطية بالذكاء الاصطناعي (صور AI) يحتاج خطة مدفوعة ولم يُفعّل حفاظًا على ميزانيتك."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
fun ScanVerificationBadge(
    verification: ScanVerificationResult?,
    isRendering: Boolean,
    isEnglish: Boolean = false,
    modifier: Modifier = Modifier,
) {
    when {
        isRendering || verification == null -> {
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = if (isEnglish) "Verifying scannability..." else "جارٍ فحص قابلية المسح...",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        verification.isFullyVerified -> {
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(12.dp),
                color = VerifiedGreenTint,
                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = if (isEnglish) "Verified" else "تم التحقق",
                        tint = VerifiedGreen,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isEnglish) {
                            "100% Scannable (Full + Print Size)"
                        } else {
                            "قابل للمسح 100% (كبير + حجم الطباعة)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        verification.isFullSizeVerified -> {
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(12.dp),
                color = GoldTint,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = if (isEnglish) "Print-size warning" else "تحذير حجم الطباعة",
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isEnglish) {
                            "Full size OK • Improve print clarity"
                        } else {
                            "نجح كبيرًا • حسّن الوضوح للطباعة"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF92400E),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        else -> {
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(12.dp),
                color = ErrorCrimsonTint,
                border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = if (isEnglish) "Scan failed" else "فشل المسح",
                        tint = ErrorCrimson,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isEnglish) {
                            "Scan check failed — needs contrast fix"
                        } else {
                            "فشل اختبار المسح — يحتاج تحسين"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun PaletteSwatchItem(
    preset: ColorPalettePreset,
    isSelected: Boolean,
    onClick: () -> Unit,
    isEnglish: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(preset.primaryHex))
                    .border(2.dp, Color(preset.secondaryHex), CircleShape),
            )
            Text(
                text = preset.name(isEnglish),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = if (isEnglish) "Selected" else "مختار",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StudioBadgePill(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = GoldTint,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF78350F),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
