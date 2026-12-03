package com.test.simswitch.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.test.simswitch.service.SimAccessibilityService

/**
 * Indique si NOTRE service d'accessibilité est activé.
 * Comparaison exacte du composant (paquet + classe) : un autre service dont le
 * nom ressemblerait au nôtre n'est pas confondu avec lui.
 */
object AccessibilityCheck {

    fun isServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(context, SimAccessibilityService::class.java)

        // 1) API officielle
        try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            val services = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            if (services.any { matches(it.id, expected) }) return true
        } catch (_: Exception) {
        }

        // 2) Repli : liste brute stockée par le système (formats variables selon le fabricant)
        val raw = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        } catch (_: Exception) {
            null
        } ?: return false
        return raw.split(':').any { matches(it, expected) }
    }

    private fun matches(id: String?, expected: ComponentName): Boolean {
        val cn = id?.trim()?.let { ComponentName.unflattenFromString(it) } ?: return false
        return cn.packageName == expected.packageName && cn.className == expected.className
    }
}
