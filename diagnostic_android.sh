#!/data/data/com.termux/files/usr/bin/bash
###############################################################################
#  SIM Switcher - Script de diagnostic ANDROID (a lancer sur le telephone)
#
#  A executer dans Termux (app gratuite sur F-Droid / Play Store) :
#     1. Installe Termux
#     2. Mets ce fichier + l'APK dans /sdcard/Download/
#     3. Dans Termux :  bash /sdcard/Download/diagnostic_android.sh
#
#  Ce script analyse POURQUOI un APK ne s'installe pas sur CE telephone.
###############################################################################

APK="${1:-/sdcard/Download/SimSwitch-v1.9.apk}"

echo "============================================================"
echo "   SIM Switcher - Diagnostic Android"
echo "============================================================"
echo ""

# --- 1. Info appareil ---
echo ">>> APPAREIL"
echo "Modele        : $(getprop ro.product.model)"
echo "Fabricant     : $(getprop ro.product.manufacturer)"
echo "Android       : $(getprop ro.build.version.release)"
echo "API level     : $(getprop ro.build.version.sdk)"
echo ""

SDK=$(getprop ro.build.version.sdk)
echo ">>> COMPATIBILITE"
if [ "$SDK" -ge 26 ]; then
  echo "OK  Android $(getprop ro.build.version.release) (API $SDK) >= API 26 requis"
else
  echo "ERREUR  API $SDK < 26 : ce telephone est TROP VIEUX pour cette app"
fi
echo ""

# --- 2. APK present ? ---
echo ">>> FICHIER APK : $APK"
if [ ! -f "$APK" ]; then
  echo "ERREUR  APK introuvable. Mets-le dans /sdcard/Download/"
  exit 1
fi
SIZE=$(stat -c%s "$APK" 2>/dev/null || echo 0)
echo "OK  Present ($((SIZE/1024)) Ko)"
echo ""

# --- 3. Espace disque ---
echo ">>> ESPACE DISQUE"
df -h /data 2>/dev/null | tail -1 | awk '{print "Libre sur /data : "$4" ("$5" utilise)"}'
echo ""

# --- 4. Analyse de la signature (le point critique) ---
echo ">>> SIGNATURE (cause n1 des echecs d'installation)"
if command -v aapt >/dev/null 2>&1; then
  aapt dump badging "$APK" 2>/dev/null | grep -E "^package:|sdkVersion:|targetSdkVersion:"
else
  echo "(aapt non dispo dans Termux - installe avec: pkg install aapt)"
fi
echo ""
echo "Rappel : un APK ciblant targetSdk >= 30 DOIT etre signe en"
echo "APK Signature Scheme v2 minimum. Un APK signe seulement en v1"
echo "(vieux jarsigner) est REJETE = 'application non installee'."
echo ""

# --- 5. Tentative d'install via pm (montre l'erreur exacte) ---
echo ">>> TENTATIVE D'INSTALLATION (montre l'erreur reelle d'Android)"
echo "Commande : pm install \"$APK\""
pm install "$APK" 2>&1 || echo "(si 'Permission denied', lance plutot l'install en tapant sur l'APK)"
echo ""

echo "============================================================"
echo "Diagnostic termine. Envoie cette sortie au developpeur."
echo "============================================================"
