# Changelog - SIM Switcher

Toutes les modifications et versions du projet SIM Switcher.

## [3.8.0] - 2026-12-04

### Nouveau
- Carte « Mise à jour » dans l'app : bouton « Vérifier les mises à jour » qui interroge la dernière release GitHub.
- Si une version plus récente existe, bouton « Mettre à jour » : téléchargement de l'APK puis ouverture de l'installateur Android.
- Si l'app est déjà à jour, elle l'indique (pas de bouton de mise à jour).

## [3.7.0] - 2026-12-03

Développé avec Orqea par Erwann Laplante.

### Sécurité
- Le receiver du widget n'est plus exporté : aucune autre application ne peut déclencher une bascule de SIM.
- L'ordre interne envoyé au service d'accessibilité est protégé sur toutes les versions d'Android (avant : seulement Android 13 et plus).
- Les modes reçus sont validés par leur nom ; toute valeur inconnue est ignorée.
- Détection exacte de notre service d'accessibilité (paquet et classe), et non plus par simple inclusion de texte.
- Le mot de passe de signature n'est plus écrit dans le code : il est lu depuis `keystore.properties` (ignoré par Git).
- La capture de calibration est enregistrée dans le stockage interne privé ; la sauvegarde automatique Android est désactivée.
- Les identifiants de carte SIM (ICCID) ne sont plus lus.

### Fiabilité
- Le mode manuel fonctionne enfin : un clic de l'utilisateur arrête l'auto. L'ancien signal (début de toucher) n'était envoyé qu'avec TalkBack actif.
- Suppression du repli « interrupteurs au hasard » qui pouvait couper les données mobiles au lieu d'une SIM.
- Un interrupteur n'est retenu que s'il est le seul de sa ligne ; correspondance exacte des libellés « SIM 1 » et « SIM 2 », plus le nom de la SIM s'il est unique.
- Si l'interrupteur d'une SIM est introuvable, l'auto rend la main au lieu d'annoncer à tort « SIM réglée ».
- Un bouton de confirmation n'est cliqué que juste après un clic de l'auto.
- Pause de 1,5 s après chaque clic : l'auto ne reclique plus un interrupteur qui n'a pas encore changé d'état.
- Arrêt garanti au bout de 15 s, même sans nouvel événement, et disjoncteur si l'écran change plus de 8 fois en 3 s.
- Refus clair des bascules impossibles (déjà dans ce mode, ou SIM 1 vers SIM 2 sans passer par « Bureau »).

### Widget
- Les noms et couleurs suivent le vrai emplacement de la SIM (avant : inversés quand seule la SIM 2 était active).
- Le widget se met à jour après chaque bascule.
- Suppression de la double mise à jour à chaque rafraîchissement.

### Projet
- Tests unitaires de la logique de bascule (5 tests) ; suppression des anciens tests qui ne compilaient plus.
- Suppression du code mort (NotificationHelper, OemDetector).
- Règles ProGuard corrigées pour le bon paquet ; la version affichée vient de la configuration de build.
- `build-release.ps1` réécrit : tests, APK signé v2 + v3 avec le keystore d'origine, vérification de la signature.

## [1.0.0] - 2026-06-30

### ✅ Ajouté
- **Widget Android**: Widget 3-boutons (Personnel/Dual/Professionnel)
- **SimManager**: Détection des SIM, labels, mode actuel
- **SimSwitchService**: Orchestration du switching avec Settings
- **SimAccessibilityService**: Automatisation UI multi-OEM
- **SimWidgetProvider**: UI du widget avec refresh automatique
- **SimSwitchBroadcastReceiver**: Réception des intents du widget
- **OemDetector**: Détection du fabricant (Samsung, Xiaomi, Google, OnePlus, Oppo, Huawei)
- **NotificationHelper**: Toast, notifications persistantes, sons
- **Multi-OEM Support**: 
  - Samsung One UI
  - Xiaomi MIUI
  - Google Pixel (Stock Android)
  - OnePlus OxygenOS
  - Oppo ColorOS
  - Huawei EMUI
  - Fallback générique
- **Gestion des erreurs**: 
  - Accessibility Service disabled detection
  - Settings not accessible handling
  - Single SIM phone support
  - Timeout management
