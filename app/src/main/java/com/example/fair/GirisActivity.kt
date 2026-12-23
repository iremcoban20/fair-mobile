package com.example.fair

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fair.databinding.ActivityGirisBinding
import kotlinx.coroutines.launch

class GirisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGirisBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (OturumDeposu.girisYapildi()) {
            anaEkranaGit()
            return
        }

        binding = ActivityGirisBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Gorunum.kenardanKenaraAyarla(this, binding.ustAlan)

        binding.btnGiris.setOnClickListener { girisYap() }
        binding.txtKayitLink.setOnClickListener {
            startActivity(Intent(this, KayitActivity::class.java))
        }
    }

    private fun girisYap() {
        val ad = binding.edtKullanici.text.toString().trim()
        val parola = binding.edtParola.text.toString()

        if (ad.isEmpty() || parola.isEmpty()) {
            hataGoster("Kullanıcı adı ve parolayı gir")
            return
        }

        mesgul(true)
        lifecycleScope.launch {
            try {
                KimlikIslemleri.giris(ad, parola)
                anaEkranaGit()
            } catch (e: Exception) {
                mesgul(false)
                hataGoster(KimlikIslemleri.hataMesaji(e))
            }
        }
    }

    private fun mesgul(evet: Boolean) {
        binding.btnGiris.isEnabled = !evet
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