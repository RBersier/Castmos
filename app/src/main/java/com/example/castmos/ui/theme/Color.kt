package com.example.castmos.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palette Castmos, reprise de la charte du prototype (section « 00 — Design System »).
 * Les six couleurs de marque sont complétées par les teintes de surface utilisées
 * dans les cartes, overlays et états sélectionnés.
 */
object CastmosColors {
    // Couleurs de marque
    val Canvas = Color(0xFF0B0912)          // Deep Space
    val Surface = Color(0xFF1C142B)         // Dark Violet
    val Secondary = Color(0xFF8B5CF6)       // Bright Violet
    val Primary = Color(0xFFFACC15)         // Stellar Yellow
    val TextPrimary = Color(0xFFF8FAFC)     // Off White
    val TextSecondary = Color(0xFFA5A1B5)   // Muted Violet

    // Accents
    val Lavender = Color(0xFFC9AFFB)
    val LavenderSoft = Color(0xFFD0B9FA)
    val TextMuted = Color(0xFFBDB6CC)
    val OnPrimary = Color(0xFF171006)
    val Error = Color(0xFFFFB4AB)           // Erreurs de saisie (rouge clair lisible sur fond sombre)

    // Surfaces & contours
    val CardDark = Color(0xFF14101F)
    val CardBorder = Color(0xFF2E233C)
    val SurfaceBorder = Color(0xFF433351)
    val SurfaceBorderSoft = Color(0xFF37294D)
    val FieldBorder = Color(0xFF7A6896)     // Contour des champs de saisie (≥ 3:1 sur le fond)
    val OverlaySurface = Color(0xFF151020)
    val OverlayBorder = Color(0xFF433454)
    val RaisedSurface = Color(0xFF20172F)
    val RaisedBorder = Color(0xFF433253)
    val ButtonSecondary = Color(0xFF322547)
    val Divider = Color(0xFF433454)
    val Scrim = Color(0xB3060410)

    // Navigation & lecteur
    val Dock = Color(0xFF100C1A)
    val NavBar = Color(0xFF16101F)
    val NavDivider = Color(0xFF382C49)
    val NavIndicator = Color(0xFF42351B)
    val MiniPlayer = Color(0xFF231A35)
    val MiniPlayerBorder = Color(0xFF413355)
    val ProgressTrack = Color(0xFF675783)

    // États « actif / aimé » (jaune sur fond brun)
    val ActiveSurface = Color(0xFF3B3021)
    val ActiveBorder = Color(0xFF81682E)
    val ChipSelected = Color(0xFF403323)
    val ChipSelectedBorder = Color(0xFF7C592E)
    val LikeBorder = Color(0xFF644C78)

    // Graphique d'écoute
    val ChartBar = Color(0xFF7558B8)
    val ChartBarCurrent = Color(0xFFCFB6FF)
    val ChartBarEmpty = Color(0xFF5B486E)
    val ChartGrid = Color(0xFF46385A)

    // Teintes complémentaires (anciennes couleurs codées en dur dans les écrans).
    val BorderMuted = Color(0xFF473759)         // Contours de lignes de résultats, puces, panneaux de détail
    val SubtleBorder = Color(0xFF3C3154)        // Contours discrets (détails podcast, édition du profil)
    val AccentBorder = Color(0xFF665187)        // Boutons à contour lavande (Edit profile, Cancel, Done)
    val AccentBorderMuted = Color(0xFF604875)   // Bouton lecture des lignes aimées, ligne mise en avant
    val CoverBorder = Color(0xFF534265)         // Pochette neutre
    val HighlightSurface = Color(0xFF2C203F)    // Fond d'élément mis en avant (ligne en cours, pochette neutre)
    val ShareSelectedSurface = Color(0xFF2D2512) // Destination de partage sélectionnée
    val FeaturedGradientTop = Color(0xFF291D3E) // Carte « Continue listening » mise en avant (dégradé)
    val FeaturedGradientBottom = Color(0xFF1B132B)
    val SeekTrack = Color(0xFF51405F)           // Rail de la barre de lecture (Now playing)
    val LogoSurface = Color(0xFF251A37)         // Pastille du logo

    // Décor (arcs orbitaux, étoiles des en-têtes et des cartes)
    val DecorArc = Color(0xFF553C72)
    val DecorStar = Color(0xFFA783DE)
    val DecorDot = Color(0xFF705195)
}
