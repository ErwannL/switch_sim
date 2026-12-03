# Quick Start - SIM Switcher Build & Deploy

Guide rapide pour obtenir l'APK prêt à déployer en 5 minutes.

## ⚡ 5-Minute Build

### 1️⃣ Vérifier l'Environnement (30s)

```bash
# Vérifier Java 11+
java -version

# Vérifier Android SDK
echo %ANDROID_HOME%

# Vérifier le projet
powershell -File verify_structure.ps1
```

**Résultat attendu**: ✅ Tous les fichiers OK

### 2️⃣ Générer Keystore & APK (2 min)

```bash
# Exécuter le script automatisé
powershell -ExecutionPolicy Bypass -File build-release.ps1
```

**Résultat**: 
- `edf-simswitcher.keystore` créé
- `app/build/outputs/apk/release/app-release.apk` (~3.5 MB)

### 3️⃣ Tester l'APK (2 min)

```bash
# Installer sur device/émulateur
adb install app/build/outputs/apk/release/app-release.apk

# Vérifier dans l'app
# Paramètres > Accessibilité > Activer "SIM Switcher"
# Ajouter widget à l'écran d'accueil
# Tester les 3 boutons
```

## 📋 Fichiers Générés

| Fichier | Taille | Utilité |
|---------|--------|---------|
| `edf-simswitcher.keystore` | ~2 KB | Clé de signature (GARDER!) |
| `app/signing.properties` | ~100 B | Config de signing (PRIVÉ) |
| `app-release.apk` | 3.5 MB | APK prête à déployer |

## ⚠️ Important

### 🔐 SAUVEGARDER LE KEYSTORE
```bash
# Le keystore est ESSENTIEL pour les futures mises à jour
# Perte du keystore = Impossible de mettre à jour l'app

# Copier en lieu sûr:
copy edf-simswitcher.keystore "\\serveur-edf\archive\"
```

### 🚫 NE PAS COMMITTER
```bash
# Ne jamais committer les fichiers sensibles:
# - edf-simswitcher.keystore (clé privée)
# - app/signing.properties (mots de passe)

# Vérifier .gitignore:
cat .gitignore | grep keystore
```

## 🚀 Déploiement

### Via Package Manager EDF

```bash
# 1. Copier l'APK
copy app-release.apk "\\edf-distribution\simswitcher-v1.0.0.apk"

# 2. Créer manifest
cat > DEPLOYMENT_MANIFEST.txt << EOF
SIM Switcher v1.0.0
Date: 2026-06-30
APK: simswitcher-v1.0.0.apk
SHA256: [calculé ci-dessous]
Taille: 3.5 MB
Minimum API: 26
Target API: 34

Installation:
1. Télécharger APK
2. Installer: adb install simswitcher-v1.0.0.apk
3. Activer Accessibilité: Paramètres > Accessibilité > SIM Switcher
4. Ajouter widget à l'écran d'accueil

Support: [contact EDF]
EOF

# 3. Calculer SHA256
certutil -hashfile "app-release.apk" SHA256
# Copier le hash dans DEPLOYMENT_MANIFEST.txt
```

### Via Direct Distribution

```bash
# Envoyer l'APK directement
# - Via ShareFile EDF
# - Via email sécurisé
# - Via clé USB chiffrée

# Toujours inclure:
- app-release.apk
- INSTALLATION_GUIDE.md
- README.md
```

## 🧪 Tests Rapides

### Test Minimal (5 min)

```bash
# 1. Installer APK
adb install app-release.apk

# 2. Ouvrir Settings > Accessibilité
adb shell am start -a android.intent.action.VIEW \
  -n com.android.settings/com.android.settings.accessibility.AccessibilitySettings

# 3. Activer SIM Switcher

# 4. Tester widget
# - Appuyer sur "Personnel"
# - Appuyer sur "Dual"
# - Appuyer sur "Professionnel"

# 5. Vérifier logs
adb logcat com.edf.simswitcher:* *:E
```

### Test Complet (30 min)

Voir [TESTING_GUIDE.md](TESTING_GUIDE.md) pour la checklist complète.

## 🐛 Troubleshooting Rapide

### "Keystore already exists"
- ✅ C'est normal, il n'est pas régénéré
- ✅ Le script demande confirmation

### "APK not found"
- Vérifier: `ls app/build/outputs/apk/release/`
- Relancer: `./gradlew.bat clean assembleRelease`

### "Gradle not found"
- Vérifier: `echo %GRADLE_HOME%`
- Utiliser: `./gradlew.bat` (wrapper inclus)

### Installation échoue
```bash
# Désinstaller la version précédente
adb uninstall com.edf.simswitcher

# Réinstaller
adb install app-release.apk
```

## 📚 Liens Utiles

- **Build Détaillé**: Voir [BUILD_AND_SIGN.md](BUILD_AND_SIGN.md)
- **Installation Utilisateur**: Voir [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md)
- **Tests Complets**: Voir [TESTING_GUIDE.md](TESTING_GUIDE.md)
- **Développement**: Voir [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md)

## ✅ Checklist De Déploiement

- [ ] Structure vérifiée: `./verify_structure.ps1`
- [ ] APK buildée: `./build-release.ps1`
- [ ] APK testée sur émulateur
- [ ] APK testée sur 3+ devices réels
- [ ] Keystore sauvegardé en lieu sûr
- [ ] signing.properties en lieu sûr
- [ ] SHA256 de l'APK calculé et documenté
- [ ] INSTALLATION_GUIDE copié
- [ ] APK distribuée via EDF Package Manager
- [ ] Documentation utilisateur fournie
- [ ] Support disponible pour les utilisateurs

## 🎯 Prochaines Étapes

1. **Maintenant**: Exécuter `build-release.ps1`
2. **Ensuite**: Tester sur devices réels
3. **Puis**: Distribuer via EDF Package Manager
4. **Enfin**: Communiquer aux utilisateurs

---

**Version**: 1.0.0  
**Dernière mise à jour**: Juin 2026
