package com.example.planmy.data.network

import android.content.pm.ApplicationInfo
import android.util.Log
import com.example.planmy.AppContext

actual fun platformDebugLog(message: String) {
    Log.d("PlanMyApi", message)
}

actual fun isDebugBuild(): Boolean =
    runCatching { AppContext.instance.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 }.getOrDefault(false)
