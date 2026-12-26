package com.noctuasilens.core.design.branding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Renders the Obsidian squircle container with the animated metamorphosis from the
 * Noctua Security Owl emblem into the target [brand] icon at [progress] (`0f..1f`).
 */
@Composable
fun NoctuaBrandIconAnimation(
    brand: NoctuaAppBrand,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .size(144.dp)
            .clip(shape)
            .background(NoctuaBrandPalette.SquircleSurface)
            .border(1.dp, NoctuaBrandPalette.SquircleBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ambient = NoctuaTransitionTimeline.easeOutCubic(
                NoctuaTransitionTimeline.segment(clamped, 0.0f, 0.35f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NoctuaBrandPalette.Emerald.copy(alpha = 0.14f * ambient),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.56f
                )
            )
            withNoctuaViewport {
                when (brand) {
                    NoctuaAppBrand.CENTINELA -> drawCentinelaMorph(clamped)
                    NoctuaAppBrand.PLUMA -> drawPlumaMorph(clamped)
                    NoctuaAppBrand.IRIS -> drawIrisMorph(clamped)
                    NoctuaAppBrand.FOLIO -> drawFolioMorph(clamped)
                    NoctuaAppBrand.VIGILIA -> drawVigiliaMorph(clamped)
                    NoctuaAppBrand.CIFRA -> drawCifraMorph(clamped)
                    NoctuaAppBrand.ECO -> drawEcoMorph(clamped)
                    NoctuaAppBrand.SUSURRO -> drawSusurroMorph(clamped)
                    NoctuaAppBrand.VUELO -> drawVueloMorph(clamped)
                }
            }
        }
    }
}

/**
 * Full-screen Obsidian animated launch splash for any Noctua Security application.
 * Plays the 3-act Owl -> App metamorphosis, reveals typography, then invokes [onFinished].
 */
@Composable
fun NoctuaBrandSplash(
    brand: NoctuaAppBrand,
    onFinished: () -> Unit,
    durationMillis: Int = NoctuaTransitionTimeline.SPLASH_DURATION_MS,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(brand, durationMillis) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing)
        )
        delay(280)
        onFinished()
    }

    val titleAlpha = NoctuaTransitionTimeline.easeOutCubic(
        NoctuaTransitionTimeline.segment(progress.value, 0.62f, 0.90f)
    )
    val footerAlpha = NoctuaTransitionTimeline.easeOutCubic(
        NoctuaTransitionTimeline.segment(progress.value, 0.16f, 0.48f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NoctuaBrandPalette.ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NoctuaBrandIconAnimation(
                brand = brand,
                progress = progress.value,
                modifier = Modifier.size(144.dp)
            )
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = brand.displayName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                ),
                color = NoctuaBrandPalette.White,
                modifier = Modifier.alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = brand.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = NoctuaBrandPalette.Slate,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )
        }

        Text(
            text = "by Noctua Security",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.0.sp),
            color = NoctuaBrandPalette.EmeraldBright,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .alpha(footerAlpha * 0.92f)
        )
    }
}

/**
 * Interactive cinema studio showcasing all 9 Noctua Security brand transitions.
 * Includes a clean recording mode (hides all controls on Obsidian `#0C1116`) for
 * recording promo videos and update announcements.
 */
@Composable
fun NoctuaBrandShowcase(
    initialBrand: NoctuaAppBrand = NoctuaAppBrand.CENTINELA,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedBrand by remember { mutableStateOf(initialBrand) }
    var useCinemaSpeed by remember { mutableStateOf(true) }
    var cleanRecordingMode by remember { mutableStateOf(false) }
    var replayTrigger by remember { mutableIntStateOf(0) }

    val progress = remember { Animatable(0f) }
    val durationMs = if (useCinemaSpeed) {
        NoctuaTransitionTimeline.CINEMA_DURATION_MS
    } else {
        NoctuaTransitionTimeline.SPLASH_DURATION_MS
    }

    LaunchedEffect(selectedBrand, useCinemaSpeed, replayTrigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
    }

    val titleAlpha = NoctuaTransitionTimeline.easeOutCubic(
        NoctuaTransitionTimeline.segment(progress.value, 0.56f, 0.88f)
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NoctuaBrandPalette.ObsidianBg)
            .clickable(
                enabled = cleanRecordingMode,
                interactionSource = interactionSource,
                indication = null
            ) {
                cleanRecordingMode = false
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Centered animated emblem & brand typography (stays visible in clean recording mode)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NoctuaBrandIconAnimation(
                brand = selectedBrand,
                progress = progress.value,
                modifier = Modifier.size(if (cleanRecordingMode) 176.dp else 156.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = selectedBrand.displayName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = NoctuaBrandPalette.White,
                modifier = Modifier.alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = selectedBrand.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = NoctuaBrandPalette.Slate,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "by Noctua Security",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.1.sp),
                color = NoctuaBrandPalette.EmeraldBright,
                modifier = Modifier.alpha(titleAlpha)
            )
        }

        // Top controls (hidden in clean recording mode)
        AnimatedVisibility(
            visible = !cleanRecordingMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estudio de Intros Noctua",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NoctuaBrandPalette.White
                    )
                    TextButton(onClick = onClose) {
                        Text("Cerrar", color = NoctuaBrandPalette.EmeraldBright)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoctuaAppBrand.entries.forEach { brand ->
                        FilterChip(
                            selected = brand == selectedBrand,
                            onClick = { selectedBrand = brand },
                            label = { Text(brand.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NoctuaBrandPalette.Emerald,
                                selectedLabelColor = NoctuaBrandPalette.DarkInk,
                                containerColor = NoctuaBrandPalette.SquircleSurface,
                                labelColor = NoctuaBrandPalette.White
                            )
                        )
                    }
                }
            }
        }

        // Bottom controls (hidden in clean recording mode)
        AnimatedVisibility(
            visible = !cleanRecordingMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = selectedBrand.transitionDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = NoctuaBrandPalette.Slate,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !useCinemaSpeed,
                        onClick = { useCinemaSpeed = false },
                        label = { Text("App (1.65s)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NoctuaBrandPalette.EmeraldDark,
                            selectedLabelColor = NoctuaBrandPalette.White,
                            containerColor = NoctuaBrandPalette.SquircleSurface,
                            labelColor = NoctuaBrandPalette.Slate
                        )
                    )
                    FilterChip(
                        selected = useCinemaSpeed,
                        onClick = { useCinemaSpeed = true },
                        label = { Text("Cine / Video (2.8s)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NoctuaBrandPalette.EmeraldDark,
                            selectedLabelColor = NoctuaBrandPalette.White,
                            containerColor = NoctuaBrandPalette.SquircleSurface,
                            labelColor = NoctuaBrandPalette.Slate
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { replayTrigger++ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reproducir", color = NoctuaBrandPalette.White)
                    }
                    Button(
                        onClick = {
                            cleanRecordingMode = true
                            replayTrigger++
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NoctuaBrandPalette.Emerald,
                            contentColor = NoctuaBrandPalette.DarkInk
                        )
                    ) {
                        Text("Modo Grabación", fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = "En Modo Grabación toca cualquier parte de la pantalla para restaurar los controles.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NoctuaBrandPalette.Slate.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
