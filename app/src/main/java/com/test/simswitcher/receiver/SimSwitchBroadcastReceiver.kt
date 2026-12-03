package com.test.simswitch.receiver

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.test.simswitch.MainActivity
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SimMode
import com.test.simswitch.util.Constants

/**
 * Reçoit les clics des boutons du widget (PendingIntent EXPLICITE, pas
 * d'intent-filter dans le manifest -> impossible de se re-déclencher soi-même).
 *
 * ORDRE DES GARDE-FOUS (aucun écran ne s'ouvre tant que tout n'est pas bon) :
 *   0. Anti double-clic (2,5 s)          -> ignore
 *   1. Permission SIM manquante          -> ouvre l'APP (pour autoriser)
 *   2. 0 ou 1 SIM                        -> TOAST seulement, RIEN ne s'ouvre
 *   3. Déjà dans le mode demandé         -> toast, rien ne s'ouvre
 *   4. Accessibilité désactivée          -> écran Accessibilité
 *   5. OK -> arme l'auto (action interne ARM_AUTO) + ouvre l'écran SIM
 */
class SimSwitchBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (intent.action != Constants.SWITCH_SIM_ACTION) return

        // Mode : extra sérialisé (widget) ou nom en texte (tests adb)
        val mode = (intent.getSerializableExtra(Constants.SIM_MODE_EXTRA) as? SimMode)
            ?: intent.getStringExtra("mode_name")?.let {
                try { SimMode.valueOf(it) } catch (_: Exception) { null }
            }
            ?: return

        // ---- Garde-fou 0 : anti double-clic / anti-rafale ----
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickAt < 2500) {
            Log.d(TAG, "debounce: clic ignoré")
            return
        }
        lastClickAt = now

        // ---- Garde-fou 1 : permission SIM ----
        val hasPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            Log.d(TAG, "permission READ_PHONE_STATE absente -> ouvre l'app")
            toast(context, "Ouvre l'app et autorise l'accès SIM")
            openApp(context)
            return
        }

        val simManager = SimManager(context)

        // ---- Garde-fou 2 : au moins 1 SIM détectée (v3.0 : 0/1/2 autorisés) ----
        val detected = simManager.detectedSimCount()
        if (detected < 1) {
            Log.d(TAG, "detected=$detected -> aucune SIM, AUCUN écran ouvert")
            toast(context, "Aucune SIM détectée")
            return
        }
        // Un mode qui exige la SIM 2 (SIM 2 seule / les 2) mais 1 seule SIM détectée
        if (detected < 2 && (mode == SimMode.PROFESSIONAL_ONLY || mode == SimMode.DUAL_MODE)) {
            Log.d(TAG, "mode $mode impossible avec $detected SIM")
            toast(context, "Il faut 2 SIM pour ce choix")
            return
        }

        // ---- Garde-fou 3 : accessibilité ----
        if (!isAccessibilityEnabled(context)) {
            Log.d(TAG, "accessibilité désactivée -> écran accessibilité")
            toast(context, "Active « SIM Switcher » dans Accessibilité")
            openSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
            return
        }

        // ---- 5. Tout est bon : armer l'auto puis ouvrir l'écran SIM ----
        Log.d(TAG, "OK -> ARM_AUTO($mode) + ouverture réglages SIM")
        val armIntent = Intent(Constants.ARM_AUTO_ACTION).apply {
            setPackage(context.packageName)   // interne uniquement
            putExtra(Constants.SIM_MODE_EXTRA, mode)
        }
        context.sendBroadcast(armIntent)
        toast(context, "AUTO : ${label(mode)}")
        openSimSettings(context)
    }

    private fun isAccessibilityEnabled(context: Context): Boolean {
        // 1) API officielle (fiable, indépendante du format de la chaîne Samsung)
        try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            val services = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            for (s in services) {
                val id = s.id ?: continue
                if (id.contains(context.packageName) && id.contains("SimAccessibilityService")) return true
            }
        } catch (_: Exception) {}
        // 2) Repli tolérant sur Settings.Secure (peu importe le format exact)
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(context.packageName) && enabled.contains("SimAccessibilityService")
    }

    private fun openSimSettings(context: Context) {
        // Du plus précis au plus général. UNE seule activité ouverte
        // (CLEAR_TOP + SINGLE_TOP : pas d'empilement si déjà ouverte).
        val candidates = mutableListOf<String>()
        candidates.add("android.settings.MANAGE_ALL_SIM_PROFILES_SETTINGS") // API 33+ : gestionnaire SIM
        candidates.add("android.settings.NETWORK_OPERATOR_SETTINGS")
        candidates.add(Settings.ACTION_WIRELESS_SETTINGS)
        candidates.add(Settings.ACTION_SETTINGS)
        for (action in candidates) {
            if (openSettings(context, action)) return
        }
    }

    private fun openSettings(context: Context, action: String): Boolean {
        return try {
            val i = Intent(action).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            context.startActivity(i)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun openApp(context: Context) {
        try {
            val i = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            context.startActivity(i)
        } catch (_: Exception) {
        }
    }

    private fun label(mode: SimMode): String = when (mode) {
        SimMode.PERSONAL_ONLY -> "SIM 1"
        SimMode.DUAL_MODE -> "Les 2 SIM"
        SimMode.PROFESSIONAL_ONLY -> "SIM 2"
        SimMode.UNKNOWN -> "Inconnu"
    }

    private fun toast(context: Context, msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "SimSwitchReceiver"

        // Anti double-clic partagé entre toutes les instances du receiver
        @Volatile
        private var lastClickAt: Long = 0L
    }
}
