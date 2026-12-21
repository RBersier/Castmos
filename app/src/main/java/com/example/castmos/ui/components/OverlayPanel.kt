package com.example.castmos.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/**
 * Carte des panneaux superposés (Now playing, détails, recherche…), centrée à l'écran.
 * Le contenu défile si le panneau dépasse la hauteur disponible. Avec [scrollable] à false,
 * c'est au contenu de gérer son propre défilement (panneau de hauteur fixe).
 */
@Composable
fun OverlayPanel(
    title: String,
    modifier: Modifier = Modifier,
    background: Color = CastmosColors.OverlaySurface,
    border: Color = CastmosColors.OverlayBorder,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .cardSurface(background, border, RoundedCornerShape(24.dp))
            .semantics { paneTitle = title }
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(bottom = 24.dp),
        content = content,
    )
}

/**
 * En-tête de panneau : bouton retour optionnel, titre, puis action à droite
 * (fermer, aimer…).
 */
@Composable
fun OverlayHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (onBack != null) 12.dp else 24.dp, end = 12.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        if (onBack != null) {
            BackButton(onClick = onBack)
            Spacer(Modifier.width(4.dp))
        }
        Text(
            title,
            style = CastmosType.Heading,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        trailing?.invoke()
    }
}

/** Marges horizontales standard du contenu d'un panneau. */
fun Modifier.panelPadding(): Modifier = this.padding(horizontal = 24.dp)
