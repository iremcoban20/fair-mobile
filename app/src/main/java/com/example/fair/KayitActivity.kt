package com.example.fair

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fair.databinding.ActivityKayitBinding
import kotlinx.coroutines.launch

class KayitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKayitBinding
    private val adDeseni = Regex("^[A-Za-z0-9_.-]{3,32}$")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKayitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Gorunum.kenardanKenaraAyarla(this, binding.ustAlan)

        binding.btnKayit.setOnClickListener { kayitOl() }
        binding.txtGirisLink.setOnClickListener { finish() }
    }

    private fun kayitOl() {
        val ad = binding.edtKullanici.text.toString().trim()
        val parola = binding.edtParola.text.toString()
        val parola2 = binding.edtParola2.text.toString()
        val kod = binding.edtKod.text.toString().trim()

        when {
            !adDeseni.matches(ad) ->
                hataGoster("Kullanıcı adı 3-32 karakter olmalı (harf, rakam, nokta, alt çizgi, tire)")
            parola.length < 8 -> hataGoster("Parola en az 8 karakter olmalı")
            parola != parola2 -> hataGoster("Parolalar aynı değil")
            kod.isEmpty() -> hataGoster("Kayıt kodunu gir")
            else -> {
                mesgul(true)
                lifecycleScope.launch {
                    try {
                        KimlikIslemleri.kayit(ad, parola, kod)
                        anaEkranaGit()
                    } catch (e: Exception) {
                        mesgul(false)
                        hataGoster(KimlikIslemleri.hataMesaji(e))
                    }
                }
            }
        }
    }

    private fun mesgul(evet: Boolean) {
        binding.btnKayit.isEnabled = !evet
        binding.progress.visibility = if (evet) View.VISIBLE else View.GONE
        if (evet) binding.txtHata.visibility = View.GONE
    }

    private fun hataGoster(metin: String) {
        binding.txtHata.text = metin
        binding.txtHata.visibility = View.VISIBLE
    }

    private fun anaEkranaGit() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}