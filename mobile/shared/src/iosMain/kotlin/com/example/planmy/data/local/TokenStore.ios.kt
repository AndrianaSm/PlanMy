package com.example.planmy.data.local

import platform.Foundation.NSUserDefaults

actual class TokenStore actual constructor() : TokenStorage {
    private val defaults = NSUserDefaults.standardUserDefaults
    actual override fun read(): String? = defaults.stringForKey("planmy_auth_token")
    actual override fun write(token: String) { defaults.setObject(token, forKey = "planmy_auth_token") }
    actual override fun clear() { defaults.removeObjectForKey("planmy_auth_token") }
}
