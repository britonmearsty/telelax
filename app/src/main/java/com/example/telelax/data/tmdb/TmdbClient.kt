package com.example.telelax.data.tmdb

import com.example.telelax.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("trending/all/week")
    suspend fun trendingWeek(@Query("language") language: String): TmdbPagedResponse<TmdbMedia>

    @GET("movie/popular")
    suspend fun popularMovies(
        @Query("language") language: String,
        @Query("page") page: Int,
    ): TmdbPagedResponse<TmdbMedia>

    @GET("tv/top_rated")
    suspend fun topRatedShows(
        @Query("language") language: String,
        @Query("page") page: Int,
    ): TmdbPagedResponse<TmdbMedia>

    @GET("movie/now_playing")
    suspend fun nowPlayingMovies(
        @Query("language") language: String,
        @Query("page") page: Int,
    ): TmdbPagedResponse<TmdbMedia>

    @GET("movie/{id}")
    suspend fun movieDetails(
        @Path("id") id: Int,
        @Query("language") language: String,
        @Query("append_to_response") append: String,
    ): TmdbDetail

    @GET("tv/{id}")
    suspend fun tvDetails(
        @Path("id") id: Int,
        @Query("language") language: String,
        @Query("append_to_response") append: String,
    ): TmdbDetail

    @GET("person/{id}")
    suspend fun personDetails(
        @Path("id") id: Int,
        @Query("language") language: String,
        @Query("append_to_response") append: String,
    ): TmdbDetail

    @GET("tv/{id}/season/{seasonNumber}")
    suspend fun seasonDetails(
        @Path("id") id: Int,
        @Path("seasonNumber") seasonNumber: Int,
        @Query("language") language: String,
    ): TmdbSeasonDetail

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean,
        @Query("language") language: String,
        @Query("page") page: Int,
    ): TmdbPagedResponse<TmdbMedia>
}

object TmdbClient {
    private const val API_URL = "https://api.themoviedb.org/3/"
    private const val IMAGE_URL = "https://image.tmdb.org/t/p/"

    val tokenConfigured: Boolean get() = BuildConfig.TMDB_TOKEN.isNotBlank()

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer ${BuildConfig.TMDB_TOKEN}")
            .header("accept", "application/json")
            .build()
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val api: TmdbApi = Retrofit.Builder()
        .baseUrl(API_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TmdbApi::class.java)

    fun imageUrl(path: String?, size: String = "w500"): String? =
        path?.takeIf { it.isNotBlank() }?.let { "$IMAGE_URL$size$it" }
}
