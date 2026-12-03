# SIM Switcher - EDF APK Widget

Une application Android permettant de switcher rapidement entre les modes SIM Personnel, Dual et Professionnel pour les employés d'EDF du CNPE du Bugey.

## 📋 Spécifications

- **Package Name**: `com.edf.simswitcher`
- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 34+ (Android 14+)
- **Version**: 1.0.0

## 🎯 Fonctionnalités

### Widget Android
- Widget 3-boutons (Personnel/Dual/Professionnel)
- Détection automatique des SIM et de leur mode actuel
- Indicateur visuel du mode actif
- Branding couleurs EDF (bleu #003DA5, orange #FF6600)

### Logique de Switching
- Utilise l'Accessibility Service pour naviguer dans Settings
- Compatible multi-OEM (Samsung, Xiaomi, Google Pixel, OnePlus, Oppo, Huawei)
- Feedback utilisateur: Toast, notifications, son de confirmation

### Gestion des Erreurs
- Détection de l'Accessibility Service (notification si désactivé)
- Gestion des téléphones monoSIM
- Timeouts et fallbacks génériques

## 📁 Structure du Projet

```
SIMSwitcher/
├── app/
│   ├── src/main/
│   │   ├── java/com/edf/simswitcher/
│   │   │   ├── manager/
│   │   │   │   └── SimManager.kt          # Gestion des SIM
│   │   │   ├── service/
│   │   │   │   ├── SimSwitchService.kt    # Orchestration
│   │   │   │   └── SimAccessibilityService.kt  # Automatisation UI
│   │   │   ├── widget/
│   │   │   │   └── SimWidgetProvider.kt   # Widget UI
│   │   │   ├── receiver/
│   │   │   │   └── SimSwitchBroadcastReceiver.kt
│   │   │   └── util/
│   │   │       ├── Constants.kt
│   │   │       ├── OemDetector.kt
│   │   │       └── NotificationHelper.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   ├── values/
│   │   │   └── xml/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 🚀 Build & Déploiement

### Prérequis
- Android Studio 2023.1+
- JDK 11+
- Android SDK 34

### Build Debug
```bash
./gradlew assembleDebug
```

### Build Release
```bash
./gradlew assembleRelease
```

L'APK sortie se trouve dans: `app/build/outputs/apk/release/app-release.apk`

### Signature
L'APK doit être signée avec un keystore EDF:
```bash
keytool -genkey -v -keystore edf-simswitcher.keystore -keyalg RSA -keysize 2048 -validity 10000 -alias simswitcher
```

## ⚙️ Configuration

### Permissions Requises
- `READ_PHONE_STATE`: Lire les informations des SIM
- `CHANGE_NETWORK_STATE`: Changer le mode des SIM
- `BIND_ACCESSIBILITY_SERVICE`: Accessibilité (user-granted)
- `POST_NOTIFICATIONS`: Notifications

### Activation Accessibilité (Utilisateur)
1. Paramètres > Accessibilité
2. Chercher "SIM Switcher"
3. Activer le service

## 🧪 Tests

### Configuration Émulateur
- Créer un AVD avec API 26+ et support Dual SIM
- Ajouter à `~/.android/emulator-user-dir/avd/{nom}.avd/config.ini`:
```
hw.dualSimCard=yes
```

### Points de Test
- [ ] Détection des SIM
- [ ] Changement Personnel → Dual → Pro
- [ ] Feedback utilisateur (toast/notif/son)
- [ ] Gestion des erreurs
- [ ] Compatibilité multi-OEM

## 📦 Distribution

### Installation Interne EDF
1. Signer l'APK avec le keystore EDF
2. Distribuer via package manager interne
3. Fournir guide d'activation Accessibilité

### Via Google Play (Non recommandé)
- Données sensibles du téléphone
- Accessibilité Service restreint par Google Play

## 🔐 Sécurité

- Pas de stockage de données sensibles
- Aucune transmission réseau
- Permissions minimales requises
- Code minifié en release (ProGuard)

## 📝 Notes Importantes

1. **Accessibilité obligatoire**: Protection Android native
2. **Multi-OEM**: Code adaptable pour nouveaux OEM
3. **Stabilité prioritaire**: Fonctionnalités > Complexité
4. **Logs détaillés**: Pour debug sur le terrain

## 🔧 Améliorations Futures (Phase 2)

- [ ] Geofencing auto-switch
- [ ] Planification horaire
- [ ] Historique de changements
- [ ] App companion avancée
- [ ] Intégration MDM

## 📞 Support

Pour questions ou problèmes:
- Contacter l'équipe EDF
- Inclure logs (`adb logcat`)
- Détail du téléphone (`Settings > About`)

---

**Version**: 1.0.0  
**Date**: Juin 2026  
**Auteur**: EDF - CNPE du Bugey
