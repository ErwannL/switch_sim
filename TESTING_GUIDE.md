# Testing Guide - SIM Switcher

Guide complet pour tester l'application SIM Switcher.

## 🧪 Types de Tests

### 1. Tests Unitaires (Unit Tests)

Testent la logique métier isolée.

```bash
./gradlew test
```

**Fichiers**: `app/src/test/java/**/*Test.kt`

Couvrent:
- SimManager (détection SIM, labels, modes)
- Constants (vérification des constantes)
- OemDetector (détection OEM)

### 2. Tests d'Instrumentation (Instrumentation Tests)

Testent sur un vrai device/émulateur Android.

```bash
# Préalable: Émulateur ou device connecté
adb devices

# Lancer les tests
./gradlew connectedAndroidTest
```

**Fichiers**: `app/src/androidTest/java/**/*Test.kt`

Couvrent:
- Widget Provider (mise à jour du widget)
- Broadcast Receiver (réception des intents)
- Services (démarrage et arrêt)

### 3. Tests d'Accessibilité

Tester que l'Accessibility Service fonctionne.

```bash
# Sur l'émulateur ou device:
adb shell settings put secure enabled_accessibility_services \
  com.edf.simswitcher/.service.SimAccessibilityService
```

### 4. Tests Manuels

Tests de fonctionnalités complètes par l'utilisateur.

## 🚀 Setup Émulateur

### 1. Créer un AVD Dual SIM

```bash
# Via Android Studio
Tools > Virtual Device Manager > Create Device

# Configuration recommandée:
- Device: Pixel 4 (ou autre flagship)
- API Level: 30+ (minimum 26)
- RAM: 4 GB
- Storage: 64 GB
- Dual SIM: Oui
```

### 2. Configuration Manuelle du Dual SIM

```bash
# Éditer le fichier de config de l'AVD
# Chemin: ~/.android/avd/[nom_avd]/config.ini

# Ajouter les lignes:
hw.dualSimCard=yes
hw.simCard=dual
hw.telephony.simulate_gsm=true

# Redémarrer l'émulateur
emulator -avd [nom_avd]
```

### 3. Vérifier la Configuration

```bash
# Connecter à l'émulateur
adb shell

# Vérifier les SIM
getprop ro.telephony.default_network
getprop ro.com.google.clientidbase

# Vérifier le nombre de slots SIM
getprop ro.telephony.sim.count
# Doit afficher: 2
```

## 📋 Checklist de Tests Manuels

### 1. Installation & Permissions

- [ ] APK installe sans erreur
- [ ] App se lance sans crash
- [ ] Icône et nom s'affichent correctement
- [ ] Widget peut être ajouté à l'écran d'accueil

### 2. Détection des SIM

- [ ] Bon nombre de SIM détectées
- [ ] Labels des SIM affichés correctement
- [ ] Mode actuel identifié correctement
- [ ] Sur monoSIM: seul le bouton Personnel visible

### 3. Widget UI

- [ ] Widget 3-boutons s'affiche
- [ ] Couleurs EDF appliquées correctement
- [ ] État actuel affiché en haut
- [ ] Boutons actif/inactif avec bonne couleur

### 4. Accessibility Service

- [ ] Service peut être activé dans Paramètres > Accessibilité
- [ ] Service reste actif après redémarrage
- [ ] Peut être désactivé sans problème

### 5. Switching Fonctionnel

- [ ] Cliquer "Personnel" → Personnel activé
- [ ] Cliquer "Dual" → Dual activé
- [ ] Cliquer "Professionnel" → Professionnel activé
- [ ] Toast de confirmation s'affiche
- [ ] Son de notification joué
- [ ] Settings s'ouvre et se ferme automatiquement

### 6. Feedback Utilisateur

- [ ] Toast affiche le bon message
- [ ] Notification temporaire pendant switching
- [ ] Son de confirmation audible
- [ ] Boutons désactivés pendant 2-3s après clic

### 7. Gestion des Erreurs

- [ ] Si Accessibility OFF → Notification d'erreur
- [ ] Si Settings ne s'ouvre pas → Message utilisateur
- [ ] Si switching échoue → Possibilité de réessayer
- [ ] Pas de crash en cas d'erreur

### 8. Performance

- [ ] Widget met à jour < 1s
- [ ] Switching complet < 15s
- [ ] Pas de lag en scrolling
- [ ] Pas de FPS drop observable

### 9. Compatibilité Multi-OEM

Tester sur:
- [ ] **Samsung** (One UI)
- [ ] **Xiaomi** (MIUI)
- [ ] **Google Pixel** (Stock Android)
- [ ] **OnePlus** (OxygenOS)
- [ ] **Oppo** (ColorOS)

### 10. Edge Cases

- [ ] Redémarrage lors du switching → Pas de crash
- [ ] Appel entrant pendant switching → Arrêt gracieux
- [ ] Batterie faible pendant switching → Gestion correcte
- [ ] Pas de connexion réseau → Fonctionne quand même
- [ ] Dark mode activé → Buttons lisibles

## 🔍 Logs et Debugging

### Voir les Logs

