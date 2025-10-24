package com.example.miappsegura.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.miappsegura.data.model.User

class SessionManager(context: Context) {

    private var prefs: SharedPreferences = context.getSharedPreferences("miappsegura_prefs", Context.MODE_PRIVATE)

    companion object {
        const val USER_TOKEN = "user_token"
        const val USER_ID = "user_id"
        const val USER_EMAIL = "user_email"
        const val USER_NAME = "user_name"
    }

    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, token)
        editor.apply()
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    fun saveUserInfo(user: User) {
        val editor = prefs.edit()
        editor.putString(USER_ID, user.id)
        editor.putString(USER_EMAIL, user.email)
        editor.putString(USER_NAME, user.name)
        editor.apply()
    }

    fun getUserInfo(): User? {
        val id = prefs.getString(USER_ID, null)
        val email = prefs.getString(USER_EMAIL, null)
        val name = prefs.getString(USER_NAME, null)

        return if (id != null && email != null && name != null) {
            User(id, email, name)
        } else {
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return fetchAuthToken() != null
    }

    fun logout() {
        val editor = prefs.edit()
        editor.remove(USER_TOKEN)
        editor.remove(USER_ID)
        editor.remove(USER_EMAIL)
        editor.remove(USER_NAME)
        editor.apply()
    }
}