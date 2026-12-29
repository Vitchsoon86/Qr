# QR Art AI — Google Play Store Listing, AdMob & Phase 5 PWA Roadmap

## 1. Google Play Policy-Compliant Metadata (≤ 30 chars, no emojis/ALL CAPS/buzzwords)

### Arabic (ar — Egypt, Saudi Arabia, UAE, MENA)
- **Title (10 chars):** `QR Art AI`
- **Short Description (76 chars):** `استوديو تصميم رموز QR فنية وماسح ضوئي مجاني للواي فاي والواتساب والتواصل`
- **Promotional Copy:**
  صمّم رموز QR فنية مخصصة لأي نشاط تجاري أو فكرة شخصية — عقارات، عيادات، مقاهٍ، متاجر، وورد — مع فحص فعلي لقابلية المسح وتصدير PNG وSVG وPDF مجانًا.
- **Full Description (Arabic):**
  QR Art AI تطبيق عربي وإنجليزي مجاني لتصميم ومسح رموز QR الفنية الاحترافية مباشرة على جهازك دون اشتراكات أو تسجيل إجباري.

  أبرز المميزات:
  • استوديو QR الإبداعي: اكتب أي نشاط تجاري أو فكرة حرة واحصل على 3 تصاميم متجهة مختلفة فورًا.
  • أنواع QR اليومية: رابط موقع، شبكة واي فاي، واتساب، بطاقة جهة اتصال (vCard)، حسابات تواصل اجتماعي (إنستجرام، تيك توك، فيسبوك، يوتيوب، X، لينكدإن، سناب شات)، رقم هاتف، ونص حر.
  • تخصيص الشعار والصور المرجعية: اختر لوجو شركتك أو صورة مرجعية عبر منتقي الصور الآمن دون أذونات تخزين واسعة.
  • تحقق فعلي من قابلية المسح: يتم فحص كل تصميم تلقائيًا بالحجم الكبير وحجم الطباعة قبل التصدير باستخدام محرك ZXing.
  • تصدير احترافي: احفظ وشارك بصيغة PNG وSVG المتجهة وPDF جاهز للطباعة مع علامات القص.
  • ماسح ضوئي مجاني بالكاميرا ومن الصور: تجربة مسح سريعة وخالية من الإعلانات المزعجة مع سجل محلي كامل.
  • خصوصية كاملة: جميع رموزك وسجلك وتصاميمك تُحفظ محليًا على جهازك فقط.

  التطبيق مجاني ومدعوم بإعلانات Google AdMob غير المزعجة مع تحكم واضح في الخصوصية وتفضيلات الإعلانات.

### English (en — International)
- **Title (9 chars):** `QR Art AI`
- **Short Description (77 chars):** `Free artistic QR code studio & scanner for Wi-Fi, WhatsApp, vCard & social`
- **Promotional Copy:**
  Turn any business idea into a real scannable vector QR design. Create Wi-Fi, WhatsApp, Contact, and Social QR codes, verify scannability, and export PNG, SVG, or print-ready PDF for free.
- **Full Description (English):**
  QR Art AI is a free, privacy-first Android studio for designing, verifying, and scanning artistic QR codes — no subscriptions, no mandatory accounts, and full Arabic (RTL) + English (LTR) support.

  Key Features:
  • Creative QR Studio: Enter any custom business or idea to generate 3 distinct vector QR proposals locally.
  • Everyday QR Types: Website URL, Wi-Fi network, WhatsApp chat, vCard Contact, Social Media (Instagram, TikTok, Facebook, YouTube, X, LinkedIn, Snapchat), Phone, and plain Text.
  • Logo & Reference Blending: Import your brand logo or reference image using Android's zero-permission Photo Picker.
  • Real ZXing Scan Verification: Every design is automatically decoded at full size and print size before export.
  • Multi-Format Export: Save and share PNG, scalable SVG, and A4 print-ready PDF files.
  • Ad-Free Camera & Gallery Scanner: Live CameraX QR scanning with flashlight toggle, gallery decoding, and local QR history.
  • Privacy First: Your generated codes, logos, and scan history stay on your device.

  QR Art AI is free and supported by non-intrusive Google AdMob ads with explicit user privacy controls.

## 2. Target Markets & Keyword Themes (Phase 4)
- **Egypt / Saudi Arabia / UAE / MENA:** تصميم باركود، صانع QR عربي، قارئ باركود، QR واي فاي، باركود واتساب، باركود منيو، QR عيادات وعقارات.
- **International (EN):** QR code maker, artistic QR generator, SVG QR export, Wi-Fi QR scanner, vCard QR, social media QR.

## 3. Store Assets Checklist
- **Adaptive Launcher Icon:** Already generated and configured in `app/src/main/res/mipmap-*/ic_launcher*.png` and `drawable/ic_launcher_foreground.xml`.
- **Feature Graphic (1024×500):** Pending real designer capture or export before Play submission.
- **Screenshots (Phone 16:9 / 9:16):** **Not yet captured** (no Android emulator/ADB is available in this container). Capture 6–8 real screenshots from a physical Android device or emulator showing:
  1. Home (Arabic RTL & English LTR)
  2. Creative QR Studio (Wi-Fi / Social / Custom prompt)
  3. 3 Generated Artistic Proposals + Verified Badge
  4. Live Customization (Color, Module Shape, Motif)
  5. Live CameraX Scanner (ad-free)
  6. Export Sheet (PNG / SVG / PDF) & Settings/Privacy

## 4. AdMob & Play Console Release Requirements
1. Create a Google AdMob account (free — no billing account needed to earn).
2. Add the app linked to Google Play Store listing and replace the official test IDs in:
   - `app/src/main/AndroidManifest.xml` (`com.google.android.gms.ads.APPLICATION_ID`)
   - `app/src/main/java/com/example/ads/AdConfig.kt` (Banner, Interstitial, Rewarded, Native unit IDs)
3. Host a free static website (e.g., GitHub Pages) containing:
   - `privacy-policy.html` (linked inside Play Console & app listing)
   - `app-ads.txt`: `google.com, pub-XXXXXXXXXXXXXXXX, DIRECT, f08c47fec0942fa0`
4. Complete Google Play **Data Safety** form (disclose AdMob Advertising ID & approximate location for ads; QR payloads remain on-device).
5. Integrate Google UMP SDK consent form before serving live ads to EEA/UK users.
6. Multi-user analytics & estimated ad revenue by country come directly from the **Google AdMob** and **Google Play Console** dashboards (never fabricated on-device).

## 5. Phase 5 — Responsive Web / PWA Plan (After Android MVP Validation)
- **Status:** Planned only (not built or deployed yet).
- **Recommended Zero-Cost Stack:** Static HTML/TypeScript + Vite + Canvas/SVG QR generator (`qrcode` MIT package) + `jsQR` / `BarcodeDetector` camera scanner + `manifest.webmanifest` + Service Worker offline cache.
- **Zero-Cost Hosting:** Cloudflare Pages or GitHub Pages (free tier, no recurring server cost).
- **Monetization:** Google AdSense (after domain verification & traffic review) with the same non-intrusive ad placement rules as Android.
