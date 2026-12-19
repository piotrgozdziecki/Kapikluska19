package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Obsidian-graphite surfaces deliver maximum legibility and crisp separation under warehouse lighting.
val DarkBackground = Color(0xFF07090D)
val DarkBackgroundElevated = Color(0xFF0B0E14)
val SurfaceDark = Color(0xFF0F131A)
val SurfaceCard = SurfaceDark
val SurfaceGlass = Color(0xFA0F131A)
val SurfaceObsidianGlass = Color(0xFA0B0E14)
val SurfaceVariantDark = Color(0xFF161C26)
val SurfaceDarkElevated = Color(0xFF1F2734)
val SurfaceCardHighlight = Color(0xFF283242)
val SurfaceInput = Color(0xFF0A0D12)

// Crisp titanium-white text and restrained cold-steel primary accents.
val ChromePlatinum = Color(0xFFF1F5FA)
val ChromeSilver = Color(0xFFC5CFD9)
val ChromeMuted = Color(0xFF939FAE)
val AccentBlue = Color(0xFF5FA8FF)
val AccentCyan = Color(0xFF3FD0E0)

// Sharper Structural Borders & Strokes (high-visibility in warehouse lighting)
val BorderDark = Color(0xFF2F3947)
val BorderLight = Color(0xFF5C6C80)
val BorderGlow = Color(0xEBF1F5FA)
val BorderSpecular = Color(0x66F1F5FA)
val BorderAmber = Color(0xB8F0BE5C)
val BorderGreen = Color(0xB84CE0A7)
val BorderPurple = Color(0xB8B7A1FF)

// High-Contrast Typography & On-Light Ink
val TextPrimary = Color(0xFFF7FAFD)
val TextSecondary = Color(0xFFD5DEE8)
val TextMuted = Color(0xFFA7B3C2)
val TextAccent = Color(0xFFF7FAFD)
val OnNeonInk = Color(0xFF060A0F)

// Tiered obsidian-graphite steel scale
val MonochromeTier1 = Color(0xFFF1F5FA)
val MonochromeTier2 = Color(0xFFC5CFD9)
val MonochromeTier3 = Color(0xFF939FAE)
val MonochromeTier4 = Color(0xFF6A7788)
val MonochromeTier5 = Color(0xFF475261)

// Distinct high-contrast operational accents shared by native modules and web views
val SegmentEmerald = Color(0xFF4CE0A7) // SKANUJ, ZOSTAJE, LIVE
val SegmentCyan = Color(0xFF3FD0E0)    // BUFOR, B25, WYDANE
val SegmentAmber = Color(0xFFF0BE5C)   // T1, OCZEKIWANIE, DHL, B10, ADR
val SegmentViolet = Color(0xFFB7A1FF)  // BAZA, FEDEX, PATON
val SegmentCoral = Color(0xFFFF8C9A)   // RAPORT, WC
val SegmentOrchid = Color(0xFFE09AF2)  // WEB

// Graphite-tinted segment navigation surfaces
val BarScanObsidian = Color(0xFF0F1F1B)
val BarScanGraphite = Color(0xFF1F4237)
val BarScanGleam = Color(0xFF9BEED0)

val BarImportObsidian = Color(0xFF0E1F25)
val BarImportGraphite = Color(0xFF1D434F)
val BarImportGleam = Color(0xFF9CEAF3)

val BarT1Obsidian = Color(0xFF231E13)
val BarT1Graphite = Color(0xFF4A3D21)
val BarT1Gleam = Color(0xFFF8D88E)

val BarDbObsidian = Color(0xFF191629)
val BarDbGraphite = Color(0xFF352F57)
val BarDbGleam = Color(0xFFD6CAFF)

val BarReportObsidian = Color(0xFF26161C)
val BarReportGraphite = Color(0xFF4F2B35)
val BarReportGleam = Color(0xFFFFBBC4)

val BarWebObsidian = Color(0xFF221627)
val BarWebGraphite = Color(0xFF472E52)
val BarWebGleam = Color(0xFFEDC6F8)

val BarPlatinumObsidian = Color(0xFF141922)
val BarPlatinumGraphite = Color(0xFF283242)
val BarPlatinumGleam = Color(0xFFD4DEE9)

// Restrained Micro-Status Indicators (Dots / Critical Faults / Safety Alerts)
val MicroStatusLive = SegmentEmerald
val MicroStatusWarning = SegmentAmber
val MicroStatusError = Color(0xFFFF6E80)

// Semantic Domain Tokens (Sectors, Statuses, Alerts)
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
val GlobalAmberBright = Color(0xFFF5D07E)

// Carrier Distinction Accents
val CarrierDhlYellow = SegmentAmber
val CarrierDhlRed = SegmentCoral
val CarrierFedExPurple = SegmentViolet
val CarrierFedExOrange = SegmentAmber

// Gradients & Optical Brushes (Obsidian Graphite)
val CardGradientDark = Brush.verticalGradient(
    colors = listOf(SurfaceVariantDark, SurfaceDark, DarkBackgroundElevated)
)

val SurfaceGradientCard = Brush.linearGradient(
    colors = listOf(SurfaceCardHighlight.copy(alpha = 0.72f), SurfaceDark)
)

val GlowGradientCyan = Brush.linearGradient(
    colors = listOf(SegmentCyan.copy(alpha = 0.16f), BorderLight.copy(alpha = 0.14f))
)

val GlowGradientGreen = Brush.linearGradient(
    colors = listOf(SegmentEmerald.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.14f))
)

val GlowGradientAmber = Brush.linearGradient(
    colors = listOf(SegmentAmber.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.14f))
)

val GlowGradientViolet = Brush.linearGradient(
    colors = listOf(SegmentViolet.copy(alpha = 0.16f), BorderDark.copy(alpha = 0.14f))
)

val HeaderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF141922), Color(0xFF0C1016), DarkBackground)
)

val SpecularBorderBrush = Brush.verticalGradient(
    colors = listOf(ChromePlatinum.copy(alpha = 0.34f), BorderDark.copy(alpha = 0.98f))
)
