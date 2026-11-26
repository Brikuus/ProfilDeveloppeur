# Profil développeur

## Description

Cette application Android présente le profil fictif de Henri Martin, développeur Android junior. Elle affiche ses informations, ses compétences, quelques projets et ses coordonnées.

Les données sont écrites directement dans le code Kotlin. L'application ne fait appel à aucune API distante et ne possède pas de stockage local.

## Composants Compose utilisés

- `Text` pour les titres et les informations.
- `Button` pour l'action « Me contacter ».
- `Icon` pour illustrer les informations.
- `Card` pour regrouper les informations et les projets.
- `OutlinedTextField` en lecture seule pour l'adresse e-mail.
- `Switch` pour passer du thème clair au thème sombre (pas fonctionnel en émulation).

## Layouts utilisés

- `Column` pour organiser les éléments verticalement (Par exemple ProfilHeader avec SectionCard.
- `Row` pour aligner des éléments horizontalement (Par exemple les technologie utiliser.
- `Box` pour superposer la petite coche sur l'avatar.
- `Spacer` pour gérer les espaces entre chaque éléments de l'application.
- `Surface` pour créer une zone visuelle cohérente avec le thème.

## Liste LazyColumn / LazyRow

Les compétences sont affichées dans une `LazyRow`, sous forme de petites cartes réutilisables `SkillCard`. Les projets sont affichés dans la `LazyColumn` principale avec le composable réutilisable `ProjectCard`.

Une liste Lazy compose les éléments nécessaires à l'affichage au fur et à mesure du défilement.

## Choix du thème

J'ai utilisé les thème de base de Material 3 (clair `lightColorScheme` et sombre `darkColorScheme`)


## Capture d'écran

Après avoir lancé l'application sur un émulateur ou un appareil Android :

![Capture d'écran de l'application](img.png)

## Notions du chapitre Compose UI réutilisées

J'ai réutilisé les composants fondamentaux, les layouts Compose, les listes modernes `LazyColumn` et `LazyRow`, les cartes réutilisables, les paramètres `Modifier`, les previews et Material Design 3 avec un thème clair et un thème sombre qui change en fonction d'une variable booléenne.
