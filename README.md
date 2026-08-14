# Shuttle Bus Manifest — Production Android Project v2.0

## Features
- Date picker
- Bus selection
- Driver name
- Declared destination email
- QR/EMP ID scanning with Android camera + Google ML Kit
- Immediate local persistence after each scan
- Scan timestamp
- Duplicate EMP ID prevention per trip
- Passenger counter
- Open/Close/Finalize trip
- Local manifest history
- Manifest detail view
- CSV attachment generation
- Share/email manifest with CSV attachment
- No email password stored in the app

## Build
Open the folder in Android Studio and allow Gradle Sync to complete.
Then use Build > Build Bundle(s) / APK(s) > Build APK(s).

## Notes
The email action opens the installed email application with the CSV manifest attached. A true unattended background email service requires a secure company mail/API backend and should not embed credentials in the APK.
The bus list can be changed in MainActivity.java.
