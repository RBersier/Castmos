# Corrections : bloc A (cahier des charges)

Branche : `feature/KT_corrections`
Référence : [CastmosAudit_Synthese.md](CastmosAudit_Synthese.md), section « A. Points qui bloquent le cahier des charges ».
Captures « avant » : [screenshots_initiaux/](screenshots_initiaux/).

## A1. Composants Material 3

**Problème.** Hormis le `Scaffold`, tous les composants interactifs étaient faits à la main (`Box`, `Row` + `clickable`, `BasicTextField`), alors que le cahier demande des composants Material 3.

**Corrections.** Les signatures des composants Castmos sont conservées : les écrans qui les utilisent n'ont pas changé. Seule leur implémentation repose désormais sur Material 3, avec les couleurs de la charte passées via `colors =`.

| Composant Castmos | Composant Material 3 | Fichier |
|---|---|---|
| `BottomNavigation` / `NavItem` | `NavigationBar` + `NavigationBarItem` | `ui/components/BottomDock.kt` |
| `PrimaryButton` | `Button` (avec un nouveau paramètre `enabled`) | `ui/components/Buttons.kt` |
| `OutlineButton` | `OutlinedButton` | `ui/components/Buttons.kt` |
| `FilterChip` (portée de recherche) | `FilterChip` | `ui/components/Buttons.kt` |
| Champs « Display name » et « Username » | `OutlinedTextField` | `ui/overlays/ProfileOverlays.kt` |
| Champ de saisie de la recherche + bouton « Go » | `OutlinedTextField` + `TextButton` | `ui/overlays/SearchOverlays.kt` |
| Message de confirmation | `SnackbarHost` + `Snackbar` | `ui/CastmosApp.kt` |

**Effet visible.** La barre de navigation passe de 64 dp à 80 dp, la hauteur standard de Material 3. L'indicateur de l'onglet actif et les couleurs ne changent pas.

## A2. État invalide et confirmation

**Problème.** Dans « Edit profile », avec un nom ou un pseudo vide, « Save profile » restait actif mais l'appui ne faisait rien, sans explication. Après un enregistrement réussi, le panneau se fermait sans confirmation.

**Corrections** (`ui/overlays/ProfileOverlays.kt`, `state/CastmosViewModel.kt`, `ui/CastmosApp.kt`) :

- **Validation et message sous le champ concerné** (`isError` + `supportingText`) :
  - nom vide : « Enter a display name. »
  - pseudo vide : « Enter a username. »
  - pseudo avec un espace : « Usernames can't contain spaces. »
- **« Save profile » désactivé** tant que la saisie est invalide.
- **Confirmation** : après l'enregistrement, une `Snackbar` « Profile updated » apparaît au-dessus du mini-lecteur. Le ViewModel expose le message (`pendingMessage`, `showMessage()`, `messageShown()`), et `CastmosApp` l'affiche une seule fois.
- **Nouvelle couleur d'erreur** `CastmosColors.Error` (`#FFB4AB`), reprise dans le thème (`error`). Contraste de 11,6:1 sur le fond.

**Scénario de démo.** Profile → Edit profile → effacer le nom → le message d'erreur apparaît et le bouton se désactive → choisir une identité → Save profile → la Snackbar apparaît et la carte d'identité est mise à jour.

## A3. Hauteurs fixes et agrandissement du texte

**Problème.** Les cartes avaient une hauteur fixe (`Modifier.height(...)`). Le texte était donc coupé quand on agrandit la police dans les réglages du système (voir `screenshots_initiaux/*_PoliceAgrandie_*.png`).

**Corrections.** `height(x)` est remplacé par `heightIn(min = x)`. Le rendu ne change pas à 100 %, et les cartes s'agrandissent si le texte en a besoin.

| Composant | Avant | Après | Fichier |
|---|---|---|---|
| `ResumeFeaturedCard` | `height(104.dp)` | `heightIn(min = 104.dp)` + marge verticale | `ui/components/EpisodeCards.kt` |
| `EpisodeCard` | `height(72.dp)` | `heightIn(min = 72.dp)` + marge verticale | `ui/components/EpisodeCards.kt` |
| `FeedCard` | `height(108.dp)` | `heightIn(min = 108.dp)` | `ui/components/PodcastCards.kt` |
| `CategoryTile` | `height(64/72.dp)` | `heightIn(min = …)` | `ui/components/PodcastCards.kt` |
| `LibraryCard` | `height(100.dp)` | `heightIn(min = 100.dp)` | `ui/components/PodcastCards.kt` |
| `MetricTile` | `height(64.dp)`, libellé sur 1 ligne | `heightIn(min = 64.dp)`, libellé sur 2 lignes | `ui/components/PodcastCards.kt` |
| `MiniPlayer` | `height(56.dp)` | `heightIn(min = 56.dp)` | `ui/components/BottomDock.kt` |
| Sélecteur de période | `height(48.dp)` | onglets en `heightIn(min = 48.dp)`, hauteur commune | `ui/components/ListeningChart.kt` |
| Champ de recherche (écran Search) | `height(50.dp)` | `heightIn(min = 50.dp)` | `ui/screens/SearchScreen.kt` |
| `ToggleActionButton`, `IdentityOption` | `height(48.dp)` | `heightIn(min = 48.dp)` | `Buttons.kt`, `ProfileOverlays.kt` |

Compléments :

- **Même hauteur sur une rangée** : les rangées Library et Lifetime totals utilisent `height(IntrinsicSize.Min)` + `fillMaxHeight()`. Quand une tuile grandit, les autres de la rangée suivent.
- **Décor des cartes** : les arcs et halos dessinés (`Canvas`) utilisent `matchParentSize()` au lieu de `fillMaxSize()`. Ils suivent ainsi la taille réelle des cartes.
- **Noms de podcast limités à une ligne** (`maxLines = 1`) dans les cartes d'épisode, pour ne pas repousser le titre de l'épisode.

## Correction associée : contraste des champs de saisie

Le contour du champ de recherche était à 1,7:1 sur le fond, sous le minimum de 3:1 (WCAG 1.4.11). Une nouvelle couleur `CastmosColors.FieldBorder` (`#7A6896`) s'applique à tous les champs. Elle est à 3,6:1 sur `Surface` et à 4,0:1 sur le fond de l'écran.

## Vérification

- `./gradlew :app:testDebugUnitTest :app:assembleDebug` : compilation et tests unitaires OK.
- Contrôle sur l'émulateur (1080 × 2400) :
  - Home, Search et Profile à 100 % : rendu identique à avant, sauf la barre de navigation.
  - Profile à 150 % (`adb shell settings put system font_scale 1.5`) : plus de texte coupé dans les tuiles, mêmes hauteurs sur une rangée.
  - Edit profile : message d'erreur, bouton désactivé, puis Snackbar de confirmation.
  - Recherche : nouveau champ, puces `FilterChip`, bouton « Go ».

## Captures « après »

À prendre aux mêmes endroits que `screenshots_initiaux/`, en particulier :

- `Accueil_PoliceAgrandie_*`, `Search_PoliceAgrandie_*`, `Profile_PoliceAgrandie_*` (police à 1.5)
- `Profile_Edit` : état invalide, puis Snackbar de confirmation
