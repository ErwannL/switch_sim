package com.test.simswitch.manager

import android.content.Context
import android.os.Build
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.test.simswitch.util.Constants
import com.test.simswitch.util.SimPrefs

enum class SimMode {
    PERSONAL_ONLY,     // SIM 1 seule
    DUAL_MODE,         // les 2
    PROFESSIONAL_ONLY, // SIM 2 seule
    UNKNOWN
}

class SimManager(private val context: Context) {

    private val subscriptionManager = SubscriptionManager.from(context)
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    /**
     * Détecte le nombre de SIM disponibles
     */
    fun getAvailableSimCount(): Int {
        return try {
            val activeSubscriptions = subscriptionManager.activeSubscriptionInfoList?.size ?: 0
            activeSubscriptions
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Retourne true si une seule SIM est présente
     */
    fun isSingleSimPhone(): Boolean {
        return getAvailableSimCount() <= 1
    }

    /**
     * Nombre de SIM "détectées" = max entre les SIM actives maintenant et le
     * maximum déjà vu (mémorisé). Ainsi, si l'utilisateur coupe une SIM via
     * l'app, on continue d'afficher les bonnes options (0/1/2) au lieu de croire
     * qu'il n'y a plus de SIM.
     */
    fun detectedSimCount(): Int {
        val active = getAvailableSimCount()
        val stored = SimPrefs.getMaxSim(context)
        if (active > stored) SimPrefs.setMaxSim(context, active)
        return maxOf(active, stored)
    }

    /**
     * Retourne true si le téléphone supporte le Dual SIM
     */
    fun isDualSimCapable(): Boolean {
        return try {
            val simCount = subscriptionManager.activeSubscriptionInfoList?.size ?: 0
            simCount >= 2 || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    telephonyManager.phoneCount >= 2)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Récupère les labels des SIM (noms définis par l'utilisateur)
     */
    fun getSimLabels(): Pair<String, String> {
        return try {
            val subscriptions = subscriptionManager.activeSubscriptionInfoList ?: emptyList()

            val label1 = if (subscriptions.isNotEmpty()) {
                subscriptions.getOrNull(0)?.displayName?.toString() ?: Constants.DEFAULT_PERSONAL_LABEL
            } else {
                Constants.DEFAULT_PERSONAL_LABEL
            }

            val label2 = if (subscriptions.size > 1) {
                subscriptions[1].displayName?.toString() ?: Constants.DEFAULT_PROFESSIONAL_LABEL
            } else {
                Constants.DEFAULT_PROFESSIONAL_LABEL
            }

            Pair(label1, label2)
        } catch (e: Exception) {
            Pair(Constants.DEFAULT_PERSONAL_LABEL, Constants.DEFAULT_PROFESSIONAL_LABEL)
        }
    }

    /**
     * Retourne tous les modes disponibles selon les SIM détectées
     */
    fun getAvailableSimModes(): List<SimMode> {
        return when {
            isSingleSimPhone() -> listOf(SimMode.PERSONAL_ONLY)
            isDualSimCapable() -> listOf(
                SimMode.PERSONAL_ONLY,
                SimMode.DUAL_MODE,
                SimMode.PROFESSIONAL_ONLY
            )
            else -> listOf(SimMode.PERSONAL_ONLY)
        }
    }

    /** Emplacements (slots) actuellement actifs : 0 = SIM 1, 1 = SIM 2. */
    fun getActiveSlots(): Set<Int> {
        return try {
            (subscriptionManager.activeSubscriptionInfoList ?: emptyList())
                .map { it.simSlotIndex }
                .filter { it >= 0 }
                .toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    /**
     * Mode actif détecté, PAR SLOT (distingue « SIM 1 seule » de « SIM 2 seule »,
     * ce que la simple taille de liste ne permettait pas).
     */
    fun getCurrentActiveMode(): SimMode {
        val slots = getActiveSlots()
        return when {
            slots.contains(0) && slots.contains(1) -> SimMode.DUAL_MODE
            slots.contains(0) -> SimMode.PERSONAL_ONLY
            slots.contains(1) -> SimMode.PROFESSIONAL_ONLY
            slots.size >= 2 -> SimMode.DUAL_MODE
            else -> SimMode.UNKNOWN
        }
    }

    /**
     * Obtient le MCC+MNC (Mobile Country Code + Mobile Network Code) du réseau
     */
    fun getNetworkOperator(): String {
        return try {
            telephonyManager.networkOperator ?: "UNKNOWN"
        } catch (e: Exception) {
            "UNKNOWN"
        }
    }

    /**
     * Obtient le nom du réseau
     */
    fun getNetworkOperatorName(): String {
        return try {
            telephonyManager.networkOperatorName ?: "UNKNOWN"
        } catch (e: Exception) {
            "UNKNOWN"
        }
    }

    /**
     * Obtient les détails de toutes les SIM actives
     */
    fun getAllSimDetails(): List<SimDetail> {
        return try {
            val subscriptions = subscriptionManager.activeSubscriptionInfoList ?: emptyList()
            subscriptions.mapIndexed { index, info ->
                SimDetail(
                    simSlot = index,
                    displayName = info.displayName?.toString() ?: "SIM ${index + 1}",
                    subscriptionId = info.subscriptionId,
                    iccId = info.iccId ?: "N/A",
                    mcc = info.mcc,
                    mnc = info.mnc
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        const val TAG = "SimManager"
    }
}

data class SimDetail(
    val simSlot: Int,
    val displayName: String,
    val subscriptionId: Int,
    val iccId: String,
    val mcc: Int,
    val mnc: Int
)
