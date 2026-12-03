package com.test.simswitch.util

object Constants {
    const val DEFAULT_PERSONAL_LABEL = "SIM 1"
    const val DEFAULT_PROFESSIONAL_LABEL = "SIM 2"

    /** Clic sur un bouton du widget (receiver NON exporté, appelé par composant explicite). */
    const val SWITCH_SIM_ACTION = "com.test.simswitch.SWITCH_SIM"

    /**
     * Action INTERNE pour armer le service d'accessibilité. Elle doit rester
     * DIFFÉRENTE de SWITCH_SIM_ACTION : réutiliser la même action faisait se
     * re-déclencher le receiver en boucle infinie (blocages v2.1 à v2.4).
     */
    const val ARM_AUTO_ACTION = "com.test.simswitch.ARM_AUTO"

    /** Mode transmis par son NOM (texte), validé par SwitchLogic.parseMode. */
    const val SIM_MODE_EXTRA = "SIM_MODE"

    const val COLOR_GRAY_TEXT = "#666666"

    /** Fichier (stockage interne privé) de la capture de l'écran SIM, pour la calibration. */
    const val CAPTURE_FILE = "last_sim_tree.txt"

    const val CREDIT = "Développé avec Orqea par Erwann Laplante"
}
