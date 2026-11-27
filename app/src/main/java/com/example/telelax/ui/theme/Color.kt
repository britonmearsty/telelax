package com.example.telelax.ui.theme

import androidx.compose.ui.graphics.Color

// True black keeps AMOLED pixels switched off instead of glowing.
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0B0B0B)
val AmoledSurfaceHigh = Color(0xFF181818)
val AmoledDivider = Color(0xFF2A2A2A)

val AmoledTextPrimary = Color(0xFFF5F5F5)
val AmoledTextSecondary = Color(0xFFA6A6A6)

// Sparse red accent: bright enough to pop, small enough to save power.
val TraktRed = Color(0xFFFF3B30)
val TraktRedDim = Color(0xFF7A1F1A)

// Tracking states each get their own accent so the button reads at a glance.
val TrackWatching = Color(0xFFFFB300)
val TrackUpToDate = Color(0xFF26A69A)
val TrackCompleted = Color(0xFF5C6BC0)
