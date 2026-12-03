# Configuration de l'Environnement - SIM Switcher

Pour générer l'APK, vous avez besoin de Java et Android SDK.

## 📋 Prérequis

### 1. Java 11 ou Plus

**Vérifier si Java est installé:**
```bash
java -version
```

**Si Java n'est pas trouvé, télécharger:**

#### Option A: Amazon Corretto (Recommandé)
- URL: https://aws.amazon.com/corretto/
- Télécharger: Corretto 11 ou 17 (Windows x64)
- Installer avec les paramètres par défaut

#### Option B: OpenJDK
- URL: https://adoptium.net/
- Télécharger: OpenJDK 11 LTS
- Installer avec les paramètres par défaut

#### Option C: Oracle JDK
- URL: https://www.oracle.com/java/technologies/downloads/
- Télécharger: JDK 11 ou 17
- Installer avec les paramètres par défaut

**Après installation:**
```bash
# Redémarrer PowerShell/Terminal
# Vérifier installation
java -version
# Doit afficher: java version "11.x.x" ou "17.x.x"
```

---

### 2. Android SDK

**Vérifier si SDK est installé:**
```bash
echo %ANDROID_HOME%
# Doit afficher: C:\Users\[username]\AppData\Local\Android\Sdk
```

**Si Android SDK n'est pas trouvé:**

#### Option A: Via Android Studio (Recommandé)
1. Télécharger: https://developer.android.com/studio
2. Installer Android Studio
3. Lancer Android Studio
4. SDK Manager va s'installer automatiquement
5. Installer les SDK versions 26-34

#### Option B: Via Command Line Tools
1. Télécharger: https://developer.android.com/studio#downloads
   - Chercher "Command line tools only"
2. Extraire dans `C:\Users\[username]\AppData\Local\Android\Sdk\cmdline-tools\`
3. Ouvrir PowerShell en admin
4. Lancer:
```bash
cd C:\Users\[username]\AppData\Local\Android\Sdk\cmdline-tools\bin
.\sdkmanager --update
.\sdkmanager "platforms;android-26" "platforms;android-30" "platforms;android-34"
.\sdkmanager "build-tools;34.0.0"
```

**Après installation:**
```bash
# Vérifier
echo %ANDROID_HOME%
# Doit afficher: C:\Users\[username]\AppData\Local\Android\Sdk
```

---

### 3. Variables d'Environnement

**Windows 11:**

1. Appuyer sur `Windows + X` → "Paramètres système"
2. Cliquer "Paramètres avancés du système"
3. Cliquer "Variables d'environnement..."
4. Sous "Variables utilisateur", cliquer "Nouveau..."

Ajouter:
```
Nom:    JAVA_HOME
Valeur: C:\Program Files\Amazon Corretto\jdk11.0.x_x
        (ou le chemin de votre installation Java)

Nom:    ANDROID_HOME
Valeur: C:\Users\[username]\AppData\Local\Android\Sdk
```

Éditer `Path`:
- Ajouter: `%JAVA_HOME%\bin`
- Ajouter: `%ANDROID_HOME%\platform-tools`
- Ajouter: `%ANDROID_HOME%\tools`

5. Cliquer OK et redémarrer PowerShell

---

## ✅ Vérifier la Configuration

```bash
# Ouvrir PowerShell en tant qu'administrateur
# Redémarrer après avoir configuré les variables

# Vérifier Java
java -version
# Résultat: java version "11.0.x" ou "17.0.x"

# Vérifier Android SDK
echo %ANDROID_HOME%
# Résultat: C:\Users\[username]\AppData\Local\Android\Sdk

# Vérifier Gradle
cd C:\Users\E88685\Documents\switch_sim
.\gradlew.bat -version
# Résultat: Gradle 8.2
```

Si tout est OK, vous pouvez maintenant exécuter:
```bash
./build-release.ps1
```

---

## 🐛 Troubleshooting

### "Java not found"
- Vérifier que Java est installé: `java -version`
- Vérifier que JAVA_HOME est configuré: `echo %JAVA_HOME%`
- Redémarrer PowerShell après configuration

### "ANDROID_HOME not found"
- Installer Android Studio ou SDK
- Configurer la variable ANDROID_HOME
- Vérifier: `echo %ANDROID_HOME%`

### "Cannot find SDK version 34"
- Ouvrir Android Studio → SDK Manager
- Installer: Android 14 (API 34)
- Relancer le build

### Gradle download timeout
- Internet peut être lent
- Relancer: `./gradlew.bat assembleRelease`
- Ou configurer un proxy si nécessaire

---

## 📋 Checklist Setup

- [ ] Java 11+ installé
- [ ] Android SDK installé
- [ ] JAVA_HOME configuré
- [ ] ANDROID_HOME configuré
- [ ] Path mis à jour
- [ ] PowerShell redémarré
- [ ] `java -version` fonctionne
- [ ] `echo %ANDROID_HOME%` fonctionne

Une fois tout configuré:
```bash
cd C:\Users\E88685\Documents\switch_sim
./build-release.ps1
```

---

**Version**: 1.0.0  
**Date**: 30 Juin 2026
