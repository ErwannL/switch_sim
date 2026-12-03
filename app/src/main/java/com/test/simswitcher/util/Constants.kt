package com.test.simswitch.util

object Constants {
    const val DEFAULT_PERSONAL_LABEL = "Personnel"
    const val DEFAULT_PROFESSIONAL_LABEL = "Professionnel"
    const val DEFAULT_DUAL_LABEL = "Dual"

    const val SWITCH_SIM_ACTION = "com.test.simswitch.SWITCH_SIM"

    // Action INTERNE pour armer le service d'accessibilité.
    // DIFFÉRENTE de SWITCH_SIM_ACTION : si on réutilisait la même action, le
    // receiver du manifest se re-déclencherait lui-même en boucle infinie
    // (cause des blocages v2.1→v2.4 : l'écran réglages se rouvrait sans fin).
    const val ARM_AUTO_ACTION = "com.test.simswitch.ARM_AUTO"

    const val SWITCH_COMPLETE_ACTION = "com.test.simswitch.SWITCH_COMPLETE"
    const val SIM_MODE_EXTRA = "SIM_MODE"

    const val ACCESSIBILITY_SERVICE_ENABLED_PREF = "accessibility_service_enabled"
    const val WIDGET_PREFS = "sim_switcher_prefs"

    const val SETTINGS_CLOSE_TIMEOUT = 15000L
    const val UI_FEEDBACK_DELAY = 2000L

    // EDF Brand Colors
    const val COLOR_EDF_BLUE = "#003DA5"
    const val COLOR_EDF_ORANGE = "#FF6600"
    const val COLOR_GRAY_INACTIVE = "#E0E0E0"
    const val COLOR_GRAY_TEXT = "#666666"
    const val COLOR_SUCCESS = "#4CAF50"
    const val COLOR_ERROR = "#F44336"

    // Notification IDs
    const val NOTIFICATION_ID_SWITCHING = 1001
    const val NOTIFICATION_ID_ERROR = 1002

    // OEM Manufacturers
    const val OEM_SAMSUNG = "samsung"
    const val OEM_XIAOMI = "xiaomi"
    const val OEM_GOOGLE = "google"
    const val OEM_ONEPLUS = "oneplus"
    const val OEM_OPPO = "oppo"
    const val OEM_HUAWEI = "huawei"
}
