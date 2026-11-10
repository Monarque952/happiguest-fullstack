# 23 — Design system HappiGuest V2 et composants de référence

**Statut :** norme de design à valider par prototype ; pas une nouvelle charte qui remplace l'identité existante.
**Source :** brand/happiguest-web-tokens.css et applications Web du dépôt, constat au 21 octobre 2026.

## 1. Identité vérifiée

Le thème produit dispose déjà des tokens suivants, réutilisables sans inventer de palette :
- Primaire `--hg-brand: #5a45fe`, actif/foncé `--hg-brand-strong: #4631e6`, fond de sélection `--hg-brand-soft: #eeeaff`.
- Texte `--hg-ink: #10182d`, secondaire `--hg-muted: #667085`, surface `--hg-surface: #fbfaf8`, surface élevée `--hg-surface-raised: #fff`.
- Séparateurs `--hg-line: #e5e7eb`, succès `--hg-success: #277a5b`, alerte `--hg-warning: #b7791f`, erreur `--hg-danger: #b33b4d`.
- Accent `--hg-accent: #b97959`, typo Plus Jakarta Sans / Outfit (avec fallback système), contrôle radius 0.75rem.
- Les clients organizer et guest importent déjà les tokens communs. Marketing conserve aussi ses propres variables de thème, à mapper plutôt qu'à surcharger globalement.

## 2. Hiérarchie et layout

- Design **flat premium**, surfaces blanches et ivoire, encadrement fin, typographie nette ; pas de cartes imbriquées sur des cartes, pas d'ombres décoratives ni de gradients couvrant le contenu.
- Grille d'espacement recommandée 4, 8, 12, 16, 24, 32, 48, 64 px. Une dimension exacte peut varier pour conserver accessibilité et brand.
- Largeur contenu dashboard max 1280–1440 px selon interface existante, formulaire max 680 px, éditeur avec preview uniquement en 2 colonnes lorsque la largeur réelle le permet.
- Mobile-first : 320/360 px avec marges 16 px, pas de grille à deux colonnes imposée ; menus et résumés restent accessibles en flux normal. Aucun champ obligatoire collé au bord.
- Résumé de commande et CTA visible sans masquer l'information ; sticky uniquement si viewport le permet, avec espace inférieur de sécurité.
- Touch targets min 44×44 px ; focus visible ; tabulation logique ; messages au clavier/screen reader ; motion réduit via prefers-reduced-motion.
- Les montants doivent toujours afficher devise/quantité et frais ; alignement tabulaire pour chiffres, texte retour à la ligne sur références longues.

## 3. Composants normalisés

| Composant | Contenu | États obligatoires | Anti-pattern prohibé |
|---|---|---|---|
| AppShell | organisation/événement, navigation, identité, aide | mobile/desktop, accessibilité, chargement | Sidebar recouvre contenu en mobile |
| Stepper | étapes onboarding | actif, terminé, bloqué, reprise | Étape « payée » avant confirmation serveur |
| FormField | label, aide, contrôle, erreur | focus, required, invalid, disabled | Placeholder substitut du label |
| PriceSummary | prix, taxes, frais, devise, quantité | devis à jour, expiré, conflict | Frais masqués ou devise implicite |
| OfferOption | prix unitaire et conditions | éligible, indisponible, sur devis | Carte « accompagnement illimité » |
| EventStatus | brouillon, actif, archivé et pub | état serveur | « actif » si draft |
| TemplatePreview | contenu invité, marque, QR espace | portrait, export, reflow, long text | Chevauchement des champs |
| InviteRecipientRow | identifiants et capacité | draft, erreur, émis, annulé | Affichage QR secret dans liste |
| UploadCSVPreview | erreurs ligne, dédoublonnage | import non destructif | Import silencieux en doublon |
| RsvpAction | accepter/décliner | envoyé, conflit, expiré | double validation |
| PaymentStatus | état PSP connu, réessai | pending, failed, paid, review | animation succès client non confirmé |
| ScanDecision | action de l'agent | admitted, denied, pending, offline | feu vert offline sans serveur |
| ErrorBoundary | incident, code, aide, retry sûr | erreur réseau, session expirée, forbidden | boucle de requêtes de paiement |

## 4. Parcours graphiques à maquetter

- **A / acquisition :** page « Organiser un événement », tarifs vérifiables, CTA sans compte préalable.
- **B / inscription :** compte, validation contact, organisation, premier brouillon.
- **C / préparation :** type/mode d'événement, configuration progressive, date/zone, invités, tables.
- **D / vente :** sélection offre, extras, prix total, paiement en attente, confirmation.
- **E / invitation :** modèle, éditeur structuré, preview, import, émission, partage.
- **F / invité :** RSVP mobile minimal et confidentiel.
- **G / terrain :** scanner Android, grande décision visuelle et raison, incident réseau.
- **H / billetterie :** catalogue catégorie, checkout, ticket, contrôle.
- **I / opération :** équipe, matériel, planning, tableaux de bord d'événement.

