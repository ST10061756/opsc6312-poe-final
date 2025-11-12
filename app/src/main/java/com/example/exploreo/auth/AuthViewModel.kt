package com.example.exploreo.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploreo.data.FirestoreRepository
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isGoogleLoading: Boolean = false,
    val isFacebookLoading: Boolean = false,
)

data class RegisterFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed class AuthEffect {
    object LoginSuccess : AuthEffect()
    object RegisterSuccess : AuthEffect()
    data class Error(val message: String) : AuthEffect()
}

class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val repository: FirestoreRepository = FirestoreRepository(),
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginFormState())
    val loginState = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterFormState())
    val registerState = _registerState.asStateFlow()

    private val _effects = MutableSharedFlow<AuthEffect>(extraBufferCapacity = 1)
    val effects = _effects.asSharedFlow()

    fun onLoginEmailChanged(value: String) {
        _loginState.update { it.copy(email = value, error = null) }
    }

    fun onLoginPasswordChanged(value: String) {
        _loginState.update { it.copy(password = value, error = null) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRegisterNameChanged(value: String) {
        _registerState.update { it.copy(name = value, error = null) }
    }

    fun onRegisterEmailChanged(value: String) {
        _registerState.update { it.copy(email = value, error = null) }
    }

    fun onRegisterPasswordChanged(value: String) {
        _registerState.update { it.copy(password = value, error = null) }
    }

    fun onRegisterConfirmPasswordChanged(value: String) {
        _registerState.update { it.copy(confirmPassword = value, error = null) }
    }

    fun toggleRegisterPasswordVisibility() {
        _registerState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleRegisterConfirmVisibility() {
        _registerState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun login() {
        val email = loginState.value.email.trim()
        val password = loginState.value.password
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _loginState.update { it.copy(error = "invalid_email") }
            return
        }
        if (password.length < 6) {
            _loginState.update { it.copy(error = "weak_password") }
            return
        }
        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, error = null) }
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                syncPasswordMetadata(password)
                repository.saveAuthProvider("password")
                _effects.emit(AuthEffect.LoginSuccess)
            } catch (t: Throwable) {
                val message = t.localizedMessage ?: "unknown_error"
                _loginState.update { it.copy(error = message) }
                _effects.emit(AuthEffect.Error(message))
            } finally {
                _loginState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun register() {
        val name = registerState.value.name.trim()
        val email = registerState.value.email.trim()
        val password = registerState.value.password
        val confirm = registerState.value.confirmPassword
        when {
            name.isBlank() -> {
                _registerState.update { it.copy(error = "name_required") }
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _registerState.update { it.copy(error = "invalid_email") }
                return
            }
            password.length < 6 -> {
                _registerState.update { it.copy(error = "weak_password") }
                return
            }
            password != confirm -> {
                _registerState.update { it.copy(error = "password_mismatch") }
                return
            }
        }
        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null && name.isNotBlank()) {
                    val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                    user.updateProfile(profile).await()
                }
                // Emit success immediately, save metadata in background
                _effects.emit(AuthEffect.RegisterSuccess)
                // Save metadata asynchronously without blocking
                viewModelScope.launch {
                    try {
                        val payload = PasswordSecurity.hashPassword(password)
                        repository.savePasswordMetadata(payload, provider = "password")
                        repository.saveAuthProvider("password")
                    } catch (e: Exception) {
                        // Log but don't block registration
                        android.util.Log.e("AuthViewModel", "Failed to save password metadata", e)
                    }
                }
            } catch (t: Throwable) {
                val message = t.localizedMessage ?: "unknown_error"
                _registerState.update { it.copy(error = message) }
                _effects.emit(AuthEffect.Error(message))
            } finally {
                _registerState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun signInWithGoogle(idToken: String?) {
        if (idToken.isNullOrBlank()) {
            _loginState.update { it.copy(error = "google_sign_in_failed") }
            return
        }
        viewModelScope.launch {
            _loginState.update { it.copy(isGoogleLoading = true, error = null) }
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                repository.saveAuthProvider("google")
                _effects.emit(AuthEffect.LoginSuccess)
            } catch (t: Throwable) {
                val message = t.localizedMessage ?: "google_sign_in_failed"
                _loginState.update { it.copy(error = message) }
                _effects.emit(AuthEffect.Error(message))
            } finally {
                _loginState.update { it.copy(isGoogleLoading = false) }
            }
        }
    }

    fun signInWithFacebook(token: String?) {
        if (token.isNullOrBlank()) {
            _loginState.update { it.copy(error = "facebook_sign_in_failed") }
            return
        }
        viewModelScope.launch {
            _loginState.update { it.copy(isFacebookLoading = true, error = null) }
            try {
                val credential = FacebookAuthProvider.getCredential(token)
                auth.signInWithCredential(credential).await()
                repository.saveAuthProvider("facebook")
                _effects.emit(AuthEffect.LoginSuccess)
            } catch (t: Throwable) {
                val message = t.localizedMessage ?: "facebook_sign_in_failed"
                _loginState.update { it.copy(error = message) }
                _effects.emit(AuthEffect.Error(message))
            } finally {
                _loginState.update { it.copy(isFacebookLoading = false) }
            }
        }
    }

    private suspend fun syncPasswordMetadata(password: String) {
        val stored = repository.fetchPasswordMetadata()
        if (stored == null || !PasswordSecurity.verifyPassword(password, stored)) {
            val payload = PasswordSecurity.hashPassword(password)
            repository.savePasswordMetadata(payload, provider = "password")
        }
    }
}


