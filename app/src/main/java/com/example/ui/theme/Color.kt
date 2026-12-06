package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Industrial Dark Palette
val AsphaltBg = Color(0xFF0E141B)
val SlateSurface = Color(0xFF151E28)
val SlateSurfaceHigh = Color(0xFF1E2936)
val SlateSurfaceHighest = Color(0xFF273445)
val SlateOutline = Color(0xFF334155)
val SlateOutlineSubtle = Color(0xFF222E3C)
val SlateTextPrimary = Color(0xFFF1F5F9)
val SlateTextSecondary = Color(0xFF94A3B8)

// Light High-Contrast Palette
val ConcreteBg = Color(0xFFF3F6FA)
val ConcreteSurface = Color(0xFFFFFFFF)
val ConcreteSurfaceHigh = Color(0xFFE7EDF4)
val ConcreteOutline = Color(0xFFCBD5E1)
val ConcreteOutlineSubtle = Color(0xFFE2E8F0)
val ConcreteTextPrimary = Color(0xFF0F172A)
val ConcreteTextSecondary = Color(0xFF475569)

// Signal Accents
val SignalEmerald = Color(0xFF10B981)
val SignalEmeraldDark = Color(0xFF059669)
val SignalAmber = Color(0xFFF59E0B)
val SignalAmberDark = Color(0xFFD97706)
val SignalCrimson = Color(0xFFEF4444)
val SignalCrimsonDark = Color(0xFFDC2626)
val SignalCyan = Color(0xFF38BDF8)
val SignalCyanDark = Color(0xFF0284C7)

@Immutable
data class ParkingColors(
    val available: Color,
    val availableContainer: Color,
    val availableBorder: Color,
    val occupied: Color,
    val occupiedContainer: Color,
    val occupiedBorder: Color,
    val reserved: Color,
    val reservedContainer: Color,
    val reservedBorder: Color,
    val plateBackground: Color,
    val plateBorder: Color,
    val plateText: Color,
    val plateBlueStripe: Color
)

val DarkParkingColors = ParkingColors(
    available = Color(0xFF10B981),
    availableContainer = Color(0xFF0B2920),
    availableBorder = Color(0xFF134E3A),
    occupied = Color(0xFFF43F5E),
    occupiedContainer = Color(0xFF2D1219),
    occupiedBorder = Color(0xFF6B1D2D),
    reserved = Color(0xFFF59E0B),
    reservedContainer = Color(0xFF2E2009),
    reservedBorder = Color(0xFF6B480C),
    plateBackground = Color(0xFFF8FAFC),
    plateBorder = Color(0xFF334155),
    plateText = Color(0xFF0F172A),
    plateBlueStripe = Color(0xFF1D4ED8)
)

val LightParkingColors = ParkingColors(
    available = Color(0xFF059669),
    availableContainer = Color(0xFFECFDF5),
    availableBorder = Color(0xFFA7F3D0),
    occupied = Color(0xFFE11D48),
    occupiedContainer = Color(0xFFFFF1F2),
    occupiedBorder = Color(0xFFFECDD3),
    reserved = Color(0xFFD97706),
    reservedContainer = Color(0xFFFFFBEB),
    reservedBorder = Color(0xFFFDE68A),
    plateBackground = Color(0xFFFFFFFF),
    plateBorder = Color(0xFF94A3B8),
    plateText = Color(0xFF0F172A),
    plateBlueStripe = Color(0xFF1E40AF)
)

val LocalParkingColors = staticCompositionLocalOf { DarkParkingColors }
