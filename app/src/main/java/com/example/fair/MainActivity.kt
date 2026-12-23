package com.example.fair

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fair.databinding.ActivityMainBinding
import com.example.fair.databinding.DialogCozBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

private data class EkranVerisi(
    val durum: DurumYaniti?,
    val hata: String?,
    val eski: Boolean,
    val arizalar: List<Olay>
)

class MainActivity : KorumaliActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: DurumViewModel by viewModels()
    private val adapter = ArizaAdapter { olay -> cozDialoguGoster(olay) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Gorunum.kenardanKenaraAyarla(this, binding.ustAlan)

        binding.listeAriza.layoutManager = LinearLayoutManager(this)
        binding.listeAriza.adapter = adapter
        binding.listeAriza.isNestedScrollingEnabled = false

        binding.txtKullanici.text = OturumDeposu.kullaniciAdi() ?: "-"
        binding.btnCikis.setOnClickListener { cikisOnayi() }

        lifecycleScope.launch {
            // Uygulama ekrandayken çalışır, arka plana geçince durur
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { KimlikIslemleri.rolYenile() }
                launch {
                    combine(
                        viewModel.durum, viewModel.hata, viewModel.veriEski, viewModel.arizalar
                    ) { d, h, e, a -> EkranVerisi(d, h, e, a) }
                        .collect { goster(it) }
                }
                launch {
                    while (true) {
                        viewModel.yenile()
                        delay(2000)
                    }
                }
            }
        }
    }

    private fun goster(v: EkranVerisi) {
        val yetkili = OturumDeposu.yetkiliMi()
        val d = v.durum

        binding.txtRol.text = if (yetkili) "Yetkili" else "İzleyici"

        // Durum kartı
        var g = if (d == null) {
            if (v.hata != null) {
                DurumGorunumu("Bağlantı yok", "Bilgisayardaki FAIR servisine ulaşılamıyor", Gorunum.NOTR, R.drawable.ic_hata)
            } else {
                DurumGorunumu("Bağlanıyor…", "", Gorunum.NOTR, R.drawable.ic_ekran)
            }
        } else {
            Gorunum.durum(d.durum)
        }
        if (d?.durum == "NORMAL" && v.arizalar.isNotEmpty()) {
            g = DurumGorunumu(
                "Onay bekleyen arıza",
                "Ekran düzeldi ama arıza henüz kapatılmadı",
                Gorunum.UYARI,
                R.drawable.ic_uyari
            )
        }
        binding.kartDurum.setCardBackgroundColor(g.renk)
        binding.imgDurum.setImageResource(g.ikon)
        binding.txtDurum.text = g.baslik
        binding.txtAciklama.text = g.aciklama
        binding.txtAciklama.visibility = if (g.aciklama.isEmpty()) View.GONE else View.VISIBLE

        binding.txtSonKontrol.text = Gorunum.saatMetni(d?.sonKontrol)
        binding.txtProfil.text = d?.profil ?: "-"

        val (noktaRengi, canliMetni) = when {
            v.hata != null -> 0xFFCBD5E1.toInt() to "Bağlantı yok"
            v.eski -> 0xFFFDE68A.toInt() to "Veri eski"
            else -> 0xFF86EFAC.toInt() to "Canlı"
        }
        binding.noktaCanli.background.mutate().setTint(noktaRengi)
        binding.txtCanli.text = canliMetni

        // Uyarı bandı
        when {
            v.hata != null -> uyariGoster(v.hata, Gorunum.TEHLIKE)
            v.eski -> uyariGoster(
                "İzleme servisi yanıt veriyor ama ekran izleme durmuş olabilir (son kontrol güncellenmiyor).",
                Gorunum.UYARI
            )
            else -> binding.kartUyari.visibility = View.GONE
        }

        // Aktif arızalar
        adapter.guncelle(v.arizalar, yetkili)
        val bos = v.arizalar.isEmpty()
        binding.txtSayi.text = v.arizalar.size.toString()
        binding.txtSayi.background.mutate().setTint(if (bos) Gorunum.BASARI else Gorunum.TEHLIKE)
        binding.listeAriza.visibility = if (bos) View.GONE else View.VISIBLE
        binding.bosDurum.visibility =
            if (bos && d != null && v.hata == null) View.VISIBLE else View.GONE
    }

    private fun uyariGoster(metin: String, renk: Int) {
        binding.kartUyari.setCardBackgroundColor(renk)
        binding.txtUyari.text = metin
        binding.kartUyari.visibility = View.VISIBLE
    }

    private fun cozDialoguGoster(olay: Olay) {
        val b = DialogCozBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(this)
            .setTitle("${Gorunum.turAdi(olay.tur)} arızasını kapat")
            .setView(b.root)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Düzeltildi") { _, _ ->
                val aciklama = b.edtNot.text.toString().trim().ifEmpty { null }
                lifecycleScope.launch {
                    val hata = viewModel.coz(olay.id, aciklama)
                    Snackbar.make(binding.root, hata ?: "Arıza kapatıldı", Snackbar.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun cikisOnayi() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Çıkış yap")
            .setMessage("Oturum bu telefonda kapatılacak.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Çıkış yap") { _, _ ->
                lifecycleScope.launch { KimlikIslemleri.cikis() }
            }
            .show()
    }
}