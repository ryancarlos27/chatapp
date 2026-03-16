package com.chatapp.presentation.contacts

import android.content.ContentResolver
import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatapp.data.model.User
import com.chatapp.data.repository.AuthRepository
import com.chatapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val userRepo: UserRepository,
    private val authRepo: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val currentUid: String get() = authRepo.currentUser?.uid ?: ""

    private val _contacts    = MutableStateFlow<List<User>>(emptyList())
    private val _searchQuery = MutableStateFlow("")

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filtered: StateFlow<List<User>> = combine(_contacts, _searchQuery) { list, q ->
        if (q.isBlank()) list
        else list.filter {
            it.name.contains(q, ignoreCase = true) || it.email.contains(q, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _importedEmails = MutableStateFlow<List<String>>(emptyList())
    val importedEmails: StateFlow<List<String>> = _importedEmails.asStateFlow()

    init { load() }

    private fun load() = viewModelScope.launch {
        // TODO: In a real app, store contacts in Firestore under users/{uid}/contacts
        // For now, load all users (suitable for small-scale academic demo)
        val all = userRepo.searchUsers("")
        _contacts.value = all.filter { it.uid != currentUid }
    }

    fun setQuery(q: String) {
        _searchQuery.value = q
        if (q.isNotBlank()) {
            viewModelScope.launch {
                _contacts.value = userRepo.searchUsers(q).filter { it.uid != currentUid }
            }
        }
    }

    /** Read device contacts and return email list (requires READ_CONTACTS permission). */
    fun importDeviceContacts(resolver: ContentResolver) = viewModelScope.launch {
        val emails = mutableListOf<String>()
        val cursor = resolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Email.ADDRESS),
            null, null, null
        )
        cursor?.use {
            while (it.moveToNext()) {
                val email = it.getString(0) ?: continue
                emails.add(email)
            }
        }
        _importedEmails.value = emails
    }
}
