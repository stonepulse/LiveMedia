package com.ross.livemedia.utils

import android.content.pm.PackageManager

fun PackageManager.getAppName(pkg: String, fallback: String = "Unknown App"): CharSequence {
    return try {
        getApplicationLabel(getApplicationInfo(pkg, 0))
    } catch (_: Exception) {
        fallback
    }
}
