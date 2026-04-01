package com.adriwebicu.deliverygirls.features.users.data.repositories

import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.core.firebase.FirebaseAuthManager
import com.adriwebicu.deliverygirls.features.users.domain.models.UpdateUserRequest
import com.adriwebicu.deliverygirls.features.users.domain.models.User
import com.adriwebicu.deliverygirls.features.users.domain.models.UserRole
import com.adriwebicu.deliverygirls.features.users.domain.repositories.UserRepository
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val tokenManager: TokenManager,
    private val firebaseAuthManager: FirebaseAuthManager
) : UserRepository {

    private val database = FirebaseDatabase.getInstance().reference.child("users")

    override suspend fun getCurrentUser(): User {
        val userId = tokenManager.getUserId() ?: throw Exception("User not logged in")
        return getUserById(userId)
    }

    override suspend fun updateCurrentUser(updateData: UpdateUserRequest): User {
        val userId = tokenManager.getUserId() ?: throw Exception("User not logged in")
        val userRef = database.child(userId.toString())

        val updates = mutableMapOf<String, Any>()
        updateData.email?.let { updates["email"] = it }
        updateData.phone?.let { updates["phone"] = it }
        updateData.full_name?.let { updates["full_name"] = it }

        if (updates.isNotEmpty()) {
            userRef.updateChildren(updates).await()
        }

        return getUserById(userId)
    }

    override suspend fun deactivateCurrentUser(): String {
        val userId = tokenManager.getUserId() ?: throw Exception("User not logged in")
        val userRef = database.child(userId.toString())
        userRef.child("is_active").setValue(false).await()
        return "Usuario desactivado correctamente"
    }

    override suspend fun getAllDrivers(): List<User> {
        val snapshot = database.orderByChild("role").equalTo("DRIVER").get().await()
        val users = mutableListOf<User>()
        snapshot.children.forEach { child ->
            val userData = child.getValue(UserData::class.java)
            if (userData != null) {
                users.add(
                    User(
                        id = userData.id,
                        email = userData.email,
                        phone = userData.phone,
                        full_name = userData.full_name,
                        role = UserRole.fromString(userData.role),
                        is_active = userData.is_active,
                        profile_image = userData.profile_image,
                        created_at = userData.created_at
                    )
                )
            }
        }
        return users
    }

    override suspend fun getUserById(id: Int): User {
        val snapshot = database.child(id.toString()).get().await()
        val userData = snapshot.getValue(UserData::class.java) ?: throw Exception("User not found")
        return User(
            id = userData.id,
            email = userData.email,
            phone = userData.phone,
            full_name = userData.full_name,
            role = UserRole.fromString(userData.role),
            is_active = userData.is_active,
            profile_image = userData.profile_image,
            created_at = userData.created_at
        )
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