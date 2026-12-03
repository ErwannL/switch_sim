# Developer Guide - SIM Switcher

Guide complet pour les développeurs travaillant sur le projet SIM Switcher.

## 🛠️ Setup Initial

### 1. Prérequis

- **Android Studio**: 2023.1 ou plus récent
- **JDK**: 11 ou 17
- **Android SDK**: 26-34
- **Gradle**: 8.2+

### 2. Installation de l'Environnement

```bash
# Cloner le repo (ou extraire les fichiers)
git clone <repo-url>
cd SIMSwitcher

# Ouvrir dans Android Studio
# File > Open > Sélectionner le dossier SIMSwitcher
```

### 3. Configuration Gradle

Le projet utilise Gradle Wrapper:
```bash
# Windows
./gradlew.bat assembleDebug

# macOS/Linux
./gradlew assembleDebug
```

## 📁 Architecture du Code

### Couches

```
UI Layer (Widget)
    ↓
Business Layer (Service)
    ↓
Manager Layer (SimManager)
    ↓
System Layer (Accessibility Service, Settings)
```

### Packages

- **`manager/`**: Logique métier (SimManager)
  - Lecture des SIM
  - Détection du mode actuel
  - Gestion des labels

- **`service/`**: Services Android
  - `SimSwitchService`: Orchestration du switching
  - `SimAccessibilityService`: Automatisation UI

- **`widget/`**: Widget UI
  - `SimWidgetProvider`: Logique du widget
  - Layouts et drawables associés

- **`receiver/`**: Broadcast receivers
  - `SimSwitchBroadcastReceiver`: Réception des commandes du widget

- **`util/`**: Utilitaires
  - `Constants`: Constantes globales
  - `OemDetector`: Détection du fabricant
  - `NotificationHelper`: Gestion des notifications

## 🧪 Tests

### Émulateur Android

#### Créer un AVD avec Dual SIM

```bash
# Via Android Studio
1. Tools > AVD Manager
2. Create Virtual Device
3. Sélectionner Pixel 4 ou autre modèle
4. Sélectionner API 26+ (API 30+ recommandé)
5. Finish
6. Éditer la config: .android/avd/Pixel_4_API_30.avd/config.ini

# Ajouter:
hw.dualSimCard=yes
hw.simCard=dual
```

#### Lancer un test

```bash
# Installer l'APK
./gradlew installDebug

# Lancer l'émulateur
emulator -avd Pixel_4_API_30

# Voir les logs
adb logcat com.edf.simswitcher:* *:E
```

### Tests Manuels

#### 1. Détection des SIM

```kotlin
// Dans SimManager.kt - Tester:
val count = simManager.getAvailableSimCount()
val labels = simManager.getSimLabels()
val mode = simManager.getCurrentActiveMode()

// Logs:
Log.d(TAG, "SIM Count: $count")
Log.d(TAG, "Labels: $labels")
Log.d(TAG, "Current Mode: $mode")
```

#### 2. Accessibility Service

```bash
# Vérifier que le service est activé
adb shell settings get secure enabled_accessibility_services

# Devrait afficher:
# com.edf.simswitcher/.service.SimAccessibilityService

# Voir les events d'accessibilité
adb logcat AccessibilityManagerService:*
```

#### 3. Widget Updates

```kotlin
// Forcer une mise à jour du widget
val appWidgetManager = AppWidgetManager.getInstance(context)
appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.btn_personal)
```

## 🎯 Ajouter Support OEM

### Exemple: Support OnePlus

1. **Ajouter la détection dans OemDetector.kt**:

```kotlin
fun isOnePlus(): Boolean {
    val oem = Build.MANUFACTURER.lowercase()
    return oem.contains("oneplus")
}
```

2. **Ajouter la logique dans SimAccessibilityService.kt**:

```kotlin
private fun performSimSwitch(mode: SimMode) {
    val root = rootInActiveWindow ?: return

    when {
        // ... autres OEM ...
        OemDetector.isOnePlus() -> switchSimOnePlus(root, mode)
    }
}

private fun switchSimOnePlus(root: AccessibilityNodeInfo, mode: SimMode) {
    try {
        // OnePlus utilise une structure similaire à Stock
        val nodes = findNodesByText(root, "SIM")
        nodes.forEach { performClick(it, mode) }
    } catch (e: Exception) {
        logError("OnePlus switch failed: ${e.message}")
        switchSimGeneric(root, mode)
    }
}
```

