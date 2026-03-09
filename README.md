# CoinMan
Classic Super Mario Clone

# Prerequisites
1. Java<br>
2. Android Studio <br>
3. Android SDK

# Installing
1. Download or Clone the Project. <br>
2. Build the Project with Android Studio

# Android release build (recommended for install)
Play Protect is more likely to block or warn on old/debug APKs. This project is configured for modern Android APIs now, and you should install a signed release APK:

```bash
export COINMAN_KEYSTORE=/absolute/path/to/your-release.jks
export COINMAN_STORE_PASSWORD=***
export COINMAN_KEY_ALIAS=***
export COINMAN_KEY_PASSWORD=***
./gradlew :android:assembleRelease
```

APK output:

`android/build/outputs/apk/release/android-release.apk` (signed, when env vars are set)

If signing env vars are missing, Gradle outputs:

`android/build/outputs/apk/release/android-release-unsigned.apk` (cannot be installed directly)

# Built With
Java<br>
libGDX<br>
Android SDK<br>
Gradle

# Author
Arnab Maji

# License
This project is licensed under the MIT License

# Screenshots
<img src="/screenshots/Screenshot_1.png" width="30%" />
<img src="/screenshots/Screenshot_2.png" width="30%" />
