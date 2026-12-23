package com.example.fair

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fair.databinding.ItemArizaBinding

class ArizaAdapter(
    private val cozTiklandi: (Olay) -> Unit
) : RecyclerView.Adapter<ArizaAdapter.Tutucu>() {

    private var liste: List<Olay> = emptyList()
    private var yetkili = false

    fun guncelle(yeni: List<Olay>, yetkili: Boolean) {
        if (yeni == liste && yetkili == this.yetkili) return
        liste = yeni
        this.yetkili = yetkili
        notifyDataSetChanged()
    }

    class Tutucu(val b: ItemArizaBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tutucu {
        val b = ItemArizaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Tutucu(b)
    }

    override fun getItemCount() = liste.size

    override fun onBindViewHolder(holder: Tutucu, position: Int) {
        val olay = liste[position]
        val b = holder.b
        val bitis = olay.bitis
        val devam = bitis == null
        val renk = if (devam) Gorunum.TEHLIKE else Gorunum.UYARI

        b.txtTur.text = Gorunum.turAdi(olay.tur)
        b.imgIkon.setImageResource(if (devam) R.drawable.ic_hata else R.drawable.ic_uyari)
        b.ikonKutu.background.mutate().setTint(renk)

        b.txtRozet.text = if (devam) "Devam ediyor" else "Düzeldi · onay bekliyor"
        b.txtRozet.background.mutate().setTint(renk)

        b.txtBaslangic.text = "Başlangıç: ${Gorunum.zamanMetni(olay.baslangic)}"
        b.txtSure.text = if (bitis == null) {
            "Sorun şu an sürüyor"
        } else {
            "Süre: ${Gorunum.sureMetni(bitis - olay.baslangic)}"
        }

        val kapatilabilir = yetkili && !devam
        b.btnCoz.isEnabled = kapatilabilir
        b.btnCoz.alpha = if (kapatilabilir) 1f else 0.45f
        b.btnCoz.setOnClickListener { cozTiklandi(olay) }
        b.txtIpucu.text = when {
            !yetkili -> "Arızayı yalnızca yetkili kullanıcılar kapatabilir"
            devam -> "Sorun sürerken kapatılamaz, düzeldikten sonra onaylayabilirsin"
            else -> "Sorun giderildiyse onayla, uyarı herkes için kalkar"
        }
    }
}