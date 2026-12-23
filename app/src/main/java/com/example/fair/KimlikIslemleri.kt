package com.example.fair

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

object KimlikIslemleri {

    suspend fun giris(kullaniciAdi: String, parola: String) {
        val yanit = ApiIstemci.servis.giris(GirisIstegi(kullaniciAdi, parola))
        OturumDeposu.kaydet(yanit.token, yanit.kullaniciAdi, yanit.rol)
    }

    suspend fun kayit(kullaniciAdi: String, parola: String, kayitKodu: String) {
        val yanit = ApiIstemci.servis.kayit(KayitIstegi(kullaniciAdi, parola, kayitKodu))
        OturumDeposu.kaydet(yanit.token, yanit.kullaniciAdi, yanit.rol)
    }

    suspend fun cikis() {
        try {
            ApiIstemci.servis.cikis()
        } catch (e: Exception) {
            // Sunucuya ulaşılamasa da telefondaki oturum kapatılır
        }
        OturumDeposu.temizle()
    }

    /** Sunucudaki güncel rolü okur (yetki sonradan verilmiş olabilir). */
    suspend fun rolYenile() {
        try {
            OturumDeposu.rolKaydet(ApiIstemci.servis.ben().rol)
        } catch (e: Exception) {
            // Bağlantı yoksa mevcut rol kalır
        }
    }

    fun hataMesaji(e: Throwable): String = when (e) {
        is HttpException -> {
            val govde = try { e.response()?.errorBody()?.string() } catch (x: Exception) { null }
            val detay = try {
                val d = JsonParser.parseString(govde).asJsonObject.get("detail")
                if (d != null && d.isJsonPrimitive) d.asString else null
            } catch (x: Exception) {
                null
            }
            detay ?: when (e.code()) {
                422 -> "Bilgileri kontrol et: kullanıcı adı 3-32 karakter (harf, rakam, . _ -), parola en az 8 karakter olmalı."
                else -> "Sunucu hatası (${e.code()})"
            }
        }
        is IOException -> "Sunucuya ulaşılamıyor. Bilgisayarda FAIR servisinin çalıştığından emin ol."
        else -> "Beklenmeyen hata: ${e.message}"
    }
}