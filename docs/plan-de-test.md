# Plan de test manuel

Appareil / émulateur : ____________________ — Android : ______ — Date : __________ —
Testeur : __________________

Remplir la colonne « Obtenu » (OK / KO + remarque) à chaque recette.

## Parcours principal (critère d'acceptation n° 2)

| N° | Exigence | Étapes | Résultat attendu | Obtenu |
|----|----------|--------|------------------|--------|
| P1 | F11 | Accueil → (+) → « Créer une série » → titre « Naruto », type Manga, total 5 → Enregistrer | Le détail de « Naruto » s'ouvre : 0 / 5 tomes possédés, « Aucun tome possédé » | |
| P2 | F01 | Détail → « Ajouter un tome » → numéro 1 proposé → Enregistrer | Tome 1 listé, possédé ; « Vous en êtes au tome 1 » ; barre à 20 % | |
| P3 | F01, F22 | Ajouter les tomes 2 et 4 | « Tome manquant : 3 » ; une ligne « Tome 3 [Manquant] » mise en évidence | |
| P4 | F20, F24 | Cocher « Lu » sur le tome 1 | « 1 tome lu », « Prochain à lire : tome 2 » | |
| P5 | F21, F23 | Revenir à l'accueil | La série affiche 3 / 5 tomes, « Vous en êtes au tome 4 », tome manquant 3, barre à 60 % | |
| P6 | F22 | Détail → « Je l'ai » sur le tome 3 | Plus aucun tome manquant | |

## Gestion des tomes et des séries

| N° | Exigence | Étapes | Résultat attendu | Obtenu |
|----|----------|--------|------------------|--------|
| T1 | F02 | Toucher un tome → modifier le titre → Enregistrer | Le nouveau titre apparaît dans la liste | |
| T2 | F03 | Modifier un tome → icône corbeille → Annuler, puis Supprimer | Annuler ne change rien ; Supprimer retire le tome | |
| T3 | 7.2 | Ajouter un tome 2 dans une série qui a déjà un tome 2 | Message « Ce numéro de tome existe déjà dans la série » ; rien n'est enregistré | |
| T4 | 7.2 | Décocher « Possédé » sur un tome lu | « Lu » est aussi décoché et la case « Lu » est désactivée | |
| T5 | F10 | Ajouter un tome sans série, titre « Dune » | Une série « Dune » de 1 tome (1 / 1) est créée | |
| T6 | F13 | Ajouter un tome en tapant « naruto » (minuscules) sans choisir la suggestion | Proposition de rattachement à « Naruto » ; « Rattacher » l'ajoute à la série existante | |
| T7 | F12 | Modifier un tome → changer la série pour une autre série existante → Enregistrer | Le tome apparaît dans la nouvelle série et disparaît de l'ancienne | |
| T8 | F11 | Détail → ✎ → renommer la série | Le nouveau titre apparaît dans le détail et à l'accueil | |
| T9 | F11, 7.2 | Détail → ⋮ → Supprimer la série → confirmer | Retour à l'accueil, la série et ses tomes ont disparu | |
| T10 | F14 | Modifier une série → vider le total | Statut « En cours », plus de barre de progression | |
| T11 | Validation | Total « 2 » pour une série qui contient le tome 3 | Erreur « Le total est inférieur au plus grand tome enregistré » | |

## ISBN, scan et réseau

| N° | Exigence | Étapes | Résultat attendu | Obtenu |
|----|----------|--------|------------------|--------|
| I1 | F04 | Saisir l'ISBN d'un manga connu → loupe | Série, numéro, titre, auteur et couverture pré-remplis | |
| I2 | NF05 | Saisir « 1234567890123 » → loupe | « ISBN invalide (10 ou 13 chiffres) », aucun appel réseau | |
| I3 | NF03 | Mode avion → saisir un ISBN valide → loupe | « Pas de connexion Internet : saisissez les informations à la main », le formulaire reste utilisable | |
| I3b | F04 | Sans clé Google Books, en Wi-Fi → ISBN 9782871294146 → loupe | Série « Naruto », tome 1, couverture pré-remplis (réponse d'Open Library) | |
| I4 | F05 | Accueil → (+) → Scanner → viser le code-barres d'un livre | Dialogue « Code-barres détecté » ; « Utiliser » ouvre le formulaire pré-rempli | |
| I5 | F05 | Refuser l'autorisation caméra | Message expliquant que la caméra est nécessaire, bouton « Réessayer » | |
| I6 | F06 | Formulaire → « Choisir une image » → choisir une photo | La couverture s'affiche dans le formulaire puis dans la liste | |

## Consultation

| N° | Exigence | Étapes | Résultat attendu | Obtenu |
|----|----------|--------|------------------|--------|
| C1 | F32 | Rechercher « kishi » | Seules les séries de Masashi Kishimoto restent | |
| C2 | F32 | Rechercher « ecole » | Trouve « L'École… » (accents ignorés) | |
| C3 | F33 | Filtres → Type Roman | Seuls les romans restent ; « Réinitialiser » rétablit tout | |
| C4 | F33 | Filtres → Statut Complète | Seules les séries dont tous les tomes du total sont possédés restent | |
| C5 | F34 | Trier par progression | Les séries les plus avancées d'abord, celles sans total à la fin | |
| C6 | F35 | Icône grille | Affichage en grille de 3 colonnes ; l'icône bascule vers la liste | |
| C7 | F25 | Onglet « À acheter » → « Acheté » sur un tome manquant | Le tome disparaît de la liste et devient possédé dans la série | |

## Données et robustesse

| N° | Exigence | Étapes | Résultat attendu | Obtenu |
|----|----------|--------|------------------|--------|
| D1 | F41 | Paramètres → Exporter → choisir un emplacement | Message « Export terminé », fichier JSON lisible | |
| D2 | F42 | Supprimer une série → Importer le fichier exporté | La série supprimée est revenue | |
| D3 | NF05 | Importer un fichier texte quelconque | « Ce fichier n'est pas une bibliothèque exportée… », bibliothèque inchangée | |
| D4 | F40 | Fermer l'application (balayer) puis la relancer | Toutes les données sont conservées | |
| D5 | NF02 | Importer une bibliothèque de 500 tomes, relancer l'application | Accueil affiché en moins de 2 secondes | |
| D6 | — | Tourner l'écran sur chaque écran, formulaire en cours de saisie | Aucun plantage, saisie conservée | |
| D7 | NF04 | Depuis l'accueil, scanner un livre | Écran de scan atteint en 2 touches ((+) puis « Scanner ») | |
