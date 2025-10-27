package id.russimobiledroidx.androidtest.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.russimobiledroidx.androidtest.database.UserDatabase
import id.russimobiledroidx.androidtest.model.User
import id.russimobiledroidx.androidtest.repository.UserRepository
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.getUsers().collect { result ->
                _isLoading.value = false
                result.onSuccess { users ->
                    _users.value = users
                }.onFailure { exception ->
                    _error.value = exception.message ?: "Unknown error"
                }
            }
        }
    }
}