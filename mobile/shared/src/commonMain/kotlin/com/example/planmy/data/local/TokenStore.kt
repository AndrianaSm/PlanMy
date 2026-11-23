package com.example.planmy.data.local

/** Where the API access token (`oat_...`) is kept between launches. */
interface TokenStorage {
    fun read(): String?
    fun write(token: String)
    fun clear()
}

/** Platform storage: SharedPreferences on Android, NSUserDefaults on iOS. */
expect class TokenStore() : TokenStorage {
    override fun read(): String?
    override fun write(token: String)
    override fun clear()
}
