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
import androidx.core.content.ContextCompat
import com.test.simswitch.manager.SimManager
import com.test.simswitch.manager.SimMode
import com.test.simswitch.manager.SwitchLogic
import com.test.simswitch.util.Constants
import com.test.simswitch.widget.SimWidgetProvider
import java.io.File

/**
 * Bascule AUTOMATIQUE de la SIM, ciblée par LIGNE (« SIM 1 » / « SIM 2 »).
 *
 * Le Gestionnaire SIM Samsung contient plusieurs interrupteurs (SIM 1, SIM 2,
 * « Basculement données »…). On ne se fie donc jamais à la position : on trouve
 * le libellé de la ligne, puis l'UNIQUE interrupteur de cette ligne.
 *
 * RÈGLE D'OR : au moindre doute, on rend la main à l'utilisateur.
 *  - Interrupteur d'une SIM introuvable ou ambigu      -> on rend la main
 *  - Budget de clics épuisé (4) ou trop d'analyses (25) -> on rend la main
 *  - 15 s écoulées                                     -> on rend la main
 *  - Trop de changements d'écran (> 8 en 3 s)          -> on rend la main
 *  - L'utilisateur clique lui-même                     -> mode manuel
 *  - Un bouton de confirmation n'est cliqué QUE juste après notre propre clic.
 */
class SimAccessibilityService : AccessibilityService() {

    // Tout s'exécute sur le fil principal (événements + Handler) : pas de concurrence.
    private var pendingMode: SimMode? = null
    private var requestTime = 0L
    private var clickBudget = MAX_CLICKS
    private var scanCount = 0
    private var lastScanAt = 0L
    private var lastOwnClickAt = 0L
    private var captured = false
    private var missCount = 0
    private val windowChanges = ArrayDeque<Long>()

    private val handler = Handler(Looper.getMainLooper())

