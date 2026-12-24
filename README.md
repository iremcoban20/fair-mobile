# FAIR – Ekran İzleme Sistemi (Android)

FAIR mobil uygulaması, bilgisayarda çalışan FAIR izleme servisine bağlanır. İzlenen ekranın durumunu canlı gösterir; donma, siyah ekran ve tek renk ekran gibi arızaları listeler. Yetkili kullanıcılar, giderilen arızaları telefondan onaylayıp kapatabilir.

> Bu depo yalnızca Android istemcisini içerir. Uygulamanın çalışması için FAIR servisinin ayrıca çalışıyor olması gerekir.

## Özellikler

- **Canlı durum:** Uygulama ekrandayken durum yaklaşık 2 saniyede bir yenilenir, arka plana geçince yenileme durur.
- **Aktif arızalar:** Her arızanın türü, başlangıç zamanı, süresi ve devam edip etmediği görünür.
- **Arıza kapatma:** Yetkili kullanıcılar, düzelen arızayı isteğe bağlı bir notla kapatır.
- **Bağlantı takibi:** Servise ulaşılamazsa veya son kontrol zamanı 10 saniyeden uzun süre değişmezse uyarı gösterilir.
- **Hesap ve oturum:** Kayıt koduyla kayıt, giriş ve çıkış yapılır. Oturum geçersizleşince giriş ekranına dönülür.

### Ekran durumları

| Servisteki değer | Uygulamadaki başlık | Anlamı |
|---|---|---|
| `NORMAL` | Her şey yolunda | Ekran canlı ve sorunsuz |
| `DONMA` | Ekran donmuş | Ekranda hareket algılanmıyor |
| `SIYAH_EKRAN` | Siyah ekran | Görüntü tamamen siyah |
| `TEK_RENK` | Tek renk ekran | İçerik yok, tek renk görünüyor |
| `HATA` | İzleme hatası | Servis ekranı okuyamıyor |
| `BASLATILIYOR` | Başlatılıyor | İzleme servisi başlıyor |

Durum `NORMAL` olduğu hâlde kapatılmamış arıza varsa başlık **Onay bekleyen arıza** olur.

### Roller

| Rol | Durumu ve arızaları görme | Arıza kapatma |
|---|:---:|:---:|
| İzleyici | ✓ | – |
| Yetkili | ✓ | ✓ (yalnızca düzelmiş arızalar) |

Rolü sunucu belirler. Uygulama her öne geldiğinde güncel rolü sunucudan okur.

## Gereksinimler

- Android 7.0 (API 24) veya üzeri telefon ya da emülatör
- Android Gradle Plugin 9.4.1'i destekleyen bir Android Studio sürümü
- Android SDK Platform 37
- Çalışan bir FAIR servisi; telefonun bu servise ağ üzerinden erişebilmesi

## Kurulum

1. Depoyu klonlayın:

   ```bash
   git clone https://github.com/iremcoban20/fair-mobile.git
   ```

2. Projeyi Android Studio'da açın ve Gradle eşitlemesinin bitmesini bekleyin.

3. `app/src/main/java/com/example/fair/ApiService.kt` dosyasındaki sunucu adresini kendi ortamınıza göre değiştirin:

   ```kotlin
   const val BASE_URL = "http://192.168.1.20:8000/"
   ```

   | Çalıştırılan yer | Adres |
      |---|---|
   | Emülatör | `http://10.0.2.2:8000/` |
   | Gerçek telefon | `http://<bilgisayarın yerel IP adresi>:8000/` |

   Adres `/` ile bitmelidir. Bilgisayarın IP adresi değişirse bu değeri güncelleyip uygulamayı yeniden derleyin.

4. Uygulamayı Android Studio'dan çalıştırın veya komut satırından derleyin:

   ```bash
   # macOS / Linux
   sh gradlew assembleDebug

   # Windows
   gradlew.bat assembleDebug
   ```

   APK `app/build/outputs/apk/debug/` klasöründe oluşur. Komut satırında SDK bulunamazsa `ANDROID_HOME` ortam değişkenini tanımlayın.

## Kullanım

1. **Kayıt ol** ekranında kullanıcı adı, parola ve size verilen kayıt veya yetkili kodunu girin.
    - Kullanıcı adı: 3-32 karakter; İngilizce harfler, rakam, `.`, `_` ve `-`
    - Parola: en az 8 karakter
