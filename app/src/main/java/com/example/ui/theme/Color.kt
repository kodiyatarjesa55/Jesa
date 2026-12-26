package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// JESA GYM AI — Flagship Futuristic Luxury Dark Palette
val MatteBlack = Color(0xFF080B12)          // Exact requested primary matte black
val AbyssBlack = Color(0xFF05070C)          // Deep architectural shadow base
val Obsidian950 = Color(0xFF080B12)
val Obsidian900 = Color(0xFF0C1222)
val Navy900 = Color(0xFF101B35)             // Exact requested dark navy
val Navy850 = Color(0xFF142244)             // Elevated navy glass surface
val Navy800 = Color(0xFF1A2C56)             // Highlighted navy metallic surface
val Obsidian800 = Color(0xFF0F1930)
val Obsidian700 = Color(0xFF21345C)
val GlassStrokeLight = Color(0x4065B8FF)    // Soft light-blue specular glass rim
val GlassStrokeSubtle = Color(0x2B176BFF)   // Subtle electric-blue card border

// Crisp High-Contrast Neutrals (text & highlights only — never screen backgrounds)
val Slate600 = Color(0xFF536B93)
val Slate500 = Color(0xFF7B93BA)
val Slate400 = Color(0xFFAEC2E2)
val Slate300 = Color(0xFFD2E0F5)
val Slate200 = Color(0xFF24375C)            // Remapped to dark navy border for safety
val Slate100 = Color(0xFF13203E)            // Remapped to dark navy surface for safety
val CanvasLight = MatteBlack                // Never render a white canvas background
val PureWhite = Color(0xFFFFFFFF)           // Exact requested crisp white ink
val CrispInk = Color(0xFFF6F9FF)

// Electric Blue & Light Blue signature neon accents
val ElectricBlue400 = Color(0xFF65B8FF)     // Exact requested Light Blue
val ElectricBlue500 = Color(0xFF176BFF)     // Exact requested Electric Blue
val ElectricBlue600 = Color(0xFF135BE0)
val ElectricBlue700 = Color(0xFF0D44B5)
val ElectricGlow = Color(0x55176BFF)

val RoyalBlue600 = ElectricBlue500
val RoyalBlue700 = ElectricBlue700
val RoyalBlue500 = ElectricBlue400
val RoyalBlue100 = Color(0x33176BFF)
val RoyalBlue50 = Color(0x1F65B8FF)

// Semantic status colors tuned strictly for deep black & navy dark glass
val StatusActiveBg = Color(0x2410B981)
val StatusActiveText = Color(0xFF34D399)
val StatusActiveDarkBg = Color(0x2610B981)
val StatusActiveDarkText = Color(0xFF34D399)

val StatusWarningBg = Color(0x24F59E0B)
val StatusWarningText = Color(0xFFFBBF24)
val StatusWarningDarkBg = Color(0x26F59E0B)
val StatusWarningDarkText = Color(0xFFFBBF24)

val StatusExpiredBg = Color(0x24EF4444)
val StatusExpiredText = Color(0xFFF87171)
val StatusExpiredDarkBg = Color(0x26EF4444)
val StatusExpiredDarkText = Color(0xFFF87171)

val WhatsAppGreen = Color(0xFF22C55E)
val WhatsAppGreenSoft = Color(0x2422C55E)
val WhatsAppGreenDark = Color(0xFF4ADE80)

// Multi-tenant white-label luxury accent presets
data class BrandPaletteOption(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
)

val BrandPalettePresets = listOf(
    BrandPaletteOption("electric_blue", "Electric Blue", 0xFF176BFF, 0xFF0D44B5),
    BrandPaletteOption("sky_neon", "Ice Light Blue", 0xFF3B9BFF, 0xFF176BFF),
    BrandPaletteOption("deep_navy", "Sapphire Pulse", 0xFF2563EB, 0xFF102A70),
    BrandPaletteOption("cobalt_sky", "Cyan Titanium", 0xFF0EA5E9, 0xFF0369A1),
    BrandPaletteOption("indigo_steel", "Indigo Volt", 0xFF5352ED, 0xFF2E2CA8),
    BrandPaletteOption("platinum_slate", "Arctic Blue", 0xFF65B8FF, 0xFF176BFF)
)
