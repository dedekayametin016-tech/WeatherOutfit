package com.example.weatheroutfit

import android.content.Context

// Kullanıcının adını telefonun hafızasında tutar
class UserPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("weather_outfit_prefs", Context.MODE_PRIVATE)

    var userName: String?
        get() = prefs.getString("user_name", null)
        set(value) {
            prefs.edit().putString("user_name", value).apply()
        }

    // Çıkış yapınca kayıtlı her şeyi sil
    fun clear() {
        prefs.edit().clear().apply()
    }
}