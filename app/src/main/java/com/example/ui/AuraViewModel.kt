package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ScannedContact
import com.example.data.UserProfile
import com.example.data.UserProfileRepository
import com.example.utils.VCardUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuraViewModel(
    private val repository: UserProfileRepository,
    private val database: AppDatabase
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = repository.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val history: StateFlow<List<ScannedContact>> = database.scannedContactDao().getAllContacts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun handleScannedQr(vcard: String) {
        viewModelScope.launch {
            val contact = VCardUtils.parseVCard(vcard)
            if (contact != null) {
                database.scannedContactDao().insertContact(contact)
            }
        }
    }
}
