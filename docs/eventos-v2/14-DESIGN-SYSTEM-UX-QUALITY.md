# 14 — Design system cible, identité existante et qualité UX

**Statut :** guide normatif de conception ; pas de refonte du code engagée. Les couleurs et polices ci-dessous sont **relevées dans les sources du dépôt**, pas une nouvelle identité inventée.

## 1. Identité actuelle vérifiée

Fichiers : brand/happiguest-mark.svg, brand/happiguest-web-tokens.css, clients/web-organizer/src/app/globals.css, app/src/main/java/com/happiguest/core/designsystem/theme/Color.kt.

| Variable du Web | Valeur actuelle | Usage |
|---|---|---|
| --hg-brand | #5A45FE | marque principale, actions |
| --hg-brand-strong | #4631E6 | hover/état actif |
| --hg-brand-soft | #EEEAFF | arrière-plan léger |
| --hg-ink | #10182D | titres/texte de contraste |
| --hg-surface | #FBFAF8 | fond principal |
| --hg-surface-raised | #FFFFFF | surfaces blanches |
| --hg-muted | #667085 | métadonnées |
| --hg-line | #E5E7EB | séparateurs et bordures |
| --hg-success | #277A5B | succès |
| --hg-warning | #B7791F | précaution |
| --hg-danger | #B33B4D | erreur/refus |
| --hg-accent | #B97959 | accent secondaire |

Polices déclarées : Plus Jakarta Sans pour UI et Outfit pour titres (avec fallbacks). Les licences des polices, leur distribution et leur auto-hébergement doivent être vérifiés ; ne pas exporter ni committer des fichiers de police non autorisés.

**Important :** Android utilise actuellement une autre palette « Wedding Editorial Luxury » (ivoire, olive, bordeaux) au niveau Compose. Une harmonisation doit commencer par cartographie et validation de compatibilité ; ne pas changer brutalement les couleurs critiques des statuts de scanner.

## 2. Direction visuelle EventOS V2

- **Flat**, léger, haut contraste, lignes nettes, grande lisibilité ; pas d'ombre imposante ou de carte décorative à chaque champ.
- Conserver le violet #5A45FE de la marque, blanc/ivoire des surfaces et accents sémantiques réservés aux vrais statuts.
- Structure : navigation latérale sur grand écran, navigation simplifiée mobile et barre de contexte organisation/événement ; limiter la profondeur.
- Pour invitations éditoriales, les palettes sont propres au template, **sans altérer l'identité du produit** dans les écrans d'administration.
- Les interfaces statutaires du scanner donnent priorité à décision, nombre, motif et réseau ; pas à la décoration.

## 3. Fondations de composants à standardiser

| Composant | Usage | Exigences |
|---|---|---|
| AppShell | Navigation responsable | Contexte et rôle visibles, événement actif clairement identifié |
| ContextSelector | Organisation/événement/zone | Choix vérifié serveur, aucun tenant implicite |
| PageHeader | Titre, état, action primaire | Adaptation mobile, jamais de texte en coin recouvert |
| StatusBanner | Paiement, réseau, commande, publication | Texte + icône + couleur, jamais couleur seule |
| Stepper | Onboarding/devis | Étape active, brouillon repris, retour possible |
| QuoteBreakdown | Base/remise/taxes/frais/total | Devise affichée, frais explicites, pas de troncature |
| FormField | Saisie + erreur et description | Label stable, message sous champ, focus associé |
| DataTable / MobileList | Contacts, invitations, paiements | Filtre, pagination, colonnes prioritaires, pas d'overflow masquant actions |
| EmptyState | Aucun événement/invité/ticket | Explication contextualisée et CTA actionnable |
| Drawer/Dialog | Confirmation d'action | Zone scroll interne, fermeture clavier, reprise après échec |
| PreviewFrame | Invitation et BAT | Mesures réelles, coupe, versions responsive, impression non modifiable accidentellement |
| CheckinDecision | Scanner | ADMIT/DENY/REVIEW explicites, contrastés, très gros libellés |
| NetworkBanner | Réseau instable | L'état serveur fait foi ; absence de faux succès |
| Toast/AuditTrail | Information et incidents | Ne pas exposer QR, noms complets ou PII superflue |

## 4. Géométrie / responsive

