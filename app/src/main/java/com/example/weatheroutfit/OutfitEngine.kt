package com.example.weatheroutfit

import java.util.Locale
import kotlin.random.Random

data class Piece(val category: String, val color: String)

data class OutfitSuggestion(
    val text: String,
    val notes: List<String>
)

private val neutralColors = setOf("Siyah", "Beyaz", "Gri", "Lacivert", "Bej", "Kahverengi")
private val trLocale: Locale = Locale.forLanguageTag("tr")

// İki renk yan yana yakışır mı?
private fun colorsMatch(a: String, b: String): Boolean =
    a == b || a in neutralColors || b in neutralColors

// Bir kutu (alt, üst, dış giyim) için gerekli kategoriler
private data class Slot(
    val categories: List<String>,
    val fallback: List<String> = emptyList(),
    val required: Boolean = true
)

// Sıcaklığa göre hangi katmanlar giyilmeli? (sıra: alt, üst, dış giyim)
private fun slotsFor(temp: Double): List<Slot> = when {
    temp < 5 -> listOf(
        Slot(listOf("Pantolon")),
        Slot(listOf("Kazak", "Sweatshirt"), fallback = listOf("Hırka", "Gömlek")),
        Slot(listOf("Mont"), fallback = listOf("Ceket"))
    )
    temp < 12 -> listOf(
        Slot(listOf("Pantolon")),
        Slot(listOf("Kazak", "Sweatshirt"), fallback = listOf("Hırka", "Gömlek")),
        Slot(listOf("Mont", "Ceket"))
    )
    temp < 18 -> listOf(
        Slot(listOf("Pantolon")),
        Slot(listOf("Sweatshirt", "Gömlek", "Kazak"), fallback = listOf("Tişört")),
        Slot(listOf("Ceket", "Hırka"), required = false)
    )
    temp < 25 -> listOf(
        Slot(listOf("Pantolon", "Etek"), fallback = listOf("Şort")),
        Slot(listOf("Tişört", "Gömlek"))
    )
    else -> listOf(
        Slot(listOf("Şort", "Etek"), fallback = listOf("Pantolon")),
        Slot(listOf("Tişört", "Gömlek"))
    )
}

// Gardıropta bu kategorilerde sahip olunan parçalar
private fun candidates(categories: List<String>, wardrobe: Map<String, Set<String>>): List<Piece> =
    categories.flatMap { category ->
        wardrobe[category].orEmpty().sorted().map { color -> Piece(category, color) }
    }

// Kutuların her birinden bir parça seçip birbiriyle uyumlu bütün kombinleri üretir
private fun combinations(slots: List<List<Piece>>): List<List<Piece>> {
    var result: List<List<Piece>> = listOf(emptyList())
    for (options in slots) {
        result = result.flatMap { partial ->
            options
                .filter { piece -> partial.all { colorsMatch(it.color, piece.color) } }
                .map { piece -> partial + piece }
        }
    }
    return result
}

// Kombine puan ver: tek canlı renk + nötrler en iyisi, tek renk en zayıfı
private fun score(outfit: List<Piece>): Int {
    val colors = outfit.map { it.color }.distinct()
    val accents = colors.count { it !in neutralColors }
    return when {
        accents == 1 -> 3
        colors.size > 1 -> 2
        else -> 1
    }
}

// "Siyah pantolon, üstüne kahverengi kazak, üstüne siyah ceket giyebilirsin."
private fun describe(outfit: List<Piece>): String {
    val shoes = outfit.firstOrNull { it.category == "Ayakkabı" }
    val clothes = outfit.filter { it.category != "Ayakkabı" }

    fun name(p: Piece) = "${p.color.lowercase(trLocale)} ${p.category.lowercase(trLocale)}"

    val parts = clothes.mapIndexed { index, piece ->
        if (index == 0) name(piece) else "üstüne ${name(piece)}"
    }
    var text = parts.joinToString(", ") + " giyebilirsin."
    if (shoes != null) text += " Ayağına ${name(shoes)} yakışır."
    return text.replaceFirstChar { it.uppercase() }
}

fun buildOutfit(
    weather: CurrentWeather,
    wardrobe: Map<String, Set<String>>,
    variant: Int
): OutfitSuggestion {
    val temp = weather.temperature
    val notes = mutableListOf<String>()

    // 1) Her kutu için elindeki parçaları bul
    val slotCandidates = mutableListOf<List<Piece>>()
    for (slot in slotsFor(temp)) {
        var list = candidates(slot.categories, wardrobe)
        if (list.isEmpty()) list = candidates(slot.fallback, wardrobe)
        if (list.isEmpty() && slot.required) {
            val names = slot.categories.joinToString(" ya da ") { it.lowercase(trLocale) }
            notes += "Bu hava için elinde $names yok. Kıyafetlerim ekranından ekleyebilirsin."
        }
        if (list.isNotEmpty()) slotCandidates += list
    }

    // 2) Uyumlu kombinleri üret (18°C üstünde elbise de seçenek)
    val regular = if (slotCandidates.isEmpty()) emptyList() else combinations(slotCandidates)
    val dresses = if (temp >= 18) candidates(listOf("Elbise"), wardrobe) else emptyList()
    val outfits = regular + dresses.map { listOf(it) }

    if (outfits.isEmpty()) {
        if (slotCandidates.isEmpty()) {
            return OutfitSuggestion(
                text = "Kombin önerebilmem için Kıyafetlerim ekranından kıyafet eklemelisin.",
                notes = notes
            )
        }
        // Hiçbir kombin uyumlu değilse, en yakınını öner
        val closest = slotCandidates.map { it.first() }
        return OutfitSuggestion(
            text = describe(closest),
            notes = notes + "Renkler pek uyumlu olmayabilir, elindeki parçalarla en yakınını önerdim."
        )
    }

    // 3) Ayakkabı ekle (uyumlu olanlardan)
    val shoes = candidates(listOf("Ayakkabı"), wardrobe)
    val withShoes = outfits.flatMap { outfit ->
        val matching = shoes.filter { shoe -> outfit.all { colorsMatch(it.color, shoe.color) } }
        if (matching.isEmpty()) listOf(outfit) else matching.map { outfit + it }
    }

    // 4) En iyi puanlılardan birini seç ("Başka kombin öner" sıradakini seçer)
    val best = withShoes.maxOf { score(it) }
    val pool = withShoes.filter { score(it) >= best - 1 }
    val chosen = pool.shuffled(Random(7))[variant % pool.size]

    return OutfitSuggestion(text = describe(chosen), notes = notes)
}