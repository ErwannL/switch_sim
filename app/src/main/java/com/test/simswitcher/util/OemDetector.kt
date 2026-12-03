package com.test.simswitch.util

import android.os.Build

object OemDetector {

    fun getOem(): String {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()
        val brand = Build.BRAND.lowercase()

        return when {
            manufacturer.contains("samsung") -> Constants.OEM_SAMSUNG
            manufacturer.contains("xiaomi") || brand.contains("xiaomi") -> Constants.OEM_XIAOMI
            manufacturer.contains("google") || brand.contains("google") -> Constants.OEM_GOOGLE
            manufacturer.contains("oneplus") || brand.contains("oneplus") -> Constants.OEM_ONEPLUS
            manufacturer.contains("oppo") || brand.contains("oppo") -> Constants.OEM_OPPO
            manufacturer.contains("huawei") || brand.contains("huawei") -> Constants.OEM_HUAWEI
            else -> "unknown"
        }
    }

    fun isSamsung(): Boolean = getOem() == Constants.OEM_SAMSUNG

    fun isXiaomi(): Boolean = getOem() == Constants.OEM_XIAOMI

    fun isGoogle(): Boolean = getOem() == Constants.OEM_GOOGLE

    fun isOnePlus(): Boolean = getOem() == Constants.OEM_ONEPLUS

    fun isOppo(): Boolean = getOem() == Constants.OEM_OPPO

    fun isHuawei(): Boolean = getOem() == Constants.OEM_HUAWEI

    fun getDeviceInfo(): String {
        return "OEM: ${Build.MANUFACTURER}, Model: ${Build.MODEL}, Android: ${Build.VERSION.SDK_INT}"
    }
}
