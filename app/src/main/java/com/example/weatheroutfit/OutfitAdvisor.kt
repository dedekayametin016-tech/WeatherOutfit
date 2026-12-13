package com.example.weatheroutfit

fun outfitAdvice(weather: CurrentWeather): String {
    val temp = weather.temperature
    val code = weather.weatherCode

    val clothes = when {
        temp < 0 -> "Çok soğuk! Kalın mont, atkı, bere ve eldiven şart."
        temp < 10 -> "Soğuk. Kalın bir mont ve kazak giy."
        temp < 18 -> "Serin. Ceket ya da hırka al."
        temp < 25 -> "Ilık. Tişört ve ince bir üst yeterli."
        else -> "Sıcak. İnce, açık renk giysiler seç ve bol su iç."
    }

    val isRainy = weather.precipitation > 0 || code in 51..67 || code in 80..82 || code in 95..99
    val isSnowy = code in 71..77 || code == 85 || code == 86

    val extra = when {
        isSnowy -> " Kar var, su geçirmez bot giy."
        isRainy -> " Yağmur var, şemsiye ya da su geçirmez ceket al."
        else -> ""
    }

    return clothes + extra
}