- **UI/UX**:
  - Couleurs EDF (bleu #003DA5, orange #FF6600)
  - Indicateur d'état actuel
  - Feedback utilisateur (toast + son)
  - Boutons disabled pendant switching

### 📝 Documentation
- README.md (vue d'ensemble)
- INSTALLATION_GUIDE.md (guide utilisateur)
- DEVELOPER_GUIDE.md (guide développeur)
- BUILD_AND_SIGN.md (build & signature)
- TESTING_GUIDE.md (guide de test)
- QUICKSTART.md (démarrage rapide)
- PROJECT_SUMMARY.md (résumé complet)

### 🧪 Tests
- Unit tests: SimManager, OemDetector
- Instrumentation tests: SimWidgetProvider
- Test suite complète

### 🔧 Infrastructure
- Gradle setup (build.gradle.kts)
- ProGuard minification
- AndroidManifest.xml complet
- Resource files (layouts, drawables, colors, strings, dimens, styles)
- Accessibility service configuration
- Widget provider configuration

### 🔐 Sécurité
- Permissions minimales
- ProGuard enabled
- Pas de données sensibles
- Pas de réseau requis
- Pas de tracking

## [Futur] - À Planifier

### Phase 2.0 - Améliorations (v1.1 - TBD)

#### Fonctionnalités Envisagées
- [ ] **Geofencing**: Auto-switch selon la localisation
  - Personnel en dehors de Bugey
  - Dual aux alentours
  - Professionnel en zone sécurisée
  
- [ ] **Planification Horaire**: Auto-switch par horaire
  - Personnel 18h-9h
  - Dual 12h-18h
  - Professionnel 9h-12h
  
- [ ] **Historique**: Logs des changements
  - Timestamp de chaque switch
  - Mode ancien → nouveau
  - Utilité pour audit
  
- [ ] **App Companion**: Paramètres avancés
  - Configurer geofencing
  - Configurer horaires
  - Voir historique
  - Notifications avancées

- [ ] **Intégration MDM**: Déploiement en masse
  - Support des politique MDM
  - Configuration distante
  - Enforcement des paramètres

#### Améliorations Techniques
- [ ] Battery optimization (geofencing aware)
- [ ] Widget size variants (2x1, 3x2, 4x1)
- [ ] Dark mode support complet
- [ ] Animation transitions
- [ ] Persistence des préférences
- [ ] Backup & restore settings

#### Documentation
- [ ] Aide en-app (tutorial)
- [ ] Video tutorial
- [ ] FAQ détaillée
- [ ] Guide MDM pour admins

### Phase 3.0 - Enterprise (v2.0 - TBD)

- [ ] Enterprise dashboard
- [ ] Remote management
- [ ] Analytics & reports
- [ ] Role-based access
- [ ] Audit logging
- [ ] Multi-tenant support

---

## Notes de Version

### v1.0.0 - Production Ready
- ✅ Tous les critères d'acceptation atteints
- ✅ Compatible Android 8.0+
- ✅ Multi-OEM tested
- ✅ Entièrement documenté
- ⏳ Prêt pour signature EDF et déploiement

---

## Historique des Builds

| Version | Date | Status | APK |
|---------|------|--------|-----|
| 1.0.0 | 2026-06-30 | ✅ Release | ~3.5 MB |
| 1.0.0-beta1 | 2026-06-29 | ✅ Internal | ~3.5 MB |
| 1.0.0-alpha1 | 2026-06-25 | ✅ Dev | ~4.0 MB |

---

## Migration Guide

### De beta1 à 1.0.0
- Aucun changement utilisateur
- Optimisations internes
- Fix de bugs mineurs

### De alpha1 à beta1
- UI refinements
- Multi-OEM improvements
- Documentation

### De 0.9 à alpha1
- Première version complète
- Tous les composants implémentés
- Tests écrits

---

## Support de Version

| Version | Status | Jusqu'à |
|---------|--------|---------|
| 1.0.0 | ✅ Active | 2027-06-30 |
| 1.1.0 | ⏳ Planned | 2027-06-30 |
| 2.0.0 | 📋 Proposed | TBD |

---

## Contribution

### Signaler un Bug
1. Vérifier qu'il n'existe pas déjà
2. Inclure device, Android version
3. Inclure logs (adb logcat)
4. Décrire les étapes de reproduction

### Proposer une Feature
1. Ouvrir issue de discussion
2. Valider avec équipe EDF
3. Ajouter au backlog
4. Planifier pour version future

### Soumettre un Fix
1. Créer branch feature
2. Inclure tests
3. Documenter les changements
4. Soumettre pull request

---

## Ressources

- [Android Docs](https://developer.android.com/)
- [ProGuard](https://www.guardsquare.com/proguard)
- [Accessibility Service](https://developer.android.com/guide/topics/ui/accessibility-services)
- [Telephony Manager](https://developer.android.com/reference/android/telephony)

---

**Dernière mise à jour**: 30 Juin 2026  
**Maintaineur**: EDF - CNPE du Bugey  
**License**: Proprietary (EDF)
