package com.test.simswitch.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.test.simswitch.R
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SimMode
import com.test.simswitch.receiver.SimSwitchBroadcastReceiver
import com.test.simswitch.util.ColorPalette
import com.test.simswitch.util.Constants
import com.test.simswitch.util.SimPrefs

class SimWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
        if (context != null && intent != null) {
            when (intent.action) {
                AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val appWidgetIds = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS) ?: intArrayOf()
                    for (appWidgetId in appWidgetIds) {
                        updateAppWidget(context, appWidgetManager, appWidgetId)
                    }
                }
            }
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_sim_switcher)

        // Le titre du widget ouvre toujours l'app (statut complet + réglages)
        views.setOnClickPendingIntent(R.id.txt_current_mode, openAppPendingIntent(context))

        val hasPerm = androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.READ_PHONE_STATE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!hasPerm) {
            // ===== Permission manquante : bouton unique -> ouvre l'app pour autoriser =====
            views.setTextViewText(R.id.txt_current_mode, "Autorisation SIM requise")
            views.setViewVisibility(R.id.btn_dual, View.GONE)
            views.setViewVisibility(R.id.btn_professional, View.GONE)
            setupOpenAppButton(context, views, "Autoriser")
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val simManager = SimManager(context)
        val sims = simManager.getAllSimDetails()
        val detected = simManager.detectedSimCount()
        val currentMode = simManager.getCurrentActiveMode()

        // Noms + couleurs personnalisés (repli sur les libellés système)
        val sim0 = sims.getOrNull(0)
        val sim1 = sims.getOrNull(1)
        val label1 = sim0?.let { SimPrefs.getName(context, it.subscriptionId, it.displayName) }
            ?: Constants.DEFAULT_PERSONAL_LABEL
        val label2 = sim1?.let { SimPrefs.getName(context, it.subscriptionId, it.displayName) }
            ?: Constants.DEFAULT_PROFESSIONAL_LABEL
        val color1 = sim0?.let { ColorPalette.drawable(SimPrefs.getColorIndex(context, it.subscriptionId, 0)) }
            ?: R.drawable.btn_widget_active
        val color2 = sim1?.let { ColorPalette.drawable(SimPrefs.getColorIndex(context, it.subscriptionId, 1)) }
            ?: R.drawable.btn_widget_active

        // Boutons : Hors site = SIM 1 · Bureau = les 2 · Zone sûre = SIM 2.
        // On n'affiche QUE les transitions valides : depuis « une seule SIM » on
        // ne peut aller que vers Dual (Samsung interdit de couper la dernière SIM
        // active). Il faut donc toujours passer par le mode Dual.
        if (detected >= 2) {
            when (currentMode) {
                SimMode.PERSONAL_ONLY -> {
                    // Seule SIM 1 active -> [Hors site (actuel), Bureau]. Pas de Zone sûre directe.
                    views.setViewVisibility(R.id.btn_personal, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_dual, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_professional, View.GONE)
                    views.setTextViewText(R.id.txt_current_mode, "Où suis-je ?")
                    setupButton(context, views, R.id.btn_personal, SimMode.PERSONAL_ONLY, currentMode, "Hors site", color1)
                    setupButton(context, views, R.id.btn_dual, SimMode.DUAL_MODE, currentMode, "Bureau", R.drawable.btn_widget_active)
                }
                SimMode.PROFESSIONAL_ONLY -> {
                    // Seule SIM 2 active -> [Bureau, Zone sûre (actuel)]. Pas de Hors site direct.
                    views.setViewVisibility(R.id.btn_personal, View.GONE)
                    views.setViewVisibility(R.id.btn_dual, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_professional, View.VISIBLE)
                    views.setTextViewText(R.id.txt_current_mode, "Où suis-je ?")
                    setupButton(context, views, R.id.btn_dual, SimMode.DUAL_MODE, currentMode, "Bureau", R.drawable.btn_widget_active)
                    setupButton(context, views, R.id.btn_professional, SimMode.PROFESSIONAL_ONLY, currentMode, "Zone sûre", color2)
                }
                else -> {
                    // Dual (les 2 actives) -> les 3 boutons
                    views.setViewVisibility(R.id.btn_personal, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_dual, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_professional, View.VISIBLE)
                    views.setTextViewText(R.id.txt_current_mode, "Où suis-je ?")
                    setupButton(context, views, R.id.btn_personal, SimMode.PERSONAL_ONLY, currentMode, "Hors site", color1)
                    setupButton(context, views, R.id.btn_dual, SimMode.DUAL_MODE, currentMode, "Bureau", R.drawable.btn_widget_active)
                    setupButton(context, views, R.id.btn_professional, SimMode.PROFESSIONAL_ONLY, currentMode, "Zone sûre", color2)
                }
            }
        } else if (detected == 1) {
            // ===== 1 SIM : rien à basculer =====
            views.setTextViewText(R.id.txt_current_mode, "1 SIM · SIM Switcher inactif")
            views.setViewVisibility(R.id.btn_personal, View.GONE)
            views.setViewVisibility(R.id.btn_dual, View.GONE)
            views.setViewVisibility(R.id.btn_professional, View.GONE)
        } else {
            // ===== 0 SIM détectée =====
            views.setTextViewText(R.id.txt_current_mode, "Aucune SIM détectée")
            views.setViewVisibility(R.id.btn_personal, View.VISIBLE)
            views.setViewVisibility(R.id.btn_dual, View.GONE)
            views.setViewVisibility(R.id.btn_professional, View.GONE)
            setupOpenAppButton(context, views, "Ouvrir l'app")
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun setupButton(
        context: Context,
        views: RemoteViews,
        buttonId: Int,
        mode: SimMode,
        currentMode: SimMode,
        label: String,
        activeDrawableRes: Int
    ) {
        val isActive = currentMode == mode

        // Appliquer le style (fonds arrondis via drawables ; couleur perso si active)
        if (isActive) {
            views.setInt(buttonId, "setBackgroundResource", activeDrawableRes)
            views.setTextColor(buttonId, Color.WHITE)
        } else {
            views.setInt(buttonId, "setBackgroundResource", R.drawable.btn_widget_inactive)
            views.setTextColor(buttonId, Color.parseColor(Constants.COLOR_GRAY_TEXT))
        }

        views.setTextViewText(buttonId, label)

        // Créer le PendingIntent pour le clic
        val intent = Intent(context, SimSwitchBroadcastReceiver::class.java).apply {
            action = Constants.SWITCH_SIM_ACTION
            putExtra(Constants.SIM_MODE_EXTRA, mode)
        }

        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            mode.ordinal,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        views.setOnClickPendingIntent(buttonId, pendingIntent)
    }

    private fun openAppPendingIntent(context: Context): android.app.PendingIntent {
        val intent = Intent(context, com.test.simswitch.MainActivity::class.java)
        return android.app.PendingIntent.getActivity(
            context,
            10,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Bouton unique qui ouvre l'app (ex : autoriser la permission). */
    private fun setupOpenAppButton(context: Context, views: RemoteViews, label: String) {
        views.setInt(R.id.btn_personal, "setBackgroundResource", R.drawable.btn_widget_active)
        views.setTextColor(R.id.btn_personal, Color.WHITE)
        views.setTextViewText(R.id.btn_personal, label)
        views.setOnClickPendingIntent(R.id.btn_personal, openAppPendingIntent(context))
    }

    companion object {
        const val TAG = "SimWidgetProvider"
    }
}
