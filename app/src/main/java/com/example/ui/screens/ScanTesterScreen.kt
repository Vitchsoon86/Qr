package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.QrHistoryEntity
import com.example.localization.UiStrings
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonTint
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenTint
import com.example.ui.viewmodel.ScanTesterState
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

/**
 * Ad-free core scanning workspace: live CameraX QR scanner, zero-permission
 * Gallery Photo Picker scanner, and local Room QR history.
 * Never interrupts scanning with ads.
 */
@Composable
fun ScanTesterScreen(
    state: ScanTesterState,
    strings: UiStrings,
    isEnglish: Boolean,
    lastCameraPayload: String?,
    historyItems: List<QrHistoryEntity>,
    onCameraQrDetected: (String) -> Unit,
    onClearCameraPayload: () -> Unit,
    onImagePicked: (Uri) -> Unit,
    onReset: () -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onClearAllHistory: () -> Unit,
    onCreateQrFromPayload: (String) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("camera") }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            activeTab = "gallery"
            onImagePicked(uri)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEnglish) "Free QR Scanner & History" else "الماسح الضوئي وسجل QR",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = if (isEnglish) {
                        "Ad-free scanning experience via camera or gallery image — 100% on-device."
                    } else {
                        "تجربة مسح خالية من الإعلانات بالكاميرا أو من الصور — تعمل محليًا بالكامل."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Mode switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = activeTab == "camera",
                    onClick = { activeTab = "camera" },
                    label = { Text(strings.cameraScanTitle) },
                    modifier = Modifier.testTag("tab_scan_camera"),
                )
                FilterChip(
                    selected = activeTab == "gallery",
                    onClick = { activeTab = "gallery" },
                    label = { Text(strings.galleryScanTitle) },
                    modifier = Modifier.testTag("tab_scan_gallery"),
                )
                FilterChip(
                    selected = activeTab == "history",
                    onClick = { activeTab = "history" },
                    label = { Text("${strings.historyTitle} (${historyItems.size})") },
                    modifier = Modifier.testTag("tab_scan_history"),
                )
            }
        }

        when (activeTab) {
            "camera" -> {
                if (!hasCameraPermission) {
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
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp),
                                )
                                Text(
                                    text = if (isEnglish) "Camera permission required" else "مطلوب إذن الكاميرا للمسح المباشر",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (isEnglish) {
                                        "Camera frames are decoded locally with ZXing and never leave your device."
                                    } else {
                                        "يتم تحليل الصورة محليًا باستخدام ZXing ولا تُرسل أي لقطات لأي خادم."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.testTag("request_camera_permission_button"),
                                ) {
                                    Text(if (isEnglish) "Enable Camera" else "السماح بالكاميرا")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 4.2f)
                                .clip(RoundedCornerShape(24.dp)),
                        ) {
                            CameraQrPreview(
                                torchEnabled = torchEnabled,
                                onQrDecoded = onCameraQrDetected,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Clean scan frame guide
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(210.dp)
                                    .border(3.dp, EmeraldBright, RoundedCornerShape(20.dp)),
                            )
                            IconButton(
                                onClick = { torchEnabled = !torchEnabled },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                                    contentDescription = if (isEnglish) "Flashlight" else "الفلاش",
                                    tint = Color.White,
                                )
                            }
                        }
                    }

                    if (!lastCameraPayload.isNullOrBlank()) {
                        item {
                            ScannedResultActionCard(
                                payload = lastCameraPayload,
                                isEnglish = isEnglish,
                                onCopy = { copyToClipboard(context, lastCameraPayload) },
                                onOpenUrl = { openIfUrl(context, lastCameraPayload) },
                                onRecreate = { onCreateQrFromPayload(lastCameraPayload) },
                                onDismiss = onClearCameraPayload,
                            )
                        }
                    }
                }
            }

            "gallery" -> {
                item {
                    Button(
                        onClick = {
                            galleryPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("pick_qr_to_verify_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEnglish) "Choose QR Image" else "اختر صورة QR لفحصها")
                    }
                }
                item {
                    GalleryScanResultCard(
                        state = state,
                        isEnglish = isEnglish,
                        onCopy = { payload -> copyToClipboard(context, payload) },
                        onOpenUrl = { payload -> openIfUrl(context, payload) },
                        onRecreate = onCreateQrFromPayload,
                        onReset = onReset,
                    )
                }
            }

            "history" -> {
                if (historyItems.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(strings.historyTitle, style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = onClearAllHistory) {
                                Text(if (isEnglish) "Clear All" else "مسح الكل")
                            }
                        }
                    }
                    items(historyItems, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCode2,
                                    contentDescription = null,
                                    tint = if (item.direction == "scanned") VerifiedGreen else MaterialTheme.colorScheme.primary,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(
                                        text = item.payload,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { copyToClipboard(context, item.payload) }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onCreateQrFromPayload(item.payload) }) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = "إنشاء تصميم", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteHistoryItem(item.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = if (isEnglish) "No QR history yet. Scan or generate a QR code to see it here." else "لا يوجد سجل بعد. امسح أو أنشئ رمز QR ليظهر هنا.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraQrPreview(
    torchEnabled: Boolean,
    onQrDecoded: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(torchEnabled, cameraRef) {
        cameraRef?.cameraControl?.enableTorch(torchEnabled)
        onDispose {}
    }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        runCatching {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(surfaceProvider)
                            }
                            val reader = MultiFormatReader().apply {
                                setHints(mapOf(DecodeHintType.CHARACTER_SET to "UTF-8"))
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            analysis.setAnalyzer(analysisExecutor) { proxy ->
                                decodeYuvFrame(proxy, reader)?.let { text ->
                                    ContextCompat.getMainExecutor(ctx).execute {
                                        onQrDecoded(text)
                                    }
                                }
                                proxy.close()
                            }
                            cameraProvider.unbindAll()
                            cameraRef = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analysis,
                            )
                        }.onFailure {
                            Log.e("CameraQrPreview", "Failed to bind CameraX", it)
                        }
                    },
                    ContextCompat.getMainExecutor(ctx),
                )
            }
        },
    )
}

