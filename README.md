# noctua-core

Librería base Android multi-módulo, **100% offline y open-source (MIT)**, compartida por todo el ecosistema de aplicaciones *privacy-first* de **Noctua Security** (*Centinela*, *Noctua Notas*, *Noctua Galería*, *Noctua Documentos*, *Noctua Calendario*).

## Módulos (`v0.1.0`)
- **`:core-design`** (`com.noctuasilens.core.design`): Paleta oficial Obsidiana + Esmeralda + Cian, 4 temas con contraste **WCAG AA (`>= 4.5:1`)** verificado por pruebas unitarias (`DARK`, `LIGHT`, `AMOLED`, `EMERALD`), componentes Material 3 en Jetpack Compose y soporte *Edge-to-Edge* para Android 15/16 (API 36).
- **`:core-crypto`** (`com.noctuasilens.core.crypto`): Cifrado autenticado **AES-256-GCM** con formato versionado y IV aleatorio único por operación, respaldo en **Android Keystore**, derivación de llaves **PBKDF2-HMAC-SHA256** (310,000 iteraciones) para respaldos portables y limpieza segura en memoria (`CryptoWipe`).
- **`:core-security`** (`com.noctuasilens.core.security`): Protección anti-capturas (`FLAG_SECURE` + `SecureScreenEffect`), gestor de bloqueo automático por inactividad (`InactivityLockManager`) y autenticación biométrica/PIN del dispositivo (`BiometricLockHelper`).

## Garantías de Privacidad
- **0 permisos declarados** en los 3 módulos (sin `INTERNET`, sin analíticas, sin telemetría).
- Compatible con **Android 8.0–16** (`minSdk = 26`, `compileSdk = 36`) y builds reproducibles para **F-Droid** y **Google Play**.

## Uso en apps de Noctua Security
En `settings.gradle.kts` de cualquier app del ecosistema:
```kotlin
includeBuild("../noctua-core")
```
Y en `app/build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.noctuasilens.core:core-design:0.1.0")
    implementation("com.noctuasilens.core:core-crypto:0.1.0")
    implementation("com.noctuasilens.core:core-security:0.1.0")
}
```

## Verificación local
```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleRelease --no-daemon
```
