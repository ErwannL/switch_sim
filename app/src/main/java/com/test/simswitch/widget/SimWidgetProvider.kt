package com.test.simswitch.widget

import android.Manifest
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.test.simswitch.MainActivity
import com.test.simswitch.R
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SimMode
import com.test.simswitch.manager.SwitchLogic
import com.test.simswitch.receiver.SimSwitchBroadcastReceiver
import com.test.simswitch.util.ColorPalette
import com.test.simswitch.util.Constants
import com.test.simswitch.util.SimPrefs

class SimWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateAppWidget(context, appWidgetManager, id)
    }

    companion object {

        /** Met à jour tous les widgets posés (après une bascule, un réglage, etc.). */
        fun refreshAll(context: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(context) ?: return
                val ids = mgr.getAppWidgetIds(ComponentName(context, SimWidgetProvider::class.java))
                for (id in ids) updateAppWidget(context, mgr, id)
            } catch (_: Exception) {
            }
        }

        private fun updateAppWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_sim_switcher)

            // Le titre ouvre toujours l'app (état complet + réglages).
            views.setOnClickPendingIntent(R.id.txt_current_mode, openAppPendingIntent(context))

            val hasPerm = ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPerm) {
                views.setTextViewText(R.id.txt_current_mode, "Autorisation SIM requise")
                views.setViewVisibility(R.id.btn_personal, View.VISIBLE)
                views.setViewVisibility(R.id.btn_dual, View.GONE)
                views.setViewVisibility(R.id.btn_professional, View.GONE)
                setupOpenAppButton(context, views, "Autoriser")
                mgr.updateAppWidget(appWidgetId, views)
                return
            }

            val simManager = SimManager(context)
            val sims = simManager.getAllSimDetails()
            val detected = simManager.detectedSimCount()
            val current = simManager.getCurrentActiveMode()

            // Noms et couleurs personnalisés, associés au VRAI emplacement de la SIM.
            val simA = sims.firstOrNull { it.simSlot == 0 }
            val simB = sims.firstOrNull { it.simSlot == 1 }
            val color1 = simA?.let { ColorPalette.drawable(SimPrefs.getColorIndex(context, it.subscriptionId, 0)) }
                ?: R.drawable.btn_widget_active
            val color2 = simB?.let { ColorPalette.drawable(SimPrefs.getColorIndex(context, it.subscriptionId, 1)) }
                ?: R.drawable.btn_widget_active

            when {
                detected >= 2 -> {
                    // Seules les transitions valides sont affichées (on passe toujours par « Bureau »).
                    val modes = SwitchLogic.availableModes(detected, current)
                    views.setTextViewText(R.id.txt_current_mode, "Où suis-je ?")
                    bind(context, views, R.id.btn_personal, SimMode.PERSONAL_ONLY, modes, current, "Hors site", color1)
                    bind(context, views, R.id.btn_dual, SimMode.DUAL_MODE, modes, current, "Bureau", R.drawable.btn_widget_active)
                    bind(context, views, R.id.btn_professional, SimMode.PROFESSIONAL_ONLY, modes, current, "Zone sûre", color2)
                }
                detected == 1 -> {
                    views.setTextViewText(R.id.txt_current_mode, "1 SIM · rien à basculer")
                    views.setViewVisibility(R.id.btn_personal, View.GONE)
                    views.setViewVisibility(R.id.btn_dual, View.GONE)
                    views.setViewVisibility(R.id.btn_professional, View.GONE)
                }
                else -> {
                    views.setTextViewText(R.id.txt_current_mode, "Aucune SIM détectée")
                    views.setViewVisibility(R.id.btn_personal, View.VISIBLE)
                    views.setViewVisibility(R.id.btn_dual, View.GONE)
                    views.setViewVisibility(R.id.btn_professional, View.GONE)
                    setupOpenAppButton(context, views, "Ouvrir l'app")
                }
            }

            mgr.updateAppWidget(appWidgetId, views)
        }

        private fun bind(
            context: Context, views: RemoteViews, buttonId: Int, mode: SimMode,
            available: List<SimMode>, current: SimMode, label: String, activeDrawableRes: Int
        ) {
            if (mode !in available) {
                views.setViewVisibility(buttonId, View.GONE)
                return
            }
            views.setViewVisibility(buttonId, View.VISIBLE)

            if (current == mode) {
                views.setInt(buttonId, "setBackgroundResource", activeDrawableRes)
                views.setTextColor(buttonId, Color.WHITE)
            } else {
                views.setInt(buttonId, "setBackgroundResource", R.drawable.btn_widget_inactive)
                views.setTextColor(buttonId, Color.parseColor(Constants.COLOR_GRAY_TEXT))
            }
            views.setTextViewText(buttonId, label)

            // Intent EXPLICITE vers le receiver non exporté ; le mode voyage par son nom.
            val intent = Intent(context, SimSwitchBroadcastReceiver::class.java).apply {
                action = Constants.SWITCH_SIM_ACTION
                putExtra(Constants.SIM_MODE_EXTRA, mode.name)
            }
            val pi = PendingIntent.getBroadcast(
                context, mode.ordinal, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(buttonId, pi)
        }

        private fun openAppPendingIntent(context: Context): PendingIntent =
            PendingIntent.getActivity(
                context, 10, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        /** Bouton unique qui ouvre l'app (ex. : pour accorder la permission). */
        private fun setupOpenAppButton(context: Context, views: RemoteViews, label: String) {
            views.setInt(R.id.btn_personal, "setBackgroundResource", R.drawable.btn_widget_active)
            views.setTextColor(R.id.btn_personal, Color.WHITE)
            views.setTextViewText(R.id.btn_personal, label)
            views.setOnClickPendingIntent(R.id.btn_personal, openAppPendingIntent(context))
        }
    }
}
