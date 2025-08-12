package com.example.android_lab2.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_lab2.data.api.RetrofitClient
import com.example.android_lab2.data.model.RickAndMortyResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class CharacterViewModel : ViewModel() {
    private val _charactersData = MutableLiveData<RickAndMortyResponse>()
    val charactersData: LiveData<RickAndMortyResponse> get() = _charactersData

    private fun fetchPersons() {
        viewModelScope.launch (Dispatchers.IO){
            try {
                _charactersData.value = RetrofitClient.api.getCharacters().body()
            } catch (e: Exception) {
            }
        }
    }


    override fun onCleared() {
        super.onCleared()
    }

}