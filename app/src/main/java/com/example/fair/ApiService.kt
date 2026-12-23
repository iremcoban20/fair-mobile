package com.example.fair

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface ApiService {
    @POST("auth/giris")
    suspend fun giris(@Body istek: GirisIstegi): KimlikYaniti

    @POST("auth/kayit")
    suspend fun kayit(@Body istek: KayitIstegi): KimlikYaniti

    @POST("auth/cikis")
    suspend fun cikis()

    @GET("auth/ben")
    suspend fun ben(): BenYaniti

    @GET("status")
    suspend fun durumGetir(): DurumYaniti

    @GET("arizalar")
    suspend fun arizalariGetir(): List<Olay>

    @POST("arizalar/{id}/coz")
    suspend fun arizaCoz(@Path("id") id: Int, @Body istek: CozumIstegi)
}

object ApiIstemci {
    // Emülatör: 10.0.2.2 bilgisayarı gösterir.
    // Gerçek telefon: bilgisayarın yerel IP adresi, örn. "http://192.168.1.20:8000/"
    const val BASE_URL = "http://10.0.2.2:8000/"

    // Her isteğe token ekler, sunucu 401 dönerse oturumu temizler
    private val yetkiEkleyici = Interceptor { zincir ->
        val istek = zincir.request()
        val yol = istek.url.encodedPath
        val kimlikIstegi = yol.endsWith("/auth/giris") || yol.endsWith("/auth/kayit")

        val token = OturumDeposu.token()
        val gidecek = if (token != null && !kimlikIstegi) {
            istek.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            istek
        }

        val yanit = zincir.proceed(gidecek)
        if (yanit.code == 401 && !kimlikIstegi) {
            OturumDeposu.temizle()
        }
        yanit
    }

    private val istemci = OkHttpClient.Builder()
        .addInterceptor(yetkiEkleyici)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    val servis: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(istemci)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}