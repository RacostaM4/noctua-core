package com.noctuasilens.core.design.designsystem

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noctuasilens.core.design.NoctuaBadge
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.branding.NoctuaAppBrand
import com.noctuasilens.core.design.branding.NoctuaBrandIconAnimation
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Single collapsible FAQ item rendered offline inside [NoctuaAboutSection].
 */
@Immutable
data class NoctuaFaqItem(
    val question: String,
    val answer: String
)

/**
 * Open-source library attribution shown inside the Licenses dialog.
 */
@Immutable
data class NoctuaLicenseItem(
    val library: String,
    val license: String,
    val purpose: String
)

/**
 * Sibling application card shown under "Otras apps de Noctua Security".
 */
@Immutable
data class NoctuaEcosystemAppCard(
    val brand: NoctuaAppBrand,
    val name: String,
    val roleEs: String,
    val roleEn: String,
    val url: String
)

/**
 * Configuration model for [NoctuaAboutScreen] and [NoctuaAboutSection].
 */
@Immutable
data class NoctuaAboutConfig(
    val brand: NoctuaAppBrand,
    val appName: String,
    val versionName: String,
    val versionCode: Int,
    val securityBadgeEs: String = "Nivel 1 · 100% Offline · AES-256-GCM · 0 red",
    val securityBadgeEn: String = "Level 1 · 100% Offline · AES-256-GCM · 0 network",
    val supportEmail: String = "soporte@noctuasecurity.org",
    val privacyEmail: String = "privacidad@noctuasecurity.org",
    val privacyPolicyUrl: String,
    val repositoryUrl: String,
    val ecosystemUrl: String = "https://noctuasecurity.org",
    val internetPermissionDeclared: Boolean = false,
    val faqsEs: List<NoctuaFaqItem> = emptyList(),
    val faqsEn: List<NoctuaFaqItem> = emptyList(),
    val extraDiagnosticLines: List<String> = emptyList(),
    val openSourceLicensesEs: List<NoctuaLicenseItem> = defaultNoctuaLicenses(isEnglish = false),
    val openSourceLicensesEn: List<NoctuaLicenseItem> = defaultNoctuaLicenses(isEnglish = true),
    val ecosystemApps: List<NoctuaEcosystemAppCard> = defaultNoctuaEcosystemApps()
)

fun defaultNoctuaLicenses(isEnglish: Boolean): List<NoctuaLicenseItem> = listOf(
    NoctuaLicenseItem(
        library = "noctua-core",
        license = "MIT",
        purpose = if (isEnglish) "Design System, AES-256-GCM crypto & lock helpers"
        else "Sistema de diseño, cifrado AES-256-GCM y utilidades de bloqueo"
    ),
    NoctuaLicenseItem(
        library = "Kotlin Standard Library",
        license = "Apache 2.0",
        purpose = if (isEnglish) "Core language runtime" else "Lenguaje y biblioteca estándar"
    ),
    NoctuaLicenseItem(
        library = "Jetpack Compose & Material 3",
        license = "Apache 2.0",
        purpose = if (isEnglish) "Declarative Android UI" else "Interfaz nativa declarativa en Android"
    ),
    NoctuaLicenseItem(
        library = "AndroidX (Core, Activity, Lifecycle, Biometric)",
        license = "Apache 2.0",
        purpose = if (isEnglish) "System integration & biometric prompts" else "Integración con Android y biometría"
    ),
    NoctuaLicenseItem(
        library = "Space Grotesk, Plus Jakarta Sans & Space Mono",
        license = "SIL OFL 1.1",
        purpose = if (isEnglish) "100% offline bundled typography" else "Tipografía local empaquetada 100% offline"
    )
)

