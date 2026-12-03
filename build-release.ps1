# SIM Switcher : compilation d'une version signée, prête à installer.
# Développé avec Orqea par Erwann Laplante
#
# Prérequis :
#   - JDK 17 (Eclipse Adoptium)
#   - Android SDK (build-tools 36.1.0)
#   - Fichier « keystore.properties » à la racine (voir keystore.properties.example)
#
# Utilisation :
#   .\build-release.ps1

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$buildTools = Join-Path $env:LOCALAPPDATA "Android\Sdk\build-tools\36.1.0"
$jdk = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot"

if (-not (Test-Path (Join-Path $root "keystore.properties"))) {
    throw "keystore.properties introuvable. Copie keystore.properties.example et remplis-le."
}
if (Test-Path $jdk) { $env:JAVA_HOME = $jdk }

# 1. Tests unitaires + APK signé (v2 + v3, requis par Android pour targetSdk 34)
Push-Location $root
try {
    & .\gradlew.bat clean testDebugUnitTest assembleRelease --console=plain
    if ($LASTEXITCODE -ne 0) { throw "La compilation a échoué." }
} finally {
    Pop-Location
}

# 2. Lecture de la version
$gradle = Get-Content (Join-Path $root "app\build.gradle.kts") -Raw
if ($gradle -notmatch 'versionName\s*=\s*"(\d+)\.(\d+)') { throw "versionName introuvable." }
$version = "$($Matches[1]).$($Matches[2])"

# 3. Vérification de la signature
$apk = Join-Path $root "app\build\outputs\apk\release\app-release.apk"
$verify = (& (Join-Path $buildTools "apksigner.bat") verify --verbose $apk) -join "`n"
if ($LASTEXITCODE -ne 0 -or ($verify -notmatch "v2 scheme \(APK Signature Scheme v2\): true")) {
    throw "Signature invalide : l'APK ne s'installerait pas."
}

# 4. Copie et archive versionnées
$outApk = Join-Path $root "SimSwitch-v$version.apk"
$outZip = Join-Path $root "SimSwitch-v$version.zip"
if (Test-Path $outApk) { throw "SimSwitch-v$version.apk existe déjà : incrémente la version (règle : jamais deux fois le même numéro)." }
Copy-Item $apk $outApk
Compress-Archive -Path $outApk, (Join-Path $root "analyse_apk.ps1") -DestinationPath $outZip

Write-Host "OK : $outApk"
Write-Host "OK : $outZip"
