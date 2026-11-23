package com.example.planmy.data.network

/**
 * Local Adonis server. 127.0.0.1 needs `adb reverse tcp:3333 tcp:3333` (emulator or USB device);
 * without it, use http://10.0.2.2:3333 on the emulator.
 */
actual val apiBaseUrl: String = "http://127.0.0.1:3333"
