package com.noctuasilens.core.design.branding

import androidx.compose.runtime.Immutable

/**
 * Official catalog of the 9 applications in the Noctua Security ecosystem
 * and their signature animated transitions from the Noctua Owl emblem.
 */
@Immutable
enum class NoctuaAppBrand(
    val displayName: String,
    val tagline: String,
    val transitionDescription: String
) {
    CENTINELA(
        displayName = "Centinela",
        tagline = "Auditoría de seguridad 100% local",
        transitionDescription = "El búho abre sus alas luminosas para convertirse en el faro protector."
    ),
    PLUMA(
        displayName = "Pluma",
        tagline = "Notas multimedia cifradas offline",
        transitionDescription = "Una pluma esmeralda del búho cae suavemente sobre una hoja con escudo."
    ),
    IRIS(
        displayName = "Iris",
        tagline = "Galería y bóveda privada sin EXIF",
        transitionDescription = "La mirada del búho se acerca hacia su iris esmeralda formando el marco de galería."
    ),
    FOLIO(
        displayName = "Folio",
        tagline = "Documentos e identificaciones cifradas",
        transitionDescription = "La mirada del búho se disuelve en el escudo y se despliega como carpeta segura."
    ),
    VIGILIA(
        displayName = "Vigilia",
        tagline = "Calendario privado 100% offline",
        transitionDescription = "El búho se eleva hacia la luna creciente que ilumina la cuadrícula del calendario."
    ),
    CIFRA(
        displayName = "Cifra",
        tagline = "Calculadora privada de alta precisión",
        transitionDescription = "La mirada del búho se alinea en una retícula esmeralda de precisión matemática."
    ),
    ECO(
        displayName = "Eco",
        tagline = "Llamadas privadas y anti-spam",
        transitionDescription = "El pico del búho emite ondas sonoras esmeralda que forman el ícono de Eco."
    ),
    SUSURRO(
        displayName = "Susurro",
        tagline = "Mensajería cifrada de extremo a extremo",
        transitionDescription = "Los ojos del búho se cierran suavemente y se deslizan en dos burbujas secretas."
    ),
    VUELO(
        displayName = "Vuelo",
        tagline = "VPN privada y sigilo de red",
        transitionDescription = "Las alas del búho se despliegan en un escudo aerodinámico de privacidad."
    )
}

/**
 * Pure deterministic phase interpolation helpers for the 3-act Noctua transition timeline:
 * - Act 1 (`0.00..0.32`): Noctua Owl emblem reveal & emerald pulse
 * - Act 2 (`0.32..0.76`): App-specific geometric metamorphosis
 * - Act 3 (`0.76..1.00`): Final icon settle, glow & typography reveal
 */
object NoctuaTransitionTimeline {
    const val SPLASH_DURATION_MS: Int = 1_650
    const val CINEMA_DURATION_MS: Int = 2_800

    fun segment(progress: Float, start: Float, end: Float): Float {
        if (end <= start) return if (progress >= end) 1f else 0f
        return ((progress - start) / (end - start)).coerceIn(0f, 1f)
    }

    fun easeOutCubic(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        val inv = 1f - clamped
        return 1f - inv * inv * inv
    }

    fun easeInOutCubic(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        return if (clamped < 0.5f) {
            4f * clamped * clamped * clamped
        } else {
            val f = -2f * clamped + 2f
            1f - (f * f * f) / 2f
        }
    }

    fun lerp(start: Float, stop: Float, fraction: Float): Float {
        return start + (stop - start) * fraction.coerceIn(0f, 1f)
    }
}
