package com.example.hw2_kotlin

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Photo(val id: String, val width: Int, val height: Int)

interface PhotoApi {
    @GET("v2/list")
    suspend fun getPhotos(@Query("page") page: Int, @Query("limit") limit: Int): List<Photo>

    companion object {
        const val BASE_URL = "https://picsum.photos/"

        // Retrofit превращает ответ JSON в список объектов Photo.
        val service: PhotoApi by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PhotoApi::class.java)
        }
    }
}
