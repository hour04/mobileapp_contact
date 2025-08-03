package com.example.myfinalproject.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myfinalproject.data.model.Contact

class SharedViewModel : ViewModel() {
    val newContactAdded = MutableLiveData<Contact?>()
}