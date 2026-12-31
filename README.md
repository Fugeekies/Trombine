# Graphe du code

Généré depuis le commit `0113a67`. **Ne pas modifier : cette branche est réécrite à chaque changement de la branche principale.**

Une flèche va du code qui utilise vers le code utilisé. Son nombre compte les liens entre fichiers.

## Modules

```mermaid
flowchart TD
  n0["Trombine"]
  n1["app"]
  n2["data"]
  n3["domain"]
  n1 -->|3| n2
  n1 -->|49| n3
  n2 -->|4| n3
```

En pointillés : modules de tests, et dépendances déclarées sans usage repéré.

## app

```mermaid
flowchart TD
  n0["(racine)"]
  n1["platform"]
  n2["ui"]
  n3["ui/components"]
  n4["ui/editor"]
  n5["ui/gifts"]
  n6["ui/home"]
  n7["ui/settings"]
  n8["ui/sheet"]
  n0 -->|4| n1
  n0 -->|3| n2
  n0 -->|1| n7
  n1 -->|2| n0
  n1 -->|1| n2
  n2 -->|2| n3
  n2 -->|2| n4
  n2 -->|1| n5
  n2 -->|1| n6
  n2 -->|1| n7
  n2 -->|3| n8
  n3 -->|3| n2
  n4 -->|1| n2
  n4 -->|1| n8
  n7 -->|1| n1
  n7 -->|2| n2
  n7 -->|1| n3
  n8 -->|9| n2
  n8 -->|3| n3
```

## domain

```mermaid
flowchart TD
  n0["(racine)"]
  n1["drawing"]
  n1 -->|5| n0
```

## Fichiers les plus utilisés

Les modifier touche le plus de code.

| Fichier | Module | Utilisé par | Dont tests |
| --- | --- | ---: | ---: |
| [`Friend.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Friend.kt) | domain | 31 | 9 |
| [`Theme.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/Theme.kt) | app | 16 | 2 |
| [`Look.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Look.kt) | domain | 13 | 1 |
| [`Link.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Link.kt) | domain | 13 | 6 |
| [`Birthday.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Birthday.kt) | domain | 9 | 3 |
| [`Moment.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Moment.kt) | domain | 9 | 3 |
| [`Category.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/sheet/Category.kt) | app | 6 | 1 |
| [`IdentityForm.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/sheet/IdentityForm.kt) | app | 5 | 0 |
| [`Shape.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/drawing/Shape.kt) | domain | 6 | 1 |
| [`Labels.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/Labels.kt) | app | 5 | 1 |
| [`Controls.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/components/Controls.kt) | app | 4 | 0 |
| [`Icons.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/app/src/main/kotlin/io/github/fugeekies/trombine/ui/components/Icons.kt) | app | 4 | 0 |
| [`FriendRepository.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/FriendRepository.kt) | domain | 4 | 0 |
| [`Me.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/Me.kt) | domain | 5 | 1 |
| [`PetLook.kt`](https://github.com/Fugeekies/Trombine/blob/0113a67b7c261a211452c1b5a3c37950d23c46df/src/domain/src/main/kotlin/io/github/fugeekies/trombine/domain/PetLook.kt) | domain | 7 | 3 |

## Pour les outils et les IA

[`code-graph.json`](code-graph.json) donne une ligne par fichier : ce qu'il déclare (`declares`), ce qu'il utilise (`uses`) et ce qui l'utilise (`used_by`). Sans changer de branche :

```sh
git fetch origin code-graph
git show FETCH_HEAD:code-graph.json | grep "NomCherché"
```

## Limites

L'analyse lit le texte sans compiler. Elle ne voit pas les appels par réflexion ou par injection, et un nom déclaré à plusieurs endroits peut être mal rattaché. Vérifier dans le code avant de supprimer quelque chose.
