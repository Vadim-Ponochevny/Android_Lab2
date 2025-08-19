package com.example.android_lab2.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_lab2.data.api.RetrofitClient
import com.example.android_lab2.data.api.RetrofitService
import com.example.android_lab2.data.model.Person
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import okio.IOException

class MainViewModel (
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val api: RetrofitService = RetrofitClient.api
) : ViewModel() {
    private val _charactersData = MutableLiveData<List<Person>>()
    val charactersData: LiveData<List<Person>> get() = _charactersData

    private val _errorDate = MutableLiveData<String>()
    val errorDate: LiveData<String> get() = _errorDate

    fun fetchPersons(ids: String) {
        viewModelScope.launch (dispatcher){
            try {
                val response = api.getCharacters(ids)

                if (response.isSuccessful) {
                    _charactersData.postValue(response.body())
                } else {
                    _errorDate.postValue("HTTP error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                when (e) {
                    is IOException -> _errorDate.postValue("Network error. Check your internet connection.")
                    else -> _errorDate.postValue("Error: ${e.message}")
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
    }

}