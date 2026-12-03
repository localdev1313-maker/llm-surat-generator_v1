package com.pussiber.suratgenerator.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// NASKAH / SSEB-AI — ARCHITECTURAL PAPER STUDIO DESIGN TOKENS
// Diselaraskan 100% dengan Web Studio (backend/static/index.html)
// ============================================================

// ── Light Theme (Architectural Drafting Studio) ─────────────
val StudioDeskBg        = Color(0xFFE4E8EE) // --desk-bg
val StudioDeskDot       = Color(0x1414202E) // --desk-dot rgba(20,32,46,0.08)
val StudioRailBg        = Color(0xFFF4F6F9) // --rail-bg
val StudioSurface       = Color(0xFFFFFFFF) // --surface
val StudioSurfaceSubtle = Color(0xFFEDF1F5) // --surface-subtle
val StudioSurfaceHover  = Color(0xFFE2E8F0) // --surface-hover

val StudioInk           = Color(0xFF14191F) // --ink
val StudioInkSecondary  = Color(0xFF38424D) // --ink-secondary
val StudioInkMuted      = Color(0xFF515C68) // --ink-muted
val StudioInkOnAccent   = Color(0xFFFFFFFF) // --ink-on-accent

val StudioAccent        = Color(0xFF1B4332) // --accent (Command Forest Green)
val StudioAccentHover   = Color(0xFF133124) // --accent-hover
val StudioAccentSoft    = Color(0xFFE3EFE8) // --accent-soft
val StudioAccentBorder  = Color(0xFFA9C6B7) // --accent-border
val StudioAccentInk     = Color(0xFF103022) // --accent-ink

val StudioBrass         = Color(0xFF85551A) // --brass
val StudioBrassSoft     = Color(0xFFF7EFE2) // --brass-soft
val StudioBrassBorder   = Color(0xFFDEC7A2) // --brass-border

val StudioSuccess       = Color(0xFF166534) // --success
val StudioSuccessSoft   = Color(0xFFE8F5EC) // --success-soft
val StudioSuccessBorder = Color(0xFFB7DFC5) // --success-border

val StudioDanger        = Color(0xFFB42318) // --danger
val StudioDangerSoft    = Color(0xFFFEF2F2) // --danger-soft
val StudioDangerBorder  = Color(0xFFF3BEBC) // --danger-border

val StudioBorder        = Color(0xFFD5DCE4) // --border
val StudioBorderStrong  = Color(0xFFBBC5D1) // --border-strong

// ── Dark Theme (Tactical Night Studio) ──────────────────────
val DarkDeskBg          = Color(0xFF0E1318)
val DarkDeskDot         = Color(0x1AE2E8F0)
val DarkRailBg          = Color(0xFF131A21)
val DarkSurface         = Color(0xFF18212A)
val DarkSurfaceSubtle   = Color(0xFF202B36)
val DarkInk             = Color(0xFFEEF2F6)
val DarkInkSecondary    = Color(0xFFC2CCD6)
val DarkInkMuted        = Color(0xFF91A0B0)
val DarkAccent          = Color(0xFF4FA37A)
val DarkAccentSoft      = Color(0xFF183126)
val DarkAccentInk       = Color(0xFFCDEBD9)
val DarkBrass           = Color(0xFFD4A159)
val DarkBrassSoft       = Color(0xFF2B2216)
val DarkBorder          = Color(0xFF2B3845)
val DarkBorderStrong    = Color(0xFF3C4D5E)
val DarkDanger          = Color(0xFFF06A60)
val DarkDangerSoft      = Color(0xFF331B1A)

// ── Semantic Status Aliases (kompatibel lintas layar) ───────
val StatusSuccess       = StudioSuccess
val StatusWarning       = StudioBrass
val StatusError         = StudioDanger
