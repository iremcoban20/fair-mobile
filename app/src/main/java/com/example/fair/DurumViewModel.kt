package com.example.fair

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DurumViewModel : ViewModel() {

    private val _durum = MutableStateFlow<DurumYaniti?>(null)
    val durum: StateFlow<DurumYaniti?> = _durum

    private val _arizalar = MutableStateFlow<List<Olay>>(emptyList())
    val arizalar: StateFlow<List<Olay>> = _arizalar

    private val _hata = MutableStateFlow<String?>(null)
    val hata: StateFlow<String?> = _hata

    private val _veriEski = MutableStateFlow(false)
    val veriEski: StateFlow<Boolean> = _veriEski

    private var sonGorulenKontrol: Double? = null
    private var sonDegisim = SystemClock.elapsedRealtime()

    suspend fun yenile() {
        try {
            val yanit = ApiIstemci.servis.durumGetir()

            // son_kontrol değişmiyorsa servis yanıt veriyor ama izleme durmuş olabilir
            if (yanit.sonKontrol != sonGorulenKontrol) {
                sonGorulenKontrol = yanit.sonKontrol
                sonDegisim = SystemClock.elapsedRealtime()
            }
            _veriEski.value = SystemClock.elapsedRealtime() - sonDegisim > ESKI_ESIK_MS

            _durum.value = yanit
            _arizalar.value = ApiIstemci.servis.arizalariGetir()
            _hata.value = null
        } catch (e: Exception) {
            _hata.value = KimlikIslemleri.hataMesaji(e)
        }
    }

    /** Başarılıysa null, değilse kullanıcıya gösterilecek hata mesajını döndürür. */
    suspend fun coz(olayId: Int, aciklama: String?): String? = try {
        ApiIstemci.servis.arizaCoz(olayId, CozumIstegi(aciklama))
        _arizalar.value = ApiIstemci.servis.arizalariGetir()
        null
    } catch (e: Exception) {
        KimlikIslemleri.hataMesaji(e)
    }

    companion object {
        private const val ESKI_ESIK_MS = 10_000L
    }
}