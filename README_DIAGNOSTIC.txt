═══════════════════════════════════════════════════════════════════
  SIM Switcher v1.7 - Installation Diagnostic Package
═══════════════════════════════════════════════════════════════════

CONTENTS:
- SimSwitch-v1.7.apk .............. The application to install
- analyse_apk.ps1 ................ Diagnostic script (Windows)
- README_DIAGNOSTIC.txt ........... This file
- DIAGNOSTIC_RULES.txt ........... Known issues & solutions

═══════════════════════════════════════════════════════════════════
HOW TO USE THE DIAGNOSTIC SCRIPT
═══════════════════════════════════════════════════════════════════

Windows (PowerShell):
1. Download the ZIP on your Windows PC
2. Extract all files to a folder
3. Open PowerShell in that folder
4. Run: powershell -ExecutionPolicy Bypass -File analyse_apk.ps1
5. Follow the prompts
6. It will generate a diagnostic report file

The script will check:
✓ APK file integrity
✓ Package name
✓ Version information
✓ Digital signature validity
✓ Android compatibility
✓ Permissions required

═══════════════════════════════════════════════════════════════════
KNOWN ISSUES & SOLUTIONS
═══════════════════════════════════════════════════════════════════

If you get "Package semble ne pas etre valide":
1. Verify phone has at least Android 8.0 (API 26+)
2. Check phone storage is not full
3. Try uninstalling any previous version first
4. Disable Google Play Protect (Settings > Google > Manage Account)

If APK signature fails in diagnostic:
- This WILL cause installation to fail
- Contact support immediately

═══════════════════════════════════════════════════════════════════
VERSION INFO
═══════════════════════════════════════════════════════════════════

Version: 1.7.0
Package: com.test.simswitch
Build Date: 2026-07-01
Target Android: API 34 (Android 14)
Min Android: API 26 (Android 8.0)

═══════════════════════════════════════════════════════════════════