Les maquettes doivent être des artefacts de conception ou prototypes isolés avant branche de production : ne pas brancher d'endpoints imaginaires dans les pages existantes.

## 5. Règles pour les invitations digitales et imprimées

- Format papier et gabarit d'impression **configurables**, sans imposer A5 ou dimensions sans fournisseur ; dimensions finales, fond perdu, zones de découpe et DPI validés par imprimeur.
- Une grille de sécurité sépare zones texte, logo et QR ; titres et noms acceptent 2–4 lignes puis adaptation typographique bornée.
- Pour le QR, imposer marge blanche (« quiet zone »), ratio conservé, contraste suffisant et test de lecture sur l'imprimante finale.
- Jamais de texte en angle, d'objet hors cadre ni de superposition non prévue ; export PDF/image au profil pré-presse défini seulement quand l'imprimeur confirme.
- Édition et preview sont non facturables ; l'émission finale est une action distincte.
- Variantes prévues : Classique, Élégance, Corporate, Prestige ; noms de collection indicatifs et visuels à créer/licencier ultérieurement. Aucun template premium fictif annoncé disponible.
- Échantillons de test : noms très longs, accents, apostrophes, multilingue, photos haute/basse résolution, QR min/max, nombre d'invités variable.

## 6. Matrice de contrôle qualité UI

| Test | Cible | Attendu |
|---|---|---|
| UI-01 | 320px et 360px | aucune collision ni scroll horizontal involontaire |
| UI-02 | zoom 200 %, contraste | contenu et boutons accessibles, focus visible |
| UI-03 | noms 50–120 caractères | lignes correctes, QR jamais couvert |
| UI-04 | réseau lent/timeout | progrès et erreurs, reprise non destructrice |
| UI-05 | devise USD/CDF | unités et frais lisibles, arrondi cohérent |
| UI-06 | agent debout sous luminosité | décision scan fortement contrastée |
| UI-07 | navigation clavier | form et dialogue utilisables |
| UI-08 | export invitation | QR scannable, fond perdu et typo vérifiés |
| UI-09 | paiement en attente | aucune confirmation prématurée |
| UI-10 | revoked RSVP/QR | aucun badge « validé » obsolète |

## 7. Ordre de réalisation

Réutiliser les tokens existants et harmoniser les composants les plus fréquents. Faire une tranche UI complète de l'onboarding et de la facturation P2 avant de multiplier des écrans vides ; P3 ajoute éditeur et templates, P4 opère scanner et dashboard, P5 ajoute billetterie et logistique.

Les dessins/maquettes produits devront distinguer explicitement « concept » et « implémenté », et ne doivent pas contenir de faux contacts, prix contractuels ou logos tiers.

## Composants et rendu multi-format — 7 novembre 2026

Ajouter EventSessionsEditor, RecipientGroupEditor, DocumentKindPicker, RenderPreviewSwitcher, AgencyDelegationPanel, TicketCheckoutStatus, AccreditationApproval, ImpactReviewDialog et ScanGroupDecision ; les parcours sont définis dans [28](28-PARCOURS-METIER-COMPLETS.md). Les variantes PDF/images utilisent le même contenu sémantique et les mêmes droits, mais chaque profil 9:16/4:5/1:1 exige un reflow réel et des zones QR intactes. Prévoir aperçus, sélection des formats, export, statut QUEUED/READY/FAILED, lien expiré, mode clavier et lecteur d'écran. Aucun nouveau design system ni remplacement de charte n'est autorisé par cette spécification.

## Règles complémentaires prioritaires — 7 novembre 2026

**Nouveaux masters Figma répertoriés** en [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) : 30 designs distincts, 15 invitation / 8 billet / 4 badge / 1 pass / 2 annonce, 11 catégories ; frames D1 1080×1920, D2 1080×1350, D3 1080×1080, papier A5/A6, ticket, badge, pass. Rendu et enregistrement client seulement [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md). Ne pas modifier une maquette Figma existante ni remplacer les assets fournis par des générateurs arbitraires.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

L'emplacement du QR de chaque invitation RSVP donnant droit d'accès doit être **unique** et référencé par `{{credential.unifiedQrUrl}}`. Un lecteur ordinaire lance la page d'invitation/RSVP ; l'app terrain lit le même URL pour contrôle serveur. Aucun second QR « RSVP », aucune donnée PII supplémentaire dans l'URL. Les données variables/rendus restent locaux sur l'appareil, même valeur sur 77 frames de référence pertinentes (non sur ANNOUNCEMENT sans accès). Contrôle visuel/QR UQR-01..16. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
