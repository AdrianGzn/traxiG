package com.adriwebicu.deliverygirls.core.firebase

import com.adriwebicu.deliverygirls.core.firebase.model.LoginResponse
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthManager @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference.child("users")

    suspend fun login(email: String, password: String): LoginResponse {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUserId = authResult.user?.uid ?: throw Exception("User ID not found")

        val snapshot = database.child(firebaseUserId).get().await()
        val userData = snapshot.getValue(UserData::class.java) ?: throw Exception("User data not found")

        val firebaseToken = authResult.user?.getIdToken(false)?.await()?.token ?: ""

        return LoginResponse(
            access_token = firebaseToken,
            token_type = "Bearer",
            role = userData.role
        )
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun getCurrentUserId(): Int {
        val firebaseUserId = auth.currentUser?.uid ?: throw Exception("User not logged in")
        val snapshot = database.child(firebaseUserId).get().await()
        val userData = snapshot.getValue(UserData::class.java) ?: throw Exception("User data not found")
        return userData.id
    }

    suspend fun logout() {
        auth.signOut()
    }

    data class UserData(
        val id: Int = 0,
        val email: String = "",
        val phone: String = "",
        val full_name: String = "",
        val role: String = "",
        val is_active: Boolean = true,
        val profile_image: String? = null,
        val created_at: String = "",
        val updated_at: String? = null,
        val fcm_token: String? = null
    )
}