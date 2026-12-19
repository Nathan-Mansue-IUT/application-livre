# Maquettes filaires

Maquettes basse fidélité des écrans (à reprendre dans Figma ou Penpot si besoin). La barre du
bas (Mes séries · À acheter · Paramètres) n'est visible que sur les trois écrans principaux.

## Accueil — Mes séries

```
┌──────────────────────────────────────┐
│ Mes séries          🔍  ⏷  ⇅  ▦      │  recherche, filtres, tri, liste/grille
├──────────────────────────────────────┤
│ ┌───┐ One Piece                      │
│ │img│ Eiichiro Oda                   │
│ │   │ Manga · En cours               │
│ └───┘ 12 tomes possédés              │
│       Vous en êtes au tome 12        │
│       Tome manquant : 7              │  (rouge)
├──────────────────────────────────────┤
│ ┌───┐ Naruto                         │
│ │img│ Manga · Terminée               │
│ └───┘ 40 / 72 tomes possédés         │
│       ███████░░░░░░░                 │  barre de progression
│                                 (+)  │  ajouter : scanner / tome / série
├──────────────────────────────────────┤
│  📚 Mes séries   🛒 À acheter   ⚙    │
└──────────────────────────────────────┘
```

## Détail d'une série

```
┌──────────────────────────────────────┐
│ ←  Naruto                     ✎   ⋮  │  modifier / supprimer la série
├──────────────────────────────────────┤
│ ┌─────┐ Naruto                       │
│ │ img │ Masashi Kishimoto            │
│ │     │ 3 / 72 tomes possédés        │
│ └─────┘ 1 tome lu                    │
│         Vous en êtes au tome 4       │
│         Prochain à lire : tome 2     │
│         Tome manquant : 3            │
│         ██░░░░░░░░░░                 │
├──────────────────────────────────────┤
│ Tome 1  Naruto Uzumaki   ☑Possédé ☑Lu│
│ Tome 2                   ☑Possédé ☐Lu│
│▒Tome 3 [Manquant]          [Je l'ai]▒│  ligne mise en évidence
│ Tome 4                   ☑Possédé ☐Lu│
│                     (+ Ajouter un tome)
└──────────────────────────────────────┘
```

## Ajout / modification d'un tome

```
┌──────────────────────────────────────┐
│ ←  Ajouter un tome                 🗑 │
├──────────────────────────────────────┤
│ [ISBN ______________ 🔍] [▮▯ Scanner]│
│ [Série ______________ ▾]  suggestions│
│ [Numéro du tome ____]                │
│ [Titre du tome ______]               │
│ [Auteur _____________]               │
│ [Type  Manga        ▾]               │
│ ┌───┐ [🖼 Choisir une image] [Retirer]│
│ └───┘                                │
│ ☑ Possédé   ☐ Lu                     │
│ [          Enregistrer             ] │
└──────────────────────────────────────┘
  Si la série existe déjà : « La série « Naruto » existe déjà.
  Voulez-vous y rattacher ce tome ? » [Créer une autre série] [Rattacher]
```

## Ajout / modification d'une série

```
┌──────────────────────────────────────┐
│ ←  Série                             │
├──────────────────────────────────────┤
│ [Titre ______________]               │
│ [Auteur _____________]               │
│ [Type  Manga        ▾]               │
│ [Nombre total de tomes __]           │
│   Laisser vide si la série est en cours
│ [          Enregistrer             ] │
└──────────────────────────────────────┘
```

## Scan de code-barres

```
┌──────────────────────────────────────┐
│ ←  Scanner un ISBN                   │
├──────────────────────────────────────┤
│                                      │
│          aperçu de la caméra         │
│                                      │
│  Placez le code-barres dans le cadre │
└──────────────────────────────────────┘
  Code-barres détecté — ISBN : 9782723488525  [Réessayer] [Utiliser]
```

## À acheter

```
┌──────────────────────────────────────┐
│ À acheter                            │
├──────────────────────────────────────┤
│▒Naruto                     [Acheté] ▒│
│▒Tome 3 · manquant                   ▒│
│ Naruto                     [Acheté]  │
│ Tome 5 · suivant                     │
└──────────────────────────────────────┘
```

## Paramètres

```
┌──────────────────────────────────────┐
│ Paramètres                           │
├──────────────────────────────────────┤
│ Données                              │
│ [ Exporter la bibliothèque (JSON) ]  │
│ [ Importer une bibliothèque       ]  │
│ À propos — Version 1.0.0             │
└──────────────────────────────────────┘
```
