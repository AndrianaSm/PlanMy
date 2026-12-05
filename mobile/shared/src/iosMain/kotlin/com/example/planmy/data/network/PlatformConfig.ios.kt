package com.example.planmy.data.network

/**
 * The Mac's address on the local Wi-Fi, so a real iPhone can reach the local Adonis server
 * (the simulator can too). It changes with the network: check it with `ipconfig getifaddr en0`.
 */
actual val apiBaseUrl: String = "http://192.168.205.84:3333"
