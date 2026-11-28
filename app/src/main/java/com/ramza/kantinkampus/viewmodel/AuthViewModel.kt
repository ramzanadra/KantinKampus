package com.ramza.kantinkampus.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ramza.kantinkampus.data.model.User
import com.ramza.kantinkampus.data.repository.AuthRepository
import com.ramza.kantinkampus.utils.Resource

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<User>>()
    val loginState: LiveData<Resource<User>> = _loginState

    private val _registerState = MutableLiveData<Resource<User>>()
    val registerState: LiveData<Resource<User>> = _registerState

    private val _resetPasswordState = MutableLiveData<Resource<String>>()
    val resetPasswordState: LiveData<Resource<String>> = _resetPasswordState

    private val _userState = MutableLiveData<User?>()
    val userState: LiveData<User?> = _userState

    init {
        _userState.value = repository.getCurrentUser()
    }

    fun login(email: String, pass: String) {
        _loginState.value = Resource.Loading()
        repository.login(email, pass) { result ->
            _loginState.postValue(result)
            if (result is Resource.Success) {
                _userState.postValue(result.data)
            }
        }
    }

    fun register(name: String, email: String, pass: String, role: String = User.ROLE_USER) {
        _registerState.value = Resource.Loading()
        repository.register(name, email, pass, role) { result ->
            _registerState.postValue(result)
            if (result is Resource.Success) {
                _userState.postValue(result.data)
            }
        }
    }

    fun sendPasswordReset(email: String) {
        _resetPasswordState.value = Resource.Loading()
        repository.sendPasswordReset(email) { result ->
            _resetPasswordState.postValue(result)
        }
    }

    fun getCurrentUser(): User? {
        val user = repository.getCurrentUser()
        _userState.value = user
        return user
    }

    fun updateProfile(name: String, callback: (Boolean) -> Unit) {
        repository.updateProfile(name) { res ->
            if (res is Resource.Success) {
                _userState.postValue(res.data)
                callback(true)
            } else {
                callback(false)
            }
        }
    }

    fun switchRoleForDemo(newRole: String): User? {
        val updated = repository.switchRoleForDemo(newRole)
        _userState.value = updated
        return updated
    }

    fun logout() {
        repository.logout()
        _userState.value = null
    }
}
