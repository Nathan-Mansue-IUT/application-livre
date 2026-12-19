# Ma Bibliothèque

Application Android (Java) de gestion d'une bibliothèque personnelle de livres et de mangas :
regroupement automatique par série, suivi des tomes possédés et lus, détection des tomes
manquants et liste « à acheter ». Tout fonctionne hors ligne, sans compte ; seul l'ISBN est
envoyé à Google Books ou Open Library pour pré-remplir les informations d'un livre.

Projet de BUT Informatique — voir le cahier des charges pour le contexte.

## Fonctionnalités

| Priorité | Exigences | État |
|----------|-----------|------|
| M | F01–F03 ajout / modification / suppression d'un tome, F10–F11 séries, F20–F22 possédé / lu / manquants, F30–F32 accueil, détail, recherche, F40 stockage local | Implémenté |
| S | F04 ISBN via API, F05 scan caméra, F12 déplacement de tome, F13 rattachement à une série existante, F14 total de tomes, F23 barre de progression, F24 prochain tome à lire, F33 filtres, F34 tris | Implémenté |
| C | F06 couverture depuis la galerie, F25 liste « à acheter », F35 liste / grille, F41–F42 export / import JSON | Implémenté |

## Prérequis

- **Android Studio** récent (Ladybug 2024.2 ou plus récent), qui fournit son propre JDK.
- **Android SDK** plateforme 35 (installée par Android Studio au premier lancement).
- Un appareil ou un émulateur **Android 8.0 (API 26)** ou plus récent. Pour le scan, un appareil
  avec caméra (ou un émulateur avec caméra virtuelle).

## Compiler et lancer

### Avec Android Studio (recommandé)

1. `File > Open…` puis choisir le dossier du projet.
2. Attendre la synchronisation Gradle (téléchargement des dépendances au premier lancement).
3. Choisir un appareil et cliquer sur **Run ▶**.

### En ligne de commande

Gradle 8.11 doit être lancé avec un **JDK 17 à 21** (par exemple le JDK fourni par Android Studio,
dossier `jbr`). Un JDK plus récent (24, 25, 27…) n'est pas supporté par cette version de Gradle.

```bash
# Windows (PowerShell) : $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
./gradlew assembleDebug          # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # installe sur l'appareil connecté
```

Le fichier `local.properties` (chemin du SDK) est créé automatiquement par Android Studio ; il
n'est pas versionné.

### Clé Google Books (facultative)

Sans clé, la recherche par ISBN fonctionne grâce à Open Library (le quota anonyme de Google Books
est généralement épuisé). Pour profiter aussi de Google Books :

1. Console Google Cloud → créer un projet → activer « Books API » → *Identifiants* → créer une
   clé d'API, restreinte à la Books API.
2. En local : ajouter `googleBooksApiKey=VOTRE_CLE` dans `local.properties`.
3. Pour l'APK de la CI : *Settings → Secrets and variables → Actions* du dépôt GitHub → secret
   `GOOGLE_BOOKS_API_KEY`.

Ne jamais écrire la clé dans un fichier versionné.

## Tests et qualité

```bash
./gradlew test                                # tests unitaires (domaine, mappers, ViewModels)
./gradlew createDebugUnitTestCoverageReport   # couverture : app/build/reports/coverage/
./gradlew connectedAndroidTest                # tests Room sur appareil / émulateur
./gradlew lint                                # Android Lint : app/build/reports/lint-results-debug.html
```

- Les règles métier (tomes manquants, progression, prochain tome…) sont dans le package
  `domain`, sans aucune dépendance Android, et testées en JUnit 4 (couverture de la couche domaine
  supérieure à 70 %).
- Les ViewModels sont testés avec Mockito ; les DAO Room avec une base en mémoire.
- Le plan de test manuel est dans [docs/plan-de-test.md](docs/plan-de-test.md).
- Style : conventions Google Java (nommage, imports explicites, 100 colonnes) avec l'indentation
  de 4 espaces du formateur d'Android Studio (voir `.editorconfig`). Pour Checkstyle, utiliser le
  plugin *CheckStyle-IDEA* avec la configuration Google en réglant l'indentation à 4.

## Architecture

MVVM en couches : `ui` (Fragments, Adapters, ViewModels) → `data` (repositories, Room, Retrofit)
→ `domain` (modèle et règles métier, Java pur). Le détail, le diagramme de classes, le schéma de la
base et la justification des bibliothèques sont dans [docs/architecture.md](docs/architecture.md).

```
app/src/main/java/fr/but/bibliotheque/
├── domain/   modèle immuable, calculs de progression, filtres, ISBN, validation des formulaires
├── data/     Room (entités, DAO), repositories, client Google Books, export JSON, couvertures
├── di/       conteneur de dépendances et fabrique de ViewModels
└── ui/       écrans : home, series, volume, scan, shopping, settings
```

## Choix fonctionnels à valider avec l'équipe

- **Lu implique possédé** : un tome ne peut être marqué « lu » que s'il est possédé ; décocher
  « possédé » décoche « lu » (règle 7.2 appliquée strictement, à assouplir pour les prêts).
- **Statuts de série** : *en cours* = total inconnu ; *terminée* = total connu mais collection
  incomplète ; *complète* = tous les tomes du total possédés.
- **Livre sans série** (F10) : il devient une série d'un seul tome portant le titre du livre.
- **Import** : remplace toute la bibliothèque, après confirmation ; un fichier invalide ne modifie
  rien.

## Organisation Git

- `main` : version stable ; aucun commit direct. Développement sur `feature/<nom>` et
  `fix/<nom>`, fusion par pull / merge request relue par un autre membre.
- Messages au format *Conventional Commits* : `feat:`, `fix:`, `test:`, `docs:`, `refactor:`…

## Documentation

| Document | Contenu |
|----------|---------|
| [docs/architecture.md](docs/architecture.md) | Couches, UML, base de données, bibliothèques, API |
| [docs/maquettes.md](docs/maquettes.md) | Maquettes filaires des écrans |
| [docs/plan-de-test.md](docs/plan-de-test.md) | Cas de test manuels |
| [docs/guide-utilisateur.md](docs/guide-utilisateur.md) | Guide d'utilisation |

## Équipe

| Membre | Rôle |
|--------|------|
| _à compléter_ | Référent Git / intégration |
| _à compléter_ | Référent qualité et tests |
| _à compléter_ | Référent interface |
| _à compléter_ | Référent base de données et API |