fun defaultNoctuaEcosystemApps(): List<NoctuaEcosystemAppCard> = listOf(
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.CENTINELA,
        name = "Centinela",
        roleEs = "Auditoría de seguridad y 13 videoguías offline",
        roleEn = "Local security audit & 13 offline video guides",
        url = "https://github.com/RacostaM4/Centinela"
    ),
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.PLUMA,
        name = "Pluma",
        roleEs = "Notas multimedia cifradas con AES-256-GCM",
        roleEn = "AES-256-GCM encrypted multimedia notes",
        url = "https://github.com/RacostaM4/NoctuaNotas"
    ),
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.VIGILIA,
        name = "Vigilia",
        roleEs = "Calendario privado 100% offline con respaldo .ics",
        roleEn = "100% offline private calendar with .ics backup",
        url = "https://github.com/RacostaM4/NoctuaCalendario"
    ),
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.CIFRA,
        name = "Cifra",
        roleEs = "Calculadora privada de alta precisión",
        roleEn = "High-precision private calculator",
        url = "https://github.com/RacostaM4/NoctuaCalculadora"
    ),
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.IRIS,
        name = "Iris",
        roleEs = "Próximamente · Bóveda y galería sin EXIF",
        roleEn = "Coming soon · EXIF-free encrypted gallery vault",
        url = "https://noctuasecurity.org"
    ),
    NoctuaEcosystemAppCard(
        brand = NoctuaAppBrand.FOLIO,
        name = "Folio",
        roleEs = "Próximamente · Bóveda de documentos e IDs",
        roleEn = "Coming soon · Encrypted document & ID vault",
        url = "https://noctuasecurity.org"
    )
)

/**
 * Pure JVM helper building non-PII diagnostic reports and RFC-compliant `mailto:` URIs.
 * Zero network calls, zero analytics, zero identifiers.
 */
object NoctuaDiagnosticBuilder {

