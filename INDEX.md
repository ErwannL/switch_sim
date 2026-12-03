# Index du Projet - SIM Switcher

Navigation complète de tous les fichiers et dossiers du projet.

## 📚 Documentation (Lire d'Abord)

### Pour les Utilisateurs
| Fichier | Objectif | Lire si... |
|---------|----------|-----------|
| [README.md](README.md) | Vue d'ensemble générale | Vous découvrez l'app |
| [QUICKSTART.md](QUICKSTART.md) | Démarrage en 5 minutes | Vous voulez builder l'APK rapidement |
| [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md) | Installation & configuration | Vous installez l'app sur un téléphone |
| [CHANGELOG.md](CHANGELOG.md) | Historique des versions | Vous voulez connaître les changements |

### Pour les Développeurs
| Fichier | Objectif | Lire si... |
|---------|----------|-----------|
| [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) | Architecture & développement | Vous modifiez le code |
| [TESTING_GUIDE.md](TESTING_GUIDE.md) | Tests complets | Vous écrivez ou exécutez des tests |
| [BUILD_AND_SIGN.md](BUILD_AND_SIGN.md) | Build & signature | Vous generez l'APK release |

### Références Complètes
| Fichier | Objectif |
|---------|----------|
| [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) | Résumé complet du projet (~2000 lignes) |
| [INDEX.md](INDEX.md) | Ce fichier - navigation complète |

---

## 🏗️ Configuration & Build

### Gradle & Configuration
```
build.gradle.kts           # Configuration Gradle racine
settings.gradle.kts        # Paramètres du projet
gradle.properties          # Propriétés Gradle
app/build.gradle.kts       # Configuration du module app
app/proguard-rules.pro     # Règles de minification
```

### Scripts
```
gradlew.bat                # Gradle wrapper Windows
gradlew                    # Gradle wrapper Unix/Mac
gradle/wrapper/
  └─ gradle-wrapper.properties  # Configuration du wrapper
build-release.ps1          # Script automatisé de build
verify_structure.ps1       # Script de vérification
```

### Signing (Généré)
```
edf-simswitcher.keystore   # Clé de signature EDF (généré par build-release.ps1)
app/signing.properties     # Configuration de signature (généré)
app/signing.properties.template  # Template (manuel)
```

---

## 📱 Code Source Kotlin

### Managers & Utilitaires
```
app/src/main/java/com/edf/simswitcher/

manager/
  └─ SimManager.kt                # Gestion des SIM (250 lignes)
     │─ getAvailableSimCount()    # Nombre de SIM
     │─ getSimLabels()            # Labels personnalisés
     │─ getCurrentActiveMode()    # Mode actuel
     │─ getAvailableSimModes()    # Modes possibles
     └─ getAllSimDetails()        # Détails complets

util/
  ├─ Constants.kt                 # Constantes globales (60 lignes)
  │  │─ Colors EDF                # #003DA5, #FF6600
  │  │─ Action strings            # Intent actions
  │  └─ IDs & timeouts            # Configuration
  │
  ├─ OemDetector.kt               # Détection du fabricant (50 lignes)
  │  │─ getOem()                  # Samsung/Xiaomi/Google/etc.
  │  │─ isSamsung(), isXiaomi()   # Détection par OEM
  │  └─ getDeviceInfo()           # Info du device
  │
  └─ NotificationHelper.kt        # Gestion des notifications (80 lignes)
     │─ showSwitchingNotification()
     │─ showSuccessNotification()
     └─ showErrorNotification()
```

### Services Android
```
service/
  ├─ SimSwitchService.kt          # Orchestration (200 lignes)
  │  │─ onHandleIntent()          # Traite les intents
  │  │─ openSimSettings()         # Ouvre Settings
  │  │─ isAccessibilityServiceEnabled()
  │  └─ waitForSettingsClosure()  # Attendre la fermeture
  │
  └─ SimAccessibilityService.kt   # Automatisation UI (350 lignes)
     │─ onAccessibilityEvent()    # Écoute les changements
     │─ performSimSwitch()        # Exécute le switching
     ├─ switchSimSamsung()        # Logique Samsung
     ├─ switchSimXiaomi()         # Logique Xiaomi
     ├─ switchSimPixel()          # Logique Google
     ├─ switchSimOnePlus()        # Logique OnePlus
     ├─ switchSimGeneric()        # Fallback générique
     └─ findNodesByText()         # Cherche UI nodes
```

