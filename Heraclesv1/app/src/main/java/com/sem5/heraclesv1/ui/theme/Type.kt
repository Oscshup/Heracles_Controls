package com.sem5.heraclesv1.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.R

/**
 * The three type families the design calls for, pulled at runtime from Google
 * Fonts (no bundled binaries). If the provider is unavailable the platform
 * falls back to its default family, so text always renders.
 *
 *   Cinzel   → display / headline / title  (the mythic wordmark)
 *   Plex Sans→ body / label
 *   Plex Mono→ every numeric readout (tabular)
 */
private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val cinzelFont = GoogleFont("Cinzel")
private val plexSansFont = GoogleFont("IBM Plex Sans")
private val plexMonoFont = GoogleFont("IBM Plex Mono")

val Cinzel = FontFamily(
    Font(googleFont = cinzelFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = cinzelFont, fontProvider = provider, weight = FontWeight.Bold),
)

val PlexSans = FontFamily(
    Font(googleFont = plexSansFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = plexSansFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = plexSansFont, fontProvider = provider, weight = FontWeight.SemiBold),
)

/** Use for numbers so digits stay tabular and on-brand. */
val PlexMono = FontFamily(
    Font(googleFont = plexMonoFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = plexMonoFont, fontProvider = provider, weight = FontWeight.Medium),
)

val HeraclesTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 40.sp),
    displayMedium = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    displaySmall = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    headlineLarge = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    headlineMedium = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.Bold, fontSize = 19.sp),
    headlineSmall = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    titleLarge = TextStyle(fontFamily = Cinzel, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    titleMedium = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    titleSmall = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    bodyLarge = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Normal, fontSize = 11.sp),
    labelLarge = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 11.sp),
    labelSmall = TextStyle(fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 10.sp),
)
