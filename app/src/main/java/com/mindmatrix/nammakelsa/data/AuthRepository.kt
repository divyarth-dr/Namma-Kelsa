package com.mindmatrix.nammakelsa.data

import com.mindmatrix.nammakelsa.utils.AppResult
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await

interface AuthRepository {
    val currentUser: StateFlow<FirebaseUser?>
    fun currentUid(): String?
    suspend fun signUp(email: String, password: String): AppResult<FirebaseUser>
    suspend fun signIn(email: String, password: String): AppResult<FirebaseUser>
    fun signOut()
}

class AuthRepositoryImpl : AuthRepository {
    private val auth = Firebase.auth
    private val externalScope = CoroutineScope(Dispatchers.IO)

    override val currentUser: StateFlow<FirebaseUser?> = callbackFlow {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }.stateIn(
        scope = externalScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = auth.currentUser
    )

    override fun currentUid(): String? = auth.currentUser?.uid

    override suspend fun signUp(email: String, password: String): AppResult<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("User creation failed, user is null")
            AppResult.Success(user)
        } catch (e: FirebaseAuthException) {
            AppResult.Error(getFriendlyErrorMessage(e.errorCode), e)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "An unknown error occurred", e)
        }
    }

    override suspend fun signIn(email: String, password: String): AppResult<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Sign in failed, user is null")
            AppResult.Success(user)
        } catch (e: FirebaseAuthException) {
            AppResult.Error(getFriendlyErrorMessage(e.errorCode), e)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "An unknown error occurred", e)
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    private fun getFriendlyErrorMessage(errorCode: String): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "The email address is badly formatted."
            "ERROR_USER_NOT_FOUND" -> "No account found with this email."
            "ERROR_WRONG_PASSWORD" -> "Incorrect password."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "An account already exists with this email."
            "ERROR_WEAK_PASSWORD" -> "The password provided is too weak."
            else -> "Authentication failed. Please try again."
        }
    }
}