```bash
# Logs de l'app
adb logcat com.edf.simswitcher:* *:E

# Avec timestamps
adb logcat -v time com.edf.simswitcher:*

# Enregistrer dans un fichier
adb logcat com.edf.simswitcher:* > logs.txt
```

### Ajouter des Logs au Code

```kotlin
import android.util.Log

class MyClass {
    fun myMethod() {
        Log.d(TAG, "Debug message")
        Log.i(TAG, "Info message")
        Log.w(TAG, "Warning message")
        Log.e(TAG, "Error message", exception)
    }
    companion object {
        const val TAG = "MyClass"
    }
}
```

### Debugger avec Breakpoints

```kotlin
// Dans Android Studio:
1. Cliquer sur le numéro de ligne pour ajouter un breakpoint
2. Lancer: Run > Debug 'app'
3. Examiner les variables dans le panneau Debug
4. Step over (F10) ou Step into (F11)
```

## 🧩 Tests Spécifiques

### Test 1: Détection des SIM

```kotlin
// Tester que SimManager détecte correctement

// Setup
val simManager = SimManager(context)

// Test
val count = simManager.getAvailableSimCount()
val labels = simManager.getSimLabels()
val mode = simManager.getCurrentActiveMode()
val isSingleSim = simManager.isSingleSimPhone()

// Assertion
Log.d(TAG, "SIM Count: $count")
Log.d(TAG, "Labels: $labels")
Log.d(TAG, "Current Mode: $mode")
Log.d(TAG, "Is Single SIM: $isSingleSim")
```

### Test 2: Widget Update

```kotlin
// Tester que le widget se met à jour

// Setup
val appWidgetManager = AppWidgetManager.getInstance(context)
val appWidgetIds = intArrayOf(1, 2, 3)

// Test
widgetProvider.onUpdate(context, appWidgetManager, appWidgetIds)

// Vérifier: pas de crash, widget visible sur écran d'accueil
```

### Test 3: Accessibility Service

```kotlin
// Tester que le service se lance

// Setup
val intent = Intent(context, SimAccessibilityService::class.java)

// Test
context.startService(intent)

// Vérifier dans Settings > Accessibility:
// "SIM Switcher" doit être disponible et activable
```

### Test 4: Broadcast Receiver

```kotlin
// Tester que les broadcasts sont reçus

// Setup
val receiver = SimSwitchBroadcastReceiver()
val intent = Intent(Constants.SWITCH_SIM_ACTION)
intent.putExtra(Constants.SIM_MODE_EXTRA, SimMode.DUAL_MODE)

// Test
receiver.onReceive(context, intent)

// Vérifier: SimSwitchService est démarré
```

## 📊 Rapport de Test

### Template

```markdown
# Rapport de Test - SIM Switcher v1.0.0

**Date**: 2026-06-30
**Testeur**: [Nom]
**Device**: Samsung Galaxy S21 (SM-G991B), Android 13

## Résumé
- Tests passés: 42/45
- Tests échoués: 3/45
- Couverture: 85%

## Tests Unitaires
- [x] SimManager - détection SIM
- [x] OemDetector - détection Samsung
- [ ] Constants - colorEdfBlue

## Tests d'Instrumentation
- [x] Widget update
- [x] Broadcast receiver
- [ ] Accessibility service activation

## Tests Manuels
- [x] Installation APK
- [x] Activation Accessibility
- [x] Switching Personnel → Dual
- [x] Feedback utilisateur
- [ ] Switching sous batterie faible

## Bugs Trouvés
1. Toast message en anglais au lieu de français (Priority: LOW)
2. Crash lors de redémarrage pendant switching (Priority: HIGH)

## Recommandations
- Fixer bug #2 avant déploiement
- Localiser les strings en français
- Tester sur 5 autres modèles OEM

**Status**: ❌ NON APPROUVÉ (attendre correction bugs)
```

## 🚀 Automation Tests (CI/CD)

### GitHub Actions Example

```yaml
name: Test

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '11'
      
      - name: Run Unit Tests
        run: ./gradlew test
      
      - name: Build Debug APK
        run: ./gradlew assembleDebug
      
      - name: Upload Test Reports
        uses: actions/upload-artifact@v2
        if: always()
        with:
          name: test-reports
          path: app/build/reports/tests/
```

## 📈 Code Coverage

### Générer un Rapport de Coverage

```bash
./gradlew jacocoTestReport

# Ouvrir: app/build/reports/jacoco/jacocoTestReport/html/index.html
```

### Objectifs de Coverage

- **Global**: 70%+
- **SimManager**: 90%+
- **Constants**: 100%
- **Services**: 60%+ (complexe à tester)

## 🎯 Checklist Final

Avant de déployer en production:

- [ ] Tous les unit tests passent
- [ ] Tous les integration tests passent
- [ ] Aucun crash ou ANR
- [ ] Coverage > 70%
- [ ] Testé sur 5+ devices/OEM
- [ ] Rapport de test signé
- [ ] Logs exempts d'erreurs CRITICAL
- [ ] Pas de données sensibles en logs

---

**Version**: 1.0.0  
**Dernière mise à jour**: Juin 2026
