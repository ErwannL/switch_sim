# Build & Signature Guide - SIM Switcher

Guide complet pour construire et signer l'APK pour la production.

## 🔐 Génération de la Clé de Signature

### 1. Générer un Keystore EDF

```bash
# Windows (PowerShell)
keytool -genkey -v -keystore edf-simswitcher.keystore `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000 `
  -alias simswitcher `
  -keypass monMotDePasse `
  -storepass monMotDePasse `
  -dname "CN=Centrale Nucléaire Bugey, OU=EDF, O=EDF, L=Bugey, ST=Ain, C=FR"

# macOS/Linux
keytool -genkey -v -keystore edf-simswitcher.keystore \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias simswitcher \
  -keypass monMotDePasse \
  -storepass monMotDePasse \
  -dname "CN=Centrale Nucléaire Bugey, OU=EDF, O=EDF, L=Bugey, ST=Ain, C=FR"
```

### 2. Paramètres Expliqués

- **-genkey**: Générer une nouvelle clé
- **-v**: Mode verbeux (affiche les détails)
- **-keystore edf-simswitcher.keystore**: Chemin du fichier keystore
- **-keyalg RSA**: Algorithme de clé (RSA pour Android)
- **-keysize 2048**: Taille de la clé (2048 bits minimum)
- **-validity 10000**: Validité en jours (~27 ans)
- **-alias simswitcher**: Alias de la clé
- **-keypass**: Mot de passe de la clé privée
- **-storepass**: Mot de passe du keystore
- **-dname**: Informations du certificat

### ⚠️ IMPORTANT: Sauvegarder le Keystore

```bash
# Le keystore est ESSENTIEL pour les futures mises à jour
# Perte du keystore = Impossible de faire une mise à jour

# Stocker en lieu sûr:
# 1. Sur un serveur d'archivage EDF
# 2. Sur un stockage chiffré
# 3. Avec un backup physique

# Documenter:
- Chemin complet du keystore
- Alias: simswitcher
- Mots de passe (dans un gestionnaire de secrets EDF)
- Date de création
- Fingerprint SHA-256
```

## 🏗️ Construction de l'APK

### 1. Vérifier l'Environnement

```bash
# Vérifier Java
java -version
# Doit être: Java 11+ ou 17+

# Vérifier Gradle
./gradlew -version
# Doit être: Gradle 8.2+

# Vérifier Android SDK
# Doit avoir API 26-34 installée
```

### 2. Configuration de Signing

Créer `app/signing.properties`:

```properties
# Chemin du keystore (absolu ou relatif)
storeFile=../edf-simswitcher.keystore

# Mots de passe (à protéger !)
storePassword=monMotDePasse
keyAlias=simswitcher
keyPassword=monMotDePasse
```

### 3. Build Debug (Développement)

```bash
# Simple et rapide
./gradlew assembleDebug

# Output: app/build/outputs/apk/debug/app-debug.apk
# Cette version est auto-signée, pour testing uniquement
```

### 4. Build Release (Production)

```bash
# Build optimisé et minifié
./gradlew assembleRelease

# Ou avec gradlew.bat sur Windows
gradlew.bat assembleRelease

# Output: app/build/outputs/apk/release/app-release.apk
```

### 5. Vérifier la Signature

```bash
# Vérifier que l'APK est correctement signée
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk

# Sortie attendue:
# sm 12345 Tue Jun 30 10:00:00 CEST 2026 AndroidManifest.xml
# ...
# jar verified.

# Voir le détail du certificat
keytool -printcert -jarfile app/build/outputs/apk/release/app-release.apk

# Ou avec apksigner (meilleur)
apksigner verify -v app/build/outputs/apk/release/app-release.apk
```

## 📦 Tailles et Optimisations

### Analyse de Taille

```bash
# Analyser la taille de l'APK
./gradlew analyzeBundleRelease

# Ouvrir: app/build/outputs/bundle/release/app-release.aab

# Voir les resources inutilisées
./gradlew lintRelease
```

### Réduire la Taille

1. **ProGuard**: Déjà configuré dans `app/proguard-rules.pro`
2. **Resources**: Supprimer les resources inutilisées
3. **Dependencies**: Minimiser les dépendances

### Taille Attendue
- **Debug APK**: ~5-8 MB
- **Release APK**: ~3-4 MB (minifié)

## 🔄 Processus de Distribution

### 1. Préparation pour EDF

```bash
# Créer un dossier de distribution
mkdir SIMSwitcher-v1.0.0-Release
cd SIMSwitcher-v1.0.0-Release

