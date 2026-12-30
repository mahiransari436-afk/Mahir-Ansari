package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>?,
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>,
    val edition: EditionDto?,
)

@JsonClass(generateAdapter = true)
data class EditionDto(
    val identifier: String,
    val language: String,
    val name: String,
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1,
)

@JsonClass(generateAdapter = true)
data class SearchResponse(
    val code: Int,
    val status: String,
    val data: SearchDataDto?,
)

@JsonClass(generateAdapter = true)
data class SearchDataDto(
    val count: Int,
    val matches: List<SearchMatchDto>?,
)

@JsonClass(generateAdapter = true)
data class SearchMatchDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: SearchSurahDto,
)

@JsonClass(generateAdapter = true)
data class SearchSurahDto(
    val number: Int,
    val englishName: String,
    val name: String,
)

interface AlQuranApi {
    @GET("surah/{surahNumber}/editions/quran-uthmani,en.sahih,ur.jalandhry,hi.hindi")
    suspend fun getSurahWithTranslations(
        @Path("surahNumber") surahNumber: Int,
    ): SurahEditionsResponse

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchAyahs(
        @Path("keyword") keyword: String,
        @Path("edition") edition: String = "en.sahih",
    ): SearchResponse
}

object NetworkClient {
    private const val BASE_URL = "https://api.alquran.cloud/v1/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val alQuranApi: AlQuranApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApi::class.java)
    }
}
