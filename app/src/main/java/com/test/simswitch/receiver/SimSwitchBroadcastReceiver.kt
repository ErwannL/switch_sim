package com.test.simswitch.receiver

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.test.simswitch.MainActivity
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SwitchLogic
import com.test.simswitch.util.AccessibilityCheck
import com.test.simswitch.util.Constants
import com.test.simswitch.widget.SimWidgetProvider

/**
 * Reçoit les clics des boutons du widget.
 *
 * SÉCURITÉ : ce receiver n'est PAS exporté (android:exported="false") et n'a
 * aucun intent-filter. Seul le widget de l'app (PendingIntent explicite) peut
 * le déclencher : aucune autre application ne peut lancer une bascule de SIM.
 *
 * ORDRE DES GARDE-FOUS (aucun écran ne s'ouvre tant que tout n'est pas bon) :
 *   0. Mode invalide                       -> ignoré
 *   1. Anti double-clic (2,5 s)            -> ignoré
 *   2. Permission SIM manquante            -> ouvre l'app (pour autoriser)
 *   3. Moins de 2 SIM                      -> message seulement, rien ne s'ouvre
 *   4. Déjà dans le mode demandé           -> message seulement
 *   5. Transition interdite (SIM 1 <-> 2)  -> message seulement
 *   6. Accessibilité désactivée            -> écran Accessibilité
 *   7. Tout est bon -> arme l'auto (action interne) + ouvre l'écran SIM
 */
class SimSwitchBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (intent.action != Constants.SWITCH_SIM_ACTION) return

        val mode = SwitchLogic.parseMode(intent.getStringExtra(Constants.SIM_MODE_EXTRA)) ?: run {
            Log.w(TAG, "mode absent ou invalide : ignoré")
            return
        }

        // ---- 1. Anti double-clic / anti-rafale ----
        val now = SystemClock.elapsedRealtime()
        synchronized(LOCK) {
            if (now - lastClickAt < DEBOUNCE_MS) {
                Log.d(TAG, "clic ignoré (anti double-clic)")
                return
            }
            lastClickAt = now
        }

        // ---- 2. Permission SIM ----
        val hasPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            toast(context, "Ouvre l'app et autorise l'accès aux SIM")
            openApp(context)
            return
        }

        val simManager = SimManager(context)

        // ---- 3. Il faut 2 SIM pour basculer ----
        val detected = simManager.detectedSimCount()
        if (detected < 2) {
            toast(context, "Une seule SIM détectée : rien à basculer")
            SimWidgetProvider.refreshAll(context)
            return
        }

        // ---- 4. Déjà dans le mode demandé ----
        val current = simManager.getCurrentActiveMode()
        if (mode == current) {
            toast(context, "Déjà en mode ${SwitchLogic.label(mode)}")
            SimWidgetProvider.refreshAll(context)
            return
        }

        // ---- 5. Transition autorisée ? (il faut passer par « Bureau ») ----
        if (mode !in SwitchLogic.availableModes(detected, current)) {
            toast(context, "Passe d'abord par « Bureau » (les 2 SIM)")
            SimWidgetProvider.refreshAll(context)
            return
        }

        // ---- 6. Accessibilité ----
        if (!AccessibilityCheck.isServiceEnabled(context)) {
            toast(context, "Active « SIM Switcher » dans Accessibilité")
            openSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
            return
        }

        // ---- 7. Armer l'auto (diffusion interne à l'app uniquement) puis ouvrir l'écran SIM ----
        Log.d(TAG, "armement de l'auto : $mode")
        context.sendBroadcast(Intent(Constants.ARM_AUTO_ACTION).apply {
            setPackage(context.packageName)
            putExtra(Constants.SIM_MODE_EXTRA, mode.name)
        })
        openSimSettings(context)
    }

    private fun openSimSettings(context: Context) {
        // Du plus précis au plus général ; une seule activité ouverte.
        val candidates = listOf(
            "android.settings.MANAGE_ALL_SIM_PROFILES_SETTINGS", // Android 13+ : gestionnaire SIM
            "android.settings.NETWORK_OPERATOR_SETTINGS",
            Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in candidates) {
            if (openSettings(context, action)) return
        }
    }

    private fun openSettings(context: Context, action: String): Boolean = try {
        context.startActivity(Intent(action).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        })
        true
    } catch (_: Exception) {
        false
    }

    private fun openApp(context: Context) {
        try {
            context.startActivity(Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
        } catch (_: Exception) {
        }
    }

    private fun toast(context: Context, msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "SimSwitchReceiver"
        private const val DEBOUNCE_MS = 2500L
        private val LOCK = Any()
        private var lastClickAt: Long = 0L
    }
}
