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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.QrDesignEntity
import com.example.model.CreativeMotif
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.VerifiedGreen

@Composable
fun LibraryScreen(
    savedDesigns: List<QrDesignEntity>,
    filter: String,
    searchQuery: String,
    isEnglish: Boolean = false,
    onFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenDesign: (QrDesignEntity) -> Unit,
    onDeleteDesign: (Long) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = savedDesigns.filter { entity ->
        val matchesFilter = when (filter) {
            "verified" -> entity.isVerified
            "studio" -> entity.isFromStudio
            else -> true
        }
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            entity.businessName.lowercase().contains(q) ||
            entity.titleAr.lowercase().contains(q) ||
            entity.contentPayload.lowercase().contains(q)
        matchesFilter && matchesSearch
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEnglish) "My Design Library" else "مكتبة تصاميمي",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = if (isEnglish) {
                        "Stored locally on your device at zero cloud cost (${savedDesigns.size} designs)"
                    } else {
                        "محفوظة محليًا على جهازك بدون أي تكلفة سحابية (${savedDesigns.size} تصميم)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text(if (isEnglish) "Search by name or URL..." else "ابحث بالاسم أو الرابط...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input"),
                shape = RoundedCornerShape(14.dp),
            )
        }

        item {
            val filters = listOf(
                "all" to (if (isEnglish) "All" else "الكل"),
                "verified" to (if (isEnglish) "Scan Verified" else "موثّق للمسح"),
                "studio" to (if (isEnglish) "Creative Studio" else "الاستوديو الإبداعي"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (id, label) ->
                    FilterChip(
                        selected = filter == id,
                        onClick = { onFilterChange(id) },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = if (savedDesigns.isEmpty()) {
                                if (isEnglish) "No saved designs yet" else "لا توجد تصاميم محفوظة بعد"
                            } else {
                                if (isEnglish) "No matching results" else "لا توجد نتائج مطابقة"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (isEnglish) {
                                "Open the Creative Studio to design and save your first artistic QR code."
                            } else {
                                "ابدأ من استوديو التصميم الإبداعي لإنشاء وحفظ أول QR فني خاص بك."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(onClick = onOpenStudio, shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text(if (isEnglish) "Design QR From Imagination" else "اصنع QR من خيالك")
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val motifLabel = CreativeMotif.entries.find { it.id == item.motifId }?.label(isEnglish)
                    ?: if (isEnglish) "Custom Design" else "تصميم مخصص"
                val statusLabel = if (item.isVerified) {
                    if (isEnglish) "Verified" else "موثّق"
                } else {
                    if (isEnglish) "Draft" else "مسودة"
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenDesign(item) }
                        .testTag("saved_item_${item.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(item.cardAccentColor)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.primaryColor)),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.businessName.ifBlank { item.titleAr },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.contentPayload,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (item.isVerified) Icons.Outlined.Verified else Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (item.isVerified) VerifiedGreen else GoldAccent,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "$motifLabel • $statusLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isVerified) VerifiedGreen else GoldAccent,
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteDesign(item.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = if (isEnglish) "Delete design" else "حذف التصميم",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