    private val armReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Constants.ARM_AUTO_ACTION) return
            val mode = SwitchLogic.parseMode(intent.getStringExtra(Constants.SIM_MODE_EXTRA)) ?: return
            startAuto(mode)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                    AccessibilityEvent.TYPE_VIEW_CLICKED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 100
        }
        // NON exporté sur TOUTES les versions d'Android : seule notre app peut armer l'auto.
        ContextCompat.registerReceiver(
            this, armReceiver, IntentFilter(Constants.ARM_AUTO_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onDestroy() {
        clear()
        try { unregisterReceiver(armReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onInterrupt() {
        clear()
    }

    private fun startAuto(mode: SimMode) {
        clear()
        Log.d(TAG, "startAuto($mode)")
        pendingMode = mode
        requestTime = SystemClock.uptimeMillis()
        clickBudget = MAX_CLICKS
        scanCount = 0
        lastScanAt = 0L
        lastOwnClickAt = 0L
        captured = false
        missCount = 0
        windowChanges.clear()
        toast("AUTO : ${SwitchLogic.label(mode)}")

        // Analyses programmées : certains écrans (Compose) émettent peu d'événements.
        for (delay in longArrayOf(1200, 2400, 3800, 5500)) {
            handler.postDelayed({ processStep() }, delay)
        }
        // Arrêt garanti, même si plus aucun événement n'arrive.
        handler.postDelayed({
            if (pendingMode != null) handBack("Temps écoulé : à toi de jouer")
        }, TIMEOUT_MS)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        pendingMode ?: return
        val now = SystemClock.uptimeMillis()

        if (now - requestTime > TIMEOUT_MS) { handBack("Temps écoulé : à toi de jouer"); return }

        val pkg = event.packageName?.toString() ?: ""
        if (pkg == packageName) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                // Un clic qui ne vient pas de nous = l'utilisateur reprend la main.
                if (now - requestTime > 900 && now - lastOwnClickAt > OWN_CLICK_WINDOW_MS) {
                    handBack("Mode manuel : à toi de jouer")
                }
                return
            }
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // Disjoncteur : trop de changements d'écran = quelque chose tourne mal.
                windowChanges.addLast(now)
                while (windowChanges.isNotEmpty() && now - windowChanges.first() > 3000) {
                    windowChanges.removeFirst()
                }
                if (windowChanges.size > 8) { handBack("Écran instable : j'arrête, à toi de jouer"); return }
            }
        }

        if (now - lastScanAt < 350) return
        lastScanAt = now
        if (++scanCount > MAX_SCANS) { handBack("Trop d'étapes : à toi de jouer"); return }

        handler.postDelayed({ processStep() }, 400)
    }

    private fun processStep() {
        val mode = pendingMode ?: return
        if (SystemClock.uptimeMillis() - requestTime > TIMEOUT_MS) { handBack("Temps écoulé : à toi de jouer"); return }
        if (clickBudget <= 0) { handBack("Étapes épuisées : à toi de jouer"); return }

        val root = rootInActiveWindow ?: return
        val rootPkg = root.packageName?.toString() ?: ""
        if (rootPkg == packageName) return

        // 1) Confirmation : UNIQUEMENT juste après notre propre clic.
        val now = SystemClock.uptimeMillis()
        if (lastOwnClickAt > 0 && now - lastOwnClickAt < CONFIRM_WINDOW_MS) {
            findConfirmButton(root)?.let {
                Log.d(TAG, "confirmation détectée : clic")
                toast("Confirmation…")
                click(it)
                return
            }
        }

        // Juste après notre clic, l'interrupteur peut encore afficher l'ancien état :
        // on attend qu'il se mette à jour, sinon on le recliquerait (et annulerait la bascule).
        if (lastOwnClickAt > 0 && now - lastOwnClickAt < SETTLE_MS) {
            handler.postDelayed({ processStep() }, SETTLE_MS - (now - lastOwnClickAt) + 100)
            return
        }

        val simManager = SimManager(this)
        val labels1 = slotLabels(1, simManager.displayNameForSlot(0), simManager.displayNameForSlot(1))
        val labels2 = slotLabels(2, simManager.displayNameForSlot(1), simManager.displayNameForSlot(0))

        // L'écran SIM est reconnu par son CONTENU (le Gestionnaire SIM Samsung
        // n'est pas forcément dans un paquet « settings »). Sinon on attend
        // (l'écran est peut-être encore en cours d'ouverture ; le délai de 15 s protège).
        val hasRowLabels = findLabelNodes(root, labels1 + labels2).isNotEmpty()
        if (!hasRowLabels) {
            if (!captured && findLabelNodes(root, SIM_SCREEN_HINTS).isNotEmpty()) {
                captureTree(root); captured = true
            }
            Log.d(TAG, "lignes SIM pas encore visibles (paquet $rootPkg) : attente")
            return
        }

        if (!captured) { captureTree(root); captured = true }

        // 2) Interrupteurs par ligne SIM.
        val sw1 = findSimToggle(root, labels1)
        val sw2 = findSimToggle(root, labels2)
        Log.d(TAG, "sw1=${sw1?.checked} sw2=${sw2?.checked}")

        if (sw1 == null || sw2 == null || sw1.bounds == sw2.bounds) {
            // Pas de repli « au hasard » : il pourrait couper les données mobiles.
            // On laisse une chance à l'écran de finir de s'afficher, puis on rend la main.
            if (++missCount >= MAX_MISSES) {
                handBack("Je ne trouve pas clairement les interrupteurs SIM : à toi de jouer")
            }
            return
        }
        missCount = 0

        applyDesired(sw1, sw2, mode)
    }

    /**
     * Un seul changement par passage (nouvelle analyse ensuite).
     * ORDRE : on ACTIVE d'abord, on DÉSACTIVE ensuite. Sinon Samsung refuse
     * (« au moins une carte SIM doit être activée »).
     */
    private fun applyDesired(sim1: Toggle, sim2: Toggle, mode: SimMode) {
        val (want1, want2) = SwitchLogic.desiredStates(mode) ?: run { handBack("Mode inconnu"); return }

        when {
            want1 && !sim1.checked -> { toast("J'active la SIM 1…"); click(sim1.node) }
            want2 && !sim2.checked -> { toast("J'active la SIM 2…"); click(sim2.node) }
            !want1 && sim1.checked -> { toast("Je coupe la SIM 1…"); click(sim1.node) }
            !want2 && sim2.checked -> { toast("Je coupe la SIM 2…"); click(sim2.node) }
            else -> {
                Log.d(TAG, "état atteint : fermeture")
                performGlobalAction(GLOBAL_ACTION_BACK)
                handBack("SIM réglée : ${SwitchLogic.label(mode)}")
            }
        }
    }

    // ------------------------------------------------------ recherche ----

    private data class Toggle(val node: AccessibilityNodeInfo, val checked: Boolean, val bounds: Rect)

    /** Libellés possibles de la ligne d'une SIM : « SIM n », et son nom s'il est unique. */
    private fun slotLabels(slot: Int, ownName: String?, otherName: String?): List<String> {
        val res = mutableListOf("SIM $slot", "SIM$slot", "Carte SIM $slot")
        if (!ownName.isNullOrBlank() && !ownName.equals(otherName, ignoreCase = true) &&
            !ownName.startsWith("SIM", ignoreCase = true)
        ) res.add(ownName)
        return res
    }

    /**
     * Trouve l'interrupteur de la ligne d'une SIM. On remonte depuis le libellé
     * jusqu'au premier ancêtre qui contient un interrupteur. S'il en contient
     * PLUSIEURS, la ligne est ambiguë : on n'en prend aucun.
     */
    private fun findSimToggle(root: AccessibilityNodeInfo, labels: List<String>): Toggle? {
        for (labelNode in findLabelNodes(root, labels)) {
            var node: AccessibilityNodeInfo? = labelNode
            var hops = 0
            while (node != null && hops < 6) {
                val toggles = togglesIn(node, limit = 2)
                if (toggles.size == 1) return toggles[0]
                if (toggles.size > 1) break
                node = node.parent
                hops++
            }
        }
        return null
    }

    /** Nœuds dont le texte correspond à un libellé ; correspondances exactes d'abord. */
    private fun findLabelNodes(root: AccessibilityNodeInfo, labels: List<String>): List<AccessibilityNodeInfo> {
        val scored = mutableListOf<Pair<Int, AccessibilityNodeInfo>>()
        bfs(root, 400) { n ->
            val best = listOfNotNull(n.text?.toString(), n.contentDescription?.toString())
                .maxOfOrNull { t -> labels.maxOf { SwitchLogic.labelMatchScore(t, it) } } ?: 0
            if (best > 0) scored.add(best to n)
        }
        return scored.sortedByDescending { it.first }.map { it.second }
    }

    private fun togglesIn(root: AccessibilityNodeInfo, limit: Int): List<Toggle> {
        val res = mutableListOf<Toggle>()
        bfs(root, 200) { n ->
            if (res.size < limit && n.isCheckable) {
                val r = Rect(); n.getBoundsInScreen(r)
                res.add(Toggle(n, n.isChecked, r))
            }
        }
        return res
    }

    private fun findConfirmButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var found: AccessibilityNodeInfo? = null
        bfs(root, 400) { n ->
            if (found != null) return@bfs
            val cls = n.className?.toString() ?: ""
            val t = n.text?.toString()?.trim() ?: ""
            if (cls.contains("Button") && t.isNotEmpty() &&
                CONFIRM_WORDS.any { t.equals(it, ignoreCase = true) } &&
                (n.isClickable || n.parent?.isClickable == true)
            ) found = n
        }
        return found
    }

    private inline fun bfs(root: AccessibilityNodeInfo, max: Int, visit: (AccessibilityNodeInfo) -> Unit) {
        val q = ArrayDeque<AccessibilityNodeInfo>()
        q.add(root)
        var visited = 0
        while (q.isNotEmpty() && visited < max) {
            val n = q.removeFirst()
            visited++
            visit(n)
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
    }

    private fun click(node: AccessibilityNodeInfo) {
        clickBudget--
        lastOwnClickAt = SystemClock.uptimeMillis()
        try {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            var p = node.parent
            var hops = 0
            while (p != null && hops < 5) {
                if (p.isClickable && p.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                p = p.parent
                hops++
            }
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        } catch (_: Exception) {
        }
    }

    // ------------------------------------------------------- capture ----

    /** Capture de l'arborescence de l'écran SIM, en stockage INTERNE privé (pour la calibration). */
    private fun captureTree(root: AccessibilityNodeInfo) {
        try {
            val sb = StringBuilder()
            sb.append("=== Capture Gestionnaire SIM (").append(Build.MANUFACTURER).append(' ')
                .append(Build.MODEL).append(", Android ").append(Build.VERSION.RELEASE).append(") ===\n")
            dump(root, 0, sb)
            File(filesDir, Constants.CAPTURE_FILE).writeText(sb.toString())
        } catch (_: Exception) {
        }
    }

    private fun dump(n: AccessibilityNodeInfo?, depth: Int, sb: StringBuilder) {
        n ?: return
        if (depth > 40 || sb.length > 200_000) return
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

    // --------------------------------------------------------- outils ----

    /** Arrête tout, prévient l'utilisateur et met le widget à jour. */
    private fun handBack(msg: String) {
        clear()
        toast(msg)
        // Laisse au système le temps de mettre à jour les SIM avant de rafraîchir le widget.
        handler.postDelayed({ SimWidgetProvider.refreshAll(this) }, 1500)
    }

    private fun clear() {
        pendingMode = null
        handler.removeCallbacksAndMessages(null)
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val TAG = "SimAccessibility"
        private const val TIMEOUT_MS = 15_000L
        private const val MAX_CLICKS = 4          // 2 interrupteurs + 2 confirmations au maximum
        private const val MAX_SCANS = 25
        private const val MAX_MISSES = 3
        private const val SETTLE_MS = 1_500L
        private const val OWN_CLICK_WINDOW_MS = 1_000L
        private const val CONFIRM_WINDOW_MS = 5_000L

        private val SIM_SCREEN_HINTS = listOf(
            "Cartes SIM", "Gestionnaire SIM", "Carte SIM", "SIM cards",
            "SIM card manager", "SIMs", "Gérer les cartes SIM"
        )
        private val CONFIRM_WORDS = listOf(
            "OK", "Activer", "Désactiver", "Confirmer", "Oui", "Continuer",
            "Turn on", "Turn off", "Enable", "Disable", "Allow", "Yes"
        )
    }
}
