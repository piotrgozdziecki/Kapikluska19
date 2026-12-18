package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Midnight navy surfaces keep operational screens calm while clarifying hierarchy.
val DarkBackground = Color(0xFF080D16)
val DarkBackgroundElevated = Color(0xFF0D1522)
val SurfaceDark = Color(0xFF121D2C)
val SurfaceCard = SurfaceDark
val SurfaceGlass = Color(0xFA121D2C)
val SurfaceObsidianGlass = Color(0xFA0D1522)
val SurfaceVariantDark = Color(0xFF19283A)
val SurfaceDarkElevated = Color(0xFF22344A)
val SurfaceCardHighlight = Color(0xFF2B415B)
val SurfaceInput = Color(0xFF0B1320)

// Cool white and blue-grey text with a restrained electric-blue action accent.
val ChromePlatinum = Color(0xFFEAF2FC)
val ChromeSilver = Color(0xFFBED0E3)
val ChromeMuted = Color(0xFF91A6BE)
val AccentBlue = Color(0xFF58A6FF)
val AccentCyan = Color(0xFF45C4D6)

// Structural Borders & Strokes
val BorderDark = Color(0xFF2A3A50)
val BorderLight = Color(0xFF526982)
val BorderGlow = Color(0xE6EAF2FC)
val BorderSpecular = Color(0x5CEAF2FC)
val BorderAmber = Color(0xA6E6B75E)
val BorderGreen = Color(0xA658D3A3)
val BorderPurple = Color(0xA6B19BFF)

// High-Contrast Typography & On-Light Ink
val TextPrimary = Color(0xFFF4F8FE)
val TextSecondary = Color(0xFFD0DDEC)
val TextMuted = Color(0xFFA3B4C9)
val TextAccent = Color(0xFFF4F8FE)
val OnNeonInk = Color(0xFF07111D)

// Tiered navy/blue-grey scale
val MonochromeTier1 = Color(0xFFEAF2FC)
val MonochromeTier2 = Color(0xFFBED0E3)
val MonochromeTier3 = Color(0xFF91A6BE)
val MonochromeTier4 = Color(0xFF687E98)
val MonochromeTier5 = Color(0xFF455A72)

// Muted, distinct operational accents shared by native modules and web views
val SegmentEmerald = Color(0xFF58D3A3) // SKANUJ, ZOSTAJE, LIVE
val SegmentCyan = Color(0xFF45C4D6)    // BUFOR, B25, WYDANE
val SegmentAmber = Color(0xFFE6B75E)   // T1, OCZEKIWANIE, DHL, B10, ADR
val SegmentViolet = Color(0xFFB19BFF)  // BAZA, FEDEX, PATON
val SegmentCoral = Color(0xFFFF8F9D)   // RAPORT, WC
val SegmentOrchid = Color(0xFFD794EB)  // WEB

// Subtle segment-tinted navigation surfaces
val BarScanObsidian = Color(0xFF11241F)
val BarScanGraphite = Color(0xFF21473A)
val BarScanGleam = Color(0xFF9BE4C4)

val BarImportObsidian = Color(0xFF10232A)
val BarImportGraphite = Color(0xFF204654)
val BarImportGleam = Color(0xFF99E4EE)

val BarT1Obsidian = Color(0xFF282316)
val BarT1Graphite = Color(0xFF4C4024)
val BarT1Gleam = Color(0xFFF2D28D)

val BarDbObsidian = Color(0xFF1D1A31)
val BarDbGraphite = Color(0xFF37305D)
val BarDbGleam = Color(0xFFD2C5FF)

val BarReportObsidian = Color(0xFF29191F)
val BarReportGraphite = Color(0xFF4F2D37)
val BarReportGleam = Color(0xFFFFB8C0)

val BarWebObsidian = Color(0xFF25192B)
val BarWebGraphite = Color(0xFF473054)
val BarWebGleam = Color(0xFFEAC1F5)

val BarPlatinumObsidian = Color(0xFF152338)
val BarPlatinumGraphite = Color(0xFF294463)
val BarPlatinumGleam = Color(0xFFC4DDF8)

// Restrained Micro-Status Indicators (Dots / Critical Faults / Safety Alerts)
val MicroStatusLive = SegmentEmerald
val MicroStatusWarning = SegmentAmber
val MicroStatusError = Color(0xFFFF7485)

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
val GlobalAmberBright = Color(0xFFF0C979)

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
    colors = listOf(Color(0xFF15243A), Color(0xFF0E1929), DarkBackground)
)

val SpecularBorderBrush = Brush.verticalGradient(
    colors = listOf(ChromePlatinum.copy(alpha = 0.28f), BorderDark.copy(alpha = 0.95f))
)
