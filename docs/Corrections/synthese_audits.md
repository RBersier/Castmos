# Synthèse des audits de Castmos

Sources : `CastmosAudit_Claude` (audit lisibilité, contrastes, cibles et noms accessibles), `CastmosAudit_PL` et `CastmosAudit_RK` (retours utilisateurs Pedro-Luca et Ryan-Kilian), cahier des charges

## Ce qui ne va pas et doit être corrigé

### A. Points qui ne respectent pas le cahier des charges

**1. Composants Material 3 quasi absents.** Critère explicite non respecté. Le thème M3 est bien configuré (`darkColorScheme`, `Typography`), mais à part le `Scaffold`, tous les composants sont faits à la main avec des `Box`, `Row` et `clickable` : boutons, barre de navigation, puces de filtre, champs de texte (`BasicTextField`). Il faut donc remplacer au moins les composants visibles pendant la démo :

- la barre de navigation par `NavigationBar` + `NavigationBarItem` ;
- `PrimaryButton` et `OutlineButton` par `Button` et `OutlinedButton` ;
- les champs de « Edit profile » et de la recherche par `OutlinedTextField` (ou `SearchBar`) ;
- les puces de portée de recherche par `FilterChip`.


**2. L'état « invalide » n'a aucun retour, et l'enregistrement n'est pas confirmé.** Dans « Edit profile », si le nom ou le pseudo est vide, « Save profile » reste actif mais l'appui ne fait rien. Aucun message de retour n'explique pourquoi. Après un enregistrement réussi, le panneau se ferme sans confirmation non plus. Le cahier des charges exige un état invalide ou de confirmation « accompagné d'un retour clair ». Il faut :

- un message d'erreur sous le champ ;
- désactiver le bouton tant que la saisie est invalide ;
- une `Snackbar` « Profile updated » après l'enregistrement.

Les états vides, eux, existent déjà : listes de likes vides, aucun résultat de recherche, file « Up next » vide. Ils sont à garder et à montrer en démo.

**3. Le texte est coupé quand on agrandit la police.** L'étape S07 demande des « tests sur deux configurations ». Le changement de configuration entre police normale et police agrandie pose problème : les cartes ont des hauteurs fixes (`height(72.dp)`, `64.dp`…), et le texte est coupé dès 130 %. Le correctif tient en une ligne par composant : `height` devient `heightIn(min = …)`.

### B. Corrections métier (retours utilisateurs)

**Home**

- **Renommer les sections** (PL). « Daily Cast » et « Feed » ne disent pas ce qu'elles contiennent. Propositions : « Continue listening », « New episodes », « Recommended for you ».
- **Alléger « Resume Listening »** (RK) : 3 épisodes au maximum, un lien « See more », et une carte mise en avant plus petite.
- **Supprimer le sous-titre du Feed** (RK) : « Based on your science and tech listens » disparaît. Le nouveau titre de section suffit à expliquer.
- **Alléger « Daily Cast »** (RK). Proposition : l'afficher en liste simple avec séparateurs plutôt qu'en cartes à contour.

**Search**

- **Recherche en temps réel** (RK). Le moteur existe déjà (`SearchState.results()`), mais il ne se lance qu'à la validation. Il suffit d'afficher les résultats sous le champ à chaque frappe.

**Profile**

- **Library** (RK) : mettre le nombre et l'icône sur la même ligne, ce qui réduit aussi la hauteur des cartes.
- **Graphique** (RK) : écrire les périodes en entier ou les rendre plus lisibles (« 12mo » donne « 12 months »). Rendre les barres cliquables pour afficher leur valeur exacte (une barre sélectionnée = un state de plus, visible).
- **Liked episodes** (RK) : retirer « Play all ».
- **Regroupement** (RK) : regrouper les épisodes aimés par podcast et les podcasts aimés par thème.

### C. Corrections techniques d'accessibilité (sous-ensemble utile pour S07)

- **Champ de recherche** : sa bordure est à 1,7:1 alors que le minimum est 3:1. Passer à `#6B5A85` ou plus clair.
- **Totaux et stats de Profile** : regrouper chiffre et libellé en un seul nœud lu par TalkBack (`mergeDescendants`).
- **Onglets de période** : leur donner un nom écrit en entier (« Last 7 days » au lieu de « 7d »).
- **Cartes cliquables** : ajouter `Role.Button`. La migration vers les composants M3 (point A1) en règle une partie d'elle-même.

## Ce qui va bien

- **Identité graphique cohérente** (RK) : palette « Deep Space », typographie hiérarchisée et thème unique.
- **Contraste du texte excellent** : il est au-dessus de 6:1 partout, alors que l'exigence AA est de 4,5:1.
- **Tailles de cibles conformes** : toutes les zones tactiles font au moins 48 dp, et chaque bouton lecture est séparé de la zone de sa carte.
- **Pages denses sans être surchargées** (RK). Les fonctions essentielles tiennent en peu d'écrans, donc il y a peu de navigation.
- **Action principale tout de suite accessible** (RK) : la reprise de lecture est en tête de l'accueil.
- **Parcours complet** : accueil → collection (Search, catégories, likes) → détail (épisode, podcast, Now Playing), avec retour en arrière géré.
- **Interactions basées sur le state Compose** : lecture/pause, like, onglets, période des stats, filtres de recherche.
- **Données locales en mémoire** (`Catalog`), sans réseau ni stockage, comme le cahier des charges le demande.
- **Bases de sémantique déjà en place** : titres marqués, boutons lecture nommés selon l'épisode, icônes décoratives ignorées, graphique résumé pour TalkBack.
