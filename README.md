# Profil développeur interactif

## 1. Description de l'application

Cette application Android présente le profil d'un développeur : son nom,
son rôle, une courte présentation, ses compétences, ses projets et ses
informations de contact.

L'application a été rendue interactive avec Jetpack Compose. L'utilisateur peut :

- rechercher un projet par son nom, sa description ou la technologie utilisée ;
- ajouter ou retirer un projet des favoris ;
- afficher uniquement les projets favoris ;
- voir le nombre de projets correspondant à la recherche et au filtre ;
- afficher ou masquer les informations de contact ;
- passer du mode clair au mode sombre à l'aide d'un interrupteur.

Les données des projets sont locales à l'application. Aucune API distante
ni base de données n'est utilisée.

## 2. États gérés par l'application

L'état principal des projets et de la recherche est regroupé dans
`ProfileUiState` :

- `projets` : liste complète des projets ;
- `searchQuery` : texte saisi dans le champ de recherche ;
- `showOnlyFavorites` : indique si le filtre « favoris uniquement » est activé ;
- `favoriteProjectIds` : identifiants des projets ajoutés aux favoris ;
- `visibleProjects` : liste des projets correspondant à la recherche et au filtre.

La liste visible est recalculée lorsque le texte de recherche, le filtre
ou les favoris changent. Le nombre de projets affichés correspond à la
taille de `visibleProjects`.

Le choix du thème est un état distinct : `modeSombre` est conservé dans
`MainActivity` avec `remember` et `mutableStateOf`. Il détermine si
`ProfilDeveloppeurTheme` applique `lightColorScheme()` ou
`darkColorScheme()`.

## 3. État local

Deux états locaux sont utilisés avec `remember` et `mutableStateOf` :

- Dans `ContactSection`, `afficherContact` permet d'afficher ou de masquer
  les informations de contact.
- Dans `MainActivity`, `modeSombre` mémorise le choix entre le thème clair
  et le thème sombre pendant l'utilisation de l'écran.

Ces états sont conservés à l'endroit où ils sont utilisés et contrôlés.
Le choix du thème n'est pas enregistré de manière persistante : il revient
au mode clair lorsque l'Activity est recréée ou que l'application est
relancée.

## 4. State Hoisting

`ProfileScreen` est un composable stateless pour les états qu'il reçoit.
Il ne stocke pas lui-même le texte de recherche, le filtre, les favoris
ou le choix du thème. Il reçoit les valeurs en paramètres et reçoit
également les actions sous forme de callbacks :

- `onSearchQueryChange` ;
- `onToggleFavoriteFilter` ;
- `onFavoriteClick` ;
- `onModeSombreChange`.

Pour le thème, la valeur `modeSombre` est détenue par `MainActivity`,
puis transmise à `ProfileContainer` et à `ProfileScreen`. Lorsque
l'utilisateur actionne le composant `Switch`, le callback
`onModeSombreChange` remonte la nouvelle valeur vers `MainActivity`.
Compose actualise alors le thème.

Les événements remontent vers le composant qui possède l'état, tandis
que les valeurs descendent vers l'interface. Cela sépare l'affichage de
la gestion des états.

## 5. ViewModel

`ProfileViewModel` gère l'état principal de l'écran et les actions liées
aux projets.

Il contient la liste locale des projets et permet de :

- modifier le texte de recherche ;
- activer ou désactiver le filtre des favoris ;
- ajouter ou retirer un projet des favoris ;
- recalculer la liste des projets visibles.

L'état modifiable est conservé dans `_uiState`, qui est privé. Le
ViewModel expose publiquement `uiState` sous la forme d'un
`StateFlow<ProfileUiState>`.

Le choix du thème n'est pas géré par le ViewModel dans cette version :
il reste dans `MainActivity`, car il est transmis directement au thème
et à l'interface.

## 6. StateFlow

Le `ViewModel` publie les changements de l'écran dans son
`MutableStateFlow`.

Dans `ProfileContainer`, `collectAsState()` observe `uiState`. Lorsque
le ViewModel publie un nouvel état, Compose reçoit la nouvelle valeur et
met à jour les composables qui en dépendent.

Le flux de fonctionnement pour les projets est donc :

1. L'utilisateur effectue une action dans l'interface.
2. Le callback appelle une fonction du `ViewModel`.
3. Le `ViewModel` met à jour l'état.
4. Le `StateFlow` publie le nouvel état.
5. `collectAsState()` transmet la nouvelle valeur à Compose.
6. L'interface est recomposée avec les nouvelles données.

Le changement de thème suit un flux distinct : le `Switch` appelle
`onModeSombreChange`, qui modifie l'état `modeSombre` détenu par
`MainActivity`. Le thème est alors recomposé avec le jeu de couleurs
correspondant.

## 7. Organisation du code

Les principaux éléments du fichier `MainActivity.kt` sont :

| Élément | Rôle |
|---|---|
| `MainActivity` | Crée le `ProfileViewModel`, détient l'état `modeSombre` et démarre l'interface Compose. |
| `ProfilDeveloppeurTheme` | Applique le jeu de couleurs clair ou sombre selon `modeSombre`. |
| `Projet` | Représente un projet avec son identifiant, son nom, sa description et sa technologie. |
| `ProfileUiState` | Regroupe les données et les états affichés pour les projets. |
| `ProfileViewModel` | Gère l'état principal et les actions sur les projets. |
| `ProfileContainer` | Observe le `StateFlow` et transmet l'état et les callbacks à l'écran. |
| `ProfileScreen` | Affiche le profil, les compétences, la recherche, les filtres, les projets et le sélecteur de thème. |
| `Switch` | Permet à l'utilisateur de basculer entre le mode clair et le mode sombre. |
| `ProjectCard` | Affiche un projet et son bouton de favori. |
| `ContactSection` | Affiche ou masque les informations de contact avec un état local. |
| `SectionCard` et `SkillCard` | Composables réutilisables pour organiser les sections et les compétences. |

## 8. Technologies et notions utilisées

- Kotlin
- Android
- Jetpack Compose
- Material Design 3
- `ViewModel`
- `StateFlow` et `MutableStateFlow`
- `collectAsState()`
- `remember` et `mutableStateOf`
- State Hoisting et callbacks
- `Switch`
- `LazyColumn` et `LazyRow`
- Thèmes clair et sombre avec `lightColorScheme()` et `darkColorScheme()`

## 9. Previews

Deux aperçus sont présents dans le fichier :

- `ProfilDevPreviewClair` présente l'écran en mode clair avec tous les projets.
- `ProfilDevPreviewSombre` présente l'écran en mode sombre avec une recherche
  « Kotlin » et le filtre des favoris activé.

Ces deux Previews montrent des apparences et des états différents.

## 10. Capture d'écran

![Capture d'écran de l'application](img_1.png)



