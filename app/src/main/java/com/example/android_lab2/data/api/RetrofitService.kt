package com.example.android_lab2.data.api

import com.example.android_lab2.data.model.RickAndMortyResponse
import retrofit2.Response
import retrofit2.http.GET

interface RetrofitService {
    @GET("character")
    suspend fun getCharacters(): Response<RickAndMortyResponse>
}