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

# Privacy
Coin Hopper does not require account registration and does not operate a backend service for gameplay data.

If a player chooses to use the optional tip feature, the app may open a compatible Solana wallet application on the device to complete the transaction. Wallet connection, authorization, and payment confirmation are handled by the external wallet application, not by this repository. No wallet private keys, seed phrases, or payment credentials are collected or stored by this project.

# Copyright
Original game code was created by Arnab Maji. This repository contains subsequent modifications, Android packaging changes, UI changes, and wallet tip integration for Coin Hopper. Unless otherwise noted, the source code in this repository is distributed under the MIT License. Third-party libraries, SDKs, and wallet applications remain the property of their respective owners and are subject to their own licenses and terms.

# Screenshots
<img src="/screenshots/Screenshot_1.png" width="30%" />
<img src="/screenshots/Screenshot_2.png" width="30%" />
