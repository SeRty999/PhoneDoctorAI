# Phone Doctor AI

Android diagnostic starter app for Samsung Galaxy S24 FE.

## Cloud APK build
Open GitHub repository → Actions → Build Phone Doctor AI APK → Run workflow.
After the workflow succeeds, open its run → Artifacts → download PhoneDoctorAI-debug-apk.zip.
Extract app-debug.apk on the phone and install it.

## Limits
Standard Android APIs expose only a subset of hardware information. Battery health, actual battery capacity, board/power-circuit faults, NAND health, and full CPU/RAM hardware diagnostics cannot be conclusively diagnosed by this app. Screen colors are manual visual checks.
