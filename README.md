# SIM Switcher

**Développé avec Orqea par Erwann Laplante**

Application Android avec un widget qui active ou coupe la SIM 1 ou la SIM 2 d'un téléphone double SIM. Un appui suffit : le service d'accessibilité ouvre le gestionnaire de cartes SIM et actionne le bon interrupteur à ta place.

| Bouton du widget | SIM 1 | SIM 2 |
|---|---|---|
| Hors site | activée | coupée |
| Bureau | activée | activée |
| Zone sûre | coupée | activée |

Le widget n'affiche que les choix possibles. Pour aller de « Hors site » à « Zone sûre », il faut passer par « Bureau » : Android refuse de couper la dernière SIM active.

## Caractéristiques

- **Paquet** : `com.test.simswitch`
- **Version** : 3.7.0 (versionCode 27)
- **Android** : 8.0 minimum (API 26), cible Android 14 (API 34)
- **Permission** : `READ_PHONE_STATE` uniquement (lire l'état des SIM)
- **Réseau** : aucun. L'application ne communique avec aucun serveur.

## Installation sur le téléphone

1. Installe `SimSwitch-v3.7.apk` (elle se met à jour par-dessus l'ancienne version, sans rien perdre).
2. Ouvre l'application et autorise l'accès aux SIM.
3. Active le service : Paramètres → Accessibilité → Applications installées → SIM Switcher.
   Sur Samsung, si l'interrupteur est grisé : Paramètres → Applications → SIM Switcher → menu ⋮ → « Autoriser les paramètres restreints ».
4. Ajoute le widget sur l'écran d'accueil (appui long → Widgets → SIM Switcher).

## Sécurité et fiabilité

- **Personne d'autre ne peut déclencher une bascule** : le receiver du widget n'est pas exporté, et l'ordre interne envoyé au service est protégé sur toutes les versions d'Android.
- **Aucun clic au hasard** : l'auto ne touche que l'interrupteur de la ligne « SIM 1 » ou « SIM 2 ». Si une ligne est introuvable ou ambiguë, il rend la main au lieu de deviner.
- **Jamais de blocage** :
  - 4 clics au maximum ;
  - arrêt automatique après 15 secondes ;
  - disjoncteur si l'écran change trop vite ;
  - passage en mode manuel dès que tu cliques toi-même.
- **Confirmations maîtrisées** : un bouton « OK » n'est cliqué que juste après un clic de l'auto.
- **Données privées** :
  - la capture de calibration reste dans le stockage interne de l'application ;
  - la sauvegarde automatique Android est désactivée ;
  - aucun identifiant de carte SIM n'est lu.
- **Aucun secret dans le code** : le mot de passe de signature est lu depuis `keystore.properties`, un fichier local jamais envoyé sur GitHub.

## Compiler

Prérequis :
- JDK 17 ;
- Android SDK (build-tools 36.1.0) ;
- `keystore.properties`, à créer en copiant `keystore.properties.example` ;
- le keystore d'origine (`edf.keystore`). Ne le change jamais : avec un autre keystore, les mises à jour ne s'installeraient plus.

Pour tout lancer d'un coup :

```powershell
.\build-release.ps1
```

Le script :
1. lance les tests unitaires ;
2. compile l'APK signé (v2 + v3) ;
3. vérifie la signature ;
4. produit `SimSwitch-vX.Y.apk` et `SimSwitch-vX.Y.zip`.

Les tests seuls :

```powershell
.\gradlew.bat testDebugUnitTest
```

## Structure

```
app/src/main/java/com/test/simswitch/
├── MainActivity.kt                    État, diagnostic, noms et couleurs des SIM
├── manager/SwitchLogic.kt             Règles de bascule (testées)
├── manager/SimManager.kt              Lecture de l'état des SIM
├── receiver/SimSwitchBroadcastReceiver.kt   Clics du widget et garde-fous
├── service/SimAccessibilityService.kt       Bascule automatique
├── widget/SimWidgetProvider.kt        Widget
└── util/                              Accessibilité, constantes, personnalisation
```

---

Développé avec Orqea par Erwann Laplante.
