package com.example.castmos.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.castmos.data.Catalog
import com.example.castmos.data.ProfileIdentity
import com.example.castmos.navigation.Overlay
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.components.CloseButton
import com.example.castmos.ui.components.LikeButton
import com.example.castmos.ui.components.OutlineButton
import com.example.castmos.ui.components.OverlayHeader
import com.example.castmos.ui.components.OverlayPanel
import com.example.castmos.ui.components.PanelRow
import com.example.castmos.ui.components.PrimaryButton
import com.example.castmos.ui.components.ShowCover
import com.example.castmos.ui.components.cardSurface
import com.example.castmos.ui.icons.CastmosIcons
import com.example.castmos.ui.theme.CastmosColors
import com.example.castmos.ui.theme.CastmosType

private val ProfileBorder = Color(0xFF3A2D50)

/**
 * Modification du profil. Les champs sont modifiables ; les identités de démonstration
 * les remplissent d'un appui. Rien n'est enregistré avant « Save profile ».
 */
@Composable
fun EditProfileOverlay(vm: CastmosViewModel) {
    var name by rememberSaveable { mutableStateOf(vm.identity.name) }
    var handle by rememberSaveable { mutableStateOf(vm.identity.handle) }
    val cleanHandle = handle.trim().let { if (it.isEmpty() || it.startsWith("@")) it else "@$it" }
    val nameError = if (name.isBlank()) "Enter a display name." else null
    val handleError = when {
        cleanHandle.length <= 1 -> "Enter a username."
        cleanHandle.any { it.isWhitespace() } -> "Usernames can't contain spaces."
        else -> null
    }
    val canSave = nameError == null && handleError == null

    OverlayPanel(title = "Edit profile", background = Color(0xFF161021), border = ProfileBorder) {
        OverlayHeader("Edit profile", modifier = Modifier.padding(top = 4.dp), trailing = { CloseButton(onClick = vm::popOverlay) })
        Text(
            "Choose a sample identity, then save.",
            style = CastmosType.Body,
            color = CastmosColors.TextSecondary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp),
        )
        ProfileField("Display name", name, { name = it }, nameError, Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp))
        ProfileField("Username", handle, { handle = it }, handleError, Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp))

        Text(
            "Sample identities",
            style = CastmosType.Title,
            color = CastmosColors.TextPrimary,
            modifier = Modifier.padding(start = 24.dp, top = 17.dp, bottom = 9.dp),
        )
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Catalog.identities.forEach { identity ->
                IdentityOption(
                    identity = identity,
                    selected = identity.name == name.trim() && identity.handle == cleanHandle,
                    onSelect = {
                        name = identity.name
                        handle = identity.handle
                    },
                )
            }
        }

        Row(
            Modifier
                .padding(start = 24.dp, end = 24.dp, top = 14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlineButton(
                text = "Cancel",
                onClick = vm::popOverlay,
                background = Color.Transparent,
                border = Color(0xFF665187),
                textColor = CastmosColors.LavenderSoft,
                modifier = Modifier.weight(0.47f),
            )
            PrimaryButton(
                text = "Save profile",
                enabled = canSave,
                onClick = {
                    vm.saveIdentity(ProfileIdentity(name.trim(), cleanHandle))
                    vm.popOverlay()
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Champ du profil : `OutlinedTextField` Material 3, avec message d'erreur sous le champ. */
@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        textStyle = CastmosType.Title,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CastmosColors.TextPrimary,
            unfocusedTextColor = CastmosColors.TextPrimary,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            focusedBorderColor = CastmosColors.Lavender,
            unfocusedBorderColor = CastmosColors.FieldBorder,
            focusedLabelColor = CastmosColors.Lavender,
            unfocusedLabelColor = CastmosColors.TextSecondary,
            cursorColor = CastmosColors.Primary,
            errorBorderColor = CastmosColors.Error,
            errorLabelColor = CastmosColors.Error,
            errorSupportingTextColor = CastmosColors.Error,
            errorCursorColor = CastmosColors.Error,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun IdentityOption(identity: ProfileIdentity, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .cardSurface(CastmosColors.Surface, ProfileBorder, RoundedCornerShape(12.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(start = 14.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(identity.name, style = CastmosType.Body.copy(fontWeight = FontWeight.SemiBold), color = CastmosColors.TextPrimary)
            Text(identity.handle, style = CastmosType.Caption, color = CastmosColors.TextSecondary)
        }
        if (selected) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(CastmosColors.Primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CastmosIcons.Check, null, tint = CastmosColors.OnPrimary, modifier = Modifier.size(11.dp))
            }
        }
    }
}

/** Épisodes aimés d'un podcast, ouverts depuis « Liked shows ». */
@Composable
fun LibraryShowOverlay(vm: CastmosViewModel, showId: String) {
    val show = Catalog.show(showId)
    val player = vm.player
    val liked = Catalog.episodesOf(showId).filter { vm.library.isEpisodeLiked(it.id) }

    OverlayPanel(title = show.title, background = CastmosColors.OverlaySurface, border = Color(0xFF433354)) {
        OverlayHeader(
            show.title,
            onBack = vm::popOverlay,
            trailing = {
                LikeButton(
                    liked = vm.library.isShowLiked(showId),
                    onClick = { vm.library.toggleShow(showId) },
                    contentDescription = "Like ${show.title}",
                )
            },
        )
        Row(Modifier.padding(start = 24.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ShowCover(show, size = 32.dp, cornerRadius = 8.dp)
            Text(
                show.category,
                style = CastmosType.BodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CastmosColors.Lavender,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        Text(
            "Liked episodes",
            style = CastmosType.Subtitle,
            color = CastmosColors.TextPrimary,
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 12.dp),
        )
        if (liked.isEmpty()) {
            Text(
                "No liked episodes from this show yet.",
                style = CastmosType.Body,
                color = CastmosColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            OutlineButton(
                text = "Browse all episodes",
                onClick = { vm.replaceOverlay(Overlay.ShowDetail(showId)) },
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp)
                    .fillMaxWidth(),
            )
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            liked.forEach { episode ->
                PanelRow(
                    title = episode.title,
                    meta = "${episode.durationMinutes} min",
                    onClick = {
                        player.play(episode.id)
                        vm.closeOverlays()
                        vm.openOverlay(Overlay.NowPlaying)
                    },
                    onClickLabel = "Play",
                    leading = { ShowCover(show, size = 40.dp, cornerRadius = 8.dp) },
                    trailingIcon = CastmosIcons.PlaySmall,
                    trailingTint = CastmosColors.Primary,
                )
            }
        }
    }
}