    fun buildDiagnosticReport(
        appName: String,
        versionName: String,
        versionCode: Int,
        androidRelease: String,
        sdkInt: Int,
        manufacturer: String,
        model: String,
        personality: NoctuaPersonality,
        internetPermissionDeclared: Boolean = false,
        isEnglish: Boolean = false,
        extraLines: List<String> = emptyList()
    ): String {
        val device = listOf(manufacturer.trim(), model.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifBlank { if (isEnglish) "Unknown" else "Desconocido" }
        val networkLabel = if (internetPermissionDeclared) {
            if (isEnglish) "Declared" else "Declarado"
        } else {
            if (isEnglish) "Not declared" else "No declarado"
        }

        val lines = mutableListOf<String>()
        if (isEnglish) {
            lines += "— Noctua Security Local Diagnostic —"
            lines += "App: $appName"
            lines += "Version: v$versionName ($versionCode)"
            lines += "Android: $androidRelease (API $sdkInt)"
            lines += "Device: $device"
            lines += "Visual personality: ${personality.name}"
            lines += "INTERNET permission: $networkLabel"
            lines += "Telemetry: Zero"
        } else {
            lines += "— Diagnóstico Local Noctua Security —"
            lines += "App: $appName"
            lines += "Versión: v$versionName ($versionCode)"
            lines += "Android: $androidRelease (API $sdkInt)"
            lines += "Dispositivo: $device"
            lines += "Personalidad visual: ${personality.name}"
            lines += "Permiso INTERNET: $networkLabel"
            lines += "Telemetría: Cero"
        }
        extraLines.filter { it.isNotBlank() }.forEach { lines += it.trim() }
        return lines.joinToString(separator = "\n")
    }

    fun buildSupportSubject(appName: String, versionName: String, isEnglish: Boolean): String =
        if (isEnglish) "[$appName v$versionName] Support & feedback"
        else "[$appName v$versionName] Soporte y comentarios"

    fun buildSupportMailtoUri(
        supportEmail: String,
        subject: String,
        body: String
    ): String {
        val cleanEmail = supportEmail.trim()
        val encSubject = encodeMailtoComponent(subject)
        val encBody = encodeMailtoComponent(body)
        return "mailto:$cleanEmail?subject=$encSubject&body=$encBody"
    }

    private fun encodeMailtoComponent(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
}

/**
 * Full-screen standardized "Acerca de y Soporte" screen adapting cleanly to
 * `CLASSIC`, `MANGA`, and `TACTICAL` personalities across every Noctua app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoctuaAboutScreen(
    config: NoctuaAboutConfig,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false,
    onReplayGuide: (() -> Unit)? = null,
    onOpenBrandStudio: (() -> Unit)? = null
) {
    val colors = NoctuaThemeTokens.colors
    val spacing = NoctuaThemeTokens.spacing
    val dividerThickness = NoctuaThemeTokens.surfaceStyle.dividerThickness

    NoctuaHalftoneBackground(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                NoctuaArrowBackGlyph(
                                    color = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        title = {
                            Text(
                                text = if (isEnglish) "About & Support" else "Acerca de y Soporte",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                    HorizontalDivider(color = colors.subtleDivider, thickness = dividerThickness)
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = spacing.screenHorizontal,
                        vertical = 18.dp
                    )
            ) {
                NoctuaAboutSection(
                    config = config,
                    isEnglish = isEnglish,
                    onReplayGuide = onReplayGuide,
                    onOpenBrandStudio = onOpenBrandStudio
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Embeddable standardized "Acerca de y Soporte" content column.
 */
@Composable
fun NoctuaAboutSection(
    config: NoctuaAboutConfig,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false,
    onReplayGuide: (() -> Unit)? = null,
    onOpenBrandStudio: (() -> Unit)? = null
) {
    val colors = NoctuaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val typography = NoctuaThemeTokens.typography
    val personality = NoctuaThemeTokens.personality
    val haptics = rememberNoctuaHaptics()
    val context = LocalContext.current

    var expandedFaqIndex by remember { mutableStateOf<Int?>(null) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    val diagnosticReport = remember(config, personality, isEnglish) {
        NoctuaDiagnosticBuilder.buildDiagnosticReport(
            appName = config.appName,
            versionName = config.versionName,
            versionCode = config.versionCode,
            androidRelease = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER ?: "",
            model = Build.MODEL ?: "",
            personality = personality,
            internetPermissionDeclared = config.internetPermissionDeclared,
            isEnglish = isEnglish,
            extraLines = config.extraDiagnosticLines
        )
    }

    val faqs = if (isEnglish) config.faqsEn.ifEmpty { config.faqsEs } else config.faqsEs.ifEmpty { config.faqsEn }
    val licenses = if (isEnglish) config.openSourceLicensesEn else config.openSourceLicensesEs
    val siblingApps = remember(config.brand, config.ecosystemApps) {
        config.ecosystemApps.filter { it.brand != config.brand }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. Identity Header
        NoctuaPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NoctuaBrandIconAnimation(
                    brand = config.brand,
                    progress = 1f,
                    modifier = Modifier.size(84.dp)
                )
                Text(
                    text = config.appName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "v${config.versionName} (${config.versionCode}) · Noctua Security",
                    style = typography.tabularMeta,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                NoctuaBadge(
                    text = if (isEnglish) config.securityBadgeEn else config.securityBadgeEs,
                    accentColor = colors.success
                )
            }
        }

        // 2. Support & Help
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NoctuaSectionHeader(
                title = if (isEnglish) "Support & Help" else "Soporte y Ayuda"
            )
            NoctuaPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptics.subtlePress()
                            val subject = NoctuaDiagnosticBuilder.buildSupportSubject(
                                appName = config.appName,
                                versionName = config.versionName,
                                isEnglish = isEnglish
                            )
                            val bodyPrefix = if (isEnglish) {
                                "Describe your question or issue below:\n\n\n"
                            } else {
                                "Describe tu duda o problema aquí:\n\n\n"
                            }
                            val mailtoUri = NoctuaDiagnosticBuilder.buildSupportMailtoUri(
                                supportEmail = config.supportEmail,
                                subject = subject,
                                body = bodyPrefix + diagnosticReport
                            )
                            openExternalUri(
                                context = context,
                                action = Intent.ACTION_SENDTO,
                                uriString = mailtoUri,
                                fallbackMessage = if (isEnglish) {
                                    "No email app found. Copy diagnostics and write to ${config.supportEmail}"
                                } else {
                                    "No se encontró app de correo. Copia el diagnóstico y escribe a ${config.supportEmail}"
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .noctuaPressScale(),
                        shape = shapes.control,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        NoctuaMailGlyph(
                            color = colors.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Contact support" else "Contactar soporte",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            copyToClipboard(
                                context = context,
                                label = "${config.appName} Diagnostics",
                                text = diagnosticReport
                            )
                            haptics.securityConfirm()
                            Toast.makeText(
                                context,
                                if (isEnglish) "Diagnostic info copied locally"
                                else "Información de diagnóstico copiada",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .noctuaPressScale(),
                        shape = shapes.control,
                        border = BorderStroke(1.dp, colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        NoctuaCopyGlyph(
                            color = colors.primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Copy diagnostic info" else "Copiar información de diagnóstico",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Text(
                        text = config.supportEmail,
                        style = typography.tabularMeta,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (onReplayGuide != null) {
                    NoctuaSurfaceDivider(startIndent = 16.dp)
                    NoctuaListRow(
                        title = if (isEnglish) "View guide & interactive tour" else "Ver guía y recorrido interactivo",
                        subtitle = if (isEnglish) "Replay the welcome and feature walkthrough."
                        else "Repite la bienvenida y el recorrido paso a paso.",
                        leadingContent = {
                            NoctuaExploreGlyph(
                                color = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        hapticOnClick = true,
                        onClick = onReplayGuide
                    )
                }

                if (onOpenBrandStudio != null) {
                    NoctuaSurfaceDivider(startIndent = 16.dp)
                    NoctuaListRow(
                        title = if (isEnglish) "Noctua Intro Studio" else "Estudio de Intros Noctua",
                        subtitle = if (isEnglish) "Preview & record animated ecosystem intros."
                        else "Previsualiza y graba las intros animadas del ecosistema.",
                        leadingContent = {
                            NoctuaPlayGlyph(
                                color = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        hapticOnClick = true,
                        onClick = onOpenBrandStudio
                    )
                }
            }
        }

        // 3. Offline FAQ
        if (faqs.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoctuaSectionHeader(
                    title = if (isEnglish) "Quick FAQ" else "Preguntas frecuentes"
                )
                NoctuaGroupedSurface {
                    faqs.forEachIndexed { index, faq ->
                        if (index > 0) {
                            NoctuaSurfaceDivider(startIndent = 16.dp)
                        }
                        val expanded = expandedFaqIndex == index
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.subtlePress()
                                    expandedFaqIndex = if (expanded) null else index
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = faq.question,
                                    style = typography.rowTitle,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (expanded) "−" else "+",
                                    style = typography.metricValue,
                                    color = colors.primary
                                )
                            }
                            AnimatedVisibility(
                                visible = expanded,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                Text(
                                    text = faq.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Privacy, Transparency & Legal
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NoctuaSectionHeader(
                title = if (isEnglish) "Privacy & Legal" else "Privacidad y Legal"
            )
            NoctuaGroupedSurface {
                // Quick verifiable audit rows
                NoctuaListRow(
                    title = if (isEnglish) "INTERNET permission" else "Permiso INTERNET",
                    leadingContent = {
                        NoctuaShieldCheckGlyph(
                            color = if (config.internetPermissionDeclared) colors.warning else colors.success,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingText = if (config.internetPermissionDeclared) {
                        if (isEnglish) "Declared" else "Declarado"
                    } else {
                        if (isEnglish) "Not declared" else "No declarado"
                    },
                    trailingTextColor = if (config.internetPermissionDeclared) colors.warning else colors.success,
                    statusDotColor = if (config.internetPermissionDeclared) colors.warning else colors.success,
                    showChevron = false
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Telemetry & trackers" else "Telemetría y rastreadores",
                    leadingContent = {
                        NoctuaShieldCheckGlyph(
                            color = colors.success,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingText = if (isEnglish) "Zero" else "Cero",
                    trailingTextColor = colors.success,
                    statusDotColor = colors.success,
                    showChevron = false
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Privacy Policy" else "Política de Privacidad",
                    subtitle = if (isEnglish) "LFPDPPP (Mexico) · Opens in browser"
                    else "LFPDPPP (México) · Se abre en el navegador",
                    leadingContent = {
                        NoctuaExternalGlyph(
                            color = colors.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    hapticOnClick = true,
                    onClick = {
                        openExternalUri(
                            context = context,
                            action = Intent.ACTION_VIEW,
                            uriString = config.privacyPolicyUrl,
                            fallbackMessage = config.privacyPolicyUrl
                        )
                    }
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Privacy & ARCO requests" else "Privacidad y Derechos ARCO",
                    subtitle = config.privacyEmail,
                    leadingContent = {
                        NoctuaMailGlyph(
                            color = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    hapticOnClick = true,
                    onClick = {
                        openExternalUri(
                            context = context,
                            action = Intent.ACTION_SENDTO,
                            uriString = "mailto:${config.privacyEmail}",
                            fallbackMessage = config.privacyEmail
                        )
                    }
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Source code on GitHub" else "Código fuente en GitHub",
                    subtitle = config.repositoryUrl.removePrefix("https://"),
                    leadingContent = {
                        NoctuaCodeGlyph(
                            color = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    hapticOnClick = true,
                    onClick = {
                        openExternalUri(
                            context = context,
                            action = Intent.ACTION_VIEW,
                            uriString = config.repositoryUrl,
                            fallbackMessage = config.repositoryUrl
                        )
                    }
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Open-source licenses" else "Licencias de código abierto",
                    subtitle = if (isEnglish) "Credits & bundled offline fonts" else "Créditos y tipografías offline",
                    leadingContent = {
                        NoctuaDocGlyph(
                            color = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    hapticOnClick = true,
                    onClick = { showLicensesDialog = true }
                )
                NoctuaSurfaceDivider(startIndent = 50.dp)
                NoctuaListRow(
                    title = if (isEnglish) "Ecosystem website" else "Sitio del ecosistema",
                    subtitle = config.ecosystemUrl.removePrefix("https://"),
                    leadingContent = {
                        NoctuaExternalGlyph(
                            color = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    hapticOnClick = true,
                    onClick = {
                        openExternalUri(
                            context = context,
                            action = Intent.ACTION_VIEW,
                            uriString = config.ecosystemUrl,
                            fallbackMessage = config.ecosystemUrl
                        )
                    }
                )
            }
        }

        // 5. Other Noctua Security apps
        if (siblingApps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoctuaSectionHeader(
                    title = if (isEnglish) "More Noctua apps" else "Otras apps de Noctua Security"
                )
                NoctuaGroupedSurface {
                    siblingApps.forEachIndexed { index, app ->
                        if (index > 0) {
                            NoctuaSurfaceDivider(startIndent = 56.dp)
                        }
                        NoctuaListRow(
                            title = app.name,
                            subtitle = if (isEnglish) app.roleEn else app.roleEs,
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(shapes.control)
                                        .background(colors.primarySubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app.name.take(1).uppercase(),
                                        style = typography.rowTitle.copy(fontWeight = FontWeight.Bold),
                                        color = colors.primary
                                    )
                                }
                            },
                            hapticOnClick = true,
                            onClick = {
                                openExternalUri(
                                    context = context,
                                    action = Intent.ACTION_VIEW,
                                    uriString = app.url,
                                    fallbackMessage = app.url
                                )
                            }
                        )
                    }
                }
            }
        }

        Text(
            text = "Noctua Security · Allende, Coahuila, México",
            style = typography.tabularMeta,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            shape = shapes.surface,
            title = {
                Text(
                    text = if (isEnglish) "Open-source licenses" else "Licencias de código abierto",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    licenses.forEach { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.library,
                                    style = typography.rowTitle,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.license,
                                    style = typography.tabularMeta,
                                    color = colors.primary
                                )
                            }
                            Text(
                                text = item.purpose,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text(
                        text = if (isEnglish) "Close" else "Cerrar",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun openExternalUri(
    context: Context,
    action: String,
    uriString: String,
    fallbackMessage: String
) {
    val intent = Intent(action, Uri.parse(uriString)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, fallbackMessage, Toast.LENGTH_LONG).show()
    }
}

// -----------------------------------------------------------------------------
// Lightweight pure-Canvas geometric glyphs (keeps core-design dependency-free)
// -----------------------------------------------------------------------------

@Composable
private fun NoctuaArrowBackGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.11f).coerceAtLeast(1.8f)
        val path = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.18f)
            lineTo(size.width * 0.28f, size.height * 0.50f)
            lineTo(size.width * 0.62f, size.height * 0.82f)
        }
        drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.30f, size.height * 0.50f),
            end = Offset(size.width * 0.84f, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun NoctuaMailGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.5f)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.10f, size.height * 0.20f),
            size = Size(size.width * 0.80f, size.height * 0.60f),
            cornerRadius = CornerRadius(size.minDimension * 0.12f),
            style = Stroke(stroke)
        )
        val flap = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.26f)
            lineTo(size.width * 0.50f, size.height * 0.56f)
            lineTo(size.width * 0.86f, size.height * 0.26f)
        }
        drawPath(flap, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun NoctuaCopyGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.30f, size.height * 0.28f),
            size = Size(size.width * 0.54f, size.height * 0.58f),
            cornerRadius = CornerRadius(size.minDimension * 0.10f),
            style = Stroke(stroke)
        )
        val back = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.68f)
            lineTo(size.width * 0.16f, size.height * 0.68f)
            lineTo(size.width * 0.16f, size.height * 0.16f)
            lineTo(size.width * 0.64f, size.height * 0.16f)
            lineTo(size.width * 0.64f, size.height * 0.24f)
        }
        drawPath(back, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun NoctuaShieldCheckGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.5f)
        val shield = Path().apply {
            moveTo(size.width * 0.50f, size.height * 0.10f)
            lineTo(size.width * 0.84f, size.height * 0.24f)
            lineTo(size.width * 0.84f, size.height * 0.50f)
            cubicTo(
                size.width * 0.84f, size.height * 0.72f,
                size.width * 0.68f, size.height * 0.84f,
                size.width * 0.50f, size.height * 0.92f
            )
            cubicTo(
                size.width * 0.32f, size.height * 0.84f,
                size.width * 0.16f, size.height * 0.72f,
                size.width * 0.16f, size.height * 0.50f
            )
            lineTo(size.width * 0.16f, size.height * 0.24f)
            close()
        }
        drawPath(shield, color, style = Stroke(stroke, join = StrokeJoin.Round))
        val check = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.52f)
            lineTo(size.width * 0.46f, size.height * 0.64f)
            lineTo(size.width * 0.68f, size.height * 0.39f)
        }
        drawPath(check, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun NoctuaExternalGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        val box = Path().apply {
            moveTo(size.width * 0.52f, size.height * 0.18f)
            lineTo(size.width * 0.18f, size.height * 0.18f)
            lineTo(size.width * 0.18f, size.height * 0.82f)
            lineTo(size.width * 0.82f, size.height * 0.82f)
            lineTo(size.width * 0.82f, size.height * 0.48f)
        }
        drawPath(box, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.48f, size.height * 0.52f),
            end = Offset(size.width * 0.84f, size.height * 0.16f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        val tip = Path().apply {
            moveTo(size.width * 0.60f, size.height * 0.16f)
            lineTo(size.width * 0.84f, size.height * 0.16f)
            lineTo(size.width * 0.84f, size.height * 0.40f)
        }
        drawPath(tip, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun NoctuaExploreGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        drawCircle(
            color = color,
            radius = size.minDimension * 0.40f,
            center = Offset(size.width / 2f, size.height / 2f),
            style = Stroke(stroke)
        )
        val needle = Path().apply {
            moveTo(size.width * 0.64f, size.height * 0.36f)
            lineTo(size.width * 0.55f, size.height * 0.55f)
            lineTo(size.width * 0.36f, size.height * 0.64f)
            lineTo(size.width * 0.45f, size.height * 0.45f)
            close()
        }
        drawPath(needle, color, style = Stroke(stroke, join = StrokeJoin.Round))
    }
}

@Composable
private fun NoctuaPlayGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        drawCircle(
            color = color,
            radius = size.minDimension * 0.40f,
            center = Offset(size.width / 2f, size.height / 2f),
            style = Stroke(stroke)
        )
        val tri = Path().apply {
            moveTo(size.width * 0.43f, size.height * 0.34f)
            lineTo(size.width * 0.68f, size.height * 0.50f)
            lineTo(size.width * 0.43f, size.height * 0.66f)
            close()
        }
        drawPath(tri, color)
    }
}

@Composable
private fun NoctuaCodeGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        val left = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.28f)
            lineTo(size.width * 0.14f, size.height * 0.50f)
            lineTo(size.width * 0.34f, size.height * 0.72f)
        }
        val right = Path().apply {
            moveTo(size.width * 0.66f, size.height * 0.28f)
            lineTo(size.width * 0.86f, size.height * 0.50f)
            lineTo(size.width * 0.66f, size.height * 0.72f)
        }
        drawPath(left, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(right, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.56f, size.height * 0.22f),
            end = Offset(size.width * 0.44f, size.height * 0.78f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun NoctuaDocGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.095f).coerceAtLeast(1.4f)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.18f, size.height * 0.12f),
            size = Size(size.width * 0.64f, size.height * 0.76f),
            cornerRadius = CornerRadius(size.minDimension * 0.10f),
            style = Stroke(stroke)
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.36f),
            end = Offset(size.width * 0.68f, size.height * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.54f),
            end = Offset(size.width * 0.68f, size.height * 0.54f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.72f),
            end = Offset(size.width * 0.54f, size.height * 0.72f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
