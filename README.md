# noctua-core

Librería base Android multi-módulo, **100% offline y open-source (MIT)**, compartida por todo el ecosistema de aplicaciones *privacy-first* de **Noctua Security** (*Centinela*, *Pluma / NoctuaNotas*, *Vigilia / NoctuaCalendario*, *Cifra / NoctuaCalculadora*, *Iris*, *Folio*, *Eco*, *Susurro* y *Vuelo*).

## Módulos (`v0.1.0`)
- **`:core-design`** (`com.noctuasilens.core.design`):
  - **Noctua Design System (NDS)** con **3 personalidades visuales** (`CLASSIC`, `MANGA`, `TACTICAL`), paleta obsidiana + verde esmeralda y **4 temas con contraste WCAG AA (`>= 4.5:1`)** verificados por pruebas unitarias.
  - Tipografía 100% offline empaquetada (`Space Grotesk`, `Plus Jakarta Sans`, `Space Mono`), háptica nativa (`NoctuaHaptics`), física de resorte (`NoctuaMotion`), dial táctico (`NoctuaTacticalGauge`), estado vacío (`NoctuaEmptyState`).
  - **`NoctuaSpotlightOverlay`**: motor reutilizable de tutorial interactivo paso a paso con recorte `BlendMode.Clear`.
  - **`NoctuaAboutScreen` / `NoctuaAboutSection`**: pantalla estándar bilingüe ES/EN de *Acerca de y Soporte* (diagnóstico local `mailto:`, copia al portapapeles, FAQ offline, auditoría rápida, política LFPDPPP, licencias OSS y catálogo del ecosistema).
  - **9 transiciones animadas de marca** (`NoctuaBrandSplash` + `NoctuaBrandShowcase`): Centinela, Pluma, Iris, Folio, Vigilia, **Cifra**, Eco, Susurro y Vuelo.
  - Soporte *Edge-to-Edge* para Android 15/16 (API 36) sin APIs obsoletas.
- **`:core-crypto`** (`com.noctuasilens.core.crypto`): Cifrado autenticado **AES-256-GCM** con formato versionado y IV aleatorio único por operación, respaldo en **Android Keystore**, derivación de llaves **PBKDF2-HMAC-SHA256** (310,000 iteraciones) para respaldos portables y limpieza segura en memoria (`CryptoWipe`).
- **`:core-security`** (`com.noctuasilens.core.security`): Protección anti-capturas (`FLAG_SECURE` + `SecureScreenEffect` con conteo de referencias), gestor de bloqueo automático por inactividad (`InactivityLockManager`) y autenticación biométrica/PIN del dispositivo (`BiometricLockHelper`).

## Garantías de Privacidad
- Sin `android.permission.INTERNET` ni analíticas o telemetría (`:core-design` declara únicamente `android.permission.VIBRATE` para háptica).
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
