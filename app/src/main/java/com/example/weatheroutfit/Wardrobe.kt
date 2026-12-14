package com.example.weatheroutfit

import android.content.Context
import androidx.compose.ui.graphics.Color

data class ClothingCategory(val name: String, val emoji: String)
data class ClothingColor(val name: String, val color: Color)

val clothingCategories = listOf(
    ClothingCategory("Tişört", "👕"),
    ClothingCategory("Gömlek", "👔"),
    ClothingCategory("Sweatshirt", "👚"),
    ClothingCategory("Kazak", "🧶"),
    ClothingCategory("Hırka", "🧥"),
    ClothingCategory("Ceket", "🧥"),
    ClothingCategory("Mont", "🧥"),
    ClothingCategory("Pantolon", "👖"),
    ClothingCategory("Şort", "🩳"),
    ClothingCategory("Etek", "👗"),
    ClothingCategory("Elbise", "👗"),
    ClothingCategory("Ayakkabı", "👟"),
    ClothingCategory("İç giyim", "🩲")
)

val clothingColors = listOf(
    ClothingColor("Siyah", Color(0xFF111111)),
    ClothingColor("Beyaz", Color(0xFFFFFFFF)),
    ClothingColor("Gri", Color(0xFF9E9E9E)),
    ClothingColor("Lacivert", Color(0xFF1A237E)),
    ClothingColor("Mavi", Color(0xFF1E88E5)),
    ClothingColor("Kahverengi", Color(0xFF6D4C41)),
    ClothingColor("Bej", Color(0xFFD7C4A3)),
    ClothingColor("Kırmızı", Color(0xFFE53935)),
    ClothingColor("Bordo", Color(0xFF800020)),
    ClothingColor("Yeşil", Color(0xFF43A047)),
    ClothingColor("Haki", Color(0xFF6B7A4B)),
    ClothingColor("Sarı", Color(0xFFFDD835)),
    ClothingColor("Turuncu", Color(0xFFFB8C00)),
    ClothingColor("Pembe", Color(0xFFF06292)),
    ClothingColor("Mor", Color(0xFF8E24AA))
)

// Hangi kategoride hangi renklerde parçan olduğunu telefonun hafızasında tutar
class WardrobePrefs(context: Context) {
    private val prefs = context.getSharedPreferences("wardrobe_prefs", Context.MODE_PRIVATE)

    fun getColors(category: String): Set<String> =
        (prefs.getStringSet("cat_$category", emptySet()) ?: emptySet()).toSet()

    fun setColors(category: String, colors: Set<String>) {
        prefs.edit().putStringSet("cat_$category", colors.toSet()).apply()
    }
    // Çıkış yapınca bütün kıyafet kayıtlarını sil
    fun clear() {
        prefs.edit().clear().apply()
    }

    // Kullanıcı kıyafet listesini en az bir kez doldurup "Bitti" dedi mi?
    var setupDone: Boolean
        get() = prefs.getBoolean("setup_done", false)
        set(value) {
            prefs.edit().putBoolean("setup_done", value).apply()
        }
}

