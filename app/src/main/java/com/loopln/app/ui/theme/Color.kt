package com.loopln.app.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// 1. BASE & CARD (Kanvas Utama)
// ==========================================
val RayoBaseCream = Color(0xFFF6EFE2)    // Latar belakang layar (Warm Cream)
val RayoCardIvory = Color(0xFFFCF7EE)    // Latar kartu utama / form (Ivory Cream)
val RayoCardBorder = Color(0xFFE4D8C4)   // Border tipis kartu (1.dp)

// ==========================================
// 2. HERO / CTA / BANNER (Aksen Utama - Terracotta)
// ==========================================
val RayoTerracotta = Color(0xFFC84635)   // Banner atas, tombol utama, teks penting
val RayoTerracottaDark = Color(0xFF9E2F20) // Saat tombol ditekan / hover

// ==========================================
// 3. AKSEN PLAYFUL (Digunakan Hemat sebagai Badge / Status / Kategori)
// ==========================================
val RayoBlushPink = Color(0xFFF7B7C4)    // Tag / Aksen Blush (untuk Split Bill atau Tagihan)
val RayoBlushSoft = Color(0xFFFADCE0)    // Latar badge lembut
val RayoMustard = Color(0xFFF5B73E)      // Kuning (untuk Tombol Bayar / Highlights)
val RayoSkyBlue = Color(0xFFB4CFE0)      // Biru muda (untuk Kategori / Tag)

// ==========================================
// 4. TIPOGRAFI & TEKS (Kunci Kesan "Mahal")
// ==========================================
val RayoEspresso = Color(0xFF231F1E)     // Judul & Teks utama (Jangan pakai hitam murni #000000!)
val RayoTaupe = Color(0xFF6E615A)        // Teks sekunder, deskripsi, placeholder
val RayoWhite = Color(0xFFFFFFFF)        // Teks di atas banner terracotta / tombol merah

// Nama lama dipertahankan agar tidak terjadi error kompilasi:
val Snow = RayoBaseCream
val NavyDeep = RayoTerracotta
val Orange = RayoMustard
val Mint = RayoCardIvory
val MintSoft = RayoCardIvory
val Slate = RayoTaupe

val Ink = RayoBaseCream
val Navy = RayoTerracotta
val Royal = RayoMustard
val Lime = RayoMustard

val Primary = RayoTerracotta
val Surface = RayoCardIvory
val OnBackground = RayoEspresso
val TextSecondary = RayoTaupe
val Outline = RayoCardBorder

val SuccessBg = Color(0xFFD4EDDA)
val SuccessText = Color(0xFF155724)
val WarnBg = Color(0xFFFFF3CD)
val WarnText = Color(0xFF856404)