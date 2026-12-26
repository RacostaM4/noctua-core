package com.noctuasilens.core.design.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoctuaAboutDiagnosticTest {

    @Test
    fun diagnosticReportSpanishIncludesRequiredMetadataAndNoNetworkClaim() {
        val report = NoctuaDiagnosticBuilder.buildDiagnosticReport(
            appName = "Vigilia",
            versionName = "0.1.0",
            versionCode = 1,
            androidRelease = "16",
            sdkInt = 36,
            manufacturer = "Google",
            model = "Pixel 9",
            personality = NoctuaPersonality.TACTICAL,
            internetPermissionDeclared = false,
            isEnglish = false,
            extraLines = listOf("Cifrado: AES-256-GCM")
        )

        assertTrue(report.contains("App: Vigilia"))
        assertTrue(report.contains("v0.1.0 (1)"))
        assertTrue(report.contains("Android: 16 (API 36)"))
        assertTrue(report.contains("Dispositivo: Google Pixel 9"))
        assertTrue(report.contains("TACTICAL"))
        assertTrue(report.contains("Permiso INTERNET: No declarado"))
        assertTrue(report.contains("Telemetría: Cero"))
        assertTrue(report.contains("Cifrado: AES-256-GCM"))
    }

    @Test
    fun diagnosticReportEnglishLocalizesCorrectly() {
        val report = NoctuaDiagnosticBuilder.buildDiagnosticReport(
            appName = "Cifra",
            versionName = "0.1.0",
            versionCode = 1,
            androidRelease = "15",
            sdkInt = 35,
            manufacturer = "",
            model = "",
            personality = NoctuaPersonality.MANGA,
            internetPermissionDeclared = false,
            isEnglish = true
        )

        assertTrue(report.contains("App: Cifra"))
        assertTrue(report.contains("Device: Unknown"))
        assertTrue(report.contains("INTERNET permission: Not declared"))
        assertTrue(report.contains("Telemetry: Zero"))
    }

    @Test
    fun supportMailtoUriEncodesSubjectAndBodyWithPercentTwenty() {
        val uri = NoctuaDiagnosticBuilder.buildSupportMailtoUri(
            supportEmail = "soporte-centinela@noctuasecurity.org",
            subject = "[Centinela v0.3.2-beta] Soporte y comentarios",
            body = "Línea 1\nLínea 2"
        )

        assertTrue(uri.startsWith("mailto:soporte-centinela@noctuasecurity.org?subject="))
        assertFalse("Mailto URI must use %20 instead of +", uri.contains("+"))
        assertTrue(uri.contains("%20"))
        assertTrue(uri.contains("%0A"))
    }

    @Test
    fun defaultEcosystemCatalogContainsActiveAndPlannedApps() {
        val apps = defaultNoctuaEcosystemApps()
        val names = apps.map { it.name }
        assertTrue(names.containsAll(listOf("Centinela", "Pluma", "Vigilia", "Cifra", "Iris", "Folio")))
        assertEquals(apps.size, names.toSet().size)
        apps.forEach { app ->
            assertTrue(app.url.startsWith("https://"))
        }
    }
}