3. **Tester sur un appareil OnePlus ou émulateur**:
- Installer l'APK
- Activer Accessibility Service
- Cliquer sur un bouton du widget
- Vérifier les logs: `adb logcat com.edf.simswitcher:*`

## 🐛 Debugging

### Logs Utiles

```bash
# Tous les logs de l'app
adb logcat com.edf.simswitcher:* *:E

# Logs de l'Accessibility Service
adb logcat AccessibilityManagerService:* *:E

# Logs des Settings
adb logcat Settings:* *:E

# Logs du Telephony
adb logcat TelephonyManager:* *:E
```

### Breakpoints dans Android Studio

1. Cliquer sur la ligne à debugger
2. Ouvrir le menu Debug: `Shift + F9` (Windows) ou `Control + D` (Mac)
3. Examiner les variables dans le panneau Variables
4. Step over: `F10`, Step into: `F11`

### Profiling

```bash
# Profiler l'app en direct
./gradlew installDebug
adb shell am profile start --sampling 1000 com.edf.simswitcher
# Utiliser l'app
adb shell am profile stop
adb pull /data/anr/method_trace_PID.trace
```

## 🔄 Cycle de Développement

### 1. Feature Branch

```bash
git checkout -b feature/my-feature
```

### 2. Code & Test

```bash
# Build debug
./gradlew assembleDebug

# Run tests
./gradlew test
```

### 3. Code Review

```bash
git push origin feature/my-feature
# Créer un Pull Request
```

### 4. Merge & Release

```bash
# Build release
./gradlew assembleRelease

# Signer l'APK (voir signing.properties)
```

## 📦 Build Release

### 1. Générer le Keystore

```bash
keytool -genkey -v -keystore edf-simswitcher.keystore \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias simswitcher \
  -keypass $PASSWORD \
  -storepass $PASSWORD
```

### 2. Configurer signing.properties

```properties
storeFile=/path/to/edf-simswitcher.keystore
storePassword=your_password
keyAlias=simswitcher
keyPassword=your_password
```

### 3. Builder l'APK Release

```bash
./gradlew assembleRelease
```

L'APK sortie: `app/build/outputs/apk/release/app-release.apk`

### 4. Vérifier la Signature

```bash
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
```

## 🔧 Modifications Courantes

### Ajouter une Nouvelle Permission

1. Ajouter dans `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.YOUR_PERMISSION" />
```

2. Si runtime permission requise (SDK 23+):
```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
    if (checkSelfPermission(Manifest.permission.YOUR_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
        requestPermissions(arrayOf(Manifest.permission.YOUR_PERMISSION), REQUEST_CODE)
    }
}
```

### Changer les Couleurs EDF

1. Éditer `res/values/colors.xml`
2. Mettre à jour `Constants.kt`
3. Mettre à jour les drawables

### Ajouter une Notification

```kotlin
val notifHelper = NotificationHelper(context)
notifHelper.showSuccessNotification("Message de succès")
```

## 📋 Checklist de Déploiement

- [ ] Tests sur 3+ appareils réels
- [ ] Tests sur émulateur (API 26, 30, 34)
- [ ] Vérification des logs (aucune erreur)
- [ ] Vérification des permissions
- [ ] Build release généré et signé
- [ ] APK testé avant distribution
- [ ] Guide d'installation fourni
- [ ] Documentation mise à jour

## 🚨 Erreurs Courantes

### "Unable to read manifest from APK"
**Cause**: APK non signée ou mal formée
**Solution**: 
```bash
# Reconstruire
./gradlew clean assembleRelease
```

### "Accessibility Service not binding"
**Cause**: Permissions incorrectes dans AndroidManifest
**Solution**: Vérifier que le service a `android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"`

### "Settings not opening"
**Cause**: Intent incorrect ou permissions manquantes
**Solution**: Utiliser `Intent(Settings.ACTION_SETTINGS)` avec flags `FLAG_ACTIVITY_NEW_TASK`

### Crashes en Accessibility Service
**Cause**: Null pointer ou node fermé
**Solution**: 
```kotlin
val root = rootInActiveWindow ?: return
val child = root.getChild(i) ?: continue
```

## 📚 Ressources

- [Android Developer Docs](https://developer.android.com/)
- [Accessibility Service Guide](https://developer.android.com/guide/topics/ui/accessibility-services)
- [Telephony Docs](https://developer.android.com/reference/android/telephony)

---

**Dernière mise à jour**: Juin 2026
