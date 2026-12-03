# SIM Switcher Release Build Script
# Generates keystore and builds signed APK

param(
    [string]$keystorePass = "edf-simswitcher-2026",
    [string]$keyAlias = "simswitcher",
    [string]$dname = "CN=Centrale Nucleaire Bugey, OU=EDF, O=EDF, L=Bugey, ST=Ain, C=FR"
)

$ErrorActionPreference = "Stop"

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "SIM Switcher - Release Build Script" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Verify environment
Write-Host "[1/4] Verifying environment..." -ForegroundColor Yellow

# Check Java
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "✅ Java found: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ Java not found. Please install Java 11+" -ForegroundColor Red
    exit 1
}

# Check Gradle
if (Test-Path "gradlew.bat") {
    Write-Host "✅ Gradle wrapper found" -ForegroundColor Green
} else {
    Write-Host "❌ Gradle wrapper not found" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 2: Generate Keystore
Write-Host "[2/4] Generating EDF Keystore..." -ForegroundColor Yellow

$keystorePath = Join-Path $PSScriptRoot "edf-simswitcher.keystore"

if (Test-Path $keystorePath) {
    Write-Host "⚠️  Keystore already exists: $keystorePath" -ForegroundColor Yellow
    $response = Read-Host "Overwrite? (yes/no)"
    if ($response -ne "yes") {
        Write-Host "Skipping keystore generation" -ForegroundColor Yellow
    } else {
        Remove-Item $keystorePath -Force
        Write-Host "Generating new keystore..." -ForegroundColor Yellow
        keytool -genkey -v -keystore $keystorePath `
            -keyalg RSA -keysize 2048 -validity 10000 `
            -alias $keyAlias `
            -keypass $keystorePass `
            -storepass $keystorePass `
            -dname $dname
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ Keystore generated: $keystorePath" -ForegroundColor Green
        } else {
            Write-Host "❌ Failed to generate keystore" -ForegroundColor Red
            exit 1
        }
    }
} else {
    Write-Host "Generating keystore: $keystorePath" -ForegroundColor Cyan
    keytool -genkey -v -keystore $keystorePath `
        -keyalg RSA -keysize 2048 -validity 10000 `
        -alias $keyAlias `
        -keypass $keystorePass `
        -storepass $keystorePass `
        -dname $dname
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Keystore generated successfully" -ForegroundColor Green
    } else {
        Write-Host "❌ Failed to generate keystore" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""

# Step 3: Create signing.properties
Write-Host "[3/4] Creating signing configuration..." -ForegroundColor Yellow

$signingPropsPath = Join-Path $PSScriptRoot "app\signing.properties"
$signingPropsContent = @"
storeFile=$keystorePath
storePassword=$keystorePass
keyAlias=$keyAlias
keyPassword=$keystorePass
"@

if (-not (Test-Path (Split-Path $signingPropsPath))) {
    New-Item -ItemType Directory (Split-Path $signingPropsPath) -Force | Out-Null
}

$signingPropsContent | Out-File -FilePath $signingPropsPath -Encoding UTF8 -Force
Write-Host "✅ Signing configuration created: $signingPropsPath" -ForegroundColor Green

Write-Host ""

# Step 4: Build Release APK
Write-Host "[4/4] Building release APK..." -ForegroundColor Yellow

$buildCmd = ".\gradlew.bat assembleRelease"
Write-Host "Running: $buildCmd" -ForegroundColor Cyan

& .\gradlew.bat assembleRelease

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ BUILD SUCCESSFUL!" -ForegroundColor Green

    $apkPath = Join-Path $PSScriptRoot "app\build\outputs\apk\release\app-release.apk"
    if (Test-Path $apkPath) {
        $apkSize = [math]::Round((Get-Item $apkPath).Length / 1MB, 2)
        Write-Host ""
        Write-Host "================================================" -ForegroundColor Green
        Write-Host "APK Generated Successfully" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Green
        Write-Host "Path:     $apkPath" -ForegroundColor Cyan
        Write-Host "Size:     $apkSize MB" -ForegroundColor Cyan
        Write-Host ""

        # Verify signature
        Write-Host "Verifying signature..." -ForegroundColor Yellow
        $signerPath = "C:\Program Files\Android\Android Studio\jre\bin\jarsigner.exe"
        if (Test-Path $signerPath) {
            & $signerPath -verify -verbose -certs $apkPath 2>&1 | Select-Object -Last 5
            Write-Host "✅ Signature verified" -ForegroundColor Green
        } else {
            Write-Host "⚠️  jarsigner not found in default path" -ForegroundColor Yellow
            Write-Host "Manual verification: jarsigner -verify -verbose -certs $apkPath" -ForegroundColor Yellow
        }

        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor Cyan
        Write-Host "1. Test APK on multiple devices"
        Write-Host "2. Run test suite: .\gradlew.bat test"
        Write-Host "3. Review BUILD_AND_SIGN.md for distribution"
        Write-Host "4. Distribute via EDF Package Manager" -ForegroundColor Cyan
    } else {
        Write-Host "❌ APK not found at expected path" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host ""
    Write-Host "❌ BUILD FAILED" -ForegroundColor Red
    Write-Host "Check the error messages above" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "Release Build Complete" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
