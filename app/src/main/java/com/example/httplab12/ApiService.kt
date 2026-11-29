package com.example.httplab12

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)


interface ApiService {
    @GET("users/{id}/posts")
    suspend fun getUserPostsNested(@Path("id") userId: Int): Response<List<Post>>

    @GET("posts")
    suspend fun getUserPostsByQuery(@Query("userId") userId: Int): Response<List<Post>>
}

object RetrofitClient {
    private const val BASE_URL = "https://typicode.com"//не работает



    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

