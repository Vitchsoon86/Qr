package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdBannerSlot
import com.example.ads.AdManager
import com.example.analytics.CrashReporter
import com.example.localization.stringsFor
import com.example.model.AppDestination
import com.example.prefs.AppLanguage
import com.example.ui.screens.CreativeStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ScanTesterScreen
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.screens.StudioResultsEditorScreen
import com.example.ui.theme.QrArtAiTheme
import com.example.ui.viewmodel.QrArtViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashReporter.install(applicationContext)
        enableEdgeToEdge()
        setContent {
            QrArtAiTheme {
                QrArtApp()
            }
        }
    }
}

private data class NavTab(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
private fun QrArtApp(
    viewModel: QrArtViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
    val savedDesigns by viewModel.savedDesigns.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val lastCameraPayload by viewModel.lastCameraScannedPayload.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val strings = stringsFor(prefs.language)
    val isEnglish = prefs.language == AppLanguage.EN
    val direction = if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl

    // Initialize AdMob SDK safely AFTER consent decision
    LaunchedEffect(prefs.consentDecided, prefs.personalizedAdsAllowed) {
        if (prefs.consentDecided) {
            AdManager.initializeIfNeeded(context, prefs.personalizedAdsAllowed)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val tabs = remember(strings) {
        listOf(
            NavTab(AppDestination.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab(AppDestination.STUDIO, strings.navStudio, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_studio"),
            NavTab(AppDestination.SCAN_TESTER, strings.navScan, Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner, "nav_scan"),
            NavTab(AppDestination.LIBRARY, strings.navLibrary, Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, "nav_library"),
            NavTab(AppDestination.SETTINGS, strings.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
        )
    }

    // Never show banner ads inside Camera Scanner or core Results Editor flows
    val showBannerOnCurrentScreen = prefs.consentDecided &&
        uiState.currentDestination in setOf(
            AppDestination.HOME,
            AppDestination.LIBRARY,
            AppDestination.SETTINGS,
        )

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column {
                    if (showBannerOnCurrentScreen) {
                        AdBannerSlot(
                            personalizedAdsAllowed = prefs.personalizedAdsAllowed,
                            labelAd = strings.adLabel,
                            onAdImpression = viewModel::recordAdImpression,
                        )
                    }
                    NavigationBar {
                        val activeTab = when (uiState.currentDestination) {
                            AppDestination.RESULTS_EDITOR -> AppDestination.STUDIO
                            else -> uiState.currentDestination
                        }
                        tabs.forEach { tab ->
                            val selected = activeTab == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Crossfade(
                targetState = uiState.currentDestination,
                label = "screen_crossfade",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) { destination ->
                when (destination) {
                    AppDestination.HOME -> HomeScreen(
                        savedDesigns = savedDesigns,
                        strings = strings,
                        isEnglish = isEnglish,
                        personalizedAdsAllowed = prefs.personalizedAdsAllowed,
                        onAdImpression = viewModel::recordAdImpression,
                        onOpenStudio = viewModel::openStudioFresh,
                        onOpenQuickGenerator = viewModel::openStudioWithContentType,
                        onSelectCategory = { cat -> viewModel.openStudioWithCategory(cat, prefillPrompt = true) },
                        onOpenSavedDesign = viewModel::openSavedDesignInEditor,
                        onNavigate = viewModel::navigateTo,
                    )
                    AppDestination.STUDIO -> CreativeStudioScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        isEnglish = isEnglish,
                        onBack = { viewModel.navigateTo(AppDestination.HOME) },
                    )
                    AppDestination.RESULTS_EDITOR -> StudioResultsEditorScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        strings = strings,
                        isEnglish = isEnglish,
                        personalizedAdsAllowed = prefs.personalizedAdsAllowed,
                        onAdImpression = viewModel::recordAdImpression,
                        onBack = { viewModel.navigateTo(AppDestination.STUDIO) },
                    )
                    AppDestination.SCAN_TESTER -> ScanTesterScreen(
                        state = uiState.scanTesterState,
                        strings = strings,
                        isEnglish = isEnglish,
                        lastCameraPayload = lastCameraPayload,
                        historyItems = historyItems,
                        onCameraQrDetected = viewModel::onCameraQrScanned,
                        onClearCameraPayload = viewModel::clearCameraScannedResult,
                        onImagePicked = viewModel::scanExternalImage,
                        onReset = viewModel::resetScanTester,
                        onDeleteHistoryItem = viewModel::deleteHistoryItem,
                        onClearAllHistory = viewModel::clearAllHistory,
                        onCreateQrFromPayload = viewModel::openPayloadInStudio,
                        onBack = { viewModel.navigateTo(AppDestination.HOME) },
                    )
                    AppDestination.LIBRARY -> LibraryScreen(
                        savedDesigns = savedDesigns,
                        filter = uiState.libraryFilter,
                        searchQuery = uiState.librarySearch,
                        isEnglish = isEnglish,
                        onFilterChange = viewModel::updateLibraryFilter,
                        onSearchChange = viewModel::updateLibrarySearch,
                        onOpenDesign = viewModel::openSavedDesignInEditor,
                        onDeleteDesign = viewModel::deleteSavedDesign,
                        onOpenStudio = viewModel::openStudioFresh,
                    )
                    AppDestination.SETTINGS -> SettingsPrivacyScreen(
                        prefs = prefs,
                        strings = strings,
                        onLanguageSelected = viewModel::setLanguage,
                        onTogglePersonalizedAds = viewModel::saveConsent,
                        onResetConsent = viewModel::resetConsent,
                        onClearAnalytics = viewModel::clearLocalAnalytics,
                        onClearCrashLogs = viewModel::clearCrashLogs,
                    )
                    else -> HomeScreen(
                        savedDesigns = savedDesigns,
                        strings = strings,
                        isEnglish = isEnglish,
                        personalizedAdsAllowed = prefs.personalizedAdsAllowed,
                        onAdImpression = viewModel::recordAdImpression,
                        onOpenStudio = viewModel::openStudioFresh,
                        onOpenQuickGenerator = viewModel::openStudioWithContentType,
                        onSelectCategory = { cat -> viewModel.openStudioWithCategory(cat, prefillPrompt = true) },
                        onOpenSavedDesign = viewModel::openSavedDesignInEditor,
                        onNavigate = viewModel::navigateTo,
                    )
                }
            }
        }

        // First-launch Privacy & Ad Consent Disclosure Dialog
        if (!prefs.consentDecided) {
            AlertDialog(
                onDismissRequest = { /* Require explicit privacy choice */ },
                title = { Text(strings.consentDialogTitle) },
                text = { Text(strings.consentDialogBody) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.saveConsent(personalizedAds = true) },
                        modifier = Modifier.testTag("consent_allow_personalized"),
                    ) {
                        Text(strings.allowPersonalized)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.saveConsent(personalizedAds = false) },
                        modifier = Modifier.testTag("consent_non_personalized"),
                    ) {
                        Text(strings.useNonPersonalized)
                    }
                },
            )
        }
    }
}
