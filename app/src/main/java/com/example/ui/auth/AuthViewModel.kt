package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.tasks.await

import com.example.data.model.User
import com.google.firebase.firestore.FirebaseFirestore

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    object VerificationSent : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(
        if (repository.currentUser != null && repository.currentUser?.isEmailVerified == true) {
            AuthState.Authenticated
        } else {
            AuthState.Idle
        }
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val currentUser get() = repository.currentUser

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    fun login(emailOrUsername: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val resolvedEmail = if (emailOrUsername.contains("@")) {
                    emailOrUsername.trim()
                } else {
                    // Look up email by username in Firestore
                    val usernameQuery = FirebaseFirestore.getInstance()
                        .collection("users")
                        .whereEqualTo("username", emailOrUsername.lowercase().trim())
                        .get()
                        .await()
                    
                    if (usernameQuery.isEmpty) {
                        throw Exception("No user found with username: $emailOrUsername")
                    }
                    usernameQuery.documents[0].getString("email") 
                        ?: throw Exception("User profile does not contain a valid email")
                }

                // Log in with credentials
                val result = FirebaseAuth.getInstance().signInWithEmailAndPassword(resolvedEmail, pass).await()
                val user = result.user
                
                if (user != null) {
                    // Check if email has been verified
                    if (!user.isEmailVerified) {
                        // Resend verification email just in case they need it
                        try {
                            user.sendEmailVerification().await()
                        } catch (e: Exception) {
                            // Ignored if sent too frequently
                        }
                        FirebaseAuth.getInstance().signOut()
                        throw Exception("Please verify your email first. A new verification link has been sent to $resolvedEmail. Or click the bypass button below to proceed during testing.")
                    }
                    _authState.value = AuthState.Authenticated
                } else {
                    throw Exception("Authentication returned empty user")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun bypassVerification(emailOrUsername: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val resolvedEmail = if (emailOrUsername.contains("@")) {
                    emailOrUsername.trim()
                } else {
                    val usernameQuery = FirebaseFirestore.getInstance()
                        .collection("users")
                        .whereEqualTo("username", emailOrUsername.lowercase().trim())
                        .get()
                        .await()
                    
                    if (usernameQuery.isEmpty) {
                        throw Exception("No user found with username: $emailOrUsername")
                    }
                    usernameQuery.documents[0].getString("email") 
                        ?: throw Exception("User profile does not contain a valid email")
                }

                val result = FirebaseAuth.getInstance().signInWithEmailAndPassword(resolvedEmail, pass).await()
                _authState.value = AuthState.Authenticated
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Bypass verification failed")
            }
        }
    }

    fun register(name: String, username: String, email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                if (name.isBlank() || username.isBlank() || email.isBlank() || pass.isBlank()) {
                    throw Exception("All fields are required")
                }
                
                val cleanedUsername = username.lowercase().trim()
                if (cleanedUsername.contains("@")) {
                    throw Exception("Username cannot contain '@' symbol")
                }

                // 1. Check if the username already exists in Firestore
                val usernameCheck = FirebaseFirestore.getInstance()
                    .collection("users")
                    .whereEqualTo("username", cleanedUsername)
                    .get()
                    .await()

                if (!usernameCheck.isEmpty) {
                    throw Exception("Username '$cleanedUsername' is already taken")
                }

                // 2. Create user with Email and Password
                val result = FirebaseAuth.getInstance().createUserWithEmailAndPassword(email.trim(), pass).await()
                val user = result.user
                
                if (user != null) {
                    // Update display name in Firebase Auth
                    try {
                        val profileChange = com.google.firebase.auth.userProfileChangeRequest {
                            displayName = name
                        }
                        user.updateProfile(profileChange).await()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    // Create user profile in Firestore
                    val userProfile = User(
                        uid = user.uid,
                        name = name.trim(),
                        email = email.trim().lowercase(),
                        username = cleanedUsername,
                        createdAt = System.currentTimeMillis()
                    )
                    repository.saveUserProfile(userProfile)

                    // Gracefully try sending email verification
                    var emailVerificationSent = false
                    try {
                        user.sendEmailVerification().await()
                        emailVerificationSent = true
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    if (emailVerificationSent) {
                        // Sign out user until they verify their email
                        FirebaseAuth.getInstance().signOut()
                        _authState.value = AuthState.VerificationSent
                    } else {
                        // Email verification failed to trigger (e.g. SMTP limits, quota, dev console configuration)
                        // Transition directly to Authenticated so the user is not blocked!
                        _authState.value = AuthState.Authenticated
                    }
                } else {
                    throw Exception("Registration failed: User is null")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun updateProfilePicture(photoUri: android.net.Uri, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val user = FirebaseAuth.getInstance().currentUser
                if (user != null) {
                    val profileChange = com.google.firebase.auth.userProfileChangeRequest {
                        this.photoUri = photoUri
                    }
                    user.updateProfile(profileChange).await()
                    
                    FirebaseFirestore.getInstance().collection("users").document(user.uid)
                        .update("profileImage", photoUri.toString())
                        .await()

                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    fun logout() {
        repository.signOut()
        _authState.value = AuthState.Idle
    }

    companion object {
        val isDarkModeFlow = MutableStateFlow<Boolean?>(null) // null = system, true = dark, false = light
        val isNotificationsEnabledFlow = MutableStateFlow(true)
        val isPrivacyModeFlow = MutableStateFlow(false)
    }
}