2. Ana ekranda durum kartını ve **Aktif arızalar** listesini izleyin.
3. Yetkiliyseniz, düzelen arızada **Düzeltildi olarak işaretle** düğmesine basın, isterseniz not ekleyip onaylayın. Uyarı tüm kullanıcılar için kalkar.

## Servis API'si

Uygulamanın servisten beklediği uç noktalar:

| Yöntem | Yol | İstek gövdesi | Yanıt |
|---|---|---|---|
| `POST` | `/auth/kayit` | `kullanici_adi`, `parola`, `kayit_kodu` | `token`, `kullanici_adi`, `rol` |
| `POST` | `/auth/giris` | `kullanici_adi`, `parola` | `token`, `kullanici_adi`, `rol` |
| `POST` | `/auth/cikis` | – | – |
| `GET` | `/auth/ben` | – | `kullanici_adi`, `rol` |
| `GET` | `/status` | – | `durum`, `son_kontrol`, `son_olay`, `profil` |
| `GET` | `/arizalar` | – | `id`, `tur`, `baslangic`, `bitis` alanlı liste |
| `POST` | `/arizalar/{id}/coz` | `aciklama` (isteğe bağlı) | – |

- Oturum açıkken kayıt ve giriş dışındaki isteklere `Authorization: Bearer <token>` başlığı eklenir.
- Zamanlar saniye cinsinden Unix zamanıdır. Devam eden arızada `bitis` değeri `null` olur.
- Arıza kapatma yetkisi için `rol` değeri `yetkili` olmalıdır.
- Hata yanıtındaki `detail` alanı metinse kullanıcıya olduğu gibi gösterilir.

## Proje yapısı

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/fair/
│   ├── FairApp.kt            # Uygulama başlangıcı
│   ├── KorumaliActivity.kt   # Oturum gerektiren ekranların temel sınıfı
│   ├── MainActivity.kt       # Durum ve arıza ekranı
│   ├── GirisActivity.kt      # Giriş ekranı
│   ├── KayitActivity.kt      # Kayıt ekranı
│   ├── DurumViewModel.kt     # Durum ve arıza verisi
│   ├── ArizaAdapter.kt       # Arıza listesi
│   ├── ApiService.kt         # API tanımı, sunucu adresi, token ekleme
│   ├── KimlikIslemleri.kt    # Giriş, kayıt, çıkış, hata mesajları
│   ├── OturumDeposu.kt       # Oturum bilgisinin saklanması
│   ├── Models.kt             # İstek ve yanıt modelleri
│   └── Gorunum.kt            # Durum metinleri, renkler, tarih biçimleri
└── res/                      # Ekran düzenleri, simgeler, temalar
```

**Teknolojiler:** Kotlin, View Binding, Material Components, ViewModel, Coroutines/StateFlow, Retrofit, OkHttp, Gson

## Sorun giderme

| Belirti | Kontrol edilecekler |
|---|---|
| "Sunucuya ulaşılamıyor" | Servis çalışıyor mu? `BASE_URL` doğru mu? Telefon ve bilgisayar aynı ağda mı? Güvenlik duvarı 8000 portunu engelliyor mu? Servis yalnızca `localhost` yerine ağdan gelen bağlantıları da dinliyor mu? |
| "Veri eski" | Servis yanıt veriyor ama ekran izleme durmuş olabilir. Bilgisayardaki izlemeyi kontrol edin. |
| Kapatma düğmesi pasif | Arıza hâlâ sürüyor olabilir veya hesabınız yetkili değildir. |

## Bilinen sınırlamalar

- Servisle iletişim şifresiz HTTP üzerinden yapılır; parola ve token da bu bağlantıdan geçer. Uygulamayı yalnızca güvendiğiniz bir ağda kullanın, internete açmadan önce HTTPS'e geçin.
- Oturum token'ı cihazda ek şifreleme olmadan `SharedPreferences` içinde saklanır.
- Uygulama kapalıyken veya arka plandayken arıza bildirimi gönderilmez.
- Sunucu adresi kodda sabittir, uygulama içinden değiştirilemez.
- Projede yalnızca Android Studio'nun örnek testleri vardır.
