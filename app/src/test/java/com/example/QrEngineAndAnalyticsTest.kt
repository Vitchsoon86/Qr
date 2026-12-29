package com.example

import android.content.Context
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.analytics.CrashReporter
import com.example.engine.LocalCreativeStudioEngine
import com.example.model.BackgroundStyle
import com.example.model.BusinessCategory
import com.example.model.ContactPayloadInput
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.QrContentType
import com.example.model.QrDesignSpec
import com.example.model.SocialPayloadInput
import com.example.model.SocialPlatform
import com.example.model.StudioInput
import com.example.model.WifiPayloadInput
import com.example.prefs.AppPreferences
import com.example.qr.ArtisticQrRenderer
import com.example.qr.QrMatrixGenerator
import com.example.qr.QrScanVerifier
import com.example.qr.QrSvgExporter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class QrEngineAndAnalyticsTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("qr_art_ai_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        CrashReporter.clear(context)
    }

    @Test
    fun `payload builders generate compliant URL WiFi WhatsApp vCard and Social payloads`() {
        val urlInput = StudioInput(contentType = QrContentType.URL, rawContent = "example.com/menu")
        assertEquals("https://example.com/menu", urlInput.buildEncodedPayload())

        val wifi = WifiPayloadInput(ssid = "Cafe;Net:1", password = "p@ss:word;1", encryption = "WPA", hidden = true)
        assertEquals("WIFI:T:WPA;S:Cafe\\;Net\\:1;P:p@ss\\:word\\;1;H:true;;", wifi.buildPayload())

        val openWifi = WifiPayloadInput(ssid = "Guest", password = "ignored", encryption = "nopass", hidden = false)
        assertEquals("WIFI:T:nopass;S:Guest;P:;H:false;;", openWifi.buildPayload())

        val waInput = StudioInput(contentType = QrContentType.WHATSAPP, rawContent = "+20 100 123 4567")
        assertEquals("https://wa.me/201001234567", waInput.buildEncodedPayload())

        val contact = ContactPayloadInput(
            fullName = "Dr. Sara Ali",
            phone = "+201009998877",
            email = "sara@dental.eg",
            company = "Smile Dental",
            website = "https://smile.eg",
        ).buildPayload()
        assertTrue(contact.contains("BEGIN:VCARD"))
        assertTrue(contact.contains("VERSION:3.0"))
        assertTrue(contact.contains("FN:Dr. Sara Ali"))
        assertTrue(contact.contains("TEL:+201009998877"))
        assertTrue(contact.contains("END:VCARD"))

        assertEquals(
            "https://instagram.com/qrart.studio",
            SocialPayloadInput(SocialPlatform.INSTAGRAM, "@qrart.studio").buildPayload(),
        )
        assertEquals(
            "https://www.tiktok.com/@qrart.eg",
            SocialPayloadInput(SocialPlatform.TIKTOK, "@qrart.eg").buildPayload(),
        )
        assertEquals(
            "https://custom.link/profile",
            SocialPayloadInput(SocialPlatform.YOUTUBE, "https://custom.link/profile").buildPayload(),
        )
    }

    @Test
    fun `QrMatrixGenerator creates valid square matrices for all QR types`() {
        val payloads = listOf(
            "https://qrart.studio",
            "WIFI:T:WPA;S:Office;P:Secret123;;",
            "https://wa.me/201001234567",
            "https://instagram.com/qrart.studio",
            ContactPayloadInput(fullName = "Omar", phone = "+966501234567").buildPayload(),
        )
        for (payload in payloads) {
            val matrix = QrMatrixGenerator.generate(payload, "H")
            assertTrue("Matrix must be >= 21x21 for $payload", matrix.size >= 21)
        }
    }

    @Test
    fun `rendered artistic QR decodes back exact payload across all 3 integration modes`() = runBlocking {
        val payload = "https://qrart.studio/verify"
        val modes = listOf(
            IntegrationMode.INSIDE_SHAPE to CreativeMotif.TOWER,
            IntegrationMode.INTEGRATED_ART to CreativeMotif.TOOTH,
            IntegrationMode.BRAND_IDENTITY to CreativeMotif.ROSE,
        )

        for ((mode, motif) in modes) {
            val spec = QrDesignSpec(
                id = "test_${mode.id}",
                titleAr = motif.labelAr,
                rationaleAr = mode.subtitleAr,
                businessName = "QR Art Test",
                categoryId = BusinessCategory.CUSTOM.id,
                creativePrompt = "Test prompt",
                contentPayload = payload,
                integrationMode = mode,
                motif = motif,
                moduleStyle = ModuleStyle.ROUNDED,
                backgroundStyle = BackgroundStyle.SOLID,
                primaryColor = Color.parseColor("#0F172A"),
                secondaryColor = Color.parseColor("#0D9488"),
                backgroundColor = Color.WHITE,
                cardAccentColor = Color.parseColor("#E6F7F5"),
                errorCorrectionLevel = "H",
                quietZoneModules = 4,
            )

            val bitmap = ArtisticQrRenderer.render(spec, widthPx = 900, heightPx = 1050)
            val result = QrScanVerifier.verifyRenderedDesign(bitmap, payload)
            assertTrue("Full-size decode failed for $mode/$motif", result.isFullSizeVerified)
            assertTrue("Print-size decode failed for $mode/$motif", result.isPrintSizeVerified)
            assertEquals("Decoded payload mismatch for $mode/$motif", payload, result.decodedText)
            bitmap.recycle()
        }
    }

    @Test
    fun `local creative engine returns 3 distinct proposals for custom Arabic prompt`() = runBlocking {
        val engine = LocalCreativeStudioEngine()
        val input = StudioInput(
            contentType = QrContentType.URL,
            rawContent = "https://smileclinic.eg",
            businessName = "عيادة ابتسامة",
            category = BusinessCategory.CUSTOM,
            creativePrompt = "أريد QR بداخله رسمة سن طبية باللون الأزرق",
        )
        val proposals = engine.generateThreeProposals(input, seedOffset = 0)
        assertEquals(3, proposals.size)
        assertEquals(setOf("A", "B", "C"), proposals.map { it.integrationMode.code }.toSet())
        assertEquals(CreativeMotif.TOOTH, proposals[0].motif)
        assertEquals(CreativeMotif.TOOTH, proposals[1].motif)
        assertEquals(CreativeMotif.HOSPITAL, proposals[2].motif)
    }

    @Test
    fun `SVG exporter emits valid scalable XML and escapes unsafe characters`() {
        val spec = QrDesignSpec(
            id = "svg_test",
            titleAr = "اختبار SVG",
            rationaleAr = "وصف",
            businessName = "A & B <Clinic>",
            categoryId = BusinessCategory.DENTAL.id,
            creativePrompt = "Tooth",
            contentPayload = "https://example.com?a=1&b=2",
            integrationMode = IntegrationMode.INSIDE_SHAPE,
            motif = CreativeMotif.TOOTH,
            moduleStyle = ModuleStyle.DIAMOND,
            backgroundStyle = BackgroundStyle.GRADIENT,
            primaryColor = Color.parseColor("#0C4A6E"),
            secondaryColor = Color.parseColor("#0284C7"),
            backgroundColor = Color.WHITE,
            cardAccentColor = Color.parseColor("#E0F2FE"),
        )
        val svg = QrSvgExporter.buildSvg(spec)
        assertTrue(svg.startsWith("""<?xml version="1.0" encoding="UTF-8"?>"""))
        assertTrue(svg.contains("<svg xmlns=\"http://www.w3.org/2000/svg\""))
        assertTrue(svg.contains("<polygon "))
        assertTrue(svg.contains("A &amp; B &lt;Clinic&gt;"))
        assertTrue(svg.contains("https://example.com?a=1&amp;b=2"))
        assertTrue(svg.trimEnd().endsWith("</svg>"))
    }

    @Test
    fun `privacy analytics computes DAU MAU D7 D30 retention and ad impressions accurately`() {
        val prefs = AppPreferences(context)
        val day0 = 20_000L

        prefs.recordActiveDay(day0)
        prefs.incrementGenerated()
        prefs.incrementScans()
        prefs.incrementExports()
        prefs.incrementAdImpressions()
        prefs.incrementAdImpressions()

        val initial = prefs.load(todayEpochDay = day0).analytics
        assertTrue(initial.isActiveToday)
        assertEquals(1, initial.monthlyActiveDaysCount)
        assertFalse(initial.d7RetentionEligible)
        assertFalse(initial.d30RetentionEligible)
        assertEquals(1, initial.qrGeneratedCount)
        assertEquals(1, initial.scansCompletedCount)
        assertEquals(1, initial.exportsCompletedCount)
        assertEquals(2, initial.adImpressionsCount)

        // Return on day 7
        prefs.recordActiveDay(day0 + 7L)
        val day7 = prefs.load(todayEpochDay = day0 + 7L).analytics
        assertTrue(day7.d7RetentionEligible)
        assertTrue(day7.d7Retained)
        assertFalse(day7.d30RetentionEligible)
        assertEquals(2, day7.monthlyActiveDaysCount)

        // Return on day 31 (day0 drops outside 30-day rolling window, leaving day7 + day31 = 2)
        prefs.recordActiveDay(day0 + 31L)
        val day31 = prefs.load(todayEpochDay = day0 + 31L).analytics
        assertTrue(day31.d30RetentionEligible)
        assertTrue(day31.d30Retained)
        assertEquals(2, day31.monthlyActiveDaysCount)
    }

    @Test
    fun `CrashReporter stores anonymized crash summary and clears cleanly`() {
        CrashReporter.recordCrash(
            context = context,
            throwable = IllegalStateException("Simulated test crash"),
            threadName = "main",
            nowMs = 1_700_000_000_000L,
        )
        val recorded = CrashReporter.readState(context)
        assertEquals(1, recorded.crashCount)
        assertEquals(1_700_000_000_000L, recorded.lastCrashTimestampMs)
        assertTrue(recorded.lastCrashSummary.orEmpty().contains("IllegalStateException"))

        CrashReporter.clear(context)
        val cleared = CrashReporter.readState(context)
        assertEquals(0, cleared.crashCount)
        assertEquals(null, cleared.lastCrashSummary)
    }
}