private fun decodeYuvFrame(image: ImageProxy, reader: MultiFormatReader): String? {
    return try {
        val plane = image.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val data = ByteArray(buffer.remaining())
        buffer.get(data)
        val source = PlanarYUVLuminanceSource(
            data,
            image.width,
            image.height,
            0,
            0,
            image.width,
            image.height,
            false,
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        reader.decodeWithState(bitmap).text
    } catch (_: Exception) {
        reader.reset()
        null
    }
}

@Composable
private fun ScannedResultActionCard(
    payload: String,
    isEnglish: Boolean,
    onCopy: () -> Unit,
    onOpenUrl: () -> Unit,
    onRecreate: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VerifiedGreenTint,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Outlined.Verified, contentDescription = null, tint = VerifiedGreen)
                Text(
                    text = if (isEnglish) "QR Scanned & Saved to History" else "تم مسح الرمز وحفظه في السجل",
                    style = MaterialTheme.typography.titleSmall,
                    color = VerifiedGreen,
                )
            }
            Text(payload, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopy) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEnglish) "Copy" else "نسخ")
                }
                if (payload.startsWith("http://") || payload.startsWith("https://")) {
                    OutlinedButton(onClick = onOpenUrl) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEnglish) "Open" else "فتح")
                    }
                }
                TextButton(onClick = onRecreate) {
                    Text(if (isEnglish) "Art QR" else "تصميم")
                }
            }
            TextButton(onClick = onDismiss) {
                Text(if (isEnglish) "Scan another" else "مسح رمز آخر")
            }
        }
    }
}

@Composable
private fun GalleryScanResultCard(
    state: ScanTesterState,
    isEnglish: Boolean,
    onCopy: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRecreate: (String) -> Unit,
    onReset: () -> Unit,
) {
    when (state) {
        ScanTesterState.Idle -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    text = if (isEnglish) "Pick any QR image from your gallery to verify and decode it locally." else "اختر أي صورة QR من جهازك للتحقق منها وفك ترميزها محليًا.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(22.dp),
                )
            }
        }
        ScanTesterState.Scanning -> {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is ScanTesterState.Decoded -> {
            ScannedResultActionCard(
                payload = state.content,
                isEnglish = isEnglish,
                onCopy = { onCopy(state.content) },
                onOpenUrl = { onOpenUrl(state.content) },
                onRecreate = { onRecreate(state.content) },
                onDismiss = onReset,
            )
        }
        is ScanTesterState.NotFound -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ErrorCrimsonTint,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = ErrorCrimson)
                        Text(
                            if (isEnglish) "No readable QR code found in this image." else "تعذر قراءة رمز QR من هذه الصورة.",
                            color = ErrorCrimson,
                        )
                    }
                    Image(
                        bitmap = state.bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(160.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit,
                    )
                    OutlinedButton(onClick = onReset) {
                        Text(if (isEnglish) "Try another image" else "المحاولة بصورة أخرى")
                    }
                }
            }
        }
        is ScanTesterState.Error -> Text(state.messageAr, color = ErrorCrimson)
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("QR Content", text))
}

private fun openIfUrl(context: Context, text: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(text)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
