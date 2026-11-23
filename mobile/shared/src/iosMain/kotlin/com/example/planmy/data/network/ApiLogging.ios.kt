package com.example.planmy.data.network

import platform.Foundation.NSLog
import kotlin.experimental.ExperimentalNativeApi

actual fun platformDebugLog(message: String) {
    NSLog("PlanMyApi: %@", message)
}

@OptIn(ExperimentalNativeApi::class)
actual fun isDebugBuild(): Boolean = Platform.isDebugBinary
