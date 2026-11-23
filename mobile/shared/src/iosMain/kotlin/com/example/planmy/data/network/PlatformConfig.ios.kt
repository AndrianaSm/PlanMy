package com.example.planmy.data.network

/** The iOS simulator shares the Mac's network, so the local Adonis server is on localhost. */
actual val apiBaseUrl: String = "http://127.0.0.1:3333"
