# Architecture

Clean Architecture, un module Gradle par couche. Décisions dans [`adr/`](adr/0001-native-android.md).

| Module | Contenu | Dépend de |
|---|---|---|
| `src/domain` | Amis et animaux, anniversaires, recherche, rappels, dessins, ports. Kotlin pur. | rien |
| `src/data` | Fichier JSON des fiches et des sauvegardes. | `domain` |
| `src/app` | Écrans Compose, rappels, verrouillage, assemblage (`TrombineApplication`). | `domain`, `data` |

## Les personnages

`drawCharacter(look, pose)` transforme les choix de l'éditeur en une liste de formes vectorielles (chemins SVG et couleurs), sans rien savoir d'Android. `Avatar.kt` ne fait que les peindre. Les formes sont celles de [`avatar.js`](design/mockups/avatar.js), dans la maquette.

Ajouter une option de dessin : une valeur dans l'`enum` de `Look.kt` (son `id` ne changera plus), son dessin dans `CharacterDrawing.kt`, son nom dans `Labels.kt` et `strings.xml`. Le compilateur signale les oublis.

## Les animaux

Un animal est un `Friend` avec un `pet` (`PetLook`) : la recherche, les cadeaux, les rappels et la sauvegarde marchent donc sans code en plus. `Friend.portrait` donne ce qui se dessine, `draw(portrait)` choisit entre `CharacterDrawing.kt` et `PetDrawing.kt`, porté de [`pets.js`](design/mockups/pets.js). Les oreilles et les museaux possibles dépendent de l'espèce (`Species.ears`, `Species.muzzles`).

Une sauvegarde qui contient un animal porte la version 2 : une version de Trombine sans animaux la refuse au lieu de les perdre. Elle porte la version 3 dès qu'un animal a un lien de famille ou de relation, que la version 0.1.0 perdrait.

## La fiche

`Category.kt` répartit les sortes de détails (`DetailKind`) en catégories : six pour un ami, cinq pour un animal (`forPeople`, `forPets`), plus les dates importantes, qui ne sont pas des détails. `SheetLayouts.kt` les montre en onglets ou en pochettes, avec la même liste (`DetailList.kt`) ; le choix est gardé dans `Settings`. Une nouvelle sorte de détail va dans une catégorie, sinon elle ne s'affiche nulle part : `CategoryTest` le vérifie.

## Les liens entre amis

Un lien est enregistré sur les deux fiches. `link()` et `without()`, dans `Link.kt`, les changent toujours ensemble ; ne jamais modifier `Friend.links` à la main. À la lecture d'un fichier, `withMendedLinks()` retire les liens vers personne et rétablit le côté manquant. Les animaux ont les mêmes liens que les humains. « Vit avec » s'y ajoute, seulement entre un animal et une personne (`LinkKind.fits`), et la liste place l'animal juste après cette personne (`petsBesideTheirHuman()`).

## Les dates importantes

Une date (`Moment`) est copiée, avec le même `id`, sur la fiche de chaque personne ou animal présent. `withMoment()` et `withoutMoment()`, dans `Moment.kt`, changent toutes les copies ensemble ; ne jamais modifier `Friend.moments` à la main. Supprimer une fiche ne laisse donc aucune référence morte. À la lecture d'un fichier, `withMendedMoments()` donne raison à la première fiche si deux copies diffèrent. `MomentDate` accepte un jour, un mois, une saison ou une année seule. Une sauvegarde qui contient une date porte la version 3.

## Ma fiche

La fiche de l'utilisateur est un `Friend` avec `me = true`, dans la même liste : les liens, la fiche et la sauvegarde marchent sans code en plus. Tout ce qui parle des autres (liste, recherche, cadeaux, rappels) passe par `others()` ou `inListOrder()`, dans `Me.kt` ; un nouvel écran doit faire de même. `openMe()` n'en crée jamais une deuxième, et `withSingleMe()` n'en garde qu'une à la lecture d'un fichier.

Une sauvegarde qui la contient porte la version 3 : une version plus ancienne la refuse au lieu d'en faire un ami.

## Le trajet d'une donnée

1. Au lancement, `FileFriendRepository` lit `friends.json` et `TrombineViewModel` garde la liste en mémoire.
2. Un écran appelle `update` : la liste change, l'écran se redessine.
3. La liste entière est enregistrée aussitôt, un enregistrement à la fois, dans un fichier à part qui remplace l'ancien d'un coup.

Un fichier illisible est mis de côté, jamais écrasé, et l'écran d'accueil le signale.

## Les langues

Android choisit le `strings.xml` selon la langue du téléphone, ou celle choisie dans Réglages (`Language.kt`) : gardée par le système à partir d'Android 13, par `Settings` avant. `language_tag` donne aux dates la langue des textes. `TranslationTest` compare les cinq fichiers ; `TranslatedScreensTest` dessine les écrans dans chaque langue à 360 dp et refuse un texte coupé.

## Les mises à jour

`GitHubReleases` lit la dernière version publiée sur GitHub et l'adresse de son APK. `Release.isNewerThan()` la compare à la version installée. S'il y en a une, le navigateur la télécharge et Android l'installe par-dessus : Trombine n'installe rien elle-même. Une APK compilée sur un PC n'a pas la clé des versions publiées : Android refuse alors de la remplacer.

## Vie privée

- Internet ne sert qu'à `GitHubReleases`, appelé quand l'utilisateur touche « Mise à jour » dans Réglages, jamais tout seul ([décision](adr/0003-internet-for-updates-only.md)). La demande ne contient rien des fiches ni du téléphone.
- Rien dans la sauvegarde automatique de Google ; `friends.json` suit seulement un transfert direct vers un nouveau téléphone (Android 12 et plus).
- Notifications : si le téléphone masque le contenu sensible sur l'écran verrouillé, ni prénom ni cadeau n'y paraît. Avec le verrouillage de Trombine, les idées cadeaux n'y sont jamais.
- Une sauvegarde est un fichier JSON lisible, non chiffré, téléphones et adresses compris : l'application le dit au moment de l'enregistrer.
