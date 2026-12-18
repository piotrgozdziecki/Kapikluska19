package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Carbon-Graphite & Architectural Gunmetal Palette
val DarkBackground = Color(0xFF090C11)
val DarkBackgroundElevated = Color(0xFF11151E)
val SurfaceDark = Color(0xFF161B25)
val SurfaceCard = SurfaceDark
val SurfaceGlass = Color(0xFA161B25)
val SurfaceObsidianGlass = Color(0xFA10141C)
val SurfaceVariantDark = Color(0xFF1E2533)
val SurfaceDarkElevated = Color(0xFF273042)
val SurfaceCardHighlight = Color(0xFF313C52)
val SurfaceInput = Color(0xFF0D1119)

// Brushed Platinum & Graphite Contrast Accents
val ChromePlatinum = Color(0xFFEDF1F7)
val ChromeSilver = Color(0xFFD2D8E4)
val ChromeMuted = Color(0xFF9EA8B8)

// Structural Borders & Strokes
val BorderDark = Color(0xFF384254)
val BorderLight = Color(0xFF69748B)
val BorderGlow = Color(0xE6EDF1F7)
val BorderSpecular = Color(0x5CECF0F6)
val BorderAmber = Color(0xA6E0AE52)
val BorderGreen = Color(0xA658C79B)
val BorderPurple = Color(0xA6AA92EE)

// High-Contrast Typography & On-Light Ink
val TextPrimary = Color(0xFFF8FAFD)
val TextSecondary = Color(0xFFE0E5EF)
val TextMuted = Color(0xFFB3BCCB)
val TextAccent = Color(0xFFF8FAFD)
val OnNeonInk = Color(0xFF0A0D12)

// Tiered Graphite/Platinum Scale
val MonochromeTier1 = Color(0xFFECF0F6)
val MonochromeTier2 = Color(0xFFD2D8E4)
val MonochromeTier3 = Color(0xFFA8B1C0)
val MonochromeTier4 = Color(0xFF7D8696)
val MonochromeTier5 = Color(0xFF555D6D)

// Muted Premium Architectural Segment Accents (Matched to Module Tabs)
val SegmentEmerald = Color(0xFF58C79B) // SKANUJ, ZOSTAJE, LIVE
val SegmentCyan = Color(0xFF5DBADF)    // BUFOR, B25, WYDANE
val SegmentAmber = Color(0xFFE0AE52)   // T1, OCZEKIWANIE, DHL, B10, ADR
val SegmentViolet = Color(0xFFAA92EE)  // BAZA, FEDEX, PATON
val SegmentCoral = Color(0xFFDF8292)   // RAPORT, WC
val SegmentOrchid = Color(0xFFD084E6)  // WEB

// Bespoke Obsidian, Smoked-Graphite & Satin-Gleam Bar Tones per Segment
val BarScanObsidian = Color(0xFF172320)
val BarScanGraphite = Color(0xFF2D4840)
val BarScanGleam = Color(0xFF9AD4BC)

val BarImportObsidian = Color(0xFF172229)
val BarImportGraphite = Color(0xFF2D4654)
val BarImportGleam = Color(0xFFA2D2E3)

val BarT1Obsidian = Color(0xFF252017)
val BarT1Graphite = Color(0xFF493E2B)
val BarT1Gleam = Color(0xFFE4C992)

val BarDbObsidian = Color(0xFF1E1B29)
val BarDbGraphite = Color(0xFF393350)
val BarDbGleam = Color(0xFFC9BCEF)

val BarReportObsidian = Color(0xFF261A1E)
val BarReportGraphite = Color(0xFF4B2F38)
val BarReportGleam = Color(0xFFE5B1BA)

val BarWebObsidian = Color(0xFF221B28)
val BarWebGraphite = Color(0xFF443150)
val BarWebGleam = Color(0xFFDDB4EA)

val BarPlatinumObsidian = Color(0xFF181C24)
val BarPlatinumGraphite = Color(0xFF3A4252)
val BarPlatinumGleam = Color(0xFFF0F3F8)

// Restrained Micro-Status Indicators (Dots / Critical Faults / Safety Alerts)
val MicroStatusLive = SegmentEmerald
val MicroStatusWarning = SegmentAmber
val MicroStatusError = Color(0xFFE06A75)

// Muted Semantic Domain Tokens (Sectors, Statuses, Alerts)
val NeonPaton = SegmentViolet
val NeonB25 = SegmentCyan
val SectorB25 = SegmentCyan
val NeonB10 = SegmentAmber
val NeonWc = SegmentCoral
val NeonZostaje = SegmentEmerald
val NeonError = MicroStatusError
val NeonIssued = SegmentEmerald
val StatusWarning = MicroStatusWarning
val ZoneViolet = SegmentViolet
val AdrAmber = SegmentAmber
val GlobalAmberGold = SegmentAmber
val GlobalAmberBright = Color(0xFFE9BF6F)

// Carrier Distinction in Muted Accents
val CarrierDhlYellow = SegmentAmber
val CarrierDhlRed = SegmentCoral
val CarrierFedExPurple = SegmentViolet
val CarrierFedExOrange = SegmentAmber

// Gradients & Optical Brushes (Layered Carbon Graphite)
val CardGradientDark = Brush.verticalGradient(
    colors = listOf(SurfaceVariantDark, SurfaceDark, DarkBackgroundElevated)
)

val SurfaceGradientCard = Brush.linearGradient(
    colors = listOf(SurfaceCardHighlight.copy(alpha = 0.72f), SurfaceDark)
)

val GlowGradientCyan = Brush.linearGradient(
    colors = listOf(SegmentCyan.copy(alpha = 0.16f), BorderLight.copy(alpha = 0.10f))
)

val GlowGradientGreen = Brush.linearGradient(
    colors = listOf(SegmentEmerald.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.10f))
)

val GlowGradientAmber = Brush.linearGradient(
    colors = listOf(SegmentAmber.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.10f))
)

val GlowGradientViolet = Brush.linearGradient(
    colors = listOf(SegmentViolet.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.10f))
)

val HeaderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF171B24), Color(0xFF12151D), DarkBackground)
)

val SpecularBorderBrush = Brush.verticalGradient(
    colors = listOf(ChromePlatinum.copy(alpha = 0.28f), BorderDark.copy(alpha = 0.95f))
)
