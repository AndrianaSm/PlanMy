package com.example.planmy.data.network

import kotlin.experimental.ExperimentalNativeApi

/**
 * Printed to stdout, which Xcode's console shows. NSLog is avoided: passing a Kotlin String
 * through its C varargs ("%@") crashes the app with EXC_BREAKPOINT on the first API call.
 */
actual fun platformDebugLog(message: String) {
    println("PlanMyApi: $message")
}

@OptIn(ExperimentalNativeApi::class)
actual fun isDebugBuild(): Boolean = Platform.isDebugBinary
