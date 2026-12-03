package com.test.simswitch.manager

import android.content.Context
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import com.test.simswitch.util.SimPrefs

/**
 * Lecture de l'état des SIM. Nécessite la permission READ_PHONE_STATE ;
 * sans elle, toutes les fonctions renvoient un résultat vide, sans planter.
 */
class SimManager(private val context: Context) {

    private val subscriptionManager: SubscriptionManager? =
        context.getSystemService(SubscriptionManager::class.java)

    private fun activeSubscriptions(): List<SubscriptionInfo> = try {
        subscriptionManager?.activeSubscriptionInfoList ?: emptyList()
    } catch (e: SecurityException) {
        emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    /** Nombre de SIM actives en ce moment. */
    fun getActiveSimCount(): Int = activeSubscriptions().size

    /**
     * Nombre de SIM « détectées » = maximum entre les SIM actives maintenant et
     * le maximum déjà vu (mémorisé). Ainsi, quand une SIM est coupée, on garde
     * les bonnes options au lieu de croire que le téléphone n'en a plus qu'une.
     */
    fun detectedSimCount(): Int {
        val active = getActiveSimCount()
        val stored = SimPrefs.getMaxSim(context)
        if (active > stored) SimPrefs.setMaxSim(context, active)
        return maxOf(active, stored)
    }

    /** Emplacements actifs : 0 = SIM 1, 1 = SIM 2. */
    fun getActiveSlots(): Set<Int> =
        activeSubscriptions().map { it.simSlotIndex }.filter { it >= 0 }.toSet()

    /** Mode actuel, déterminé par emplacement (distingue « SIM 1 seule » de « SIM 2 seule »). */
    fun getCurrentActiveMode(): SimMode = SwitchLogic.modeFromSlots(getActiveSlots())

    /** SIM actives, triées par emplacement réel (et non par ordre de la liste système). */
    fun getAllSimDetails(): List<SimDetail> =
        activeSubscriptions()
            .filter { it.simSlotIndex >= 0 }
            .sortedBy { it.simSlotIndex }
            .map { info ->
                SimDetail(
                    simSlot = info.simSlotIndex,
                    displayName = info.displayName?.toString()?.takeIf { it.isNotBlank() }
                        ?: "SIM ${info.simSlotIndex + 1}",
                    subscriptionId = info.subscriptionId
                )
            }

    /** Nom système d'une SIM dans un emplacement donné (sert à reconnaître sa ligne à l'écran). */
    fun displayNameForSlot(slot: Int): String? =
        getAllSimDetails().firstOrNull { it.simSlot == slot }?.displayName
}

data class SimDetail(
    val simSlot: Int,
    val displayName: String,
    val subscriptionId: Int
)
