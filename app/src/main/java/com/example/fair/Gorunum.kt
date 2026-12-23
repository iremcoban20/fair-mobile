package com.example.fair

import android.app.Activity
import android.graphics.Color
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DurumGorunumu(
    val baslik: String,
    val aciklama: String,
    val renk: Int,
    val ikon: Int
)

object Gorunum {
    val BASARI = 0xFF16A34A.toInt()
    val TEHLIKE = 0xFFDC2626.toInt()
    val UYARI = 0xFFD97706.toInt()
    val NOTR = 0xFF64748B.toInt()

    private val tamBicim = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.forLanguageTag("tr-TR"))
    private val saatBicimi = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("tr-TR"))

    fun durum(tur: String): DurumGorunumu = when (tur) {
        "NORMAL" -> DurumGorunumu("Her şey yolunda", "Ekran canlı ve sorunsuz çalışıyor", BASARI, R.drawable.ic_tamam)
        "DONMA" -> DurumGorunumu("Ekran donmuş", "Ekranda hareket algılanmıyor", TEHLIKE, R.drawable.ic_hata)
        "SIYAH_EKRAN" -> DurumGorunumu("Siyah ekran", "Ekran görüntüsü tamamen siyah", TEHLIKE, R.drawable.ic_hata)
        "TEK_RENK" -> DurumGorunumu("Tek renk ekran", "Ekranda içerik yok, tek renk görünüyor", TEHLIKE, R.drawable.ic_hata)
        "HATA" -> DurumGorunumu("İzleme hatası", "İzleme servisi ekranı okuyamıyor", UYARI, R.drawable.ic_uyari)
        "BASLATILIYOR" -> DurumGorunumu("Başlatılıyor", "İzleme servisi başlıyor", NOTR, R.drawable.ic_ekran)
        else -> DurumGorunumu(tur, "", NOTR, R.drawable.ic_ekran)
    }

    fun turAdi(tur: String): String = when (tur) {
        "DONMA" -> "Ekran donması"
        "SIYAH_EKRAN" -> "Siyah ekran"
        "TEK_RENK" -> "Tek renk ekran"
        "HATA" -> "İzleme hatası"
        else -> tur
    }

    fun zamanMetni(unix: Double?): String =
        if (unix == null) "-" else tamBicim.format(Date((unix * 1000).toLong()))

    fun saatMetni(unix: Double?): String =
        if (unix == null) "-" else saatBicimi.format(Date((unix * 1000).toLong()))

    fun sureMetni(saniye: Double): String {
        val s = saniye.toLong()
        return when {
            s < 60 -> "$s sn"
            s < 3600 -> "${s / 60} dk ${s % 60} sn"
            else -> "${s / 3600} sa ${(s % 3600) / 60} dk"
        }
    }

    /** Ekranı kenardan kenara yapar, üst alanın durum çubuğunun altına girmesini sağlar. */
    @Suppress("DEPRECATION")
    fun kenardanKenaraAyarla(activity: Activity, ustGorunum: View) {
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        activity.window.statusBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = false

        val ilkUst = ustGorunum.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(ustGorunum) { v, insets ->
            val cubuk = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = ilkUst + cubuk.top)
            insets
        }
    }
}