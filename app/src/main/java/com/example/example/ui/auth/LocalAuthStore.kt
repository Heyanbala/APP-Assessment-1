package com.example.example.ui.auth

import android.content.Context
import com.example.example.data.WelfareDatabaseHelper
import com.example.example.data.dao.SessionDao
import com.example.example.data.dao.UserDao

data class LocalAuthUser(
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val password: String,
    val role: String,
    val active: Boolean = true
)

data class LocalAuthSession(
    val userId: Int,
    val fullName: String,
    val email: String,
    val role: String
)

class LocalAuthStore(context: Context) {
    private val databaseHelper = WelfareDatabaseHelper(context)
    private val userDao = UserDao(databaseHelper)
    private val sessionDao = SessionDao(databaseHelper)
    private val publicRegistrationRoles = setOf("Resident", "Carer")
    private val disabledAccountMessage = "Your account is disabled. Please contact an administrator."

    fun registerUser(user: LocalAuthUser): AuthResult {
        val normalizedEmail = user.email.trim().lowercase()
        val normalizedRole = publicRegistrationRoles.firstOrNull {
            it.equals(user.role.trim(), ignoreCase = true)
        }

        if (normalizedRole == null) {
            return AuthResult.Error("Only Resident or Carer can self-register")
        }

        if (userDao.findUserByEmail(normalizedEmail) != null) {
            return AuthResult.Error("An account with this email already exists")
        }

        val isSaved = userDao.addUser(
            user.copy(
                fullName = user.fullName.trim(),
                email = normalizedEmail,
                role = normalizedRole
            )
        )

        return if (isSaved) {
            val savedUser = userDao.findUserByEmail(normalizedEmail)
            if (savedUser == null) {
                AuthResult.Error("Account could not be loaded")
            } else {
                sessionDao.saveSession(savedUser)
                AuthResult.Success(
                    role = savedUser.role,
                    userId = savedUser.id,
                    fullName = savedUser.fullName,
                    email = savedUser.email
                )
            }
        } else {
            AuthResult.Error("Account could not be created")
        }
    }

    fun loginUser(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findUserByEmail(normalizedEmail)

        return if (user == null || user.password != password) {
            AuthResult.Error("Email or password is incorrect")
        } else if (!user.active) {
            sessionDao.clearSession()
            AuthResult.Error(disabledAccountMessage)
        } else {
            sessionDao.saveSession(user)
            AuthResult.Success(
                role = user.role,
                userId = user.id,
                fullName = user.fullName,
                email = user.email
            )
        }
    }

    fun getSavedSession(): LocalAuthSession? {
        val session = sessionDao.getSavedSession() ?: return null
        val user = userDao.findUserByEmail(session.email)

        return if (user == null || !user.active) {
            sessionDao.clearSession()
            null
        } else {
            session
        }
    }

    fun signOut() {
        sessionDao.clearSession()
    }
}

sealed class AuthResult {
    data class Success(
        val role: String,
        val userId: Int,
        val fullName: String,
        val email: String
    ) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
