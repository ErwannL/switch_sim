# Verification script for SIM Switcher project structure
# PowerShell script to verify all required files exist

$errors = @()
$warnings = @()
$success = @()

Write-Host "Verification de la structure du projet SIM Switcher..." -ForegroundColor Cyan
Write-Host ""

# Required files
$requiredFiles = @(
    # Gradle
    "settings.gradle.kts",
    "build.gradle.kts",
    "gradle.properties",
    "app\build.gradle.kts",
    "app\proguard-rules.pro",
    "gradle\wrapper\gradle-wrapper.properties",

    # Android
    "app\src\main\AndroidManifest.xml",

    # Kotlin source
    "app\src\main\java\com\edf\simswitcher\manager\SimManager.kt",
    "app\src\main\java\com\edf\simswitcher\service\SimSwitchService.kt",
    "app\src\main\java\com\edf\simswitcher\service\SimAccessibilityService.kt",
    "app\src\main\java\com\edf\simswitcher\widget\SimWidgetProvider.kt",
    "app\src\main\java\com\edf\simswitcher\receiver\SimSwitchBroadcastReceiver.kt",
    "app\src\main\java\com\edf\simswitcher\util\Constants.kt",
    "app\src\main\java\com\edf\simswitcher\util\OemDetector.kt",
    "app\src\main\java\com\edf\simswitcher\util\NotificationHelper.kt",

    # Resources
    "app\src\main\res\layout\widget_sim_switcher.xml",
    "app\src\main\res\drawable\btn_widget_inactive.xml",
    "app\src\main\res\drawable\ic_launcher.xml",
    "app\src\main\res\drawable\ic_launcher_foreground.xml",
    "app\src\main\res\values\colors.xml",
    "app\src\main\res\values\strings.xml",
    "app\src\main\res\values\dimens.xml",
    "app\src\main\res\values\styles.xml",
    "app\src\main\res\values\ic_launcher_background.xml",
    "app\src\main\res\xml\sim_widget_provider_info.xml",
    "app\src\main\res\xml\accessibility_service_config.xml",

    # Tests
    "app\src\test\java\com\edf\simswitcher\manager\SimManagerTest.kt",
    "app\src\test\java\com\edf\simswitcher\util\OemDetectorTest.kt",
    "app\src\androidTest\java\com\edf\simswitcher\widget\SimWidgetProviderTest.kt",

    # Documentation
    "README.md",
    "INSTALLATION_GUIDE.md",
    "DEVELOPER_GUIDE.md",
    "BUILD_AND_SIGN.md",
    "TESTING_GUIDE.md",
    ".gitignore"
)

# Check each file
foreach ($file in $requiredFiles) {
    $path = Join-Path $PSScriptRoot $file
    if (Test-Path $path) {
        $success += $file
        Write-Host "OK $file" -ForegroundColor Green
    } else {
        $errors += $file
        Write-Host "MISSING $file" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "VERIFICATION SUMMARY" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host "OK Files:        $($success.Count)" -ForegroundColor Green
Write-Host "Missing Files:   $($errors.Count)" -ForegroundColor $(if ($errors.Count -gt 0) { "Red" } else { "Green" })

if ($errors.Count -gt 0) {
    Write-Host ""
    Write-Host "Files to create:" -ForegroundColor Yellow
    foreach ($file in $errors) {
        Write-Host "   - $file" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "Directory Structure:" -ForegroundColor Cyan
$dirs = @(
    "app\src\main\java\com\edf\simswitcher\manager",
    "app\src\main\java\com\edf\simswitcher\service",
    "app\src\main\java\com\edf\simswitcher\widget",
    "app\src\main\java\com\edf\simswitcher\receiver",
    "app\src\main\java\com\edf\simswitcher\util",
    "app\src\main\res\layout",
    "app\src\main\res\drawable",
    "app\src\main\res\values",
    "app\src\main\res\xml",
    "app\src\test\java\com\edf\simswitcher\manager",
    "app\src\test\java\com\edf\simswitcher\util",
    "app\src\androidTest\java\com\edf\simswitcher\widget",
    "gradle\wrapper"
)

foreach ($dir in $dirs) {
    $path = Join-Path $PSScriptRoot $dir
    if (Test-Path $path) {
        Write-Host "OK $dir" -ForegroundColor Green
    } else {
        Write-Host "MISSING $dir" -ForegroundColor Red
    }
}

Write-Host ""
if ($errors.Count -eq 0) {
    Write-Host "🎉 Structure complete et valide!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "⚠️  Des fichiers manquent. Creez-les avant de builder." -ForegroundColor Yellow
    exit 1
}
