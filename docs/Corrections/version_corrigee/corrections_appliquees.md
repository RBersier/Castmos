# Corrections : blocs A (cahier des charges), B (retours utilisateurs), C (accessibilité) et D (vérification finale)

Branche : `feature/KT_corrections`
Référence : [synthese_audits.md](../version_initiale/synthese_audits.md), sections « A. Points qui bloquent le cahier des charges », « B. Corrections métier » et « C. Corrections techniques d'accessibilité ».
Captures « avant » : [screenshots_initiaux/](../version_initiale/screenshots_initiaux/).
Captures « après » : [screenshots_corriges/](screenshots_corriges/).

# Bloc A : cahier des charges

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

# Bloc B : corrections métier (retours utilisateurs)

## B1. Home

**Sections renommées** (retour PL : noms peu clairs) :

| Avant | Après |
|---|---|
| Resume Listening | Continue listening |
| Daily Cast | New episodes |
| Feed | Recommended for you |

**« Continue listening » allégé** (retour RK) :

- Trois épisodes au maximum sur l'accueil (`HOME_RESUME_LIMIT`).
- Un lien « See more » ouvre la liste complète, sur un nouvel écran « Continue listening » (`Screen.ContinueListening`, `ContinueListeningScreen`).
- La carte mise en avant a désormais la même taille que les autres (pochette de 48 dp, hauteur minimale de 72 dp, au lieu de 72 dp et 104 dp). Son fond plus clair, sa barre de progression jaune et son bouton lecture jaune suffisent à la distinguer. `ResumeProgress` accepte maintenant des couleurs `fill` et `track`.

**« New episodes » allégé** (retour RK) : les épisodes s'affichent en liste simple avec séparateurs, sans fond ni contour. `EpisodeCard` gagne un paramètre `framed = false` pour cette variante. Les badges « New » passent du jaune à la lavande (texte `Lavender` sur fond `ButtonSecondary`, contraste 7,4:1), pour garder le jaune aux actions de lecture (`ui/components/Common.kt`, `NewBadge`).

**Sous-titre supprimé** (retour RK) : « Based on your science and tech listens » disparaît. « Recommended for you » utilise désormais le même `SectionHeader` que les autres sections, ce qui uniformise les espacements.

Fichiers : `ui/screens/HomeScreen.kt`, `ui/components/EpisodeCards.kt`, `navigation/Destinations.kt`, `ui/CastmosApp.kt`, `ui/screens/SearchListScreens.kt` (`FullListScaffold` passe en `internal` pour être réutilisé).

## B2. Search : recherche en temps réel

Retour RK : la barre de recherche ne réagissait qu'à la validation.

- Dès qu'un caractère est saisi, les résultats remplacent les recherches récentes sous le champ, et se mettent à jour à chaque frappe (state Compose `query`).
- Le type de résultat est celui de la puce sélectionnée. Sans puce, c'est le premier type qui a des résultats (`bestScopeFor`).
- « Go » ou la touche Entrée ouvrent toujours le panneau « Search results ».
- Ouvrir un résultat enregistre la saisie dans les recherches récentes.
- La liste de résultats (compteur, état vide « No … match », lignes) est factorisée dans `SearchResultsList`. L'aperçu en direct et le panneau « Search results » utilisent tous les deux ce composant.

- **Taille fixe du panneau** : le panneau était centré et sa hauteur suivait le nombre de résultats, donc il changeait de taille et le champ se déplaçait à chaque frappe. Il occupe désormais toute la hauteur disponible au-dessus du clavier (`fillMaxHeight()`). L'en-tête, le champ et les filtres restent fixes, et seule la zone en dessous (résultats ou recherches récentes) défile. Elle revient en haut à chaque nouvelle saisie. `OverlayPanel` gagne un paramètre `scrollable = false` pour ce cas.

Fichiers : `ui/overlays/SearchOverlays.kt`, `ui/components/OverlayPanel.kt`.

## B3. Profile

**Library** (retour RK) : l'icône et le nombre sont sur la même ligne, le libellé en dessous. La hauteur minimale de la carte passe de 100 dp à 76 dp. Fichier : `ui/components/PodcastCards.kt` (`LibraryCard`).

**Graphique d'écoute** (retour RK : abréviations, valeurs précises) :

