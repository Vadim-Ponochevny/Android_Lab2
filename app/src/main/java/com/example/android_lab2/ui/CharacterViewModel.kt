package com.example.android_lab2.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_lab2.data.api.RetrofitClient
import com.example.android_lab2.data.model.Person
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException


class CharacterViewModel : ViewModel() {
    private val _charactersData = MutableLiveData<List<Person>>()
    val charactersData: LiveData<List<Person>> get() = _charactersData

    val start = 1
    val end = 826
    val numbers = generateSequence(start) { if (it < end) it + 1 else null }.toList().joinToString(",")

    fun fetchPersons() {
        viewModelScope.launch (Dispatchers.IO){
            try {
                val response = RetrofitClient.api.getCharacters(numbers)

                if (response.isSuccessful) {
                    _charactersData.postValue(response.body())
                } else {
                    Log.d("fetch_error", "HTTP error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                when (e) {
                    is IOException -> Log.d("fe", "Ошибка сети. Проверьте подключение к интернету.")
                    is HttpException -> Log.d("fe", "Ошибка сервера: ${e.code()}. ${e.message()}")
                    else -> Log.d("fe","Произошла ошибка: ${e.message}")
                }
            }
        }
    }


    override fun onCleared() {
        super.onCleared()
    }

}