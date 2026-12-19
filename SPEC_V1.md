# Especificación V1 — `noctua-core` (`v0.1.0`)

**Organización:** Noctua Security (René Omar Acosta · Allende, Coahuila, México)  
**Licencia:** MIT · **Grupo Maven:** `com.noctuasilens.core`  
**Compatibilidad:** `minSdk = 26`, `compileSdk = 36`, `buildToolsVersion = "36.0.0"`, Kotlin `2.0.0`, AGP `8.9.1`, Gradle `8.11.1`, Jetpack Compose BOM `2024.06.00`.

## 1. Objetivo y Alcance (V1)
Proveer una librería Android multi-módulo, **100% offline** (cero permisos de red, cero telemetría, cero SDKs propietarios) compartida por todo el ecosistema **Noctua Security** (*Centinela*, *Notas*, *Galería*, *Documentos*, *Calendario* y futuras apps).

## 2. Invariantes de Seguridad (No Negociables)
1. **Cero permisos declarados** en los `AndroidManifest.xml` de los 3 módulos (ni `INTERNET`, ni almacenamiento, ni ubicación).
2. **Criptografía estándar y auditable:** exclusivamente `AES/GCM/NoPadding` (256 bits, IV aleatorio de 12 bytes por operación vía `SecureRandom`, tag de autenticación de 128 bits, soporte de AAD) y `PBKDF2WithHmacSHA256` (310,000 iteraciones, salt aleatorio de 16 bytes) para respaldos portables con contraseña.
3. **Cero llaves o secretos hardcodeados**, cero `ECB`, cero `MD5`/`SHA-1` para seguridad, y limpieza explícita de arreglos sensibles en memoria (`CryptoWipe`).
4. **Contraste WCAG AA (`>= 4.5:1`) verificado por prueba unitaria** en todos los temas de `core-design`.
5. **Reproducible / F-Droid ready:** compatible con `includeBuild("../noctua-core")` y `publishToMavenLocal`.

## 3. Módulos de V1
| Módulo | Namespace | Responsabilidad |
| :--- | :--- | :--- |
| `:core-design` | `com.noctuasilens.core.design` | Paleta Obsidiana + Esmeralda + Cian, 4 temas WCAG AA (`DARK`, `LIGHT`, `AMOLED`, `EMERALD`), `NoctuaTheme`, componentes Material 3 (`NoctuaCard`, `NoctuaBadge`, `NoctuaPrimaryButton`) y edge-to-edge Android 15/16. |
| `:core-crypto` | `com.noctuasilens.core.crypto` | `AesGcmCipher` (formato versionado `[0x01][12B IV][ciphertext+tag]`), `AndroidKeyStoreProvider` (AES-256-GCM en Keystore), `PassphraseKeyDerivation` (PBKDF2 310k) y `CryptoWipe`. |
| `:core-security` | `com.noctuasilens.core.security` | `ScreenSecurityHelper` + `SecureScreenEffect` (`FLAG_SECURE`), `InactivityLockManager` (máquina de estados testable para auto-bloqueo) y `BiometricLockHelper` (`BiometricPrompt` con fallback a PIN/patrón). |

## 4. Criterios de Aceptación V1
- `.\gradlew.bat testDebugUnitTest lintDebug assembleRelease --no-daemon` termina con exit `0` y `0` errores de lint.
- Pruebas unitarias pasando en los 3 módulos (incluyendo contraste WCAG AA, round-trip/tamper/AAD de AES-GCM, PBKDF2 y temporizador de bloqueo por inactividad).
- Revisión en contexto fresco (**Goldfish**) aprobada contra `noctua-android-security`.
