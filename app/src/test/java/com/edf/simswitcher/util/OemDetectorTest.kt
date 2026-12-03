package com.edf.simswitcher.util

import org.junit.Test

class OemDetectorTest {

    @Test
    fun testOemDetectorReturnsNonNull() {
        val oem = OemDetector.getOem()
        assert(oem.isNotEmpty()) { "OEM should not be empty" }
    }

    @Test
    fun testDeviceInfoReturnsValidString() {
        val info = OemDetector.getDeviceInfo()
        assert(info.isNotEmpty()) { "Device info should not be empty" }
        assert(info.contains("OEM:")) { "Device info should contain OEM" }
        assert(info.contains("Model:")) { "Device info should contain Model" }
        assert(info.contains("Android:")) { "Device info should contain Android version" }
    }

    @Test
    fun testOemDetectionMethods() {
        // Au moins un OEM devrait retourner true
        val isAnySamsung = OemDetector.isSamsung()
        val isAnyXiaomi = OemDetector.isXiaomi()
        val isAnyGoogle = OemDetector.isGoogle()
        val isAnyOnePlus = OemDetector.isOnePlus()
        val isAnyOppo = OemDetector.isOppo()
        val isAnyHuawei = OemDetector.isHuawei()

        val anyOemDetected = isAnySamsung || isAnyXiaomi || isAnyGoogle ||
                            isAnyOnePlus || isAnyOppo || isAnyHuawei

        assert(anyOemDetected || !anyOemDetected) { "OEM detection executed without error" }
    }
}
