# 0003 — Internet, seulement pour chercher une mise à jour

Date : 31/12/2026. Statut : acceptée.

## Contexte

Trombine se télécharge sur GitHub, pas dans une boutique : rien ne prévient d'une nouvelle version. L'application n'avait pas la permission Internet, et le site le promettait.

## Décision

Une ligne de Réglages demande à GitHub la dernière version publiée, seulement quand on la touche. S'il y en a une, le navigateur télécharge l'APK.

L'autre choix était d'ouvrir la page des versions dans le navigateur, sans permission, mais sans pouvoir dire s'il y a du nouveau.

## Conséquences

- L'application a la permission Internet. La promesse devient : les fiches restent sur le téléphone, et rien n'en est envoyé.
- Aucune vérification automatique, ni au lancement, ni en arrière-plan.
- La demande porte le nom « Trombine » à la place du modèle du téléphone. GitHub voit l'adresse IP, et la page de confidentialité le dit.
- Tout autre usage d'Internet demande une nouvelle décision.
