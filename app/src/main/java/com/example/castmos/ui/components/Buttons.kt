package com.example.castmos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

/**
 * Bouton icône rond : `OutlinedIconButton` Material 3, de [circleSize] de diamètre,
 * centré dans une zone tactile de 48 dp (la place qu'il occupe dans la mise en page).
 * Sert pour la navigation (retour, fermer), les commandes du lecteur et le « like ».
 */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    circleSize: Dp = 40.dp,
    iconSize: Dp = 14.dp,
    background: Color = MaterialTheme.colorScheme.surface,
    border: Color? = CastmosColors.OverlayBorder,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    stateDescription: String? = null,
) {
    Box(modifier.size(48.dp), contentAlignment = Alignment.Center) {
        OutlinedIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(circleSize)
                .semantics { if (stateDescription != null) this.stateDescription = stateDescription },
            shape = CircleShape,
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = background,
                contentColor = tint,
                disabledContainerColor = background,
                disabledContentColor = tint,
            ),
            border = border?.let { BorderStroke(1.dp, it) },
        ) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

/** Bouton fermer (croix) des panneaux. */
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) = RoundIconButton(
    icon = CastmosIcons.Close,
    contentDescription = "Close",
    onClick = onClick,
    modifier = modifier,
    iconSize = 12.dp,
)

/** Bouton retour (flèche) des panneaux. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) = RoundIconButton(
    icon = CastmosIcons.Back,
    contentDescription = "Back",
    onClick = onClick,
    modifier = modifier,
    iconSize = 16.dp,
)

/** Bouton de commande du lecteur, avec un état actif jaune (shuffle, repeat). */
@Composable
fun TransportButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    iconSize: Dp = 16.dp,
) = RoundIconButton(
    icon = icon,
    contentDescription = contentDescription,
    onClick = onClick,
    modifier = modifier,
    stateDescription = if (active) "On" else null,
    circleSize = 42.dp,
    iconSize = iconSize,
    background = if (active) CastmosColors.ActiveSurface else MaterialTheme.colorScheme.surfaceVariant,
    border = if (active) CastmosColors.ActiveBorder else CastmosColors.RaisedBorder,
    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
)

/** Cœur « aimer » : contour violet, ou cœur plein jaune quand l'élément est aimé. */
@Composable
fun LikeButton(
    liked: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) = RoundIconButton(
    icon = if (liked) CastmosIcons.HeartFilled else CastmosIcons.Heart,
    contentDescription = contentDescription,
    onClick = onClick,
    modifier = modifier,
    stateDescription = if (liked) "Liked" else "Not liked",
    circleSize = 42.dp,
    iconSize = 17.dp,
    background = if (liked) CastmosColors.ActiveSurface else MaterialTheme.colorScheme.surfaceVariant,
    border = if (liked) CastmosColors.ActiveBorder else CastmosColors.LikeBorder,
    tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
)

enum class PlayButtonStyle { Primary, Secondary }

/** Bouton lecture rond : jaune (action principale) ou violet (action secondaire). */
@Composable
fun PlayButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    style: PlayButtonStyle = PlayButtonStyle.Secondary,
    playing: Boolean = false,
) {
    val primary = style == PlayButtonStyle.Primary
    RoundIconButton(
        icon = if (playing) CastmosIcons.Pause else CastmosIcons.Play,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        circleSize = if (primary) 44.dp else 38.dp,
        iconSize = if (playing) 14.dp else 15.dp,
        background = if (primary) MaterialTheme.colorScheme.primary else CastmosColors.ButtonSecondary,
        border = null,
        tint = if (primary) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.tertiary,
    )
}

/** Bouton plein jaune (Save profile, Resume episode, Play all…) : `Button` Material 3. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    height: Dp = 48.dp,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = height),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = CastmosColors.ButtonSecondary,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingIcon != null) Icon(leadingIcon, null, modifier = Modifier.size(12.dp))
            Text(
                text,
                style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
                modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            )
            trailing?.invoke(this)
        }
    }
}

/** Bouton à contour (Cancel, Done, Share, Up next…) : `OutlinedButton` Material 3. */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    background: Color = MaterialTheme.colorScheme.surfaceVariant,
    border: Color = CastmosColors.RaisedBorder,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    centered: Boolean = icon == null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = background, contentColor = textColor),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = if (!centered && trailing != null) Modifier.weight(1f) else Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) Icon(icon, null, modifier = Modifier.size(18.dp))
            Text(
                text,
                style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
            )
            trailing?.invoke(this)
        }
    }
}

/** Action à deux états (« Like episode » / « Liked episode ») : `OutlinedButton` Material 3. */
@Composable
fun ToggleActionButton(
    label: String,
    selectedLabel: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { stateDescription = if (selected) "On" else "Off" },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) CastmosColors.ActiveBorder else CastmosColors.OverlayBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) CastmosColors.ActiveSurface else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
        ),
    ) {
        Text(
            if (selected) selectedLabel else label,
            style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

/** Puce de filtre (portée de recherche, type de résultat) : `FilterChip` Material 3. */
@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold)) },
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = CastmosColors.ChipSelected,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = CastmosColors.BorderMuted,
            selectedBorderColor = CastmosColors.ChipSelectedBorder,
        ),
    )
}
