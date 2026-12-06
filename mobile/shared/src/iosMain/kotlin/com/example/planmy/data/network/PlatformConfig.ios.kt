package com.example.planmy.data.network

import platform.Foundation.NSProcessInfo

/**
 * For a real iPhone: the Mac's address on the local Wi-Fi. Put your own IP here locally
 * (`ipconfig getifaddr en0`) and don't commit it.
 */
private const val MAC_WIFI_URL = "http://YOUR_MAC_IP:3333"

/** The simulator shares the Mac's network, so it always reaches the local server on localhost. */
private const val SIMULATOR_URL = "http://127.0.0.1:3333"

private val isSimulator: Boolean = NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null

actual val apiBaseUrl: String = if (isSimulator) SIMULATOR_URL else MAC_WIFI_URL
