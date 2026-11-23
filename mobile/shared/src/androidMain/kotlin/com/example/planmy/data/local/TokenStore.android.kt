package com.example.planmy.data.local

import android.content.Context
import com.example.planmy.AppContext

actual class TokenStore actual constructor() : TokenStorage {
    private val preferences = AppContext.instance.getSharedPreferences("planmy_auth", Context.MODE_PRIVATE)
    actual override fun read(): String? = preferences.getString("token", null)
    actual override fun write(token: String) { preferences.edit().putString("token", token).apply() }
    actual override fun clear() { preferences.edit().remove("token").apply() }
}
