package com.example.fair

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object OturumDeposu {

    private lateinit var tercihler: SharedPreferences

    private val _girisli = MutableStateFlow(false)
    val girisli: StateFlow<Boolean> = _girisli

    fun baslat(context: Context) {
        tercihler = context.applicationContext
            .getSharedPreferences("fair_oturum", Context.MODE_PRIVATE)
        _girisli.value = token() != null
    }

    fun token(): String? = tercihler.getString("token", null)

    fun kullaniciAdi(): String? = tercihler.getString("kullanici_adi", null)

    fun girisYapildi(): Boolean = token() != null

    fun kaydet(token: String, kullaniciAdi: String) {
        tercihler.edit()
            .putString("token", token)
            .putString("kullanici_adi", kullaniciAdi)
            .apply()
        _girisli.value = true
    }

    fun temizle() {
        tercihler.edit().clear().apply()
        _girisli.value = false
    }
}