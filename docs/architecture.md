# Documentation technique

## 1. Architecture en couches (MVVM)

```mermaid
flowchart TD
    subgraph UI["Présentation — fr.but.bibliotheque.ui"]
        F[Fragments / Adapters] --> VM[ViewModels]
    end
    subgraph DATA["Données — fr.but.bibliotheque.data"]
        R[Repositories<br/>interfaces] --> RI[Implémentations Room]
        R --> API[BookMetadataProvider<br/>Google Books puis Open Library]
        R --> B[BackupRepository<br/>JSON]
    end
    subgraph DOMAIN["Domaine — fr.but.bibliotheque.domain (Java pur)"]
        M[Series, Volume, SeriesSummary...]
        S[SeriesProgressCalculator<br/>ShoppingListBuilder, SeriesFilter...]
    end
    VM --> R
    VM --> S
    RI --> M
    DI[di.AppContainer] -.construit.-> RI & API & B & VM
```

Règles respectées :

- **Le domaine ne dépend de rien** : aucune classe `android.*` ni bibliothèque ; il est testé
  sur la JVM.
- **Les Fragments n'ont pas de logique métier** : ils lisent les champs, observent les `LiveData`
  et délèguent au ViewModel. Les calculs (manquants, progression, filtres, validation) sont dans
  le domaine.
- **Inversion de dépendances** : les ViewModels ne connaissent que des interfaces
  (`SeriesRepository`, `VolumeRepository`, `BookMetadataProvider`, `CoverImageStore`,
  `BackupRepository`). Seul `di.AppContainer` instancie les implémentations ; changer d'API
  (Open Library au lieu de Google Books) revient à écrire une nouvelle implémentation de
  `BookMetadataProvider` et à modifier une ligne du conteneur.
- **Objets immuables** dans le domaine (`Series`, `Volume`… construits par *builders*, copies
  via `toBuilder()` / `withOwned()`), et `Optional` au lieu de `null`.

### Fils d'exécution

Room interdit les accès disque sur le fil principal : `TaskRunner` exécute les opérations sur un
fil d'arrière-plan et renvoie le résultat sur le fil principal via `ResultCallback`. Les lectures
observées (`LiveData` renvoyées par Room) sont mises à jour automatiquement après chaque écriture.

## 2. Diagramme de classes (domaine)

```mermaid
classDiagram
    class Series {
        -long id
        -String title
        -String author
        -BookType type
        -OptionalInt totalVolumes
        -String coverUrl
        -Instant createdAt
        +toBuilder() Builder
    }
    class Volume {
        -long id
        -long seriesId
        -int number
        -String title
        -String isbn
        -String coverUrl
        -boolean owned
        -boolean read
        -Instant addedAt
        +withOwned(boolean) Volume
        +withRead(boolean) Volume
        +withSeriesId(long) Volume
    }
    class BookType {
        <<enumeration>>
        NOVEL
        MANGA
        COMIC
        OTHER
    }
    class SeriesWithVolumes {
        +getSeries() Series
        +getVolumes() List~Volume~
        +findDisplayCover() Optional~String~
    }
    class SeriesSummary {
        +getOwnedCount() int
        +getReadCount() int
        +getLastOwnedNumber() OptionalInt
        +getNextToRead() OptionalInt
        +getMissingNumbers() List~Integer~
        +getProgress() OptionalDouble
        +getStatus() SeriesStatus
        +getReadingState() ReadingState
    }
    class SeriesProgressCalculator {
        +findMissingVolumes(List~Volume~) List~Integer~
        +findLastOwnedNumber(List~Volume~) OptionalInt
        +findNextToRead(List~Volume~) OptionalInt
        +computeProgress(Series, List~Volume~) OptionalDouble
        +computeStatus(Series, List~Volume~) SeriesStatus
        +summarize(SeriesWithVolumes) SeriesSummary
    }
    class ShoppingListBuilder {
        +build(List~SeriesSummary~) List~ShoppingItem~
    }
    class SeriesFilter {
        +withQuery(String) SeriesFilter
        +withType(Optional) SeriesFilter
        +apply(List~SeriesSummary~) List~SeriesSummary~
    }
    class SeriesSorter {
        +sort(List~SeriesSummary~, SeriesSortOrder) List~SeriesSummary~
    }
    Series --> BookType
    SeriesWithVolumes o-- Series
    SeriesWithVolumes o-- "0..*" Volume
    SeriesSummary o-- SeriesWithVolumes
    SeriesProgressCalculator ..> SeriesSummary : crée
    ShoppingListBuilder ..> ShoppingItem : crée
    SeriesFilter ..> SeriesSummary
    SeriesSorter ..> SeriesSummary
```

Autres classes du domaine : `IsbnValidator` (format et clé de contrôle ISBN-10 / ISBN-13),
`VolumeTitleParser` (« One Piece - Tome 12 » → série « One Piece », tome 12), `SeriesMatcher`
(série de même titre, sans tenir compte de la casse — F13), `VolumeFormValidator` et
`SeriesFormValidator` (validation des formulaires).

## 3. Base de données (Room / SQLite)

