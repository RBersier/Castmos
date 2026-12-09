package com.example.castmos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
 * Bouton rond de 48 dp (zone tactile) contenant une pastille de [circleSize].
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
    background: Color = CastmosColors.Surface,
    border: Color? = CastmosColors.OverlayBorder,
    tint: Color = CastmosColors.TextPrimary,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(background)
                .let { if (border != null) it.border(1.dp, border, CircleShape) else it },
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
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
    modifier = modifier.semantics { if (active) stateDescription = "On" },
    circleSize = 42.dp,
    iconSize = iconSize,
    background = if (active) CastmosColors.ActiveSurface else CastmosColors.RaisedSurface,
    border = if (active) CastmosColors.ActiveBorder else CastmosColors.RaisedBorder,
    tint = if (active) CastmosColors.Primary else CastmosColors.TextPrimary,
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
    modifier = modifier.semantics { stateDescription = if (liked) "Liked" else "Not liked" },
    circleSize = 42.dp,
    iconSize = 17.dp,
    background = if (liked) CastmosColors.ActiveSurface else CastmosColors.RaisedSurface,
    border = if (liked) CastmosColors.ActiveBorder else CastmosColors.LikeBorder,
    tint = if (liked) CastmosColors.Primary else CastmosColors.Lavender,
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
        background = if (primary) CastmosColors.Primary else CastmosColors.ButtonSecondary,
        border = null,
        tint = if (primary) CastmosColors.Canvas else CastmosColors.Lavender,
    )
}

/** Bouton plein jaune (Save profile, Resume episode, Play all…). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    height: Dp = 48.dp,
) {
    Row(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(CastmosColors.Primary)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, if (trailing == null && leadingIcon == null) Alignment.CenterHorizontally else Alignment.Start),
    ) {
        if (leadingIcon != null) Icon(leadingIcon, null, tint = CastmosColors.OnPrimary, modifier = Modifier.size(12.dp))
        Text(
            text,
            style = CastmosType.Body.copy(fontWeight = FontWeight.Bold),
            color = CastmosColors.OnPrimary,
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
        )
        trailing?.invoke(this)
    }
}

/** Bouton à contour (Cancel, Done, Share, Up next…). */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    background: Color = CastmosColors.RaisedSurface,
    border: Color = CastmosColors.RaisedBorder,
    textColor: Color = CastmosColors.TextPrimary,
    centered: Boolean = icon == null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .cardSurface(background, border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = textColor, modifier = Modifier.size(18.dp))
        Text(
            text,
            style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
        )
        trailing?.invoke(this)
    }
}

/** Action à deux états (« Like episode » / « Liked episode »). */
@Composable
fun ToggleActionButton(
    label: String,
    selectedLabel: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .cardSurface(
                background = if (selected) Color(0xFF3B3020) else CastmosColors.Surface,
                border = if (selected) Color(0xFF806524) else CastmosColors.OverlayBorder,
                shape = shape,
            )
            .clickable(role = Role.Switch, onClick = onClick)
            .semantics { stateDescription = if (selected) "On" else "Off" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (selected) selectedLabel else label,
            style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) CastmosColors.Primary else CastmosColors.Lavender,
        )
    }
}

/** Puce de filtre (portée de recherche, type de résultat). */
@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = CastmosType.Label.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) CastmosColors.Primary else CastmosColors.TextPrimary,
            modifier = Modifier
                .cardSurface(
                    background = if (selected) CastmosColors.ChipSelected else CastmosColors.Surface,
                    border = if (selected) CastmosColors.ChipSelectedBorder else Color(0xFF473759),
                    shape = shape,
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