- 320 et 360 px : un seul axe vertical, largeur flexible, zones de sécurité, aucun champ à taille fixe dépassant le viewport.
- 768 px : deux colonnes uniquement si validation de contenu long.
- 1024 px et plus : lecture en grille 12 colonnes si utile, sans bloc dense inutile.
- Zone interactive minimale existante `--hg-touch-target: 2.75rem` (44 px) ; respecter sur Web et s'aligner sur un minimum ergonomique correspondant sur Android.
- Les conteneurs doivent autoriser rupture des mots longs/numéros et ne pas forcer un min-width provoquant scroll horizontal de page.
- Toutes les boîtes de dialogue accessibles : focus piégé avec sortie, scroll de contenu si hauteur insuffisante.
- Safe areas Android et navigateur mobile, orientation portrait/paysage, clavier visible.
- Préférences reduced motion ; ne pas déclencher flashes ou animations distrayantes au contrôle d'accès.
- Animations 100–250 ms purement informatives (à adapter), aucune transition qui retarde le scan ou la confirmation paiement.
- Impression : aperçu exact/contrôle des marges et bleed ; données critiques (nom, date, QR) ne doivent jamais être sous une image décorative.

## 5. États sémantiques

- SUCCESS / ACTIVE : afficher libellé clair et action possible.
- WARNING / PENDING : « En attente » pour paiement, réseau, production ; ne pas le présenter comme acquis.
- ERROR / DENIED : couleur + motif + direction opérateur.
- CANCELLED / REVOKED : aucun droit d'accès délivré ; scanner affiche refus stable.
- OFFLINE : pas d'admission finale prétendue, sauf système de validation local autoritatif ultérieurement approuvé.
- Type de carte : invitation mariage, conférence, billet sont des catégories fonctionnelles, pas des couleurs de risque.

## 6. Checklist automatisable de qualité visuelle

1. Captures Playwright/Cypress aux largeurs 320, 360, 390, 768, 1024, 1440 avec écran rempli, erreur, liste vide et liste longue.
2. Test long texte noms/entreprises/lieux et version FR, puis pseudo-localisation text expansion >=30 %.
3. Zoom navigateur 200 %, clavier, touch, focus-visible et lecteur d'écran.
4. Éviter débordement CSS : pas d'intersection inattendue de boîtes contenant texte/actions ; pas de couche fixe cachant CTA.
5. Mesurer p95 d'affichage et d'interactivité sur réseau mobile simulé, budget JS par route.
6. Test impression/export d'invitation à résolution cible (voir 15-INVITATION-TEMPLATE-CATALOGUE.md), codes QR de plusieurs tailles et contraste.
7. Contrôle légibilité sans polices réseau non disponibles ; fallback local standard.
8. Cohérence composants Web / Compose (termes, icônes, statuts), respect des différences ergonomiques plateforme.

## 7. Design ownership et interdits

- La marque est gouvernée par les ressources existantes et leur licence, pas par une réinvention automatique.
- Ne pas ajouter de superpositions libres non contraintes dans l'éditeur d'invitations.
- Ne pas exposer en UI de configurations réservées aux administrateurs plateforme aux organisateurs finaux.
- Aucun mock ou capture vendu comme interface fonctionnelle.
- Les templates privés des clients (photo/couple/nom) doivent rester des données événement, pas des exemples publics exposés.

## Extension design : documents et profils de partage — 7 novembre 2026

Prévoir un atelier qui distingue INVITATION, TICKET, ACCREDITATION, ACCESS_PASS et ANNOUNCEMENT, sans forcer un schéma de champs commun. Chaque document doit disposer de compositions natives PDF digital/print et PNG/JPEG/WebP aux ratios 9:16, 4:5, 1:1, reflow contrôlé, QR à zone de silence non rognable, noms longs, langues et tailles typographiques testées. L'image compressée par une messagerie doit être évaluée sur téléphones réels ; offrir PNG/PDF en secours si JPEG dégrade le QR. Les statuts de scanner utilisent toujours les tokens sémantiques, pas la palette d'une invitation. Voir [26](26-RENDU-PDF-IMAGE-PARTAGE.md).

## Décision impérative : génération locale et catalogue Figma — 7 novembre 2026

**Spécification Figma imposée pour les premiers templates :** [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) détaille exactement **30 compositions maîtresses**, 11 types d'événement, 77 frames de référence D1/D2/D3/P1/P2/T1/B1/P3. Elles seront **fournies par le designer dans Figma** et non créées arbitrairement par l'implémenteur. Les exports PDF/PNG/JPEG/WebP sont réalisés **localement sur appareil**, sans service de rendu ou stockage de fichier côté serveur ([30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md)).