```mermaid
erDiagram
    SERIES ||--o{ VOLUMES : contient
    SERIES {
        INTEGER id PK
        TEXT title "NOT NULL"
        TEXT author "NOT NULL"
        TEXT type "NOVEL | MANGA | COMIC | OTHER"
        INTEGER total_volumes "NULL = en cours"
        TEXT cover_url
        INTEGER created_at "epoch ms"
    }
    VOLUMES {
        INTEGER id PK
        INTEGER series_id FK "ON DELETE CASCADE"
        INTEGER number "UNIQUE (series_id, number)"
        TEXT title
        TEXT isbn "index"
        TEXT cover_url
        INTEGER owned "0 / 1"
        INTEGER read "0 / 1"
        INTEGER added_at "epoch ms"
    }
```

Intégrité : clé étrangère avec suppression en cascade (supprimer une série supprime ses tomes),
unicité du couple `(series_id, number)` (une tentative de doublon lève
`DuplicateVolumeException`, affichée comme « Ce numéro de tome existe déjà dans la série »).
La règle « lu ⇒ possédé » est garantie par la classe `Volume`.

## 4. Bibliothèques

| Besoin | Bibliothèque | Justification |
|--------|--------------|---------------|
| Persistance | Room 2.6 | Recommandée par le cahier des charges ; requêtes vérifiées à la compilation |
| Observation | LiveData, ViewModel 2.8 | Recommandées ; survivent à la rotation de l'écran |
| Navigation | Navigation Component 2.8 | Recommandée ; barre du bas et retour arrière gérés |
| API REST | Retrofit 2.11 + Gson | Recommandées ; Gson sert aussi à l'export JSON |
| Images | Glide 4.16 | Recommandée ; cache et chargement asynchrone des couvertures |
| Scan | ML Kit Barcode Scanning 17.3 (modèle embarqué) | Recommandée ; fonctionne hors ligne |
| Caméra | CameraX 1.4 (camera2, lifecycle, view) | **Ajoutée** : ML Kit analyse des images mais ne fournit pas l'aperçu caméra ; CameraX gère l'aperçu et le cycle de vie |
| Caméra (Java) | `com.google.guava:listenablefuture` 1.0 | **Ajoutée** : type `ListenableFuture` renvoyé par CameraX, nécessaire pour l'appeler depuis Java (artefact vide de code métier) |
| Interface | Material Components 1.12 | Material Design 3 (NF04) |
| Tests | JUnit 4, Mockito 5, arch core-testing, AndroidX Test | Recommandées ; `InstantTaskExecutorRule` pour tester les LiveData |

## 5. API de métadonnées

**Choix : Google Books, avec repli automatique sur Open Library.** `FallbackMetadataProvider`
interroge Google Books ; si la requête échoue ou ne trouve rien, il interroge Open Library. Le
reste de l'application ne voit qu'un seul `BookMetadataProvider`.

Pourquoi deux sources : sans clé, toutes les requêtes Google Books partagent un quota quotidien
anonyme, constaté épuisé en décembre 2026 (réponse HTTP 429 « Quota exceeded … Queries per
day ») ; la recherche échouait alors même avec une connexion. Open Library est gratuite, sans
clé, et connaît les éditions françaises courantes (par exemple « Naruto, tome 1 »,
ISBN 9782871294146).

### Google Books (`https://www.googleapis.com/books/v1/volumes?q=isbn:<ISBN>`)

- Clé **facultative**, jamais versionnée : `googleBooksApiKey=...` dans `local.properties`, ou
  secret `GOOGLE_BOOKS_API_KEY` du dépôt GitHub pour l'APK construit par la CI. Une clé donne un
  quota propre au projet. Une clé Android est lisible dans l'APK : la restreindre à l'API Books
  et au paquet `fr.but.bibliotheque` dans la console Google Cloud.
- Bonne couverture des éditions françaises de mangas et de BD (titre, auteurs, couverture). Le
  numéro de tome est rarement fourni à part : il est extrait du titre / sous-titre par
  `VolumeTitleParser`, ou lu dans `seriesInfo.bookDisplayNumber` quand il existe.
- Les liens de couverture `http://` sont réécrits en `https://` (Android bloque le trafic en clair).
### Open Library (`https://openlibrary.org/api/books?bibkeys=ISBN:<ISBN>&format=json&jscmd=data`)

- Sans clé ; l'application s'identifie par un `User-Agent` générique, comme le demande
  Open Library, sans aucune donnée personnelle.
- Le titre (« Naruto, tome 1 ») est découpé par `VolumeTitleParser`. Les auteurs de mangas sont
  parfois en écriture japonaise : le champ reste modifiable avant l'enregistrement.
- Confidentialité (NF06) : seul l'ISBN est transmis ; aucune donnée personnelle, aucun
  identifiant d'appareil.

En cas d'échec (NF03), le formulaire reste utilisable et le message distingue l'absence de
connexion (« Pas de connexion Internet ») d'un service qui refuse de répondre (« Le service de
recherche ne répond pas pour le moment »).

## 6. Gestion des erreurs (NF05)

- Les repositories transmettent les erreurs à `ResultCallback.onError` ; `ErrorMessages` les
  traduit en messages clairs (réseau, doublon, fichier invalide…) affichés en Snackbar.
- Les saisies sont validées avant tout enregistrement (`VolumeFormValidator`,
  `SeriesFormValidator`) et les erreurs affichées sous les champs concernés.
- L'import vérifie tout le fichier avant de remplacer la bibliothèque, dans une transaction.