- **Onglets de période** : « 12mo », « 30d », « 7d », « 24h » deviennent « Year », « Month », « Week », « Day ». « All time » devient « All ». TalkBack lit le nom complet de la période (« Last 7 days »).
- **Graduations de l'axe** : « 60m », « 150h » deviennent « 60 min », « 150 h ». La colonne de l'axe passe de 35 dp à 44 dp.
- **Barres cliquables** : un appui sélectionne la barre, qui passe en violet pastel (`ChartBarCurrent`, la teinte déjà utilisée pour la période en cours), de même que son libellé. Sa valeur exacte s'affiche dans une étiquette pastel au-dessus (« 58 min », « 56 h 5 min »). Tant qu'une barre est sélectionnée, la dernière barre reprend la couleur normale, pour qu'il n'y ait qu'une barre pastel à la fois. Un second appui désélectionne. La sélection est un state Compose remis à zéro au changement de période.
- Une indication « Tap a bar to see its exact value. » s'affiche sous le graphique.

Fichiers : `ui/components/ListeningChart.kt`, `data/Models.kt`, `data/ListeningStatsData.kt`.

**Liked episodes** (retour RK) :

- Le bouton « Play all » est supprimé.
- Les épisodes sont regroupés par podcast. Chaque groupe a un en-tête avec le nom du podcast et son nombre d'épisodes (`GroupHeader`, marqué comme titre pour TalkBack).
- Le compteur devient « 24 episodes saved · 8 shows ».
- Les lignes n'affichent plus le nom du podcast, déjà dans l'en-tête (`showTitleInMeta = false`).

**Liked shows** (retour RK) :

- Les podcasts sont regroupés par thème, dans l'ordre des catégories du catalogue, avec le même `GroupHeader`.
- La ligne n'affiche plus la catégorie, déjà dans l'en-tête (`showCategory = false`).

Fichiers : `ui/screens/LikedEpisodesScreen.kt`, `ui/screens/LikedShowsScreen.kt`, `ui/components/EpisodeCards.kt`, `ui/components/PodcastCards.kt`.

# Bloc C : corrections techniques d'accessibilité

| Point de la synthèse | État | Où |
|---|---|---|
| Contour du champ de recherche à 1,7:1 (minimum 3:1) | Fait avec le bloc A : `FieldBorder` `#7A6896`, 3,6:1 sur `Surface` | voir « Correction associée » ci-dessus |
| Onglets de période abrégés | Fait avec le bloc B : TalkBack lit le nom complet (« Last 7 days ») | `ui/components/ListeningChart.kt` |
| Totaux et stats de Profile lus en plusieurs morceaux | Corrigé : regroupement des nœuds | voir C1 |
| Cartes cliquables sans rôle | Corrigé : `Role.Button` | voir C2 |

## C1. Regroupement des stats pour TalkBack

**Problème.** TalkBack s'arrêtait deux fois par tuile : sur « 14 », puis sur « Shows completed ». Même chose dans « Listening stats », pour « Listening time » puis le total, et pour la période puis les dates.

**Correction.** `Modifier.semantics(mergeDescendants = true) {}` regroupe ces textes en un seul nœud :

- `MetricTile` est lue « 14, Shows completed » (`ui/components/PodcastCards.kt`).
- Le bloc « Listening time » + total est lu « Listening time, 4 h 32 min ».
- Le bloc période + dates est lu « Last 7 days, Nov 19–25 » (`ui/components/ListeningChart.kt`).

## C2. Rôle « bouton » sur les zones cliquables

**Problème.** Les cartes et lignes cliquables avaient un libellé d'action (`onClickLabel`), mais pas de rôle. TalkBack ne les annonçait donc pas comme des boutons.

**Correction.** `role = Role.Button` est ajouté aux 12 zones cliquables qui n'en avaient pas :

- **Cartes d'épisode** : `ResumeFeaturedCard`, `EpisodeCard`, `LikedEpisodeRow` et `PanelRow` (`ui/components/EpisodeCards.kt`).
- **Cartes de podcast et de bibliothèque** : `FeedCard`, `TrendingTile`, `CategoryTile`, `LikedShowRow` et `LibraryCard` (`ui/components/PodcastCards.kt`).
- **Mini-lecteur** : la zone « Open Now playing » (`ui/components/BottomDock.kt`).
- **Recherche** : les lignes de recherches récentes (`ui/overlays/SearchOverlays.kt`).
- **Now playing** : la zone qui ouvre les détails de l'épisode (`ui/overlays/NowPlayingOverlay.kt`).

Les boutons, puces et onglets migrés vers Material 3 (bloc A) avaient déjà leur rôle. Le voile cliquable qui ferme les panneaux n'en a pas besoin : il a déjà un libellé « Close ».

# Bloc D : vérification finale (cahier des charges)

Une relecture du cahier des charges (`docs/consignes/GUI2-Projet-Cahier-des-charges.pdf`) et de la grille d'évaluation a montré trois points faibles sur la cohérence graphique, les composants Material 3 et l'adaptation à deux formats d'écran. Ces corrections ne changent pas le rendu, sauf la navigation en paysage.

## D1. Regroupement des couleurs codées en dur