### Widget & Receivers
```
widget/
  └─ SimWidgetProvider.kt         # Widget UI (280 lignes)
     │─ onUpdate()                # Mise à jour du widget
     │─ updateAppWidget()         # Détection SIM et UI
     ├─ setupButton()             # Style des boutons
     └─ getPendingIntent()        # Intent au clic

receiver/
  └─ SimSwitchBroadcastReceiver.kt # Réception broadcasts (30 lignes)
     └─ onReceive()               # Traite SWITCH_SIM action
```

### Enums & Data Classes
```
Fichiers Kotlin (voir imports):
  ├─ SimMode enum
  │  ├─ PERSONAL_ONLY
  │  ├─ DUAL_MODE
  │  ├─ PROFESSIONAL_ONLY
  │  └─ UNKNOWN
  │
  └─ SimDetail data class
     ├─ simSlot: Int
     ├─ displayName: String
     ├─ subscriptionId: Int
     ├─ iccId: String
     ├─ mcc: Int
     └─ mnc: Int
```

---

## 🎨 Ressources Android

### Layouts XML
```
res/layout/
  └─ widget_sim_switcher.xml      # Layout principal (40 lignes)
     ├─ txt_current_mode          # Texte d'état
     ├─ btn_personal              # Bouton Personnel
     ├─ btn_dual                  # Bouton Dual
     └─ btn_professional          # Bouton Professionnel
```

### Drawables
```
res/drawable/
  ├─ btn_widget_inactive.xml      # Style bouton inactif
  ├─ ic_launcher.xml              # Icône adaptive
  ├─ ic_launcher_foreground.xml   # Foreground icône
  └─ ic_launcher_background.xml   # Background color
```

### Values (Ressources)
```
res/values/
  ├─ colors.xml                   # Couleurs EDF
  │  ├─ edf_blue: #003DA5
  │  ├─ edf_orange: #FF6600
  │  ├─ gray_inactive: #E0E0E0
  │  └─ ...
  │
  ├─ strings.xml                  # Textes localisés
  │  ├─ app_name
  │  ├─ widget_personal/dual/pro
  │  ├─ msg_*_activated
  │  └─ err_*
  │
  ├─ dimens.xml                   # Dimensions
  │  ├─ widget_min_width: 250dp
  │  ├─ button_height: 48dp
  │  └─ spacing_*
  │
  ├─ styles.xml                   # Styles & thèmes
  │  ├─ Theme.SIMSwitcher
  │  └─ WidgetButton
  │
  └─ ic_launcher_background.xml   # Couleur fond icône
```

### XML Configuration
```
res/xml/
  ├─ sim_widget_provider_info.xml # Configuration du widget
  │  ├─ minWidth: 250dp
  │  ├─ minHeight: 40dp
  │  ├─ updatePeriodMillis: 1800000
  │  └─ targetCellWidth: 4
  │
  └─ accessibility_service_config.xml  # Config service
     ├─ accessibilityEventTypes
     ├─ accessibilityFeedbackType
     └─ notificationTimeout
```

---

## 🧪 Tests

### Unit Tests (JVM)
```
src/test/java/com/edf/simswitcher/

manager/
  └─ SimManagerTest.kt            # Tests SimManager (~50 lignes)
     ├─ testGetSimLabels_ReturnsFallbackWhenNoSimsDetected()
     ├─ testIsSingleSimPhone_ReturnsTrueWhenOnlyOneSimPresent()
     ├─ testGetAvailableSimModes_DualSimPhone()
     └─ testIsDualSimCapable_ReturnsTrue()

util/
  └─ OemDetectorTest.kt           # Tests OemDetector (~40 lignes)
     ├─ testOemDetectorReturnsNonNull()
     ├─ testDeviceInfoReturnsValidString()
     └─ testOemDetectionMethods()
```

### Instrumentation Tests (Android)
```
src/androidTest/java/com/edf/simswitcher/

widget/
  └─ SimWidgetProviderTest.kt     # Tests Widget (~60 lignes)
     ├─ testWidgetProviderInitializes()
     ├─ testOnUpdate()
     └─ testOnReceive()
```

---

## 📋 Android Manifest

