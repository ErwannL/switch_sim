package com.test.simswitch.manager

/** Mode SIM demandé ou constaté. */
enum class SimMode {
    PERSONAL_ONLY,     // SIM 1 seule  (« Hors site »)
    DUAL_MODE,         // les 2 SIM    (« Bureau »)
    PROFESSIONAL_ONLY, // SIM 2 seule  (« Zone sûre »)
    UNKNOWN
}

/**
 * Règles de bascule, sans aucune dépendance Android : elles sont testées
 * par des tests unitaires (app/src/test).
 */
object SwitchLogic {

    /** État voulu (SIM 1 active, SIM 2 active) pour un mode ; null si le mode n'est pas applicable. */
    fun desiredStates(mode: SimMode): Pair<Boolean, Boolean>? = when (mode) {
        SimMode.PERSONAL_ONLY -> Pair(true, false)
        SimMode.PROFESSIONAL_ONLY -> Pair(false, true)
        SimMode.DUAL_MODE -> Pair(true, true)
        SimMode.UNKNOWN -> null
    }

    /** Mode actuel déduit des emplacements actifs (0 = SIM 1, 1 = SIM 2). */
    fun modeFromSlots(slots: Set<Int>): SimMode = when {
        0 in slots && 1 in slots -> SimMode.DUAL_MODE
        0 in slots -> SimMode.PERSONAL_ONLY
        1 in slots -> SimMode.PROFESSIONAL_ONLY
        else -> SimMode.UNKNOWN
    }

    /**
     * Modes proposés selon le nombre de SIM et l'état actuel.
     * Depuis « une seule SIM active », on ne peut aller que vers « les 2 » :
     * Samsung refuse de couper la dernière SIM active. Il faut donc toujours
     * passer par le mode « Bureau ».
     */
    fun availableModes(detectedSims: Int, current: SimMode): List<SimMode> {
        if (detectedSims < 2) return emptyList()
        return when (current) {
            SimMode.PERSONAL_ONLY -> listOf(SimMode.PERSONAL_ONLY, SimMode.DUAL_MODE)
            SimMode.PROFESSIONAL_ONLY -> listOf(SimMode.DUAL_MODE, SimMode.PROFESSIONAL_ONLY)
            else -> listOf(SimMode.PERSONAL_ONLY, SimMode.DUAL_MODE, SimMode.PROFESSIONAL_ONLY)
        }
    }

    /** Lit un mode transmis par son nom ; refuse tout ce qui n'est pas un mode valide. */
    fun parseMode(name: String?): SimMode? =
        SimMode.values().firstOrNull { it.name == name && it != SimMode.UNKNOWN }

    fun label(mode: SimMode): String = when (mode) {
        SimMode.PERSONAL_ONLY -> "Hors site (SIM 1)"
        SimMode.DUAL_MODE -> "Bureau (les 2 SIM)"
        SimMode.PROFESSIONAL_ONLY -> "Zone sûre (SIM 2)"
        SimMode.UNKNOWN -> "Inconnu"
    }

    /**
     * Reconnaît le libellé d'une ligne SIM.
     * Priorité 2 : texte exactement égal ; priorité 1 : texte qui commence par le
     * libellé suivi d'un séparateur (ex. « SIM 1 · Free ») ; 0 : pas de correspondance.
     * On n'accepte PAS un simple « contient » : « Appels : SIM 1 » ne doit pas
     * être pris pour la ligne de la SIM 1.
     */
    fun labelMatchScore(text: String, label: String): Int {
        val t = text.trim()
        if (t.isEmpty() || label.isBlank()) return 0
        if (t.equals(label, ignoreCase = true)) return 2
        if (t.length > label.length && t.startsWith(label, ignoreCase = true)) {
            val next = t[label.length]
            if (!next.isLetterOrDigit()) return 1
        }
        return 0
    }
}
