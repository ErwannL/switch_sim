# SIM Switcher APK Diagnostic Script
# This script analyzes the APK to diagnose installation issues

param(
    [string]$ApkPath = "SimSwitch-v1.7.apk"
)

Write-Host "╔════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║  SIM Switcher v1.7 - APK Diagnostic Tool             ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Check if APK exists
if (-not (Test-Path $ApkPath)) {
    Write-Host "❌ ERROR: APK not found at: $ApkPath" -ForegroundColor Red
    exit 1
}

Write-Host "✅ APK found: $ApkPath" -ForegroundColor Green
$apkSize = ((Get-Item $ApkPath).Length / 1MB)
Write-Host "   Size: $([math]::Round($apkSize, 2)) MB" -ForegroundColor Green
Write-Host ""

# Find aapt tool
$aaptPath = $null
$buildToolsPath = "C:\Users\erwan\AppData\Local\Android\Sdk\build-tools"
if (Test-Path $buildToolsPath) {
    $aaptPath = (Get-ChildItem "$buildToolsPath\*\aapt.exe" | Sort-Object -Property FullName -Descending | Select-Object -First 1).FullName
}

if (-not $aaptPath) {
    Write-Host "⚠️  WARNING: aapt tool not found - some checks will be skipped" -ForegroundColor Yellow
    Write-Host "   Expected at: $buildToolsPath\*/aapt.exe" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host "📊 ANALYZING APK STRUCTURE..." -ForegroundColor Cyan
    Write-Host ""

    # Extract package info
    $badgingOutput = & $aaptPath dump badging $ApkPath 2>&1

    # Package name
    if ($badgingOutput -match "^package: name='([^']+)'") {
        Write-Host "📦 Package Name: $($matches[1])" -ForegroundColor Green
    } else {
        Write-Host "❌ Package name not found!" -ForegroundColor Red
    }

    # Version
    if ($badgingOutput -match "versionCode='(\d+)' versionName='([^']+)'") {
        Write-Host "📌 Version: $($matches[2]) (Code: $($matches[1]))" -ForegroundColor Green
    }

    # Target SDK
    if ($badgingOutput -match "compileSdkVersion='(\d+)'") {
        Write-Host "🎯 Target SDK: $($matches[1])" -ForegroundColor Green
    }

    Write-Host ""
    Write-Host "📋 PERMISSIONS & FEATURES:" -ForegroundColor Cyan

    # Extract permissions
    $permissionsFound = $false
    foreach ($line in $badgingOutput) {
        if ($line -match "^uses-permission:") {
            if (-not $permissionsFound) {
                Write-Host "   Permissions:" -ForegroundColor Gray
                $permissionsFound = $true
            }
            Write-Host "   $line" -ForegroundColor Gray
        }
    }

    if (-not $permissionsFound) {
        Write-Host "   ✅ No special permissions required" -ForegroundColor Green
    }

    Write-Host ""
}

# Check signature
Write-Host "🔐 SIGNATURE VERIFICATION:" -ForegroundColor Cyan
$jarsignerPath = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\jarsigner.exe"

if (Test-Path $jarsignerPath) {
    $verifyOutput = & $jarsignerPath -verify -verbose $ApkPath 2>&1
    if ($verifyOutput -match "jar verified") {
        Write-Host "✅ APK signature is VALID" -ForegroundColor Green
    } else {
        Write-Host "❌ APK signature is INVALID" -ForegroundColor Red
        Write-Host "   This will cause 'Package semble ne pas etre valide'" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️  jarsigner not found - skipping signature check" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "📋 DIAGNOSTIC SUMMARY:" -ForegroundColor Cyan
Write-Host ""

# Diagnostic checks
$issues = @()

if ($apkSize -lt 2) {
    $issues += "⚠️  APK is too small (< 2 MB) - might be incomplete"
}

if ($apkSize -gt 10) {
    $issues += "⚠️  APK is large (> 10 MB) - might have unused dependencies"
}

if ($issues.Count -eq 0) {
    Write-Host "✅ All checks passed! APK appears to be valid." -ForegroundColor Green
    Write-Host ""
    Write-Host "If installation still fails, possible causes:" -ForegroundColor Yellow
    Write-Host "1. 📱 Phone storage is full" -ForegroundColor Yellow
    Write-Host "2. 🤖 Android version incompatible (need Android 8.0+)" -ForegroundColor Yellow
    Write-Host "3. 🔒 Google Play Protect or security policy blocking it" -ForegroundColor Yellow
    Write-Host "4. 📡 APK corrupted during Discord/WhatsApp transfer" -ForegroundColor Yellow
    Write-Host "5. ⚙️  Device manufacturer restrictions" -ForegroundColor Yellow
} else {
    Write-Host "⚠️  Issues detected:" -ForegroundColor Yellow
    foreach ($issue in $issues) {
        Write-Host $issue -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "📝 Export results to file? (Y/n): " -ForegroundColor Cyan -NoNewline
$export = Read-Host
if ($export -ne "n") {
    $outputFile = "apk_diagnostic_$(Get-Date -Format 'yyyyMMdd_HHmmss').txt"
    $reportContent = @"
SIM Switcher APK Diagnostic Report
Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')

APK File: $ApkPath
Size: $([math]::Round($apkSize, 2)) MB

Diagnostic Results:
$($badgingOutput -join "`n")

Verification Status: $(if ($verifyOutput -match "jar verified") { "VALID" } else { "INVALID" })

Issues Found: $($issues.Count)
$($issues -join "`n")
"@

    $reportContent | Out-File -FilePath $outputFile -Encoding UTF8
    Write-Host "✅ Report saved to: $outputFile" -ForegroundColor Green
}

Write-Host ""
Write-Host "Done!" -ForegroundColor Cyan
