package com.test.simswitch.util

import android.content.Context
import android.graphics.Color

/**
 * Palette fixe de 6 couleurs (chaque couleur a un drawable arrondi pré-fait,
 * ce qui garde des coins arrondis dans le widget tout en étant compatible
 * avec toutes les versions d'Android — RemoteViews ne peut pas teinter à la volée).
 */
object ColorPalette {

    data class Swatch(val index: Int, val color: Int, val drawableRes: Int)

    // Ordre = index stocké dans les préférences
    val swatches: List<Swatch> = listOf(
        Swatch(0, Color.parseColor("#003DA5"), com.test.simswitch.R.drawable.btn_sim_color_0), // Bleu EDF
        Swatch(1, Color.parseColor("#FF6600"), com.test.simswitch.R.drawable.btn_sim_color_1), // Orange EDF
        Swatch(2, Color.parseColor("#1E8E3E"), com.test.simswitch.R.drawable.btn_sim_color_2), // Vert
        Swatch(3, Color.parseColor("#D93025"), com.test.simswitch.R.drawable.btn_sim_color_3), // Rouge
        Swatch(4, Color.parseColor("#6A1B9A"), com.test.simswitch.R.drawable.btn_sim_color_4), // Violet
        Swatch(5, Color.parseColor("#00838F"), com.test.simswitch.R.drawable.btn_sim_color_5)  // Turquoise
    )

    fun color(index: Int): Int = swatches.getOrElse(index) { swatches[0] }.color
    fun drawable(index: Int): Int = swatches.getOrElse(index) { swatches[0] }.drawableRes
}

/**
 * Nom + couleur personnalisés par SIM, persistés (clé = subscriptionId).
 */
object SimPrefs {
    private const val PREFS = "sim_custom_prefs"

    fun getName(context: Context, subId: Int, default: String): String {
        return prefs(context).getString("name_$subId", null)?.takeIf { it.isNotBlank() } ?: default
    }

    fun setName(context: Context, subId: Int, name: String) {
        prefs(context).edit().putString("name_$subId", name.trim()).apply()
    }

    /** Index de couleur dans ColorPalette. Défaut : SIM slot 0 -> bleu, slot 1 -> orange. */
    fun getColorIndex(context: Context, subId: Int, defaultIndex: Int): Int {
        return prefs(context).getInt("coloridx_$subId", defaultIndex)
    }

    fun setColorIndex(context: Context, subId: Int, index: Int) {
        prefs(context).edit().putInt("coloridx_$subId", index).apply()
    }

    /** Nombre maximum de SIM déjà détecté (pour garder des options stables). */
    fun getMaxSim(context: Context): Int = prefs(context).getInt("max_sim", 0)
    fun setMaxSim(context: Context, n: Int) {
        prefs(context).edit().putInt("max_sim", n).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