**Problème.** Environ 66 couleurs étaient écrites en dur (`Color(0xFF…)`) dans les écrans et les composants, souvent en doublon à peu de chose près (`#433354`, `#433459`, `#423451` pour un même contour).

**Correction.** Toutes les couleurs passent par la palette `CastmosColors` (`ui/theme/Color.kt`) :

- 14 nouvelles teintes nommées (`BorderMuted`, `SubtleBorder`, `AccentBorder`, `HighlightSurface`, `FeaturedGradientTop`, `SeekTrack`…), plus 3 teintes de décor (`DecorArc`, `DecorStar`, `DecorDot`) ;
- les quasi-doublons (écart de 1 à 6 points par canal, invisible à l'œil) sont fusionnés avec la teinte existante la plus proche, par exemple `#433354` avec `OverlayBorder`.

Seules les couleurs de l'illustration de l'avatar restent dans `ui/components/ProfileAvatar.kt` : ce sont celles du dessin, pas de l'interface.

## D2. Couleurs lues via le thème Material 3

**Problème.** Le thème Material 3 était défini, mais les écrans lisaient directement `CastmosColors` et jamais `MaterialTheme.colorScheme`.

**Correction.** Le `darkColorScheme` (`ui/theme/Theme.kt`) associe les couleurs Castmos aux rôles Material 3, et les écrans lisent ces rôles via `MaterialTheme.colorScheme` (226 endroits) :

| Rôle Material 3 | Couleur Castmos |
|---|---|
| `primary` / `onPrimary` | Jaune `Primary` / `OnPrimary` |
| `tertiary` | Lavande `Lavender` |
| `background` | `Canvas` |
| `surface` / `surfaceVariant` | `Surface` / `RaisedSurface` |
| `onSurface` / `onSurfaceVariant` | `TextPrimary` / `TextSecondary` |
| `outline` / `outlineVariant` | `SurfaceBorder` / `SurfaceBorderSoft` |
| `error`, `scrim` | `Error`, `Scrim` |

Les teintes sans rôle Material 3 (graphique, états « actif », décor, contours secondaires) restent dans `CastmosColors`, comme palette étendue.

## D3. Navigation latérale en paysage

**Problème.** En paysage, le mini-lecteur et la barre de navigation occupaient près de la moitié de la hauteur de l'écran.

**Correction.** En paysage, une `NavigationRail` Material 3 (`SideNavigation`, `ui/components/BottomDock.kt`) remplace la barre du bas, avec les mêmes onglets, couleurs et indicateur. Seul le mini-lecteur reste en bas. Le contenu gagne environ 100 dp de hauteur. Le choix se fait dans `ui/CastmosApp.kt` selon l'orientation ; le portrait ne change pas.

## D4. Composants maison remplacés par Material 3

**Problème.** Après le bloc A, plusieurs composants interactifs restaient faits à la main (`Box` + `clickable`, `cardSurface`).

**Correction.** Comme pour le bloc A, les signatures des composants Castmos sont conservées. Seule leur implémentation change, et les couleurs de la charte passent par `colors =`.

| Composant Castmos | Composant Material 3 | Fichier |
|---|---|---|
| `RoundIconButton` et ses dérivés (`CloseButton`, `BackButton`, `TransportButton`, `LikeButton`, `PlayButton`) | `OutlinedIconButton` | `ui/components/Buttons.kt` |
| Gros bouton lecture/pause de Now playing | `FilledIconButton` | `ui/overlays/NowPlayingOverlay.kt` |
| Barre de lecture (`SeekBar`) | `Slider`, dessiné en fine ligne sans poignée | `ui/overlays/NowPlayingOverlay.kt` |
| `ProgressLine` (barres de progression) | `LinearProgressIndicator` | `ui/components/Common.kt` |
| `PeriodSelector` (All / Year / Month / Week / Day) | `SingleChoiceSegmentedButtonRow` + `SegmentedButton`, sans coche ni contour | `ui/components/ListeningChart.kt` |
| Cartes (épisodes, podcasts, catégories, bibliothèque, compteurs, `PanelRow`, mini-lecteur) | `Card`, via le nouveau composant réutilisable `CastmosCard` | `ui/components/Common.kt`, `EpisodeCards.kt`, `PodcastCards.kt`, `BottomDock.kt` |
| Faux champ de recherche de l'écran Search | `Surface` cliquable | `ui/screens/SearchScreen.kt` |
| Options d'identité (Edit profile) et destinations de partage | `Surface` sélectionnable (rôle « bouton radio ») | `ui/overlays/ProfileOverlays.kt`, `PlaybackOverlays.kt` |
| « See more », « Remove », « Clear » | `TextButton` | `ui/components/Common.kt`, `EpisodeCards.kt`, `ui/overlays/SearchOverlays.kt` |
| `ToggleActionButton` (« Like episode » / « Liked episode ») | `OutlinedButton` | `ui/components/Buttons.kt` |
| `NewBadge` | `Badge` | `ui/components/Common.kt` |
| `Divider` | `HorizontalDivider` | `ui/components/Common.kt` |

`CastmosCard` garde l'annonce TalkBack de l'action (« Open … ») via un libellé `onClickLabel`, comme avant.

**Restent faits maison, volontairement :**

- **Zones « ouvrir les détails » dans les cartes d'épisode et le mini-lecteur.** C'est une sous-zone de la carte, à côté du bouton lecture. En faire une carte cliquable entière mettrait deux actions au même endroit.
- **Panneaux superposés (`OverlayPanel`) et voile assombri.** Les passer en `ModalBottomSheet` changerait l'animation et la mise en page validées dans Figma.
- **Lignes « Recent searches ».** `ListItem` imposerait d'autres marges, donc le rendu changerait.

**Effet visible.** Aucun, sauf les barres de progression, rentrées d'environ 2 dp à chaque bout à cause de leur extrémité arrondie.

## Vérification

### Bloc A

- `./gradlew :app:testDebugUnitTest :app:assembleDebug` : compilation et tests unitaires OK.
- Contrôle sur l'émulateur (1080 × 2400) :
  - Home, Search et Profile à 100 % : rendu identique à avant, sauf la barre de navigation.
  - Profile à 150 % (`adb shell settings put system font_scale 1.5`) : plus de texte coupé dans les tuiles, mêmes hauteurs sur une rangée.
  - Edit profile : message d'erreur, bouton désactivé, puis Snackbar de confirmation.
  - Recherche : nouveau champ, puces `FilterChip`, bouton « Go ».

### Bloc B

- `./gradlew :app:testDebugUnitTest :app:installDebug` : compilation et tests unitaires OK.
- Contrôle sur l'émulateur :
  - Home : nouvelles sections, 3 épisodes « Continue listening » de même taille, « See more » ouvre la liste complète (4 épisodes), badges « New » en lavande.
  - Search : la saisie de « sig » affiche 3 podcasts sans valider. Le panneau garde la même taille avec 18 résultats (« s ») comme avec 3 (« signa »), et la longue liste défile sous les filtres.
  - Profile : Library sur une ligne, onglets « All / Year / Month / Week / Day », axe « 60 min / 30 min ». L'appui sur « Sun » affiche « 58 min » au-dessus de la barre, passée en violet pastel.
  - Liked episodes groupés par podcast, sans « Play all » ; Liked shows groupés par thème.

### Bloc C

- `./gradlew :app:testDebugUnitTest :app:installDebug` : compilation et tests unitaires OK.
- L'arbre d'accessibilité de Profile (`adb shell uiautomator dump`) expose bien les noms complets des onglets de période et le résumé du graphique.
- `uiautomator` affiche chaque texte séparément et ne montre ni les regroupements ni les rôles. À contrôler avec TalkBack (ou Accessibility Scanner) pour le dossier S07 :
  - une tuile « Lifetime totals » est lue en une seule fois ;
  - une carte Feed est annoncée comme un bouton.

### Bloc D

- `./gradlew :app:testDebugUnitTest :app:installDebug` : compilation et tests unitaires OK.
- `grep "Color(0x"` hors de `ui/theme/` : seul `ProfileAvatar.kt` reste.
- Contrôle sur l'émulateur (1080 × 2400), comparé aux captures précédentes :
  - portrait : Home, Profile (sélecteur de période, graphique, Library, Lifetime totals), Now playing et panneau de recherche identiques ;
  - paysage : navigation latérale sur Profile et Search, contenu plus haut, état conservé à la rotation ;
  - aucun plantage dans le journal (`adb logcat -b crash`).
- Pas encore vérifié avec TalkBack : libellés des cartes (`CastmosCard`) et annonce « Search » du faux champ.

## Captures « après »

À prendre aux mêmes endroits que `screenshots_initiaux/`, en particulier :

- `Accueil_PoliceAgrandie_*`, `Search_PoliceAgrandie_*`, `Profile_PoliceAgrandie_*` (police à 1.5)
- `Profile_Edit` : état invalide, puis Snackbar de confirmation
- `Accueil_1`, `Accueil_2` : sections renommées, « Continue listening » limité, « New episodes » en liste
- Nouvel écran « Continue listening » (via « See more »)
- `Search` : recherche en temps réel pendant la saisie
- `Profile` : Library, onglets de période et barre sélectionnée
- `Profile_LikedEpisodes`, `Profile_LikedShows` : regroupements
- Bloc D : Profile et Search en paysage (navigation latérale), Now playing (boutons et barre de lecture Material 3)
