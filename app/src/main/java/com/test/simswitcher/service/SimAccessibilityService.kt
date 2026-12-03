package com.test.simswitch.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SimMode
import com.test.simswitch.util.Constants
import java.io.File

/**
 * Bascule AUTO de la SIM — ciblage par LIGNE (« SIM 1 » / « SIM 2 »).
 *
 * Sur le Gestionnaire SIM Samsung il y a 3 interrupteurs (SIM 1, SIM 2 et
 * « Basculement données »). On ne se fie donc PAS à la position : on trouve le
 * texte « SIM 1 » / « SIM 2 », on remonte à la ligne, et on prend l'interrupteur
 * DE CETTE ligne. Impossible de toucher le mauvais.
 *
 * Sécurité (jamais de blocage) : budget 6 clics, 25 analyses max, timeout 15 s,
 * toucher l'écran => manuel, capture d'écran systématique pour calibration.
 */
class SimAccessibilityService : AccessibilityService() {

    @Volatile private var pendingMode: SimMode? = null
    @Volatile private var requestTime = 0L
    @Volatile private var clickBudget = 6
    @Volatile private var scanCount = 0
    @Volatile private var lastScanAt = 0L
    @Volatile private var captured = false

    private val handler = Handler(Looper.getMainLooper())

    private val armReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Constants.ARM_AUTO_ACTION) {
                val mode = intent.getSerializableExtra(Constants.SIM_MODE_EXTRA) as? SimMode
                if (mode != null) startAuto(mode)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                    AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 100
        }
        val filter = IntentFilter(Constants.ARM_AUTO_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(armReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(armReceiver, filter)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        try { unregisterReceiver(armReceiver) } catch (_: Exception) {}
    }

    override fun onInterrupt() {}

    private fun startAuto(mode: SimMode) {
        // v3.0+ : on autorise 0/1/2 SIM. On ne bloque plus sur le nombre de SIM ;
        // si aucun interrupteur n'est trouvé à l'écran, on rend la main (+ capture).
        Log.d(TAG, "startAuto($mode)")
        pendingMode = mode
        requestTime = SystemClock.uptimeMillis()
        clickBudget = 6
        scanCount = 0
        lastScanAt = 0L
        captured = false
        toast("AUTO : ${label(mode)}")
        // Scans proactifs : certains écrans (Compose) émettent peu d'événements
        // d'accessibilité. On force donc des passages, en plus de ceux déclenchés
        // par les événements. Chaque passage est protégé (garde "réglages").
        handler.postDelayed({ processStep() }, 1200)
        handler.postDelayed({ processStep() }, 2400)
        handler.postDelayed({ processStep() }, 3800)
        handler.postDelayed({ processStep() }, 5500)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        pendingMode ?: return
        val now = SystemClock.uptimeMillis()

        if (now - requestTime > 15000) { handBack("Temps écoulé — à toi de jouer"); return }

        if (event.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            if (now - requestTime > 900) handBack("Mode MANUEL — à toi de jouer")
            return
        }

        // On ignore juste nos propres écrans (l'app) ; c'est processStep qui
        // décide, par le CONTENU, si c'est bien l'écran SIM. (Le « Gestionnaire
        // SIM » Samsung n'est pas dans un package "settings".)
        val pkg = event.packageName?.toString() ?: ""
        if (pkg == packageName) return

        if (now - lastScanAt < 350) return
        lastScanAt = now
        if (scanCount++ > 25) { handBack("Trop d'étapes — à toi de jouer"); return }

        handler.postDelayed({ processStep() }, 400)
    }

    private fun processStep() {
        val mode = pendingMode ?: return
        if (clickBudget <= 0) { handBack("Étapes épuisées — à toi de jouer"); return }

        val root = rootInActiveWindow ?: return
        val rootPkg = root.packageName?.toString() ?: ""

        // On ignore nos propres écrans
        if (rootPkg == packageName) return

        // Reconnaît l'écran SIM par son CONTENU (robuste : le « Gestionnaire SIM »
        // Samsung n'est pas forcément dans un package "settings"). On accepte aussi
        // les packages réglages/téléphonie classiques. Sinon on attend (pas de
        // handBack prématuré, jusqu'au timeout).
        val looksLikeSim =
            rootPkg.contains("settings", true) || rootPkg.contains("telephony", true) ||
                    rootPkg.contains("phone", true) ||
                    findNodeByAnyText(root, listOf(
                        "SIM 1", "SIM 2", "Cartes SIM", "Gestionnaire SIM", "Carte SIM",
                        "SIM cards", "SIM card manager", "SIMs", "Gérer les cartes SIM"
                    )) != null
        if (!looksLikeSim) {
            Log.d(TAG, "écran non-SIM (pkg=$rootPkg) — attente")
            return
        }
        Log.d(TAG, "écran SIM reconnu (pkg=$rootPkg)")

        // Capture systématique (1x) pour calibration / preuve
        if (!captured) { captureTree(root); captured = true }

        // 1) Popup de confirmation ouverte ? -> confirmer
        findConfirmButton(root)?.let {
            Log.d(TAG, "confirmation détectée -> clic")
            toast("Confirmation…")
            clickBudget--; click(it); return
        }

        // 2) Interrupteurs par ligne SIM (SIM 2 peut être absente sur un mono-SIM)
        var sw1 = findSimToggle(root, 1)
        var sw2 = findSimToggle(root, 2)
        Log.d(TAG, "sw1=${sw1 != null}(checked=${sw1?.checked}) sw2=${sw2 != null}(checked=${sw2?.checked})")

        if (sw1 == null && sw2 == null) {
            // Ciblage par ligne impossible -> repli sur les interrupteurs globaux (haut->bas)
            val globals = findAllCheckables(root)
            Log.d(TAG, "repli global: ${globals.size} interrupteurs")
            if (globals.isEmpty()) {
                handBack("Interrupteurs SIM introuvables. Ouvre l'app → « Voir la capture ».")
                return
            }
            sw1 = globals.getOrNull(0)
            sw2 = globals.getOrNull(1)
        }

        applyDesired(sw1, sw2, mode)
    }

    /**
     * Applique le mode voulu ; un seul changement par passage (re-scan ensuite).
     * ORDRE IMPORTANT : on ACTIVE d'abord, on DÉSACTIVE ensuite. Sinon Samsung
     * refuse (« au moins une carte SIM doit être activée ») si on coupe la
     * dernière SIM active avant d'allumer l'autre.
     */
    private fun applyDesired(sim1: Checkable?, sim2: Checkable?, mode: SimMode) {
        val (want1, want2) = desiredStates(mode)

        // 1) ACTIVER ce qui doit l'être
        if (sim1 != null && !sim1.checked && want1) {
            Log.d(TAG, "ACTIVE SIM 1"); toast("J'active SIM 1…"); clickBudget--; click(sim1.node); return
        }
        if (sim2 != null && !sim2.checked && want2) {
            Log.d(TAG, "ACTIVE SIM 2"); toast("J'active SIM 2…"); clickBudget--; click(sim2.node); return
        }
        // 2) DÉSACTIVER ce qui doit l'être
        if (sim1 != null && sim1.checked && !want1) {
            Log.d(TAG, "COUPE SIM 1"); toast("Je coupe SIM 1…"); clickBudget--; click(sim1.node); return
        }
        if (sim2 != null && sim2.checked && !want2) {
            Log.d(TAG, "COUPE SIM 2"); toast("Je coupe SIM 2…"); clickBudget--; click(sim2.node); return
        }

        // Tout est déjà comme voulu -> on ferme
        Log.d(TAG, "état atteint -> fermeture")
        toast("SIM réglée : ${label(mode)}")
        performGlobalAction(GLOBAL_ACTION_BACK)
        clear()
    }

    private fun desiredStates(mode: SimMode): Pair<Boolean, Boolean> = when (mode) {
        SimMode.PERSONAL_ONLY -> Pair(true, false)     // SIM 1 seule
        SimMode.PROFESSIONAL_ONLY -> Pair(false, true) // SIM 2 seule
        SimMode.DUAL_MODE -> Pair(true, true)          // les 2
        SimMode.UNKNOWN -> Pair(true, true)
    }

    // -------- Recherche par ligne SIM --------

    private data class Checkable(val node: AccessibilityNodeInfo, val checked: Boolean, val top: Int)

    /** Trouve l'interrupteur de la ligne « SIM <n> » (ou d'une ligne renommée contenant ce texte). */
    private fun findSimToggle(root: AccessibilityNodeInfo, slot: Int): Checkable? {
        val labels = listOf("SIM $slot", "SIM$slot", "Carte SIM $slot")
        val labelNode = findNodeByAnyText(root, labels) ?: return null
        // Remonte jusqu'à un ancêtre contenant un interrupteur
        var node: AccessibilityNodeInfo? = labelNode
        var hops = 0
        while (node != null && hops < 6) {
            val chk = firstCheckableIn(node)
            if (chk != null) return chk
            node = node.parent
            hops++
        }
        return null
    }

    private fun firstCheckableIn(root: AccessibilityNodeInfo): Checkable? {
        val q = ArrayDeque<AccessibilityNodeInfo>(); q.add(root); var v = 0
        while (q.isNotEmpty() && v < 200) {
            val n = q.removeFirst(); v++
            if (isToggle(n)) {
                val r = Rect(); n.getBoundsInScreen(r)
                return Checkable(n, n.isChecked, r.top)
            }
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
        return null
    }

    private fun findAllCheckables(root: AccessibilityNodeInfo): List<Checkable> {
        val res = mutableListOf<Checkable>()
        val q = ArrayDeque<AccessibilityNodeInfo>(); q.add(root); var v = 0
        while (q.isNotEmpty() && v < 400) {
            val n = q.removeFirst(); v++
            if (isToggle(n)) { val r = Rect(); n.getBoundsInScreen(r); res.add(Checkable(n, n.isChecked, r.top)) }
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
        return res.sortedBy { it.top }
    }

    private fun isToggle(n: AccessibilityNodeInfo): Boolean {
        if (!n.isCheckable) return false
        val cls = n.className?.toString() ?: ""
        // Samsung/AOSP : Switch, SwitchCompat, CheckBox, ToggleButton — ou tout node checkable
        return cls.contains("Switch") || cls.contains("CheckBox") ||
                cls.contains("Toggle") || n.isCheckable
    }

    private fun findNodeByAnyText(root: AccessibilityNodeInfo, texts: List<String>): AccessibilityNodeInfo? {
        val q = ArrayDeque<AccessibilityNodeInfo>(); q.add(root); var v = 0
        while (q.isNotEmpty() && v < 400) {
            val n = q.removeFirst(); v++
            val t = (n.text?.toString() ?: "") + " " + (n.contentDescription?.toString() ?: "")
            if (t.isNotBlank() && texts.any { t.trim().equals(it, true) || t.contains(it, true) }) return n
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
        return null
    }

    private fun findConfirmButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val words = listOf("OK", "Activer", "Désactiver", "Confirmer", "Oui", "Continuer",
            "Turn on", "Turn off", "Enable", "Disable", "Allow", "Yes")
        val q = ArrayDeque<AccessibilityNodeInfo>(); q.add(root); var v = 0
        while (q.isNotEmpty() && v < 400) {
            val n = q.removeFirst(); v++
            val cls = n.className?.toString() ?: ""
            if (cls.contains("Button")) {
                val t = (n.text?.toString() ?: "").trim()
                if (t.isNotEmpty() && words.any { t.equals(it, true) } &&
                    (n.isClickable || n.parent?.isClickable == true)) return n
            }
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
        return null
    }

    private fun click(node: AccessibilityNodeInfo) {
        try {
            // 1) Le nœud lui-même
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            // 2) On remonte jusqu'à un ancêtre cliquable (la ligne)
            var p = node.parent
            var hops = 0
            while (p != null && hops < 5) {
                if (p.isClickable && p.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                p = p.parent
                hops++
            }
            // 3) Dernier recours : clic « brut » sur le nœud
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        } catch (_: Exception) {}
    }

    private fun captureTree(root: AccessibilityNodeInfo) {
        try {
            val sb = StringBuilder()
            sb.append("=== Capture Gestionnaire SIM (").append(Build.MANUFACTURER).append(' ')
                .append(Build.MODEL).append(", Android ").append(Build.VERSION.RELEASE).append(") ===\n")
            dump(root, 0, sb)
            val dir = getExternalFilesDir(null) ?: filesDir
            File(dir, "last_sim_tree.txt").writeText(sb.toString())
        } catch (_: Exception) {}
    }

    private fun dump(n: AccessibilityNodeInfo?, depth: Int, sb: StringBuilder) {
        n ?: return
        if (depth > 40) return
        val cls = n.className?.toString()?.substringAfterLast('.') ?: "?"
        val txt = n.text?.toString() ?: ""
        val desc = n.contentDescription?.toString() ?: ""
        val id = try { n.viewIdResourceName ?: "" } catch (_: Exception) { "" }
        sb.append("  ".repeat(depth)).append(cls)
        if (txt.isNotBlank()) sb.append(" text='").append(txt).append('\'')
        if (desc.isNotBlank()) sb.append(" desc='").append(desc).append('\'')
        if (id.isNotBlank()) sb.append(" id='").append(id.substringAfterLast('/')).append('\'')
        if (n.isCheckable) sb.append(" CHECKABLE checked=").append(n.isChecked)
        if (n.isClickable) sb.append(" clickable")
        sb.append('\n')
        for (i in 0 until n.childCount) dump(n.getChild(i), depth + 1, sb)
    }

    private fun handBack(msg: String) { clear(); toast(msg) }
    private fun clear() { pendingMode = null; handler.removeCallbacksAndMessages(null) }

    private fun label(mode: SimMode): String = when (mode) {
        SimMode.PERSONAL_ONLY -> "SIM 1"
        SimMode.DUAL_MODE -> "Les 2 SIM"
        SimMode.PROFESSIONAL_ONLY -> "SIM 2"
        SimMode.UNKNOWN -> "Inconnu"
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val TAG = "SimAccessibility"
    }
}
