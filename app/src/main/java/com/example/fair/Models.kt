package com.example.fair

import com.google.gson.annotations.SerializedName

data class SonOlay(
    val tur: String,
    val zaman: Double
)

data class DurumYaniti(
    val durum: String,
    @SerializedName("son_kontrol") val sonKontrol: Double?,
    @SerializedName("son_olay") val sonOlay: SonOlay?,
    val profil: String? = null
)

data class Olay(
    val id: Int,
    val tur: String,
    val baslangic: Double,
    val bitis: Double?
)

data class GirisIstegi(
    @SerializedName("kullanici_adi") val kullaniciAdi: String,
    val parola: String
)

data class KayitIstegi(
    @SerializedName("kullanici_adi") val kullaniciAdi: String,
    val parola: String,
    @SerializedName("kayit_kodu") val kayitKodu: String
)

data class KimlikYaniti(
    val token: String,
    @SerializedName("kullanici_adi") val kullaniciAdi: String,
    val rol: String? = null
)

data class BenYaniti(
    @SerializedName("kullanici_adi") val kullaniciAdi: String,
    val rol: String? = null
)

data class CozumIstegi(
    val aciklama: String? = null
)