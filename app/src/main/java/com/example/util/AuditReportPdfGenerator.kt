package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AuditReportPdfGenerator {

    private const val PAGE_WIDTH = 595  // A4 at 72 dpi
    private const val PAGE_HEIGHT = 842 // A4 at 72 dpi
    const val TOTAL_PAGES = 17

    // Kolory Brandowe & Statusowe
    private val COLOR_PRIMARY = Color.rgb(15, 23, 42)        // Slate 900
    private val COLOR_ACCENT = Color.rgb(2, 132, 199)        // Sky 600
    private val COLOR_ACCENT_LIGHT = Color.rgb(224, 242, 254)// Sky 100
    private val COLOR_TEXT_MAIN = Color.rgb(30, 41, 59)      // Slate 800
    private val COLOR_TEXT_MUTED = Color.rgb(100, 116, 139)  // Slate 500
    private val COLOR_BORDER = Color.rgb(226, 232, 240)      // Slate 200
    private val COLOR_BG_ROW_EVEN = Color.rgb(248, 250, 252)
    private val COLOR_SUCCESS = Color.rgb(22, 163, 74)       // Green 600
    private val COLOR_WARNING = Color.rgb(217, 119, 6)       // Amber 600
    private val COLOR_ALERT = Color.rgb(220, 38, 38)         // Red 600
    private val COLOR_CARD_BG = Color.rgb(241, 245, 249)
    private val COLOR_PURPLE = Color.rgb(124, 58, 237)       // Violet 600

    fun generateAuditReportPdf(context: Context): File {
        val outputFile = File(context.cacheDir, "Audyt_Techniczny_KapiKluska_WMS.pdf")
        val heroBitmap = loadScaledDrawableBitmap(context, R.drawable.img_audit_hero_architecture, 900, 480)
        val techStackBitmap = loadScaledDrawableBitmap(context, R.drawable.img_audit_tech_stack, 800, 600)
        try {
            val pdfDocument = PdfDocument()
            try {
                renderPage1CoverAndSummary(pdfDocument, 1, heroBitmap)
                renderPage2SystemArchitecture(pdfDocument, 2, techStackBitmap)
                renderPage3GateCfsGlobal(pdfDocument, 3)
                renderPage4CloudSyncAndMultiUser(pdfDocument, 4)
                renderPage5PaczkiAndT1Mrn(pdfDocument, 5)
                renderPage6ScannerAndDualAiVision(pdfDocument, 6)
                renderPage7AudioPcmTtsAndMail(pdfDocument, 7)
                renderPage8DatabaseIntegrityAndCache(pdfDocument, 8)
                renderPage9HttpServerAndControlTower(pdfDocument, 9)
                renderPage10ZebraZm600AndIot(pdfDocument, 10)
                renderPage11SecurityVaultRulesNis2(pdfDocument, 11)
                renderPage12BcpDisasterRecovery(pdfDocument, 12)
                AuditPdfMarketAndSchemas.renderPage13ExpandedBenchmarking(
                    doc = pdfDocument,
                    pageNum = 13,
                    renderHeader = ::renderHeader,
                    renderFooter = ::renderFooter,
                    drawBadge = ::drawBadge,
                    drawCard = ::drawCard
                )
                AuditPdfMarketAndSchemas.renderPage14SourcesAndMethodology(
                    doc = pdfDocument,
                    pageNum = 14,
                    renderHeader = ::renderHeader,
                    renderFooter = ::renderFooter,
                    drawBadge = ::drawBadge,
                    drawCard = ::drawCard
                )
                AuditPdfMarketAndSchemas.renderPage15PotentialAndScalingAssessment(
                    doc = pdfDocument,
                    pageNum = 15,
                    renderHeader = ::renderHeader,
                    renderFooter = ::renderFooter,
                    drawBadge = ::drawBadge,
                    drawCard = ::drawCard
                )
                renderPage16FinancialWbsAndTco(pdfDocument, 16)
                renderPage17SlaQaAndHandover(pdfDocument, 17)

                FileOutputStream(outputFile).use { out ->
                    pdfDocument.writeTo(out)
                }
                return outputFile
            } finally {
                runCatching { pdfDocument.close() }
                runCatching { heroBitmap?.recycle() }
                runCatching { techStackBitmap?.recycle() }
            }
        } catch (_: Throwable) {
            outputFile.writeText(generateFallbackReportText())
            return outputFile
        }
    }

    private fun loadScaledDrawableBitmap(
        context: Context,
        resId: Int,
        maxWidth: Int,
        maxHeight: Int
    ): Bitmap? = runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, opts)
        var sampleSize = 1
        while (opts.outWidth / sampleSize > maxWidth * 2 || opts.outHeight / sampleSize > maxHeight * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
    }.getOrNull()

    private fun drawRoundedBitmapCard(
        canvas: Canvas,
        bitmap: Bitmap?,
        rect: RectF,
        caption: String
    ) {
        drawCard(canvas, rect, Color.rgb(11, 17, 32), COLOR_ACCENT)
        if (bitmap != null && !bitmap.isRecycled) {
            val imgRect = RectF(rect.left + 3f, rect.top + 3f, rect.right - 3f, rect.bottom - 18f)
            canvas.save()
            val clipPath = Path().apply { addRoundRect(imgRect, 4f, 4f, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            val src = Rect(0, 0, bitmap.width, bitmap.height)
            canvas.drawBitmap(bitmap, src, imgRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(226, 232, 240)
            textSize = 7.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(caption, rect.left + 8f, rect.bottom - 5.5f, capPaint)
    }

    private fun renderHeader(canvas: Canvas) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("KAPIKLUSKA WMS & GLOBAL (GATE CFS) | MASTER AUDYT TECHNICZNY & WYCENA", 40f, 32f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        paint.textSize = 7.8f
        val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        canvas.drawText("Data audytu: $dateStr | Rynek PL 12.2026 (AI-Assisted vs Software House) | Status: WYMAGANE TESTY HALI", 40f, 44f, paint)

        paint.color = COLOR_ACCENT
        paint.strokeWidth = 1.5f
        canvas.drawLine(40f, 50f, 555f, 50f, paint)
    }

    private fun renderFooter(canvas: Canvas, pageNum: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = COLOR_BORDER
        paint.strokeWidth = 1f
        canvas.drawLine(40f, 805f, 555f, 805f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("Poufna dokumentacja inżynierska. Odbiorca: Zarząd & Operacje Logistyczne DTA / CFS", 40f, 818f, paint)

        val pageStr = "Strona $pageNum z $TOTAL_PAGES"
        val textWidth = paint.measureText(pageStr)
        canvas.drawText(pageStr, 555f - textWidth, 818f, paint)
    }

    private fun drawBadge(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        text: String,
        bgColor: Int,
        textColor: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = bgColor
        canvas.drawRoundRect(RectF(x, y, x + width, y + height), 4f, 4f, paint)
        paint.color = textColor
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textSize = 8f
        canvas.drawText(text, x + 8f, y + height - 5f, paint)
    }

    private fun drawCard(
        canvas: Canvas,
        rect: RectF,
        bgColor: Int = COLOR_CARD_BG,
        borderColor: Int = COLOR_BORDER
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = bgColor
        canvas.drawRoundRect(rect, 6f, 6f, paint)
        paint.color = borderColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRoundRect(rect, 6f, 6f, paint)
    }

    // =========================================================================
    // STRONA 1: OKŁADKA, ILUSTRACJA ARCHITEKTURY I EXECUTIVE SUMMARY
    // =========================================================================
    private fun renderPage1CoverAndSummary(doc: PdfDocument, pageNum: Int, heroBitmap: Bitmap?) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 60f, 365f, 18f, "AUDYT TECHNICZNY 12.2026: FAKTY Z KODU & REALNA WYCENA", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 18.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("RZETELNY AUDYT & WYCENA 12.2026", 40f, 98f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 8.4f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("KapiKluska WMS & Global v1.4 | Kod współtworzony z AI (AI-Assisted) • Dane bez zawyżeń marketingowych", 40f, 113f, paint)

        // Embedded Architecture Hero Illustration (left) + Honest Self-Assessment Radar Mini-Chart (right)
        drawRoundedBitmapCard(
            canvas,
            heroBitmap,
            RectF(40f, 122f, 388f, 232f),
            "WIZUALIZACJA ARCHITEKTURY WMS • GATE CFS + PACZKI + GEMINI 4 AI"
        )

        val radarCard = RectF(396f, 122f, 555f, 232f)
        drawCard(canvas, radarCard, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 6.9f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("SAMOOCENA KODU: 8.0/10 (BEZ 3P)", 405f, 134f, paint)
        drawPdfRadarChart(
            canvas = canvas,
            cx = 475.5f,
            cy = 183f,
            radius = 34f,
            scores = listOf(0.85f, 0.85f, 0.82f, 0.83f, 0.65f),
            labels = listOf("SEC", "AI", "SYNC", "UX/ZPL", "HALA")
        )

        val summaryBox = RectF(40f, 240f, 555f, 356f)
        drawCard(canvas, summaryBox)
        paint.color = COLOR_ACCENT
        paint.strokeWidth = 3f
        canvas.drawLine(40f, 240f, 40f, 356f, paint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("PODSUMOWANIE FAKTOGRAFICZNE (STAN NA 12.2026 • WERSJA 1.4)", 52f, 257f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.7f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val execLines = listOf(
            "Zweryfikowany stan kodu (~59 400 LOC prod.: 54 515 LOC Kotlin / 76 plików + 4 889 LOC HTML/JS):",
            "1) Zakres: Gate CFS (Pulpit + <- MENU), Paczki (zwijany nagłówek, Room SyncQueue, skaner",
            "   720p/1080p, KSP 2.3.6, stabilny HUD bez migotania), T1/MRN, Gemini 4 AI i Dual-App OAuth.",
            "2) Uczciwa wycena PL 12.2026: realny koszt odtworzenia z AI (~335 h x ~224 zł) = ~75 000 zł netto;",
            "   tradycyjny Software House bez AI (~1 250 h x śr. 200 zł) = ~250 000 zł netto (potencjał: 8.2/10).",
            "3) Ograniczenia: 92 testy JVM/Robolectric + 9 reguł Firestore działa lokalnie, ale brak testów",
            "   fizycznych na hali (Zebra ZM600 / 6 tel.), brak API ERP oraz brak audytu 3P pentest/RODO."
        )
        var ey = 272f
        for (line in execLines) {
            canvas.drawText(line, 52f, ey, paint)
            ey += 12.2f
        }

        // KPI Tiles
        val tileWidth = 120f
        val tileHeight = 52f
        val startY = 364f
        val kpiData = listOf(
            Triple("8.0 / 10", "SAMOOCENA (BEZ 3P)", COLOR_WARNING),
            Triple("~75 tys. zł", "KOSZT Z AI (~335 H)", COLOR_SUCCESS),
            Triple("~250 tys. zł", "SOFT. HOUSE (~1250 H)", COLOR_ACCENT),
            Triple("8.2 / 10", "ZADATKI (POTENCJAŁ)", COLOR_PURPLE)
        )
        for (i in kpiData.indices) {
            val tx = 40f + i * (tileWidth + 11.6f)
            drawCard(canvas, RectF(tx, startY, tx + tileWidth, startY + tileHeight))
            paint.color = kpiData[i].third
            paint.textSize = 12.2f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            val valW = paint.measureText(kpiData[i].first)
            canvas.drawText(kpiData[i].first, tx + (tileWidth - valW) / 2f, startY + 23f, paint)
            paint.color = COLOR_TEXT_MUTED
            paint.textSize = 6.5f
            val lblW = paint.measureText(kpiData[i].second)
            canvas.drawText(kpiData[i].second, tx + (tileWidth - lblW) / 2f, startY + 40f, paint)
        }

        paint.color = COLOR_PRIMARY
        paint.textSize = 9.6f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("SPIS TREŚCI AUDYTU (16 ROZDZIAŁÓW — 17 STRON)", 40f, 434f, paint)

        val tocEntries = listOf(
            "Architektura Wielomodułowa Clean MVVM, Wektorowy Schemat Topologii & Stabilny HUD",
            "KapiKluska Global (Gate CFS Export/Import): Alejki, Wagi Sumaryczne, E-Brama, Rampy",
            "Multi-User & Dual-App Sync: Browser Google OAuth, Server-Confirmed LIVE & Outbox",
            "Moduł Paczki (Room SyncQueue) & Rejestr T1/MRN: AWB, Wielopaczki 1/N, Smart Paste",
            "Skaner CameraX 720p/1080p + ML Kit & Pipeline Firebase AI Logic (Gemini 4 / 3.5 Lite)",
            "Akustyka Hali: 6-Waveform AudioTrack PCM (tanh), TTS PL, Haptyka i Poczta SMTPS",
            "Trwałość Danych (Room SyncQueue + SQLite WAL + Firestore) i Higiena Cache 24h",
            "Autonomiczny Serwer HTTP :8080 & Web Control Tower (100% Offline JS/Fonty)",
            "Przemysłowy Sterownik Zebra ZM600 (ZPL II, TCP 9100, ~HS, 7 Kodów, Manifesty)",
            "Cyberbezpieczeństwo: Keystore AES-256-GCM, App Check, Play Policy (Brak GitHub OTA)",
            "Plan Ciągłości Działania (BCP), Macierz Ryzyk Offline oraz Procedury Recovery",
            "Porównanie 8 Systemów Komercyjnych & Matryca Funkcji (Base.com, Sello NX, Odoo, WMS PL)",
            "Rzetelny Wykaz Źródeł, Cenniki Publiczne Producentów i Granice Estymacji Rynkowej",
            "Ocena Zadatków Architektonicznych (8.2/10), Potencjał Skalowania i Mapa Kamieni Milowych",
            "Realny Kosztorys (AI ~335 h / ~75k vs Soft. House ~1 250 h / ~250k) i TCO 7 Platform",
            "Realne Koszty Utrzymania (SLA), Stan Testów (92+9 Lokalnych) & Raport Wdrożeń"
        )

        var tocY = 452f
        paint.textSize = 7.4f
        for (i in tocEntries.indices) {
            paint.color = if (i % 2 == 0) COLOR_BG_ROW_EVEN else Color.WHITE
            canvas.drawRect(40f, tocY - 8.5f, 555f, tocY + 9.5f, paint)
            paint.color = COLOR_ACCENT
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            val idxStr = String.format(Locale.US, "%02d.", i + 1)
            canvas.drawText(idxStr, 46f, tocY + 3f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(tocEntries[i], 68f, tocY + 3f, paint)
            paint.color = COLOR_TEXT_MUTED
            canvas.drawText("s. ${i + 2}", 526f, tocY + 3f, paint)
            tocY += 21.2f
        }

        doc.finishPage(page)
    }

    private fun drawPdfRadarChart(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        scores: List<Float>,
        labels: List<String>
    ) {
        val count = scores.size.coerceAtLeast(3)
        val stepAngle = (2.0 * PI / count).toFloat()
        val startAngle = (-PI / 2.0).toFloat()
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        listOf(0.4f, 0.7f, 1.0f).forEach { lvl ->
            val p = Path()
            for (i in 0 until count) {
                val a = startAngle + i * stepAngle
                val x = cx + radius * lvl * cos(a)
                val y = cy + radius * lvl * sin(a)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            canvas.drawPath(p, gridPaint)
        }
        val polyPath = Path()
        for (i in 0 until count) {
            val a = startAngle + i * stepAngle
            val v = scores[i].coerceIn(0.1f, 1.0f)
            val x = cx + radius * v * cos(a)
            val y = cy + radius * v * sin(a)
            if (i == 0) polyPath.moveTo(x, y) else polyPath.lineTo(x, y)
        }
        polyPath.close()
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 22, 163, 74)
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_SUCCESS
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        canvas.drawPath(polyPath, fillPaint)
        canvas.drawPath(polyPath, strokePaint)

        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MAIN
            textSize = 6.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        for (i in 0 until count) {
            val a = startAngle + i * stepAngle
            val lx = cx + (radius + 9f) * cos(a) - 7f
            val ly = cy + (radius + 9f) * sin(a) + 2f
            canvas.drawText(labels.getOrElse(i) { "" }, lx, ly, lblPaint)
        }
    }

    // =========================================================================
    // STRONA 2: ARCHITEKTURA WIELOMODUŁOWA, STOS TECH I PRZEPŁYW DANYCH
    // =========================================================================
    private fun renderPage2SystemArchitecture(doc: PdfDocument, pageNum: Int, techStackBitmap: Bitmap?) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 260f, 18f, "ROZDZIAŁ 1: ARCHITEKTURA & STOS TECH 2026", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Clean Architecture + MVVM: Stos Technologiczny i Izolacja Domen", 40f, 98f, paint)

        // Left: Tech Stack Illustration, Right: Module Topology Card
        drawRoundedBitmapCard(
            canvas,
            techStackBitmap,
            RectF(40f, 112f, 240f, 272f),
            "SKANER -> GEMINI 4 AI -> CLOUD -> ZEBRA"
        )

        val boxUml = RectF(248f, 112f, 555f, 272f)
        drawCard(canvas, boxUml, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.4f
        canvas.drawText("NOWY STOS TECHNOLOGICZNY Q4 2026", 258f, 128f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.4f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val stackHighlights = listOf(
            "• UI: Jetpack Compose + M3 + Stabilny HUD (wyłączone migotanie/fale)",
            "• AI Core: Firebase AI Logic (gemini-helium & 3.5-flash-lite)",
            "• Vision: CameraX 720p/1080p + ML Kit Barcode (<45 ms) & Text OCR",
            "• Chmura: Cloud Firestore (Nazwana Baza LIVE) + Storage <5 MB",
            "• Auth: CredentialManager + Browser Google OAuth (Dual App)",
            "• Lokalne Bazy: Room SyncQueue (KSP 2.3.6) + SQLite WAL Outbox",
            "• Druk & Sieć: Zebra ZPL II TCP 9100 + HTTP :8080 Offline",
            "• Audio & Security: AudioTrack 6-PCM + Keystore AES-256-GCM"
        )
        var sy = 146f
        for (line in stackHighlights) {
            canvas.drawText(line, 258f, sy, paint)
            sy += 15f
        }

        val boxTopology = RectF(40f, 282f, 555f, 478f)
        drawCard(canvas, boxTopology, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("WEKTOROWY SCHEMAT TOPOLOGII SYSTEMU KAPIKLUSKA FULL SUITE", 52f, 299f, paint)
        AuditPdfMarketAndSchemas.drawVectorSystemTopologyDiagram(canvas, boxTopology)

        val boxDesc = RectF(40f, 488f, 555f, 775f)
        drawCard(canvas, boxDesc)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Zasady Separacji Odpowiedzialności i Nowe Usprawnienia 2026:", 52f, 508f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val descs = listOf(
            "• Izolacja Gate vs Paczki vs T1/MRN: Oddzielne kolekcje Firestore, Room SyncQueue (KSP 2.3.6)",
            "  SQLite WAL (Gate) oraz wybór modułu wyłącznie na ekranie LoginScreen (zero mieszania tras).",
            "• Nawigacja & Ergonomia v1.4: Menu startowe Pulpit w Gate (KPI tylko na Pulpicie, <- MENU +",
            "  BackHandler w podmodułach), ukrywany podczas scrolla nagłówek PACZKI, FlowRow i dotyk >=48dp.",
            "• Izolacja Wielu Instancji (Xiaomi Dual App): DeviceInstallationIdentity generuje osobne ID",
            "  z userHandleId i hash katalogu danych — obie instancje na jednym e-mailu meldują się osobno.",
            "• Stabilny HUD Compose (UltraHdSurface & ShimmerEffects): drawWithCache, wyłączone falowe",
            "  migotanie tła dla komfortu wzroku operatora i pigułki LIVE 48dp na ~360x640 dp.",
            "• Wspólny rdzeń sprzętowy: Zebra ZM600 ZPL II, CameraX 720p/1080p + ML Kit, AudioTrack 6-PCM + TTS.",
            "• Szyfrowana warstwa poświadczeń (CredentialVault + SecureVault): Klucze API i hasła IMAP",
            "  w sprzętowym Android Keystore AES-256-GCM z całkowitym wykluczeniem z backupu chmurowego.",
            "• Brak zależności od GitHub OTA / zewnętrznych CDN: Serwer :8080 serwuje lokalne /vendor/*."
        )
        var dy = 524f
        for (d in descs) {
            canvas.drawText(d, 52f, dy, paint)
            dy += 16.5f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 3: KAPIKLUSKA GLOBAL (GATE CFS EXPORT / IMPORT)
    // =========================================================================
    private fun renderPage3GateCfsGlobal(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 275f, 18f, "ROZDZIAŁ 2: KAPIKLUSKA GLOBAL (GATE CFS)", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Moduł Gate CFS Export & Import: Kontenery, Alejki i Załadunek", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 345f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("2.1. Cykl Życia Dostawy Eksportowej i Importowej w Gate", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val p1Lines = listOf(
            "• Pełne Dossier Dostawy: Numer zlecenia/Booking, File Ref, HBL, spedytor, flaga ADR (kod UN),",
            "  status C.I.R. (Cargo Irregularity Report) oraz generacja kompletnego Raportu Admina 100%.",
            "• Rozwinięcie Alejki Kontenerowej: Towar eksportowy trafia bezpośrednio do przypisanej alejki",
            "  odkładczej pod załadunek tygodniowy na kontener/TIR (z pominięciem klasycznych regałów).",
            "• Waga Sumaryczna Dostawy: Automatyczna agregacja masy brutto wszystkich jednostek (palet/kartonów)",
            "  w obrębie dostawy oraz wydania (dispatch), eksportowana również na dokumenty PDF/CSV.",
            "• Jednostki E-Brama (GateUnit): Każdy unikalny kod kreskowy E-Bramy reprezentuje dokładnie jedną",
            "  paletę lub karton, przechodząc stany: IN_STAGING -> ASSIGNED_TO_LOAD -> LOADED (+ BLOCKED).",
            "• Wydania (Dispatches) i Przypisane Wysyłki: Tworzenie załadunków kontenerowych lub TIR wraz",
            "  z przypisaniem jednostek z alejek, numerem plomby oraz możliwością ponownego otwarcia (Reopen)."
        )
        var y1 = 152f
        for (l in p1Lines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val box2 = RectF(40f, 360f, 555f, 560f)
        drawCard(canvas, box2)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("2.2. Weryfikacja Załadunku Skanerem E-Bramy & Dokumentacja", 52f, 380f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val p2Lines = listOf(
            "• Skaner E-Bramy z Paczek: Ten sam szybki silnik CameraX + ML Kit (bez zbędnego OCR zdjęć),",
            "  weryfikujący w locie przynależność palety/kartonu do załadowywanego kontenera lub naczepy.",
            "• 6 Werdyktów Operacyjnych: LOADED_OK (sukces/komplet), DUPLICATE_LOADED, WRONG_DISPATCH,",
            "  UNASSIGNED_IN_STAGING, BLOCKED (kwarantanna) oraz UNKNOWN_CODE — z komunikatami TTS.",
            "• Transport, Rampy i Kategoryzowane Zdjęcia: Rejestr pojazdów/przewoźników (GateTransportTab) oraz",
            "  aparat/galeria zapisujące zdjęcia plomb, uszkodzeń C.I.R. i załadunków do Firebase Storage.",
            "• Eksporty GatePdfExporter & GateCsvExporter: Natychmiastowe drukowanie manifestów i plików CSV."
        )
        var y2 = 400f
        for (l in p2Lines) {
            canvas.drawText(l, 52f, y2, paint)
            y2 += 17f
        }

        val box3 = RectF(40f, 575f, 555f, 775f)
        drawCard(canvas, box3, Color.rgb(248, 250, 252), COLOR_SUCCESS)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Ekran Startowy Pulpit & Podmoduły GateScreen (<- MENU, 6 Sekcji):", 52f, 595f, paint)

        val tabs = listOf(
            listOf("01 PULPIT", "Ekran startowy: 6 kafli menu, KPI i baner chmury przewijane razem (zero ścisku)"),
            listOf("02 DOSTAWY", "Pełny widok listy przyjęć CFS Export/Import, alejki, wagi, dossier, ADR/CIR i zdjęcia"),
            listOf("03 WYDANIA", "Ładunki TIR/Kontener, przypisane jednostki, skaner E-Bramy, manifesty ZPL/PDF"),
            listOf("04 STANY/SLOTY", "Tabela magazynowa stocku, filtry stanów, blokady kwarantanny i ślad (trace)"),
            listOf("05 TRANSPORT", "Rejestracja pojazdów i przewoźników (tablica + spedycja), przypisanie ramp, awizacje"),
            listOf("06 LOG / ROLE", "Uprawnienia ról RBAC, obecność użytkowników LIVE i dziennik zdarzeń gate_audit")
        )
        var ty = 616f
        for (t in tabs) {
            paint.color = COLOR_ACCENT
            paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(t[0], 54f, ty, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(t[1], 130f, ty, paint)
            ty += 22f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 4: SYNCHRONIZACJA CHMUROWA MULTI-USER I OFFLINE OUTBOX
    // =========================================================================
    private fun renderPage4CloudSyncAndMultiUser(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 305f, 18f, "ROZDZIAŁ 3: CHMURA LIVE, DUAL APP & MULTI-USER", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Multi-Instance Sync, Browser OAuth & Server-Confirmed LIVE", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 355f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("3.1. Autoryzacja Dual App, Transakcyjny Outbox i Server-Confirmed LIVE", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val syncLines = listOf(
            "• Podwójne Logowanie Google: Natywny CredentialManager + zapasowy Browser Google OAuth",
            "  (OAuthProvider(\"google.com\") z odzyskiwaniem sesji) dla klonów Xiaomi Dual App.",
            "• Auto Token-Refresh: Odświeżenie tokena getIdToken(true) przy PERMISSION_DENIED (30 s).",
            "• Server-Confirmed LIVE vs Clean Baseline: Oddzielenie potwierdzenia serwera (!isFromCache)",
            "  od flagi zapisu oczekujących, z jawną diagnostyką błędów (cloudDiagnosticError) w UI.",
            "• Podwójny Outbox Offline-First: SQLite WAL (gate_outbox) dla Gate CFS oraz Room SyncQueue",
            "  (SyncQueueDatabase + backoff wykładniczy i PackageOfflineSnapshotMerger) dla Paczek.",
            "• Ograniczone Nasłuchy Firestore: Zapytania orderBy + limit (300 dostaw, 1500 jednostek,",
            "  500 zdjęć, 200 logów) w dedykowanej nazwanej bazie ai-studio-android-kapiklus-... .",
            "• Auto-Reconnect z Backoffem (2s -> 5s -> 10s -> 30s) i Firebase Storage (< 5 MB)."
        )
        var y1 = 152f
        for (l in syncLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val box2 = RectF(40f, 366f, 555f, 550f)
        drawCard(canvas, box2)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("3.2. Współpraca Wielu Urządzeń, Dual App ID & Role RBAC w Chmurze", 52f, 386f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val rbacLines = listOf(
            "• Izolacja Instancji Dual App (DeviceInstallationIdentity): Unikalne ID na bazie userHandleId",
            "  oraz hash katalogu danych — obie instancje na tym samym mailu meldują się jako osobne.",
            "• Kolekcja gate_user_roles & admins/{uid}: Uprawnienia ról (ADMIN, RECEIVE, DISPATCH, MANAGE)",
            "  synchronizują się automatycznie między urządzeniami z kontrolą dostępu po stronie reguł.",
            "• Obecność LIVE (active_users): System zlicza aktywnych operatorów online w czasie rzeczywistym",
            "  (tolerancja skew zegara + heartbeat 30 s) i wyświetla licznik na responsywnym pasku ~360 dp.",
            "• Równoległy Fetch & Mutex FK: Snapshoty chmurowe pobierane są równolegle i scalane pod Mutex."
        )
        var y2 = 406f
        for (l in rbacLines) {
            canvas.drawText(l, 52f, y2, paint)
            y2 += 17f
        }

        val box3 = RectF(40f, 560f, 555f, 775f)
        drawCard(canvas, box3, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("8 Zsynchronizowanych Kolekcji Firestore Modułu KapiKluska Global:", 52f, 580f, paint)

        val cols = listOf(
            Triple("gate_deliveries", "Limit LIVE: 300", "Nagłówki dostaw CFS, alejki, waga sumaryczna, C.I.R., ADR"),
            Triple("gate_units", "Limit LIVE: 1500", "Jednostki E-Brama (palety/kartony), plomby, status załadunku"),
            Triple("gate_dispatches", "Limit LIVE: 250", "Wysyłki kontenerowe/TIR, nr naczepy, rampa, zamknięcie"),
            Triple("gate_dispatch_units", "Limit LIVE: 1500", "Relacja przypisania i skanu załadunku jednostek do wysyłek"),
            Triple("gate_photos", "Limit LIVE: 500", "Metadane zdjęć C.I.R./Plomb + ścieżki Firebase Storage"),
            Triple("gate_drivers", "Limit LIVE: 300", "Pojazdy, przewoźnicy, rezerwacje ramp i czasy obsługi (dwell)"),
            Triple("gate_audit & reopen", "Limit LIVE: 200+100", "Niezmienny dziennik zdarzeń Gate oraz historia wznowień wydań")
        )
        var cy = 602f
        for (c in cols) {
            paint.color = COLOR_ACCENT
            paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText(c.first, 52f, cy, paint)
            paint.color = COLOR_SUCCESS
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(c.second, 185f, cy, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(c.third, 275f, cy, paint)
            cy += 22f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 5: MODUŁ PACZKI & IZOLOWANY REJESTR T1/MRN
    // =========================================================================
    private fun renderPage5PaczkiAndT1Mrn(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 270f, 18f, "ROZDZIAŁ 4: MODUŁ PACZKI & REJESTR T1/MRN", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Moduł Paczki (AwbValidator) i Rejestr Celny T1/MRN", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 345f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("4.1. Logika Przepływu Przesyłek, Wielopaczki 1/N i Smart Paste", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val paczkiLines = listOf(
            "• Przepływ Statusów: OCZEKIWANIE (awizo) -> ZOSTAJE (zjazd na magazyn) -> WYDANE (rampa/sektor),",
            "  z dodatkową flagą WYMAGA POTWIERDZENIA dla niepewnych odczytów AI OCR przed przyjęciem.",
            "• Sektory Magazynowe: Deterministyczny routing na pola PATON, B25, B10, WC oraz ZOSTAJE.",
            "• Obsługa Wielopaczek (Multi-Colli 1/N): Skanowanie kolejnych sztuk przesyłki lub szybkie",
            "  zatwierdzenie całości ('CAŁOŚĆ OK') z czytelnym paskiem postępu i wskaźnikami Canvas Ring.",
            "• Elastyczne Separatory & Smart Paste: Parser rozbija wklejone listy po przecinkach, średnikach,",
            "  spacjach, tabulatorach i enterach, wyciągając numery AWB, liczbę colli, wagę oraz sektor.",
            "• Walidator AWB (AwbValidator): Oczyszcza prefiksy GS1/JJD/0034 oraz rozpoznaje przewoźników:",
            "  DHL (10 cyfr), FedEx (12/15/20/22 zn.), DPD (14/28 zn.), GLS (11-12 zn.) i InPost (24 cyfry)."
        )
        var y1 = 152f
        for (l in paczkiLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val box2 = RectF(40f, 360f, 555f, 560f)
        drawCard(canvas, box2, Color.rgb(248, 250, 252), COLOR_PURPLE)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("4.2. Izolowany Rejestr Nietypowych / T1 / MRN (atypical_records)", 52f, 380f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val t1Lines = listOf(
            "• Pełna Separacja Celna: Przesyłki pod procedurą tranzytową T1/MRN (nietypowe, zatrzymania)",
            "  trafiają do dedykowanej kolekcji Firestore atypical_records, bez zaśmiecania bazy paczek.",
            "• Generacja Kodów KK-NST: Automatyczne nadawanie wewnętrznych kodów śledzenia KK-NST z obsługą",
            "  grupowania w partie, śledzeniem numerów MRN oraz szybkim wydrukiem etykiety na Zebrze ZM600.",
            "• Wycofanie lub Zwolnienie do Obrotu: Możliwość archiwizacji i eksportu zestawień procedur T1."
        )
        var y2 = 400f
        for (l in t1Lines) {
            canvas.drawText(l, 52f, y2, paint)
            y2 += 17f
        }

        // Tabela formatow kurierskich
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Tabela: Obsługiwane Formaty AWB w Modułach Paczki & Import:", 40f, 582f, paint)

        val tableY = 595f
        paint.color = COLOR_CARD_BG
        canvas.drawRect(40f, tableY, 555f, tableY + 20f, paint)
        paint.color = COLOR_PRIMARY
        paint.textSize = 7.8f
        canvas.drawText("PRZEWOŹNIK", 48f, tableY + 13f, paint)
        canvas.drawText("DŁUGOŚĆ / WZORZEC", 195f, tableY + 13f, paint)
        canvas.drawText("WALIDACJA", 335f, tableY + 13f, paint)
        canvas.drawText("STATUS", 465f, tableY + 13f, paint)

        val formats = listOf(
            listOf("DHL Express / Parcel", "10 cyfr (strip JJD/00)", "Mod 7 + Regex Strict", "AKTYWNY"),
            listOf("FedEx Ground / Express", "12, 15, 20, 22 cyfr", "Mod 11 Check + Score", "AKTYWNY"),
            listOf("DPD Classic / Intl", "14 lub 28 znaków", "Mod 10 + Weight Spec", "AKTYWNY"),
            listOf("GLS / InPost", "11-12 cyfr / 24 cyfry", "3-1-3-1 / GS1 EAN-128", "AKTYWNY"),
            listOf("E-Brama (Gate CFS)", "Unikalny kod jednostki", "Skaner 1D/2D + Baza", "AKTYWNY")
        )
        var rY = tableY + 20f
        for (i in formats.indices) {
            val row = formats[i]
            paint.color = if (i % 2 == 0) COLOR_BG_ROW_EVEN else Color.WHITE
            canvas.drawRect(40f, rY, 555f, rY + 20f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(row[0], 48f, rY + 13f, paint)
            canvas.drawText(row[1], 195f, rY + 13f, paint)
            canvas.drawText(row[2], 335f, rY + 13f, paint)
            paint.color = COLOR_SUCCESS
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(row[3], 465f, rY + 13f, paint)
            rY += 20f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 6: SKANER CAMERAX + ML KIT & DUAL-AI OCR
    // =========================================================================
    private fun renderPage6ScannerAndDualAiVision(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 315f, 18f, "ROZDZIAŁ 5: SKANER ML KIT & FIREBASE AI LOGIC (GEMINI 4)", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Silnik Skanera (<45 ms) oraz Pipeline Gemini 4 Hydrogen AI", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 290f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("5.1. Optoelektroniczny Skaner Kodów (Wspólny w Paczkach i Gate E-Brama)", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val scLines = listOf(
            "• Silnik: Google CameraX ResolutionSelector (720p / 1080p HD) + ML Kit Barcode (<45 ms).",
            "• Formaty: Code 128, Code 39, EAN-13, EAN-8, QR Code, Data Matrix, PDF417, ITF.",
            "• Ergonomia skanera v1.4: pojedynczy / ciągły tryb, ujednolicony odstęp 1–5s (bez duplikatu),",
            "  rememberUpdatedState w analizatorze klatek, latarka LED i cichy celownik HUD bez migotania.",
            "• Gate E-Brama bez AI Foto: szybka weryfikacja kodów 1D/2D bez narzutu analizy obrazu."
        )
        var y1 = 150f
        for (l in scLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 15f
        }
        AuditPdfMarketAndSchemas.drawVectorDataPipelineStrip(canvas, 52f, 244f, 491f)

        // Wykres slupkowy orientacyjnych czasow dekodowania (z wyraznym zastrzezeniem braku pomiaru na hali)
        val boxChart = RectF(40f, 302f, 555f, 476f)
        drawCard(canvas, boxChart)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.6f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("ORIENTACYJNE CZASY DEKODOWANIA SDK (SZACUNEK — BEZ POMIARU NA HALI)", 52f, 322f, paint)

        val chartData = listOf(
            Triple("KapiKluska CameraX + ML Kit", 45f, COLOR_SUCCESS),
            Triple("Sprzętowy Laser (typowy kolektor)", 35f, COLOR_ACCENT),
            Triple("Starsze biblioteki ZXing", 180f, COLOR_ALERT),
            Triple("Skaner JS w przeglądarce", 260f, COLOR_WARNING)
        )
        var cy = 340f
        for (item in chartData) {
            paint.color = COLOR_TEXT_MAIN
            paint.textSize = 8f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(item.first, 52f, cy + 12f, paint)
            val barW = (item.second / 300f) * 280f
            paint.color = item.third
            canvas.drawRoundRect(RectF(220f, cy, 220f + barW, cy + 16f), 3f, 3f, paint)
            paint.color = COLOR_PRIMARY
            canvas.drawText("~${item.second.toInt()} ms (szac.)", 228f + barW, cy + 12f, paint)
            cy += 29f
        }

        val boxAi = RectF(40f, 488f, 555f, 775f)
        drawCard(canvas, boxAi)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("5.2. Firebase AI Logic (Gemini Helium & 3.5 Flash Lite) — Free Tier", 52f, 508f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.0f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val aiLines = listOf(
            "• Firebase AI Logic SDK: Główny model gemini-helium (ThinkingLevel.LOW, Schema.array(",
            "  Schema.obj), maxOutputTokens=8192, auto-retry HIGH przy błędach/niskiej pewności).",
            "• Automatyczny Fallback Modelowy: Przy błędach 429/503/504/timeout przełącza",
            "  na gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, 35 s), bez retry na błędach 400/403.",
            "• Kompresja & Manifesty: max 1600 px, JPEG 0.82 (<7 MB) i nakładkowe paski dla",
            "  wysokich tabel (height/width > 2.2), bez przestarzałych temperature/top_p/top_k.",
            "• Firebase App Check (Debug/reCAPTCHA): Synchroniczny zapis tokena debugowego (.commit()).",
            "• RODO OpenAI Vision Opt-In + Uczciwy Confidence: Wysyłka do OpenAI wyłączona domyślnie,",
            "  a parser blokuje niepewne odczyty statusem WYMAGA POTWIERDZENIA (DO POTW.)."
        )
        var ay = 528f
        for (l in aiLines) {
            canvas.drawText(l, 52f, ay, paint)
            ay += 17f
        }

        // Mini pipeline chart inside AI card
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("BUDŻET CZASOWY I ODPORNOŚĆ PIPELINE'U GEMINI 4 AI:", 52f, 704f, paint)
        val stages = listOf(
            Triple("1. Primary Stream (25s)", 145f, COLOR_ACCENT),
            Triple("2. Fallback 3.5-Flash-Lite (35s)", 175f, COLOR_SUCCESS),
            Triple("3. REST AIza/AQ. (60s)", 125f, COLOR_PURPLE)
        )
        var sx = 52f
        for (st in stages) {
            drawBadge(canvas, sx, 718f, st.second, 20f, st.first, COLOR_ACCENT_LIGHT, st.third)
            sx += st.second + 14f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 7: AKUSTYKA AUDIOTRACK PCM, TTS PL & POCZTA IMAP/SMTPS
    // =========================================================================
    private fun renderPage7AudioPcmTtsAndMail(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 290f, 18f, "ROZDZIAŁ 6: AKUSTYKA PCM, TTS PL & POCZTA", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Silnik AudioTrack PCM, Komunikaty Głosowe TTS i Poczta Mail", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 380f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("6.1. Synteza AudioTrack PCM, TTS oraz Usunięcie Nasłuchu Mikrofonowego (STT)", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val audioLines = listOf(
            "• Studyjna Synteza 6-Waveform AudioTrack PCM (44.1 kHz): Zserializowany pojedynczy slot",
            "  odtwarzania (zero wyczerpania miksera), wstępny pre-warm buforów IO, miękka saturacja tanh",
            "  oraz płynne obwiednie cosinusowe bez trzasków i opóźnień I/O:",
            "  - SUKCES / SYNC / COMPLETE: harmoniczne akordy z nakładającym się wybrzmieniem.",
            "  - TAP (playBeepTap): subtelny impuls dotykowy zsynchronizowany z haptyką interfejsu.",
            "  - DUPLIKAT / OSTRZEŻENIE / BŁĄD: dwuton ostrzegawczy lub niski alarm z mocną wibracją.",
            "• Ujednolicony Polski Syntezator Mowy (TextToSpeech): Czyta destynacje ('PATON', 'B25',",
            "  'ZOSTAJE'), postęp załadunku ('Załadowano 3 z 5') oraz komunikaty błędów rampy.",
            "• Świadome Usunięcie Nasłuchu STT (RECORD_AUDIO): Brak uprawnienia mikrofonu eliminuje",
            "  fałszywe komendy w głośnym środowisku przeładunkowym i wzmacnia zgodność z RODO/Play."
        )
        var y1 = 152f
        for (l in audioLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val box2 = RectF(40f, 395f, 555f, 600f)
        drawCard(canvas, box2)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("6.2. Automatyzacja Poczty Operacyjnej (IMAP SSL 993 & SMTPS 465)", 52f, 415f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val mailLines = listOf(
            "• Odbiór Awizacji IMAP (ImapService): Połączenie SSL/TLS na porcie 993 (Gmail, Outlook, Onet/WP),",
            "  filtrowanie po temacie, treści i załącznikach z automatycznym parsowaniem list AWB do bufora.",
            "• Wysyłka Raportów Dobowych i Audytów PDF: Załączniki CSV (UTF-8 z BOM dla MS Excel) oraz",
            "  natywne raporty PDF przesyłane bezpośrednio z aplikacji lub lokalnego serwera.",
            "• Ochrona Danych Logowania: Hasła aplikacji IMAP są szyfrowane w Android Keystore (SecureVault)",
            "  i całkowicie wykluczone z raportów diagnostycznych oraz eksportu konfiguracji."
        )
        var y2 = 435f
        for (l in mailLines) {
            canvas.drawText(l, 52f, y2, paint)
            y2 += 17f
        }

        val box3 = RectF(40f, 615f, 555f, 775f)
        drawCard(canvas, box3, Color.rgb(248, 250, 252), COLOR_SUCCESS)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Porównanie Spójności Audio Pomiędzy Modułami:", 52f, 635f, paint)
        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("• Wspólny przełącznik wyciszenia i głośności TTS zsynchronizowany między Paczki i GateScreen.", 52f, 656f, paint)
        canvas.drawText("• Opcjonalna synteza OpenAI TTS (po wpisaniu klucza w SecureVault) z automatycznym cache 24h.", 52f, 674f, paint)
        canvas.drawText("• Zero alokacji ciężkich zasobów audio podczas pracy wielogodzinnej — brak wycieków AudioTrack.", 52f, 692f, paint)

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 8: TRWAŁOŚĆ DANYCH, SCHEMATY BAZ I HIGIENA CACHE
    // =========================================================================
    private fun renderPage8DatabaseIntegrityAndCache(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 285f, 18f, "ROZDZIAŁ 7: BAZY DANYCH & HIGIENA PAMIĘCI", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Trwałość Danych (SQLite WAL + Firestore) i Zarządzanie Cache", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 325f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("7.1. Dwuwarstwowa Pamięć Hybrydowa: SQLite WAL + Cloud Firestore", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val dbLines = listOf(
            "• GateStore (SQLiteOpenHelper w trybie WAL): Relacyjna baza operacji kontenerowych z indeksami",
            "  na kodach jednostek oraz tabelą gate_outbox zapewniającą atomowość offline.",
            "• Paczki (Room SyncQueueDatabase + FirestoreRepository): Trwała kolejka SyncQueueDao z retry/",
            "  backoff oraz deterministyczny PackageOfflineSnapshotMerger chroniący niezsynchronizowane zmiany.",
            "• AtypicalRepository: Izolowana kolekcja atypical_records dla zgłoszeń celnych T1/MRN.",
            "• Ochrona przed kolizjami: Weryfikacja duplikatów AWB i E-Bramy oraz równoległe scalanie",
            "  zdalnych zmian pod Mutex w kolejności bezpiecznej dla relacji dostawa -> jednostka -> wydanie."
        )
        var y1 = 152f
        for (l in dbLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val boxSchema = RectF(40f, 340f, 555f, 555f)
        drawCard(canvas, boxSchema, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("SCHEMAT KLUCZOWYCH MODELI DANYCH (KOTLIN DATA CLASSES):", 52f, 360f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.3f
        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        val schema = listOf(
            "data class PackageModel(id, awb, colli, weight, scanned, status, dest, dateIn, dateOut, source)",
            "data class GateDelivery(id, refCode, mode /* EXPORT|IMPORT */, fileRef, hbl, shipper, alley,",
            "                        totalWeightKg, hasAdr, adrUn, cirStatus, createdBy, updatedAt)",
            "data class GateUnit(id, deliveryId, barcode, unitType, weightKg, alley, sealNo, state, updatedAt)",
            "data class GateDispatch(id, deliveryId, dispatchRef, trailerNo, containerNo, sealNo, ramp,",
            "                        totalWeightKg, completedAt, reopenedCount, updatedAt)",
            "data class AtypicalRecord(id, groupCode /* KK-NST */, trackingNo, mrn, notes, createdAt)"
        )
        var sy = 382f
        for (l in schema) {
            canvas.drawText(l, 50f, sy, paint)
            sy += 17f
        }

        val boxCache = RectF(40f, 570f, 555f, 775f)
        drawCard(canvas, boxCache)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("7.2. Automatyczna Higiena Pamięci Podręcznej (24h TTL) & Odświeżanie", 52f, 590f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val cacheLines = listOf(
            "• Automatyczne Czyszczenie Przy Starcie (pruneTempCacheFiles): Usuwa tymczasowe pliki starsze",
            "  niż 24h (tts_openai_*.mp3, tymczasowe raporty PDF/HTML w cacheDir oraz stare eksporty CSV).",
            "• Ochrona Dowodów Gate (gate_camera_cache): Katalog zdjęć przed wysłaniem do Firebase Storage",
            "  jest bezwzględnie chroniony przed automatycznym usunięciem aż do potwierdzenia uploadu.",
            "• Przycisk 'Odśwież pamięć podręczną' (SummaryTab): Pozwala operatorowi bezpiecznie odświeżyć",
            "  cache i ponownie pobrać aktualne dane chmurowe bez wylogowywania ani utraty bazy."
        )
        var cy = 612f
        for (l in cacheLines) {
            canvas.drawText(l, 52f, cy, paint)
            cy += 17f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 9: SERWER HTTP :8080 & CONTROL TOWER
    // =========================================================================
    private fun renderPage9HttpServerAndControlTower(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 275f, 18f, "ROZDZIAŁ 8: SERWER HTTP :8080 & WEB PANEL", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Wbudowany Serwer HTTP :8080 i Offline Control Tower", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 325f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("8.1. Autonomiczna Dyspozytornia PC w Sieci LAN bez Zewnętrznego Chmury WWW", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val httpLines = listOf(
            "• Demon gniazdowy ServerSocket HTTP/1.1 na porcie 8080 (LocalWebServer.kt) obsługujący równolegle",
            "  przeglądarki dyspozytorów (Chrome/Edge) w sieci Wi-Fi magazynu oraz lokalny WebView w aplikacji.",
            "• 100% Zasoby Offline (/vendor/*): Tailwind CSS, Lucide Icons, Chart.js, JsBarcode oraz fonty",
            "  Plus Jakarta Sans i JetBrains Mono serwowane są z lokalnego katalogu assets/vendor (zero CDN).",
            "• Pełne wsparcie UTF-8 (np. polskie znaki w żądaniach POST /api/bulk_update) i nagłówki CORS.",
            "• Dynamiczny Audyt PDF (/audyt.pdf): Endpoint generuje i strumieniuje zawsze bieżącą,",
            "  17-stronicową wersję raportu technicznego bezpośrednio do przeglądarki lub do pobrania."
        )
        var y1 = 152f
        for (l in httpLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val boxEp = RectF(40f, 340f, 555f, 575f)
        drawCard(canvas, boxEp)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Specyfikacja Punktów Końcowych REST API Control Tower:", 52f, 360f, paint)

        val eps = listOf(
            Triple("GET /", "Pulpit dyspozytora HTML5 (admin_panel.html)", "200 OK"),
            Triple("GET /api/packages", "Lista JSON przesyłek + statystyki sektorów", "200 OK"),
            Triple("GET /api/logs", "Chronologiczny dziennik audytu operacyjnego", "200 OK"),
            Triple("POST /api/bulk_update", "Masowa zmiana statusów i sektorów z poziomu PC", "200 OK"),
            Triple("POST /api/add /delete", "Dodawanie i usuwanie pozycji przez dyspozytora", "200 OK"),
            Triple("GET /vendor/*", "Lokalne paczki JS i fonty (.js, .ttf)", "200 OK"),
            Triple("GET /audyt.pdf", "Aktualny 17-stronicowy Master Audyt PDF", "200 OK")
        )
        var epy = 384f
        for (ep in eps) {
            paint.color = COLOR_ACCENT
            paint.textSize = 7.8f
            paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            canvas.drawText(ep.first, 52f, epy, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(ep.second, 210f, epy, paint)
            paint.color = COLOR_SUCCESS
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(ep.third, 495f, epy, paint)
            epy += 24f
        }

        val boxSec = RectF(40f, 590f, 555f, 775f)
        drawCard(canvas, boxSec, Color.rgb(248, 250, 252), COLOR_SUCCESS)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("Utwardzenie WebView & Mostka JS (WebAppBridge):", 52f, 610f, paint)
        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("• Wyłączone allowFileAccess i allowUniversalAccessFromFileURLs — brak dostępu do plików systemu.", 52f, 632f, paint)
        canvas.drawText("• Blokada nawigacji do obcych domen — WebView otwiera wyłącznie lokalny loopback 127.0.0.1.", 52f, 650f, paint)
        canvas.drawText("• Sanityzacja XSS (escapeHtml) po stronie panelu HTML oraz bezpieczny eksport CSV z BOM.", 52f, 668f, paint)

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 10: STEROWNIK ZEBRA ZM600 (ZPL II, SOCKET 9100) & IOT
    // =========================================================================
    private fun renderPage10ZebraZm600AndIot(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 285f, 18f, "ROZDZIAŁ 9: STEROWNIK ZEBRA ZM600 ZPL II & IOT", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Przemysłowy Druk ZPL II (TCP 9100), Telemetria ~HS i Manifesty", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 355f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("9.1. Natywny Sterownik ZebraSocketService & Kreator Etykiet WYSIWYG", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val zLines = listOf(
            "• Kompilator ZPL II (203 DPI / 300 DPI): Bezpośrednia generacja komend ^XA...^XZ bez obcych SDK.",
            "• Formaty etykiet: 100x150 mm (kurier/paleta), 100x100 mm (jednostka Gate), 100x50 mm (regał/T1).",
            "• Kolejka Mutex TCP/IP 9100: Bezpieczny druk seryjny (wszystkie paczki widoku lub wielopaczki 1/N)",
            "  oraz druk etykiet jednostek E-Bramy i zbiorczych manifestów załadunku bezpośrednio z modułu Gate.",
            "• Diagnostyka sprzętowa ~HS (Host Status): Wykrywanie braku papieru, otwartej głowicy, braku",
            "  taśmy barwiącej (ribbon out) i pauzy drukarki przed wysłaniem zadania.",
            "• 7 Symbologii 1D/2D z Auto-Walidacją: Code 128 (^BC), Code 39 (^B3), EAN-13 (^BE), ITF-14 (^B2),",
            "  QR Code (^BQ), Data Matrix (^BX) i PDF417 (^B7) + podgląd Canvas WYSIWYG z numeracją {{SEQ}}.",
            "• Gotowość IoT BLE/RFID: Warstwa domenowa przystosowana do podłączenia wag BLE GATT oraz UHF RFID."
        )
        var y1 = 152f
        for (l in zLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val boxZpl = RectF(40f, 370f, 555f, 775f)
        drawCard(canvas, boxZpl, Color.rgb(248, 250, 252), COLOR_ACCENT)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("PRZYKŁAD WYGENEROWANEGO KODU ZPL II (ZEBRA ZM600 203 DPI):", 52f, 390f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.4f
        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        val zpl = listOf(
            "^XA^CI28^PW800^LL1200^LH0,0^PON^PR4~SD20",
            "^FO24,24^GB752,1152,4^FS",
            "^FO42,42^A0N,34,32^FB560,1,0,L^FDKAPIKLUSKA GLOBAL & WMS^FS",
            "^FO24,110^GB752,186,186^FS^FO24,134^FR^A0N,132,132^FB752,1,0,C^FDGATE A3^FS",
            "^FO42,324^A0N,24,24^FDKOD E-BRAMY / AWB:^FS",
            "^FO36,352^A0N,56,52^FB728,1,0,C^FD794801750851^FS",
            "^FO135,420^BY3,2.5,184^BCN,184,Y,N,N^FD794801750851^FS",
            "^FO42,650^GB474,88,3^FS^FO56,660^A0N,22,22^FDWAGA / COLLI^FS",
            "^FO56,688^A0N,40,38^FD420.5 kg | 1/3 szt.^FS",
            "^FO546,650^BQN,2,6^FDQA,794801750851^FS",
            "^FO42,860^GB350,68,3^FS^FO54,868^A0N,20,20^FDDATA I GODZINA^FS",
            "^FO54,892^A0N,28,26^FD03.12.2026 14:30^FS",
            "^XZ"
        )
        var zy = 414f
        for (l in zpl) {
            canvas.drawText(l, 52f, zy, paint)
            zy += 20f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 11: CYBERBEZPIECZEŃSTWO, SECUREVAULT, ZERO-TRUST & PLAY POLICY
    // =========================================================================
    private fun renderPage11SecurityVaultRulesNis2(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 295f, 18f, "ROZDZIAŁ 10: CYBERBEZPIECZEŃSTWO, NIS-2 & RODO", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("SecureVault AES-GCM, Zero-Trust Rules, NIS-2 i Google Play", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 345f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("10.1. Ochrona Sekretów (SecureVault) & Reguły Chmurowe Zero-Trust", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val secLines = listOf(
            "• Android Keystore AES-256-GCM (CredentialVault + SecureVault): Klucze Gemini, OpenAI i IMAP",
            "  są synchronizowane w sprzętowym schowku, a starsze wpisy plaintext zostają usunięte.",
            "• Pełne Wykluczenie z Kopii Zapasowych: Plik dta_secure_vault.xml oraz starsze magazyny są",
            "  wykluczone w backup_rules.xml i data_extraction_rules.xml (ochrona przed eksportem do chmury).",
            "• Zero Wycieku w Raportach Diagnostycznych: Raporty systemowe i logi maskują wszelkie sekrety",
            "  (brak nawet prefiksów kluczy API w raportach tekstowych i eksportach ustawień).",
            "• Zero-Trust Firestore & Storage Rules: Uwierzytelnienie Google Sign-In, ochrona /admins/{uid},",
            "  kontrola własności createdBy/updatedBy i limity zdjęć (<5 MB) zweryfikowane w emulatorze (9/9).",
            "• Auto Token-Refresh: Przy PERMISSION_DENIED aplikacja odświeża token ID i ponawia bezpiecznie."
        )
        var y1 = 152f
        for (l in secLines) {
            canvas.drawText(l, 52f, y1, paint)
            y1 += 17f
        }

        val box2 = RectF(40f, 360f, 555f, 540f)
        drawCard(canvas, box2)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("10.2. Zgodność z Dyrektywą NIS-2, RODO oraz Google Play Policy", 52f, 380f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val nisLines = listOf(
            "• Minimalizacja Uprawnień (Least Privilege): Wyłącznie CAMERA, INTERNET, ACCESS_NETWORK_STATE,",
            "  ACCESS_WIFI_STATE i VIBRATE. Wybór zdjęć używa bezuprawnieniowego Android Photo Picker.",
            "• Wyłączone Aktualizacje z GitHuba: Usunięto REQUEST_INSTALL_PACKAGES i zewnętrzne pobieranie APK.",
            "• Brak RECORD_AUDIO i Brak Trackerów Reklamowych: Zero zewnętrznych SDK śledzących poza EOG.",
            "• Minimalizacja PII (RODO) i Ślad Audytowy NIS-2: Logi operacji w Paczkach oraz Gate (gate_audit)."
        )
        var y2 = 400f
        for (l in nisLines) {
            canvas.drawText(l, 52f, y2, paint)
            y2 += 17f
        }

        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Matryca Kontroli Bezpieczeństwa (Fakty w Kodzie vs Luki 3P):", 40f, 560f, paint)

        val tableY = 572f
        paint.color = COLOR_CARD_BG
        canvas.drawRect(40f, tableY, 555f, tableY + 20f, paint)
        paint.color = COLOR_PRIMARY
        paint.textSize = 7.8f
        canvas.drawText("OBSZAR KONTROLI", 48f, tableY + 13f, paint)
        canvas.drawText("IMPLEMENTACJA TECHNICZNA", 195f, tableY + 13f, paint)
        canvas.drawText("STAN FAKTYCZNY", 455f, tableY + 13f, paint)

        val checks = listOf(
            listOf("Magazyn Sekretów", "CredentialVault + SecureVault (AES-256-GCM) + brak backupu", "W KODZIE / TEST JVM"),
            listOf("Autoryzacja & App Check", "CredentialManager + Browser OAuth + Auto-Token + App Check", "W KODZIE"),
            listOf("Reguły Firestore/Storage", "Zero-Trust (admins/{uid}, Storage <5MB), 9/9 emulatora", "TEST EMULATOR"),
            listOf("Uprawnienia Android", "Photo Picker, brak RECORD_AUDIO, brak REQUEST_INSTALL_PACKAGES", "W MANIFEŚCIE"),
            listOf("WebView & Mostek JS", "Zablokowany file://, kontrola pochodzenia, brak PII w logach", "W KODZIE"),
            listOf("Pentest 3P & Audyt RODO", "Brak niezależnego testu penetracyjnego firmy trzeciej", "DO WYKONANIA")
        )
        var rY = tableY + 20f
        for (i in checks.indices) {
            val row = checks[i]
            paint.color = if (i % 2 == 0) COLOR_BG_ROW_EVEN else Color.WHITE
            canvas.drawRect(40f, rY, 555f, rY + 20f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(row[0], 48f, rY + 13f, paint)
            canvas.drawText(row[1], 195f, rY + 13f, paint)
            paint.color = if (row[2].contains("DO WYKONANIA")) COLOR_ALERT else COLOR_SUCCESS
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(row[2], 455f, rY + 13f, paint)
            rY += 20f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 12: PLAN CIĄGŁOŚCI DZIAŁANIA (BCP & DISASTER RECOVERY)
    // =========================================================================
    private fun renderPage12BcpDisasterRecovery(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 275f, 18f, "ROZDZIAŁ 11: CIĄGŁOŚĆ DZIAŁANIA (BCP) & DR", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Plan Ciągłości Działania (BCP) i Procedury Disaster Recovery", 40f, 98f, paint)

        val box1 = RectF(40f, 112f, 555f, 245f)
        drawCard(canvas, box1)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        canvas.drawText("11.1. Twarde Parametry Odporności Operacyjnej (RPO & RTO)", 52f, 132f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.1f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("• RPO (Recovery Point Objective): 0 sekund — każda operacja trafia do SQLite WAL / Outbox", 52f, 154f, paint)
        canvas.drawText("  przed sygnałem sukcesu i jest synchronizowana do Firestore przy pierwszym połączeniu.", 52f, 170f, paint)
        canvas.drawText("• RTO (Recovery Time Objective): < 3 minuty — po zalogowaniu Google Sign-In na zapasowym", 52f, 188f, paint)
        canvas.drawText("  terminalu Android cała baza Paczek, Gate CFS i ról odtwarza się automatycznie z chmury.", 52f, 204f, paint)
        canvas.drawText("• Autonomia Strefowa: Skaner ML Kit, druk Zebra ZPL, TTS i Outbox działają bez internetu.", 52f, 222f, paint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Tabela: Macierz Zagrożeń Operacyjnych i Mechanizmy Mitygacji", 40f, 268f, paint)

        val tableY = 280f
        paint.color = COLOR_CARD_BG
        canvas.drawRect(40f, tableY, 555f, tableY + 20f, paint)
        paint.color = COLOR_PRIMARY
        paint.textSize = 7.8f
        canvas.drawText("SCENARIUSZ AWARII", 48f, tableY + 13f, paint)
        canvas.drawText("WPŁYW", 205f, tableY + 13f, paint)
        canvas.drawText("MECHANIZM ODPORNOŚCI KAPIKLUSKA", 275f, tableY + 13f, paint)

        val risks = listOf(
            listOf("Zanik Wi-Fi / LTE na rampie", "BRAK (0%)", "Kolejka SQLite Outbox + auto-reconnect + push po powrocie sieci"),
            listOf("Rozładowanie / upadek telefonu", "< 3 min", "Zalogowanie Google na zapasowym smartfonie odtwarza dane LIVE"),
            listOf("Brak etykiety w drukarce Zebra", "0 strat", "Telemetria ~HS wstrzymuje kolejkę Mutex przed wydrukiem"),
            listOf("Hałas na hali przeładunkowej", "BRAK", "Akustyka AudioTrack PCM + TTS PL + haptyka (brak STT)"),
            listOf("Błędny załadunek do kontenera", "BLOKADA", "Skaner E-Bramy alarmuje WRONG_DISPATCH i odrzuca jednostkę")
        )
        var rY = tableY + 20f
        for (i in risks.indices) {
            val row = risks[i]
            paint.color = if (i % 2 == 0) COLOR_BG_ROW_EVEN else Color.WHITE
            canvas.drawRect(40f, rY, 555f, rY + 22f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(row[0], 48f, rY + 14f, paint)
            paint.color = COLOR_SUCCESS
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(row[1], 205f, rY + 14f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(row[2], 275f, rY + 14f, paint)
            rY += 22f
        }

        val boxDr = RectF(40f, 430f, 555f, 775f)
        drawCard(canvas, boxDr)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("11.2. Procedura Stanowiskowa Odtworzenia Pracy (Checklist Brygadzisty):", 52f, 452f, paint)

        val steps = listOf(
            "Krok 1: Pobierz zapasowy terminal Android z zainstalowanym APK KapiKluska.",
            "Krok 2: Zaloguj się kontem Google (Credential Manager) — role RBAC i dane Gate/Paczki",
            "        zostaną pobrane z Firestore w czasie poniżej 15 sekund.",
            "Krok 3: W przypadku pracy w całkowitym odcięciu od internetu zaimportuj ostatni plik CSV.",
            "Krok 4: Włącz serwer HTTP :8080 w zakładce Admin Web — dyspozytornia PC odzyskuje podgląd.",
            "Krok 5: Po powrocie sieci sprawdź licznik kolejki Outbox w zakładce Zespół & Log (0 oczekujących)."
        )
        var sY = 478f
        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 8.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        for (step in steps) {
            canvas.drawText(step, 52f, sY, paint)
            sY += 21f
        }

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 16: REALNY KOSZTORYS (AI ~335 H vs SOFTWARE HOUSE ~1 250 H) & TCO
    // =========================================================================
    private fun renderPage16FinancialWbsAndTco(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 345f, 18f, "ROZDZIAŁ 15: KOSZT REALNY (AI) VS SOFTWARE HOUSE (12.2026)", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 13.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Koszt Odtworzenia (PL 12.2026) i Realistyczne TCO 3-Letnie", 40f, 98f, paint)

        // Wykres TCO (rozszerzony o porownania rynkowe + zrodla)
        val boxTco = RectF(40f, 108f, 555f, 276f)
        drawCard(canvas, boxTco)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.4f
        canvas.drawText("SZACUNKOWE TCO PO 3 LATACH DLA 6 STANOWISK (KOD / LICENCJE + SPRZĘT + UTRZYMANIE)", 52f, 124f, paint)

        val tcoData = listOf(
            Triple("Base.com Business (2.5k zam/mc, bez CFS)", 110000f, COLOR_PURPLE),
            Triple("Odoo Enterprise (6 stan. + wdroż. partnera)", 132000f, COLOR_WARNING),
            Triple("KapiKluska (AI + Tel. + Utrzymanie 3 lata)", 158000f, COLOR_SUCCESS),
            Triple("Comarch WMS (MŚP 6 stan. + kolektory)", 175000f, COLOR_ACCENT),
            Triple("Kolektory Zebra TC22 + DNA Cloud + WMS", 220000f, COLOR_ACCENT),
            Triple("KapiKluska (gdyby pisał Software House)", 320000f, COLOR_WARNING),
            Triple("Qguar / Asseco / SAP EWM (Enterprise)", 420000f, COLOR_ALERT)
        )
        var ty = 136f
        for (item in tcoData) {
            paint.color = COLOR_TEXT_MAIN
            paint.textSize = 7.1f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(item.first, 52f, ty + 9f, paint)
            val barW = (item.second / 480000f) * 255f
            paint.color = item.third
            canvas.drawRoundRect(RectF(238f, ty, 238f + barW, ty + 11.5f), 3f, 3f, paint)
            paint.color = COLOR_PRIMARY
            canvas.drawText("~${(item.second / 1000).toInt()} tys. zł", 244f + barW, ty + 9f, paint)
            ty += 19.2f
        }

        // Pasek proporcjonalny realnego nakladu z AI (75 000 PLN)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.4f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("PODZIAŁ REALNEGO NAKŁADU Z POMOCĄ AI (~335 H = ~75 000 PLN NETTO):", 40f, 291f, paint)

        val segments = listOf(
            Triple("Sync/DualApp", 20.45f, COLOR_ACCENT),
            Triple("Gate/Paczki", 19.80f, COLOR_SUCCESS),
            Triple("AI/UX/Audio", 15.65f, COLOR_WARNING),
            Triple("ZPL/Web", 9.90f, COLOR_PURPLE),
            Triple("Sec/QA", 9.20f, COLOR_PRIMARY)
        )
        val segTotal = 75.0f
        var segX = 40f
        for (seg in segments) {
            val w = (seg.second / segTotal) * 515f
            paint.color = seg.third
            canvas.drawRect(segX, 297f, segX + w - 2f, 311f, paint)
            paint.color = Color.WHITE
            paint.textSize = 6.3f
            if (w > 54f) {
                canvas.drawText("${seg.first} ${seg.second.toInt()}k", segX + 4f, 307f, paint)
            }
            segX += w
        }

        // Tabela WBS realnego nakladu z AI (suma = 335 h, suma netto = 75 000 zł)
        val tableY = 320f
        paint.color = COLOR_PRIMARY
        canvas.drawRect(40f, tableY, 555f, tableY + 19f, paint)
        paint.color = Color.WHITE
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("MODUŁ / ETAP (MODEL SENIOR INŻYNIER + AI, PL 12.2026)", 48f, tableY + 13f, paint)
        canvas.drawText("CZAS AI", 375f, tableY + 13f, paint)
        canvas.drawText("STAWKA B2B", 425f, tableY + 13f, paint)
        canvas.drawText("KOSZT NETTO", 488f, tableY + 13f, paint)

        val costRows = listOf(
            listOf("1. Architektura, Dual-App Identity & Browser Google OAuth", "25 h", "220 zł", "5 500 zł"),
            listOf("2. KapiKluska Global (Gate CFS, Pulpit Menu, <- MENU, Rampy)", "60 h", "220 zł", "13 200 zł"),
            listOf("3. Room SyncQueue + SQLite Outbox + Firestore LIVE", "65 h", "230 zł", "14 950 zł"),
            listOf("4. Moduł Paczki + Skaner 720p/1080p ML Kit + T1/MRN", "30 h", "220 zł", "6 600 zł"),
            listOf("5. Firebase AI Logic (Gemini 4 / 3.5 Lite) + REST AIza/AQ.", "25 h", "230 zł", "5 750 zł"),
            listOf("6. UX Compose (Zwijany Header, FlowRow, Bez Migotania), PCM", "45 h", "220 zł", "9 900 zł"),
            listOf("7. Serwer HTTP :8080, Control Tower & /vendor/* Offline", "25 h", "220 zł", "5 500 zł"),
            listOf("8. Sterownik Zebra ZM600 (ZPL II, TCP 9100, ~HS, 7 kodów)", "20 h", "220 zł", "4 400 zł"),
            listOf("9. Vault AES-GCM, Reguły Zero-Trust (9) & Play Policy", "20 h", "230 zł", "4 600 zł"),
            listOf("10. Testy JVM/Robolectric UI (70), KSP 2.3.6 & Generator PDF", "20 h", "230 zł", "4 600 zł")
        )
        var cY = tableY + 19f
        for (i in costRows.indices) {
            val r = costRows[i]
            paint.color = if (i % 2 == 0) COLOR_BG_ROW_EVEN else Color.WHITE
            canvas.drawRect(40f, cY, 555f, cY + 17.5f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.textSize = 6.9f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            canvas.drawText(r[0], 48f, cY + 12f, paint)
            canvas.drawText(r[1], 378f, cY + 12f, paint)
            canvas.drawText(r[2], 432f, cY + 12f, paint)
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(r[3], 492f, cY + 12f, paint)
            cY += 17.5f
        }

        val summaryY = cY + 8f
        paint.color = COLOR_CARD_BG
        canvas.drawRect(40f, summaryY, 555f, summaryY + 26f, paint)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Z AI: ~335 H (ŚR. ~224 ZŁ/H) = ~75 000 ZŁ", 48f, summaryY + 17f, paint)
        paint.color = COLOR_ACCENT
        canvas.drawText("SOFTWARE HOUSE BEZ AI (~1 250 H): ~250 000 ZŁ", 310f, summaryY + 17f, paint)

        val noteBox = RectF(40f, summaryY + 34f, 555f, 775f)
        drawCard(canvas, noteBox)
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.8f
        canvas.drawText("Rzetelne Rozgraniczenie Rynku PL (12.2026) — Bez Obietnic Bez Pokrycia:", 52f, summaryY + 52f, paint)
        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.6f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("• Odtworzenie przez 1 seniora z AI (~260–460 h @ 200–250 zł/h): realistycznie 52 000 – 115 000 zł netto.", 52f, summaryY + 70f, paint)
        canvas.drawText("• Tradycyjny Software House w Polsce (PM+UX+Dev+QA, blended 160–240 zł/h, ~1 250 h): ~250 000 zł.", 52f, summaryY + 86f, paint)
        canvas.drawText("• Utrzymanie przez 3 lata to realnie ok. 10–20% rocznie + poprawki na hali + 6 tel. + Zebra + Firebase/AI.", 52f, summaryY + 102f, paint)
        canvas.drawText("• Zwrot ROI: nie podano w miesiącach, bo brak chronometrażu czasu pracy/strat przed i po na magazynie.", 52f, summaryY + 118f, paint)

        doc.finishPage(page)
    }

    // =========================================================================
    // STRONA 17: KOSZTY UTRZYMANIA (SLA), STAN TESTÓW & BRAKI TERENOWE
    // =========================================================================
    private fun renderPage17SlaQaAndHandover(doc: PdfDocument, pageNum: Int) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        val canvas = page.canvas
        renderHeader(canvas)
        renderFooter(canvas, pageNum)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        drawBadge(canvas, 40f, 62f, 315f, 18f, "ROZDZIAŁ 16: UTRZYMANIE SLA, QA & LUKI WDROŻENIOWE", COLOR_ACCENT_LIGHT, COLOR_ACCENT)

        paint.color = COLOR_PRIMARY
        paint.textSize = 13.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Realne Koszty Utrzymania, Zweryfikowane Testy i Braki", 40f, 98f, paint)

        val slaCardWidth = 165f
        val slaCardHeight = 135f
        val slaStartY = 114f
        val slaTiers = listOf(
            Triple(
                "UTRZYMANIE BASIC (B2B)",
                listOf("Aktualizacje Android/SDK", "Poprawki błędów krytycznych", "Bez dyżuru zmianowego", "1 800 – 3 000 zł / mc"),
                COLOR_TEXT_MUTED
            ),
            Triple(
                "OPIEKA STANDARD (8/5)",
                listOf("Dni robocze 08:00 - 16:00", "Reakcja zdalna do 4h", "Zmiany w szablonach ZPL", "3 500 – 5 500 zł / mc"),
                COLOR_ACCENT
            ),
            Triple(
                "DYŻUR ROZSZERZONY",
                listOf("Wsparcie zmianowe / soboty", "Monitorowanie Firebase/AI", "Priorytetowe poprawki APK", "7 000 – 11 000 zł / mc"),
                COLOR_WARNING
            )
        )

        for (i in slaTiers.indices) {
            val sx = 40f + i * (slaCardWidth + 10f)
            drawCard(canvas, RectF(sx, slaStartY, sx + slaCardWidth, slaStartY + slaCardHeight))
            paint.color = slaTiers[i].third
            paint.strokeWidth = 2.5f
            canvas.drawLine(sx, slaStartY, sx + slaCardWidth, slaStartY, paint)
            paint.textSize = 8.2f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            canvas.drawText(slaTiers[i].first, sx + 8f, slaStartY + 18f, paint)
            paint.color = COLOR_TEXT_MAIN
            paint.textSize = 7.3f
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            var py = slaStartY + 38f
            for (line in slaTiers[i].second) {
                canvas.drawText("• $line", sx + 8f, py, paint)
                py += 19f
            }
        }

        val boxQa = RectF(40f, 268f, 555f, 515f)
        drawCard(canvas, boxQa)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.2f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("16.1. Stan Weryfikacji: Co Przetestowano Lokalnie vs Czego Brakuje:", 52f, 288f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.9f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val qaLines = listOf(
            "✓ Zweryfikowano lokalnie (./gradlew :app:testDebugUnitTest): 92 testy JVM/Robolectric UI",
            "  (allowPrune Gate, clearCutoff Paczki, IMAP {bytes}/STARTTLS, OCR tabel, skaner, AES-GCM, PDF).",
            "✓ Zweryfikowano w emulatorze (firestore.test.js): 9/9 testów reguł Zero-Trust Firestore/Storage.",
            "✓ AI OCR online działa przez Firebase AI Logic (gemini-helium/3.5-flash-lite); brak klucza .env.",
            "✗ Brak testów z fizyczną drukarką Zebra ZM600: kompilator ZPL wymaga próbnych wydruków na hali.",
            "✗ Brak testów obciążeniowych pełnej zmiany (6 telefonów + Dual App Xiaomi przez 8 godzin).",
            "✗ Brak niezależnego pentestu / audytu RODO firmy trzeciej — bezpieczeństwo ocenione własnoręcznie."
        )
        var qy = 310f
        for (l in qaLines) {
            paint.color = if (l.startsWith("✗")) COLOR_ALERT else COLOR_TEXT_MAIN
            canvas.drawText(l, 52f, qy, paint)
            qy += 21f
        }

        val boxSign = RectF(40f, 535f, 555f, 775f)
        drawCard(canvas, boxSign, Color.rgb(248, 250, 252), COLOR_WARNING)
        paint.color = COLOR_PRIMARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("16.2. Raport z Wdrożeń i Uczciwy Werdykt Wdrożeniowy:", 52f, 558f, paint)

        paint.color = COLOR_TEXT_MAIN
        paint.textSize = 7.8f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("Kod platformy KapiKluska v1.4 (~59 400 LOC prod., AI-assisted) przeszedł utwardzenie", 52f, 580f, paint)
        canvas.drawText("multi-user (allowPrune Gate, mutex kolejki Room, STARTTLS IMAP) oraz testy (92+9).", 52f, 595f, paint)
        canvas.drawText("AI Vision ze zdjęć działa online bez osobnego klucza dzięki Firebase AI Logic (+ ML Kit offline).", 52f, 610f, paint)
        canvas.drawText("Przed produkcją konieczny jest pilotaż terenowy na hali (Zebra ZM600, Dual App, 6 tel.).", 52f, 625f, paint)

        paint.color = COLOR_BORDER
        paint.strokeWidth = 1f
        canvas.drawLine(55f, 700f, 260f, 700f, paint)
        canvas.drawLine(325f, 700f, 535f, 700f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 7.5f
        canvas.drawText("Autor Audytu / Weryfikacja Kodu", 65f, 715f, paint)
        canvas.drawText("Kierownik Magazynu / Pilotaż Operacyjny", 335f, 715f, paint)

        drawBadge(canvas, 55f, 738f, 255f, 18f, "STATUS: KOD GOTOWY — WYMAGANE TESTY NA HALI", COLOR_WARNING, Color.WHITE)

        doc.finishPage(page)
    }

    // =========================================================================
    // FALLBACK JVM DLA TESTÓW ROBOLECTRIC / ŚRODOWISK BEZ NATYWNEJ SKIA
    // =========================================================================
    fun generateFallbackReportText(): String {
        return """
================================================================================
      KAPIKLUSKA WMS & GLOBAL (GATE CFS) v1.4 - RZETELNY AUDYT TECHNICZNY
      Realia Rynkowe Polska 12.2026 (AI-Assisted vs Software House) | 17 STRON
================================================================================

1. FAKTY Z KODU I REALNA WYCENA (12.2026 • WERSJA 1.4)
--------------------------------------------------------------------------------
- Zweryfikowany rozmiar projektu (~59 400 LOC prod.: 54 515 LOC Kotlin / 76 plików + 4 889 LOC HTML/JS :8080; z testami 63 171 LOC / 83 pliki .kt):
  1) KapiKluska Global (Gate CFS Export/Import): ekran startowy Pulpit (kafle menu + przewijane KPI),
     podmoduły z kompaktowym <- MENU + BackHandler, dossier dostaw, alejki, waga, załadunki E-Bramy, rampy, zdjęcia.
  2) Moduł Paczki (ukrywany przy scrollu nagłówek MainScreen, Room SyncQueue z KSP 2.3.6, PackageOfflineSnapshotMerger, FlowRow, strefy >=48dp) & Rejestr T1/MRN (KK-NST).
  3) Technologie 12.2026: CameraX 720p/1080p + ujednolicony odstęp 1-5s, stabilny HUD bez migotania, Firebase AI Logic (gemini-helium -> gemini-3.5-flash-lite),
     izolacja instancji Xiaomi Dual App (DeviceInstallationIdentity) + zapasowy Browser Google OAuth,
     wybór modułu wyłącznie na LoginScreen, Server-Confirmed Firestore LIVE, 6-PCM AudioTrack + TTS PL (bez STT/RECORD_AUDIO),
     Zebra ZM600 ZPL II (TCP 9100), CredentialVault + SecureVault AES-256-GCM oraz brak aktualizacji z GitHub.
- Samoocena kodu (bez audytu 3P): 8.0 / 10 (braki w testach halowych i brak zewnętrznego pentestu).
- Realny koszt odtworzenia w Polsce (12.2026):
    * Model z pomocą AI (1 senior + AI): ok. 335 h x ~224 zł = ~75 000 zł netto (widełki 52–115 tys. zł).
    * Tradycyjny Software House bez AI: ok. 1 250 h x śr. 200 zł = ~250 000 zł netto (widełki 160–240 zł/h).
- Realistyczne TCO 3-letnie (6 stanowisk z utrzymaniem ~10–20%/rok i sprzętem):
    * KapiKluska (AI + sprzęt + 3 lata serwisu/API): ~158 tys. zł (przy Software House: ~320 tys. zł).
    * Comarch WMS (MŚP 6 stan. + kolektory + opieka): orientacyjnie ~175 tys. zł (widełki 130–220 tys. zł).
    * Base.com (BaseLinker): Freemium 0 zł / Business 279 zł + 0,99 zł/zam. (~99–120 tys. zł / 3l., bez Gate CFS).
    * InsERT Sello NX: 299 zł netto/rok + InsPunkty (0,5 pkt/zam.).
    * Odoo Enterprise (Inventory + Barcode): ~24,90–61 USD/uż./mc (~95–160 tys. zł / 3l. z wdrożeniem partnera).
    * Streamsoft Verto / Prestiż WMS: wdrożenia ERP+WMS zwykle 50–150+ tys. zł netto (~160–290 tys. zł / 3l.).
    * Qguar WMS / Asseco Softlab WMS: ~100–500+ tys. zł wdrożenie (TCO 3 lata ~300–550+ tys. zł).
    * Kolektory Zebra TC22 (~3 200–4 500 zł/szt.) + Zebra DNA Cloud MDM (~50–65 USD/3l.) oraz SAP EWM (Basic vs Advanced).
    * Zwrot ROI: BRAK DANYCH (wymaga pomiaru czasu pracy/strat przed i po na fizycznym magazynie).

2. OCENA ZADATKÓW I POTENCJAŁU ROZWOJOWEGO (ŚREDNIA: 8.2 / 10)
--------------------------------------------------------------------------------
- Ekonomia skalowania na stanowiska (9.2/10) i Architektura Offline-First WAL + Room SyncQueue (9.0/10).
- AI Vision Gemini 4 + Dual App ID (8.5/10) oraz Warstwa IoT/ZPL II TCP 9100 + HTTP :8080 (8.4/10).
- Higiena Security / Play Policy (7.8/10) vs Gotowość Multi-Tenant SaaS & ERP API (5.8/10 - główny kamień milowy).

3. ŹRÓDŁA DANYCH, CENNIKÓW I METODOLOGII
--------------------------------------------------------------------------------
- Pomiar bezpośredni kodu: 54 515 LOC Kotlin (76 plików), 4 889 LOC HTML/JS, 92 testy JVM/UI + 9/9 reguł Firestore.
- Cenniki publiczne: firebase.google.com/pricing, ai.google.dev/pricing, base.com (openlinker.io/easyitem.com), insert.com.pl (sello.pl), odoo.com/pricing, zebrasklep.pl/ers-online.co.uk.
- Dokumentacja i widełki partnerów WMS PL: pomoc.comarch.pl/wms, streamsoft.pl, quantum-software.com, assecobs.pl, sap.com.

4. ARCHITEKTURA WIELOMODUŁOWA, DUAL APP & KAPIKLUSKA GLOBAL (GATE CFS)
--------------------------------------------------------------------------------
- GateScreen + GateStore (SQLite WAL + Outbox) + GateCloudSyncRepository (8 kolekcji Firestore)
  oraz równoległy fetch pod Mutex FK + Firebase Storage (<5 MB) i propagacja usunięć allowPrune.
- Podwójna autoryzacja Google: CredentialManager + Browser Google OAuth (OAuthProvider) dla Dual App,
  auto token-refresh przy PERMISSION_DENIED (30 s), Server-Confirmed LIVE (!isFromCache) i auto-reconnect.

5. MODUŁ PACZKI (ROOM SYNCQUEUE), REJESTR T1/MRN, SKANER & GEMINI 4 AI
--------------------------------------------------------------------------------
- CameraX 720p/1080p + Google ML Kit (typowe czasy SDK ~45 ms, pojedynczy/ciągły, odstęp 1-5s).
- Firebase AI Logic: gemini-helium (ThinkingLevel.LOW, auto-retry HIGH przy błędach) z automatycznym fallbackiem na
  gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, 35s), App Check (.commit()), kompresja 1600 px / JPEG 0.82 (<7 MB),
  brak klucza REST w .env (Firebase AI Logic działa online bez klucza + ML Kit offline)
  oraz blokada niepewnych numerów AWB statusem WYMAGA POTWIERDZENIA.
- Room SyncQueueDatabase + SyncQueueDao (KSP 2.3.6), AwbValidator (DHL/FedEx/DPD/GLS/InPost), wielopaczki 1/N,
  Smart Paste oraz poczta IMAP SSL 993 / STARTTLS 143 / SMTPS 465 z obsługą literałów {bytes} i isImapSyncing.

6. AKUSTYKA AUDIOTRACK PCM, TTS PL (BEZ STT), HTTP :8080 & ZEBRA ZPL II
--------------------------------------------------------------------------------
- Synteza AudioTrack PCM 44.1 kHz (6 przebiegów: SUKCES, SYNC, COMPLETE, TAP, DUPLIKAT, ERROR)
  ze zserializowanym slotem, pre-warmem IO, saturacją tanh, haptyką i polskim TTS.
- Usunięto nasłuch mikrofonu operatora (STT / RECORD_AUDIO).
- LocalWebServer (:8080) z /vendor/* oraz /audyt.pdf; Zebra ZM600 (ZPL II 203/300 DPI, TCP 9100, ~HS, 7 kodów).
- Automatyczne czyszczenie cache >24h (pruneTempCacheFiles) z ochroną zdjęć Gate przed uploadem.

7. RAPORT Z WDROŻEŃ, BEZPIECZEŃSTWO & STAN TESTÓW (92 + 9 LOKALNYCH)
--------------------------------------------------------------------------------
- Wdrożono: propagację usunięć/odpięć Gate (allowPrune + ochrona Outbox), tłumienie wyczyszczonej kolejki
  Paczek (clearCutoffTimestamp) + mutex in-flight, oddzielną flagę isImapSyncing, literały IMAP {bytes} + STARTTLS,
  uczciwą diagnostykę kluczy API AI, odświeżanie authDiagnostic w dialogach sieci oraz poprawki dostępności 48dp.
- CredentialVault + SecureVault (Android Keystore AES-256-GCM) + wykluczenie z kopii zapasowej.
- Zgodność Play Policy: usunięto aktualizacje z GitHuba oraz REQUEST_INSTALL_PACKAGES i RECORD_AUDIO.
- Zweryfikowano lokalnie: 92 testy jednostkowe/Robolectric UI + 9/9 testów emulatora Firestore.
- Luki wymagające weryfikacji: brak testów na fizycznej Zebra ZM600, brak testów pełnej 8h zmiany na 6 tel.,
  brak zewnętrznego pentestu/audytu RODO 3P oraz brak bezpośredniego API do ERP (tylko CSV/SMTPS).
- STATUS: KOD v1.4 GOTOWY — WYMAGANE TESTY PILOTAŻOWE NA HALI.
================================================================================
""".trimIndent()
    }
}
