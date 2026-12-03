package com.test.simswitch

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.test.simswitch.manager.SimDetail
import com.test.simswitch.manager.SimManager
import com.test.simswitch.util.ColorPalette
import com.test.simswitch.util.SimPrefs
import com.test.simswitch.widget.SimWidgetProvider
import java.io.File

/**
 * Écran principal : statut, personnalisation des SIM (nom + couleur), aide, sécurité.
 * UI 100% programmatique -> compatible tout Android.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val VERSION = "3.6"
        private val BLUE = Color.parseColor("#003DA5")
        private val ORANGE = Color.parseColor("#FF6600")
        private val BG = Color.parseColor("#F2F4F8")
        private val TEXT_DARK = Color.parseColor("#1A1A2E")
        private val TEXT_GRAY = Color.parseColor("#666B7A")
        private val GREEN = Color.parseColor("#1E8E3E")
        private val RED = Color.parseColor("#D93025")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        requestPhonePermissionIfNeeded()
        buildUi()
    }

    override fun onResume() {
        super.onResume()
        refreshWidgets()
        buildUi()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refreshWidgets()
        buildUi()
    }

    // ---------------------------------------------------------------- UI ----

    private fun buildUi() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(BG)
        scroll.isFillViewport = true
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(24))
        }
        scroll.addView(root)

        // ===== En-tête =====
        val header = card(BLUE)
        header.addView(TextView(this).apply {
            text = "SIM Switcher"; textSize = 24f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        header.addView(TextView(this).apply {
            text = "Bascule de SIM en un clic  ·  v$VERSION"; textSize = 13f
            setTextColor(Color.parseColor("#CCE0F0")); setPadding(0, dp(2), 0, 0)
        })
        root.addView(header)

        val permOk = hasPhonePermission()
        val accOk = isAccessibilityEnabled()

        // ===== GATE ROUGE : accessibilité désactivée (bloque tout l'AUTO) =====
        if (!accOk) {
            val gate = card(Color.parseColor("#D93025"))
            gate.addView(TextView(this).apply {
                text = "⚠️  Service d'accessibilité désactivé"
                textSize = 17f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
            })
            gate.addView(TextView(this).apply {
                text = "Sans lui, l'app ne peut PAS cocher les SIM (c'est pour ça que ça ouvre juste le menu Accessibilité)."
                textSize = 13f; setTextColor(Color.parseColor("#FFE0DC")); setPadding(0, dp(4), 0, dp(2))
            })
            gate.addView(actionButton("① Ouvrir Accessibilité") {
                try { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } catch (_: Exception) {}
            })
            gate.addView(actionButton("② Si le bouton est grisé : réglages de l'app") {
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.parse("package:$packageName")))
                } catch (_: Exception) {}
            })
            gate.addView(TextView(this).apply {
                text = "Astuce Samsung : si l'interrupteur d'accessibilité est grisé (« Paramètre restreint »), va dans les réglages de l'app → menu ⋮ → « Autoriser les paramètres restreints », puis reviens l'activer."
                textSize = 12f; setTextColor(Color.parseColor("#FFE0DC")); setPadding(0, dp(8), 0, 0)
            })
            root.addView(gate)
        }

        // NB : la bascule des SIM se fait UNIQUEMENT depuis le widget.
        // Cette app ne sert qu'au diagnostic / réglages (nom & couleur).

        // ===== État =====
        val status = card(Color.WHITE)
        status.addView(sectionTitle("ÉTAT"))
        status.addView(statusRow("Permission SIM", if (permOk) "Accordée" else "Requise", permOk))
        if (!permOk) status.addView(actionButton("Autoriser l'accès SIM") { requestPhonePermissionIfNeeded(force = true) })

        var sims: List<SimDetail> = emptyList()
        if (permOk) {
            sims = SimManager(this).getAllSimDetails()
            val simText = when {
                sims.size >= 2 -> "${sims.size} détectées"
                sims.size == 1 -> "1 détectée"
                else -> "Aucune"
            }
            status.addView(statusRow("SIM", simText, sims.isNotEmpty()))
        }
        status.addView(statusRow("Service d'accessibilité", if (accOk) "Activé" else "Désactivé", accOk))
        root.addView(status)

        // ===== Diagnostic : ce que le SYSTÈME voit réellement =====
        val diag = card(Color.WHITE)
        diag.addView(sectionTitle("DIAGNOSTIC"))
        val raw = try {
            Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        } catch (_: Exception) { null }
        diag.addView(statusRow("SIM Switcher vu comme actif", if (accOk) "OUI" else "NON", accOk))
        diag.addView(TextView(this).apply {
            text = "Services accessibilité actifs (système) :\n" + (if (raw.isNullOrBlank()) "(aucun)" else raw)
            textSize = 11f; setTextColor(TEXT_GRAY); typeface = Typeface.MONOSPACE
            setTextIsSelectable(true); setPadding(0, dp(6), 0, 0)
        })
        diag.addView(hint("Si tu as activé le service mais que ça affiche « NON », fais une capture de ce bloc et envoie-la moi."))
        root.addView(diag)

        // ===== Mes SIM (personnalisation) =====
        if (permOk) {
            val simCard = card(Color.WHITE)
            simCard.addView(sectionTitle("MES SIM  ·  nom & couleur"))
            if (sims.isEmpty()) {
                simCard.addView(hint("Aucune SIM détectée. Insère une SIM et rouvre l'app."))
            } else {
                sims.forEachIndexed { i, sim ->
                    simCard.addView(simRow(sim, defaultColorIndex(i)))
                }
                simCard.addView(hint("Le nom et la couleur s'appliquent au widget."))
            }
            root.addView(simCard)
        }

        // ===== Calibration (capture d'écran SIM si dispo) =====
        val capture = captureFile()
        if (capture != null && capture.exists()) {
            val calib = card(Color.WHITE)
            calib.addView(sectionTitle("CALIBRATION"))
            calib.addView(hint("Une capture de l'écran SIM a été enregistrée (la dernière bascule n'a pas trouvé les interrupteurs). Envoie-la au développeur pour un ciblage exact."))
            calib.addView(actionButton("Voir la capture") { showCapture(capture) })
            root.addView(calib)
        }

        // ===== Widget =====
        val widgetCard = card(Color.WHITE)
        widgetCard.addView(sectionTitle("WIDGET"))
        widgetCard.addView(hint(
            "1.  Appui long sur l'écran d'accueil → Widgets → SIM Switcher\n" +
            "2.  Taille : 3-4 de large, 1-2 de haut\n" +
            "3.  Avec 2 SIM : appuie sur Hors site / Bureau / Zone sûre\n" +
            "4.  Le titre du widget ouvre cette app"
        ))
        root.addView(widgetCard)

        // ===== Sécurité =====
        val safety = card(Color.WHITE)
        safety.addView(sectionTitle("SÉCURITÉ ANTI-BLOCAGE"))
        safety.addView(hint(
            "•  Ne touche que les interrupteurs à changer\n" +
            "•  Gère la confirmation puis ferme\n" +
            "•  Toucher l'écran → mode manuel\n" +
            "•  Budget de clics borné + arrêt après 15 s"
        ))
        root.addView(safety)

        root.addView(TextView(this).apply {
            text = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n$packageName · v$VERSION"
            textSize = 11f; setTextColor(TEXT_GRAY); gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0)
        })

        setContentView(scroll)
    }

    // ---- Ligne SIM personnalisable ----
    private fun simRow(sim: SimDetail, defColor: Int): LinearLayout {
        val name = SimPrefs.getName(this, sim.subscriptionId, sim.displayName)
        val colorIdx = SimPrefs.getColorIndex(this, sim.subscriptionId, defColor)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(6))
        }
        // Pastille couleur
        row.addView(View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL; setColor(ColorPalette.color(colorIdx))
            }
            layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply { rightMargin = dp(12) }
        })
        // Nom + slot
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        texts.addView(TextView(this).apply {
            text = name; textSize = 16f; setTextColor(TEXT_DARK); typeface = Typeface.DEFAULT_BOLD
        })
        texts.addView(TextView(this).apply {
            text = "SIM ${sim.simSlot + 1} · ${sim.displayName}"; textSize = 12f; setTextColor(TEXT_GRAY)
        })
        row.addView(texts)
        // Bouton modifier
        row.addView(TextView(this).apply {
            text = "Modifier"; textSize = 13f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(ORANGE) }
            isClickable = true
            setOnClickListener { showEditDialog(sim, colorIdx) }
        })
        return row
    }

    private fun showEditDialog(sim: SimDetail, currentColorIdx: Int) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(8))
        }

        container.addView(TextView(this).apply {
            text = "Nom"; textSize = 13f; setTextColor(TEXT_GRAY); typeface = Typeface.DEFAULT_BOLD
        })
        val input = EditText(this).apply {
            setText(SimPrefs.getName(this@MainActivity, sim.subscriptionId, sim.displayName))
            setSingleLine(true)
            setTextColor(TEXT_DARK)
        }
        container.addView(input)

        container.addView(TextView(this).apply {
            text = "Couleur"; textSize = 13f; setTextColor(TEXT_GRAY); typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(16), 0, dp(8))
        })

        val selected = intArrayOf(currentColorIdx)
        val swatchRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val swatchViews = mutableListOf<View>()
        ColorPalette.swatches.forEach { sw ->
            val v = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)).apply { rightMargin = dp(10) }
                background = swatchDrawable(sw.color, sw.index == selected[0])
                isClickable = true
                setOnClickListener {
                    selected[0] = sw.index
                    swatchViews.forEachIndexed { idx, vv ->
                        vv.background = swatchDrawable(ColorPalette.color(idx), idx == sw.index)
                    }
                }
            }
            swatchViews.add(v)
            swatchRow.addView(v)
        }
        container.addView(swatchRow)

        AlertDialog.Builder(this)
            .setTitle("Personnaliser la SIM")
            .setView(container)
            .setPositiveButton("Enregistrer") { _, _ ->
                val newName = input.text.toString().trim().ifEmpty { sim.displayName }
                SimPrefs.setName(this, sim.subscriptionId, newName)
                SimPrefs.setColorIndex(this, sim.subscriptionId, selected[0])
                refreshWidgets()
                buildUi()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun swatchDrawable(color: Int, selectedState: Boolean): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            if (selectedState) setStroke(dp(3), TEXT_DARK)
        }

    private fun showCapture(file: File) {
        val text = try { file.readText() } catch (_: Exception) { "(lecture impossible)" }
        val tv = TextView(this).apply {
            setText(text); textSize = 11f; setTextIsSelectable(true)
            setPadding(dp(20), dp(12), dp(20), dp(12)); typeface = Typeface.MONOSPACE
        }
        val sv = ScrollView(this).apply { addView(tv) }
        AlertDialog.Builder(this)
            .setTitle("Capture écran SIM")
            .setView(sv)
            .setPositiveButton("Fermer", null)
            .show()
    }

    // ------------------------------------------------------- composants ----

    private fun card(bgColor: Int): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(bgColor) }
        }
        c.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }
        return c
    }

    private fun sectionTitle(title: String) = TextView(this).apply {
        text = title; textSize = 12f; setTextColor(BLUE); typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.06f; setPadding(0, 0, 0, dp(8))
    }

    private fun statusRow(label: String, value: String, ok: Boolean): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(4))
        }
        row.addView(TextView(this).apply {
            text = "●"; textSize = 14f; setTextColor(if (ok) GREEN else RED); setPadding(0, 0, dp(10), 0)
        })
        row.addView(TextView(this).apply {
            text = label; textSize = 14f; setTextColor(TEXT_DARK)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        row.addView(TextView(this).apply {
            text = value; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (ok) GREEN else RED)
        })
        return row
    }

    private fun actionButton(label: String, onClick: (View) -> Unit): TextView {
        val b = TextView(this).apply {
            text = label; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
            gravity = Gravity.CENTER; setPadding(dp(16), dp(11), dp(16), dp(11))
            background = GradientDrawable().apply { cornerRadius = dp(12).toFloat(); setColor(ORANGE) }
            isClickable = true; setOnClickListener(onClick)
        }
        b.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(8) }
        return b
    }

    private fun hint(textStr: String) = TextView(this).apply {
        text = textStr; textSize = 12.5f; setTextColor(TEXT_GRAY)
        setLineSpacing(dp(2).toFloat(), 1f); setPadding(0, dp(4), 0, dp(2))
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    // ---------------------------------------------------------- logique ----

    private fun defaultColorIndex(slotIndex: Int): Int = slotIndex % ColorPalette.swatches.size

    private fun captureFile(): File? {
        val dir = getExternalFilesDir(null) ?: filesDir
        return File(dir, "last_sim_tree.txt")
    }

    private fun hasPhonePermission(): Boolean = ContextCompat.checkSelfPermission(
        this, Manifest.permission.READ_PHONE_STATE
    ) == PackageManager.PERMISSION_GRANTED

    private fun requestPhonePermissionIfNeeded(force: Boolean = false) {
        if (!hasPhonePermission() || force) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_PHONE_STATE), 100)
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        try {
            val am = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
            val services = am.getEnabledAccessibilityServiceList(
                android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            )
            for (s in services) {
                val id = s.id ?: continue
                if (id.contains(packageName) && id.contains("SimAccessibilityService")) return true
            }
        } catch (_: Exception) {}
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(packageName) && enabled.contains("SimAccessibilityService")
    }

    private fun refreshWidgets() {
        try {
            val mgr = AppWidgetManager.getInstance(this)
            val ids = mgr.getAppWidgetIds(ComponentName(this, SimWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                sendBroadcast(Intent(this, SimWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                })
            }
        } catch (_: Exception) {}
    }
}