```
app/src/main/AndroidManifest.xml  (~90 lignes)

Permissions:
  ├─ READ_PHONE_STATE              # Lire les SIM
  ├─ CHANGE_NETWORK_STATE          # Changer mode SIM
  ├─ BIND_ACCESSIBILITY_SERVICE    # Accessibilité
  ├─ POST_NOTIFICATIONS            # Notifications
  ├─ ACCESS_FINE_LOCATION          # Optionnel (futur)
  └─ INTERNET                      # Optionnel (logs futur)

Components:
  ├─ <receiver> SimWidgetProvider  # Widget provider
  ├─ <receiver> SimSwitchBroadcastReceiver
  ├─ <service> SimSwitchService
  └─ <service> SimAccessibilityService

Meta-data:
  ├─ android.appwidget.provider
  └─ android.accessibilityservice
```

---

## 🔍 Fichiers Utilitaires

### Git
```
.gitignore                         # Fichiers à ignorer
                                  (keystore, build/, IDE files)
```

### Scripts PowerShell
```
verify_structure.ps1               # Vérifier la structure
build-release.ps1                  # Build & sign automatisé
```

---

## 📊 Statistiques du Projet

### Lignes de Code
```
Kotlin Source:           ~1,300 lignes
- SimManager:              250
- SimAccessibilityService: 350
- SimSwitchService:        200
- SimWidgetProvider:       280
- Tests:                   200
- Utilities:               ~220

XML Resources:           ~300 lignes
- Layouts:                 40
- Drawables:               40
- Values:                  150
- Configuration:           70

Build/Config:            ~400 lignes

Documentation:           ~3,500 lignes
```

### Fichiers
```
Total:                    ~50 fichiers
- Kotlin:                 8 fichiers
- Tests:                  3 fichiers
- XML:                    12 fichiers
- Documentation:          8 fichiers
- Configuration:          6 fichiers
- Scripts:                2 fichiers
- Other:                  5 fichiers
```

---

## 🚀 Workflow Typique

### Développement
1. Éditer code Kotlin
2. Écrire tests
3. Build: `./gradlew.bat assembleDebug`
4. Installer: `adb install app-release.apk`
5. Tester sur device

### Avant Déploiement
1. Vérifier structure: `./verify_structure.ps1`
2. Exécuter tests: `./gradlew.bat test`
3. Build release: `./build-release.ps1`
4. Tester APK: voir TESTING_GUIDE.md
5. Signer & distribuer: voir BUILD_AND_SIGN.md

### Maintenance
1. Mettre à jour CHANGELOG.md
2. Incrémenter version dans build.gradle.kts
3. Créer nouvelle release APK
4. Distribuer via EDF Package Manager

---

## 📌 Points d'Entrée Clés

Pour modifier l'app, commencer par:

1. **Widget UI**: `widget/SimWidgetProvider.kt:updateAppWidget()`
2. **Logique SIM**: `manager/SimManager.kt:getCurrentActiveMode()`
3. **Automation**: `service/SimAccessibilityService.kt:performSimSwitch()`
4. **Notifications**: `util/NotificationHelper.kt:showSuccessNotification()`
5. **Couleurs**: `res/values/colors.xml`
6. **Permissions**: `app/src/main/AndroidManifest.xml`

---

## ✅ Checklist Utilisation

### Pour les Utilisateurs
- [ ] Lire README.md
- [ ] Suivre INSTALLATION_GUIDE.md
- [ ] Activer Accessibility Service
- [ ] Ajouter widget
- [ ] Tester les 3 boutons

### Pour les Développeurs
- [ ] Lire DEVELOPER_GUIDE.md
- [ ] Cloner le projet
- [ ] Exécuter verify_structure.ps1
- [ ] Modifier code
- [ ] Écrire tests
- [ ] Build & tester

### Pour les Ops/DevOps
- [ ] Lire BUILD_AND_SIGN.md
- [ ] Exécuter build-release.ps1
- [ ] Vérifier signature
- [ ] Tester APK
- [ ] Distribuer via EDF

---

## 🔗 Liens Utiles

- **GitHub**: [À ajouter]
- **Slack**: [À ajouter]
- **Documentation EDF**: [À ajouter]
- **Issue Tracker**: [À ajouter]

---

**Dernière mise à jour**: 30 Juin 2026  
**Version**: 1.0.0  
**Statut**: ✅ Production Ready
