package com.example.android_lab2.data.api

import com.example.android_lab2.data.model.Person
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface RetrofitService {
    @GET("cha5racter/{ids}")
    suspend fun getCharacters(
        @Path("ids") ids: String
    ) : Response<List<Person>>
}