# 03 — Système visuel et composants Figma

## 1. Tokens de départ à conserver

Ces valeurs sont relevées dans le dépôt et servent de base de compatibilité. Le designer peut affiner les nuances et les paires de contraste, mais tout changement doit rester traçable et être validé dans les trois portails.

| Token | Valeur de référence | Usage |
|---|---|---|
| `brand` | `#5A45FE` | action principale, focus, sélection |
| `brand-strong` | `#4631E6` | hover, actif renforcé |
| `brand-soft` | `#EEEAFF` | surface de sélection légère |
| `ink` | `#10182D` | titres et texte fort |
| `surface` | `#FBFAF8` | fond principal |
| `surface-raised` | `#FFFFFF` | surface de lecture |
| `muted` | `#667085` | métadonnées et aide |
| `line` | `#E5E7EB` | séparateurs et contours |
| `success` | `#277A5B` | admis, actif confirmé |
| `warning` | `#B7791F` | attente, attention |
| `danger` | `#B33B4D` | refus, erreur, révocation |
| `accent` | `#B97959` | accent secondaire contrôlé |

Typographie de référence : Plus Jakarta Sans pour l'interface, Outfit pour certains titres, avec fallback système et licences vérifiées. Ne pas dépendre d'une police distante non disponible.

## 2. Échelle et géométrie

- grille d'espacement : `4 / 8 / 12 / 16 / 24 / 32 / 48 / 64` ;
- cible tactile minimale : `44 × 44 px` ;
- bordure et séparation avant ombre ;
- rayon modéré et cohérent, sans empiler des cartes ;
- contenu dashboard : environ `1280–1440 px` maximum selon densité ;
- formulaire : environ `680 px` maximum ;
- marges mobiles : `16 px` minimum ;
- mobile : un seul axe par défaut ; deux colonnes seulement lorsque le contenu le justifie ;
- desktop : sidebar/navigation persistante avec zone de contenu flexible ;
- mobile : navigation compacte, drawer ou barre basse sans recouvrir l'action courante.

## 3. AppShell commun

Chaque shell doit contenir :

1. identité HappiGuest ;
2. nom du portail ou de l'espace ;
3. contexte actif organisation/événement/session lorsque pertinent ;
4. rôle utilisateur et accès au profil ;
5. navigation adaptée au rôle ;
6. zone principale avec titre, état et action primaire ;
7. région d'annonce accessible pour erreurs et succès ;
8. skip link et focus visible.

La sidebar ne doit jamais forcer un scroll horizontal, couvrir le contenu ou devenir illisible à 200 % de zoom.

## 4. Bibliothèque de composants à produire dans Figma

### Fondation

`Color`, `Typography`, `Spacing`, `Radius`, `Elevation`, `Iconography`, `Motion`, `Focus`, `Breakpoints`, `Data-display`.

### Navigation et contexte

`AppShell`, `SideNav`, `MobileNav`, `TopBar`, `Breadcrumbs`, `ContextSelector`, `RoleBadge`, `PageHeader`, `SkipLink`.

### Formulaires

`TextField`, `PasswordField`, `Select`, `Combobox`, `DateTimeField`, `NumberStepper`, `Textarea`, `FileDropzone`, `ConsentField`, `FormActions`, `InlineValidation`.

### Données et états

`StatusBadge`, `StatusBanner`, `Metric`, `DataTable`, `MobileList`, `FilterBar`, `Pagination`, `EmptyState`, `LoadingSkeleton`, `ErrorState`, `ForbiddenState`, `NotFoundState`, `NetworkBanner`, `ConflictPanel`.

### Actions sensibles

`ConfirmActionPanel`, `ReasonDialog`, `ImpactReviewDialog`, `RetryAction`, `Toast`, `AuditTrail`, `UnsavedChangesGuard`.

### Événement et invitations

`EventCard`, `EventStatus`, `EventStepper`, `SessionRow`, `VenueRow`, `MembershipRow`, `InviteRecipientRow`, `GroupCapacity`, `UploadCSVPreview`, `RSVPAction`, `InvitationPreview`.

### Accès terrain

`ScannerFrame`, `ManualCodeEntry`, `AccessContextBar`, `CheckinDecision`, `AdmissionSummary`, `RefusalReason`, `CapacityIndicator`, `ScanHistoryRow`.

### Commerce

`OfferOption`, `QuoteBreakdown`, `OrderSummary`, `PaymentStatus`, `FairScaleHandoff`, `EntitlementUsage`, `ReconciliationRow`.

### Rendu local

`DocumentKindPicker`, `RenderPreviewSwitcher`, `PreviewFrame`, `ExportLocalPanel`, `QRQuietZone`, `RenderError`. Ces composants ne doivent jamais suggérer une génération serveur.

## 5. Règles de variantes

Chaque composant documente ses variantes et ne crée pas une variation par écran. Les variantes minimales sont : `default`, `hover`, `focus`, `disabled`, `loading`, `error`, `success`, `warning`, `compact`, `mobile` lorsque utile.

Les statuts métier utilisent toujours un libellé et une icône en plus de la couleur :

| Statut | Libellé recommandé | Usage |
|---|---|---|
| `ACTIVE` | Actif | événement publié, invitation utilisable |
| `DRAFT` | Brouillon | préparation non publiée |
| `PENDING` | En attente | paiement, synchronisation ou validation serveur |
| `ADMIT` | Admission autorisée | décision serveur positive |
| `DENY` | Accès refusé | décision serveur négative avec motif |
| `REVIEW` | Vérification requise | cas nécessitant intervention |
| `REVOKED` | Révoqué | droit non utilisable |
| `ARCHIVED` | Archivé | événement non opérationnel |

## 6. Motion et interaction

- 100–250 ms pour feedback et transitions non critiques ;
- aucune animation qui retarde le scan ou masque le résultat ;
- état réduit avec `prefers-reduced-motion` ;
- confirmation visuelle après réponse serveur uniquement ;
- animation de succès interdite avant preuve serveur pour paiement/admission ;
- focus visible et conservé après erreur de validation ;
- clavier et lecteur d'écran traités comme parcours de première classe.

## 7. Livrables Figma attendus

- une page `Foundations` ;
- une page `Components` avec propriétés, variantes et usages ;
- une page `Patterns` par portail ;
- une page `Flows` avec connexions et états ;
- une page `Responsive` avec 320, 360, 768, 1024 et 1440 px ;
- une page `Content & Edge cases` avec noms longs, erreurs et traductions ;
- une page `Handoff` avec tokens, mesures, règles d'implémentation et annotations ;
- un marquage clair `CONCEPT`, `CONTRACT-DEPENDENT` ou `READY-FOR-IMPLEMENTATION`.