# Copier les fichiers essentiels
cp ../app/build/outputs/apk/release/app-release.apk .
cp ../README.md .
cp ../INSTALLATION_GUIDE.md .
cp ../DEVELOPER_GUIDE.md .

# Créer un manifest
cat > MANIFEST.txt << EOF
SIM Switcher APK v1.0.0
Date: $(date)
SHA256: $(sha256sum app-release.apk | cut -d' ' -f1)
Taille: $(ls -lh app-release.apk | awk '{print $5}')

Fichiers inclus:
- app-release.apk (APK signée)
- README.md (Documentation générale)
- INSTALLATION_GUIDE.md (Guide utilisateur)
- DEVELOPER_GUIDE.md (Guide développeur)
EOF
```

### 2. Vérification Avant Distribution

```bash
# Checksum SHA256
sha256sum app-release.apk
# Conserver pour vérification ultérieure

# Taille
du -h app-release.apk

# Signature
apksigner verify -v app-release.apk
```

### 3. Distribution via EDF

Les méthodes possibles:
- ✅ **Package Manager Interne**: Recommandé
- ✅ **Partage Direct**: Via ShareFile ou équivalent
- ❌ **Google Play**: Non recommandé (accessibilité restreinte)
- ❌ **GitHub Releases**: Données sensibles

## 🔍 Troubleshooting

### "Keystore file not found"

```bash
# Vérifier le chemin dans signing.properties
# Le chemin doit être absolu ou relatif depuis app/

# Chemin relatif depuis app/:
storeFile=../edf-simswitcher.keystore

# Ou chemin absolu:
storeFile=/C:/Users/E88685/Documents/edf-simswitcher.keystore
```

### "Invalid keystore format"

```bash
# Vérifier que le keystore est au bon format
keytool -list -v -keystore edf-simswitcher.keystore

# Régénérer si nécessaire:
keytool -genkey -v -keystore edf-simswitcher.keystore \
  -keyalg RSA -keysize 2048 -validity 10000 -alias simswitcher
```

### "Build fails with minification error"

```bash
# Augmenter la mémoire Gradle
export GRADLE_OPTS=-Xmx2048m

# Ou éditer gradle.properties:
org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m
```

### Build très lent

```bash
# Activer le build cache
org.gradle.caching=true

# Paralléliser les builds
org.gradle.parallel=true

# Réduire les plugins non essentiels
```

## 📋 Checklist Pré-Déploiement

- [ ] Keystore créé et sauvegardé
- [ ] signing.properties configuré
- [ ] APK release générée et testée
- [ ] Signature vérifiée (`apksigner verify`)
- [ ] Aucune erreur ProGuard
- [ ] Size < 5 MB
- [ ] Installation sur 3+ appareils réels
- [ ] Tous les boutons du widget testés
- [ ] Accessibility Service peut s'activer
- [ ] Pas de crash ou ANR
- [ ] Logs exempts d'erreurs
- [ ] Documentation à jour

## 🚀 Déploiement

### Installation Manuelle sur Téléphone

```bash
# Installer via adb
adb install app-release.apk

# Ou via gestionnaire de fichiers (pour utilisateurs)
# Copier app-release.apk sur téléphone
# Ouvrir Fichier Manager > Localiser app-release.apk > Installer
```

### Installation en Masse (MDM)

Pour les déploiements en masse via MDM EDF:

```bash
# Format APK standard compatible avec tous les MDM
# Signer avec le certificat EDF (voir Keystore)
# Distribuer via le portail MDM EDF
```

### Mise à Jour

Pour une future version v1.1.0:

```bash
# IMPORTANT: Utiliser le MÊME keystore
# Sinon, impossible d'installer la mise à jour

# Incrémenter versionCode et versionName:
# app/build.gradle.kts:
versionCode = 2  # Incrémenter
versionName = "1.1.0"  # Nouveau numéro

./gradlew assembleRelease
# L'APK peut maintenant être installée par-dessus la v1.0.0
```

## 📚 Références

- [Android App Signing](https://developer.android.com/about/versions/pie/android-9.0-changes-28)
- [APK Signer Docs](https://source.android.com/docs/security/apksigning)
- [Proguard Documentation](https://www.guardsquare.com/proguard)

---

**Version**: 1.0.0  
**Date**: Juin 2026  
**Auteur**: EDF - CNPE du Bugey
