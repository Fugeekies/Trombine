# Changelog

Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et les versions suivent le [versionnage sémantique](https://semver.org/lang/fr/).

## [Unreleased]

### Added

- Coiffure « long bouclé ».
- Museau écrasé pour les chiens et les chats (carlin, bouledogue, persan), et motif « masque » pour une face et des oreilles d'une autre couleur.
- Dates importantes : première rencontre, vacances… Une date se note une fois avec ceux qui y étaient et se voit sur chacune de leurs fiches. Elle peut être incomplète (« août 2019 », « été 2019 », « 2019 »), et la recherche la trouve.
- Ma fiche, dans Réglages : une seule, avec les mêmes détails qu'un ami. On se relie à ses amis et à ses animaux depuis sa fiche ou la leur, en choisissant « Moi ». Ses animaux passent en tête de la liste.
- Animaux : chien, chat, lapin, hamster et cochon d'Inde à dessiner, avec leur fiche (goûts, santé, cadeaux, notes, vétérinaire), leur race et la personne avec qui ils vivent. Filtre Tous, Amis ou Animaux au-dessus de la liste.
- Interface en anglais, allemand, italien et espagnol, en plus du français. Trombine suit la langue du téléphone, en anglais pour les autres langues, ou celle choisie dans Réglages › Langue.
- Guide d'utilisation dans les cinq langues (`docs/guide/`).
- Workflow « Release », lancé à la main : tests, APK signée avec une clé stable et publication dans les Releases de GitHub.
- Site de présentation et page de confidentialité dans les cinq langues (`site/`).
- Fiche rangée en six onglets à trombones de couleur (Goûts, Allergies, Tailles, Cadeaux, Notes, Contact), ou en pochettes avec aperçu, au choix dans Réglages.
- Téléphone et adresse d'un ami, avec « Appeler » et « Itinéraire ».
- Éditeur de personnage : cheveux, visage, taille, corpulence, habits et accessoires, avec annulation et tirage au hasard.
- Fiches : allergies, goûts, couleurs, tailles, passe-temps, idées cadeaux et notes, avec surnom et anniversaire.
- Liens entre les amis : famille (parent, frère ou sœur, cousin…) et relation (en couple, amis très proches, connaissances), visibles sur les deux fiches et trouvés par la recherche.
- Liens des animaux : les mêmes que ceux des humains, avec une personne ou entre deux animaux, en plus de « Vit avec ». Une sauvegarde qui en contient n'est pas lisible par la version 0.1.0.
- Recherche dans toutes les fiches, apparence comprise. Les allergies passent en premier, en rouge.
- Liste des idées cadeaux par ordre d'anniversaire.
- Rappels d'anniversaire, 7 jours avant puis le jour même.
- Signe astrologique affiché sous l'anniversaire, pour les amis et les animaux.
- Sauvegarde et reprise des fiches par fichier, et verrouillage par empreinte ou code.
- Maquette : prototype cliquable, logo et film de présentation.
- Mise à jour, dans Réglages : Trombine cherche sur GitHub s'il y a une version plus récente, seulement quand on le demande, puis le navigateur la télécharge. L'application a pour cela la permission Internet ; rien des fiches n'est envoyé.

### Changed

- Les poils longs d'un animal se voient sur tout le corps, plus seulement sur la tête, le poitrail et la queue.
- Supprimer est plus simple : une poubelle sur chaque lien de la liste, et une autre en haut de la fiche. Une confirmation est demandée dans les deux cas.
- Créer une fiche se fait en deux étapes : d'abord le prénom, le surnom et l'anniversaire (nom, race et anniversaire pour un animal), ensuite le dessin. L'éditeur n'a plus de champ pour le nom. Abandonner une fiche commencée demande confirmation.
- Les cheveux, les yeux et la taille ne sont plus écrits à côté du personnage. La recherche les trouve toujours.

### Fixed

- Deux animaux peuvent être reliés même quand aucune fiche n'est celle d'une personne : le bouton des liens restait caché.
