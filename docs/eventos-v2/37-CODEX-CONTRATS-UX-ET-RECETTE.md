# 37 — Contrat d'implémentation Codex : routes, états UI, autorité et recette

**Version : 2026-11-08 · Statut : consignes de développement, non preuve d'implémentation.**

**Figma :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt

**Ne pas démarrer le développement V2 avant la vérification des gates P1 existantes.** Les documents `33`–`36` listent les écrans et les masters réellement présents, avec les identifiants Figma. Le présent document spécifie comment utiliser ces références **sans redessiner les interfaces ni inventer des contrats métier**.

## 1. Démarrage du lot

Avant toute édition de code, Codex doit inventorier les fonctionnalités existantes et relever :

- Rôles, autorisations, organisation et événement actifs, routes Next.js, navigation Android native, composants UI existants, services métiers Ktor/Kotlin et contrats OpenAPI.
- Migrations Flyway (ne jamais modifier les V1–V11 historiques), tables/DTOs des entitlements, QR V1, RSVP, commandes, transactions, admissions et snapshots de devis.
- Les tests E2E et d'intégration existants ; leur mode de lancement et leur état actuel.
- Les points où les écrans Figma définissent un état cible non encore supporté par le backend.

Le contenu de `11-API-CONTRACTS-BLUEPRINT.md` est un blueprint : **aucune route candidate ne doit être annoncée comme existante sans lecture de l'OpenAPI et du code réel**. Conserver la rétrocompatibilité.

## 2. Matrice de surfaces et responsabilités

| Surface | Acteur | Figma | Données d'autorité / restrictions |
|---|---|---|---|
| Web marketing | Visiteur | page 17 + 17J–17O | Catalogue contractuel publié ; ni fausse réservation ni prix inventé |
| Web organisateur | Owner / gestionnaire | pages 01–07, 12–14, 26 | Tenant actif, brouillon, quotas, versions, permissions et traces |
| Web invité | Détenteur d'invitation | pages 08, 27R–27T, 29A–29E | Token public → strict périmètre du lien ; RSVP sans admission |
| Web acheteur | Acheteur vérifié | page 09 | Quote/commande, paiement PSP confirmé, tickets de l'acheteur |
| Web opérateur HappiGuest | Support / finance / administrateur habilité | pages 13, 14, 18, 26 | Accès minimal, justification et audit ; pas de super-pouvoir implicite |
| Agence déléguée | Partenaire autorisé | pages 02, 19 | Mandat accepté, limites par client/event, révocation immédiate |
| Android terrain | Agent / superviseur | pages 11, 27A–27Q, 29J–29O | Auth/mission/porte/zone, service d'accès central online-first |
| Rendu local | Web / Android du détenteur autorisé | pages 06–07, 29F–29I, 29P | Payload métier JSON ; fichiers personnels uniquement sur appareil |
| États réutilisables | Tous les acteurs | pages 20–21 | Chargement, vide, refus, expiration, conflit, reprise |
| CRUD | Responsables autorisés | pages 23–24 | 20 entités × CREATE/READ/UPDATE/retrait contrôlé, desktop et mobile |
| Responsive critique | Web mobile | page 25 | Spécimens 320/360 px pour 10 parcours ; zoom et clavier à tester |

## 3. Hiérarchie de données attendue par les interfaces

Ne pas inventer des champs backend à partir des libellés fictifs du prototype. Les objets suivants sont **conceptuels** et doivent être mappés aux DTOs déjà existants ou définis/approuvés :

- **SessionContext** : `actorId`, `activeOrganizationId`, `activeEventId`, permissions effectivement accordées, expiration de session et mandat éventuel.
- **EventContext** : mode d'admission, eventKind, visibility, dates IANA, statut de publication, version et sessions/lieux/portes autorisés.
- **RecipientGroup** : bénéficiaires, capacité autorisée, RSVP individuel/partiel, sessions autorisées, admissions confirmées, tables/places éventuelles.
- **Credential** : identifiant logique versionné, statut (non émis / actif / révoqué), URL HTTPS opaque unique (quand applicable), sessions/entitlements.
- **RenderPayload** : identifiant de master `HG-...`, version de composition, format/profil, textes sémantiques minimisés, assets statiques autorisés et valeur QR uniquement pour acteur habilité.
- **CommercialQuote/Order** : lignes de prix et quantités distinctes (documents, personnes, billets, impression, personnel), devises/taxes/frais, validité, paiement PSP et idempotence.
- **AccessDecision** : acteur de scan authentifié, contexte événement/session/porte/zone, verdict `ADMIT|DENY|REVIEW`, motif court, identifiant de décision journalisé et consommation transactionnelle seulement pour `ADMIT`.
- **AgencyDelegation** : organisation cliente, organisme prestataire, rôle/scope, permission exacte, acceptation client, date de fin, révocation et audit.

**Règle d'implémentation :** chaque composant doit associer les données d'entrée à une source fiable ; les valeurs figurant dans Figma ne sont que des exemples de rendu.

## 4. Modèle de navigation / progression

Une transition UI simple peut être locale : changement d'onglet, retour, ouverture d'aperçu sans QR, sélection de modèle ou exploration d'une fiche déjà autorisée.

La création d'organisation, la publication, l'émission, la révocation, la création de commande, la confirmation de paiement, le rendu final autorisé et l'admission **ne sont jamais des transitions de succès purement locales**. Elles nécessitent une réponse métier confirmée, avec gestion des erreurs, version/conflit et réessai sûr.

### 4.1 Parcours standard organisateur

`17A → 01I → 01J → 01R → 02N → 02O/02P → 03Q/03R → 03S/03U → 04J/04L → 05C/05J/05K → 06J/06K → 13L/13N/13O → 07K/07L → 29F/29G/29H → 08J → 29J/29K → 13H`.

Des branches conditionnelles existent pour billetterie, prestations, groupe, handicap de permission, réémission, programme multi-cérémonies et remboursement. **Ne pas forcer un parcours unique à tous les événements.**

### 4.2 Paiement

`QUOTE READY → ORDER CREATED → PSP PENDING → (CONFIRMED | FAILED | REVIEW_REQUIRED)`.

Une redirection navigateur ou une intention de paiement **ne confirme rien**. Seul le traitement PSP vérifié et idempotent peut débloquer quota, document ou ticket.

- `PENDING` : maintenir l'écran de suivi sans émettre.
- `FAILED` : conserver le panier / devis et fournir un nouveau moyen autorisé.
- `CONFIRMED` : créditer une fois, même en cas de webhooks redoublés.
- `REVIEW_REQUIRED` : geler l'attribution et ouvrir la revue autorisée.

### 4.3 QR unique RSVP et admission (pages 08, 11, 27, 29)

1. Prévisualisation sans QR actif (29P), sauvegarde de brouillon ; aucun quota consommé.
2. Émission **métier** unique côté serveur : un credential versionné et un `unifiedQrUrl` canonique HTTPS opaque si prestation RSVP + accès.
3. Rendu local du même QR en PDF/PNG/JPEG/WebP, sans le régénérer ni créer de nouvelles autorisations.
4. Lecteur QR ordinaire → page publique `GET` limitée au détenteur du lien, RSVP autorisé ou lecture seule après deadline (29A–29E), **zéro admission**.
5. App HappiGuest Android authentifiée → parsing strict de l'URL et allowlist, contexte agent/event/session/porte, API d'accès protégée (29J), puis décision serveur `ADMIT/DENY/REVIEW` (29K–29M).
6. Réseau absent → statut inconnu et aucune admission (29N). Double lecture concurrente → une seule consommation (29O).
7. Credential révoqué, RSVP décliné selon politique ou session non autorisée → refus avec motif minimisé. Réédition graphique ne change pas le credential.

La valeur du QR **ne doit jamais apparaître** dans logs, analytics, capture d'erreur, journaux partagés ou URL d'administration non nécessaires.

### 4.4 Rendu documentaire et sauvegarde (pages 06, 07, 29)

- Récupérer un payload JSON métier et la version de template avec permission vérifiée.
- Assembler la pièce **en mémoire sur le client** et générer localement PDF/PNG/JPEG/WebP. Les previews ne comportent aucun QR actif avant émission.
- Demander explicitement dossier/destination via API plateforme prise en charge. `SAVE` ≠ `SAVED` : écran sauvegardé seulement après accusé du système de fichiers.
- Annulation du sélecteur : aucun fichier enregistré ; erreurs de mémoire ou moteur de rendu : reprise locale sans fallback de rendu serveur.
- Partage manuel : `ready_to_share` et ouverture de feuille de partage ne signifient pas `delivered`.
- Toute réexportation du même document conserve le credential et le coût/usage logique, sauf politique différente explicitement confirmée.

## 5. Composants et interaction à reproduire fidèlement

**Identité** : logos officiels page 16 ; **design system** : composants et tokens page 15 ; **documents** : 30 masters et 77 cadres page 06 ; **nouvelle nomenclature QR** : page 29 (le code 26A à 26T désigne les opérations actuelles, pas les flux QR V2).

Pour chaque frame cible :

1. Reproduire l'ordre sémantique, espaces, alignements, contrôles et variations de taille à partir des composants Figma éditables.
2. S'assurer de la présence de labels visibles, validation sous champ, focus, clavier et erreurs accessibles (ne pas se contenter de la maquette visuelle).
3. Concevoir interactions réellement utilisables pour recherche, pagination, filtres, retour, annulation, création/édition/archivage, confirmations d'impact, export local et détail.
4. Utiliser les états 20–21. Ne pas créer une nouvelle apparence pour les mêmes états quand une référence existe.
5. Éviter la duplication de composants locaux dans chacune des applications si une bibliothèque commune peut être partagée sans rompre l'architecture existante.
6. Au besoin, expliciter un défaut dans une frame source et faire valider l'ajustement au lieu de « réinventer » une page entière.

## 6. Matrice de tests obligatoires pour chaque lot

| Axe | Scénarios / preuves attendues |
|---|---|
| Géométrie UI | 320, 360, 390 px ; tablette et bureau ; zoom navigateur 200 % ; clavier ouvert ; textes de 60–120 caractères ; CDF et USD ; aucun CTA masqué |
| Accessibilité | Navigation clavier complète, contraste WCAG adapté, focus visible, messages d'erreur annoncés, targets tactiles adaptées |
| Tenant / rôles | Owner, gestionnaire, collaborateur, prestataire, agence active/révoquée, agent porte, superviseur, support ; aucune fuite croisée |
| Invitations | Un seul QR logique RSVP+scan ; lecture publique séparée ; révocation ; RSVP partiel ; deadline RSVP distincte du droit |
| Rendu local | NS-01..10 : serveur sans fichier/backup/cache, export local, annulation de sauvegarde, réédition, profils numériques/papier, mémoire limitée |
| Accès terrain | UQR-01..16 : allowlist HTTPS, session/porte, ADMIT/DENY/REVIEW, offline non validé, course concurrente, ancien QR révoqué |
| Commerce | Panier/prix/taxes/frais définitifs, PENDING PSP, webhooks répétés, FAILED, remboursement, chargeback, droits attribués une fois |
| Invitations / CSV | Preview de 1 000 lignes, erreurs par ligne, doublons, correction, import idempotent, attribution tables sans surcapacité |
| Opérations / ressources | Agent et matériel réservés avant vente ferme, refus sur indisponibilité, délégations et missions expirées |
| Non-régression | Endpoints V1, migrations historiques, comptes existants, QR historiques, Android et écrans actuels |
| Audit | Journal de modification de droits, émission, admission, annulation, refund et intervention sensible, sans secrets ni fichiers personnels |

## 7. Livrables attendus de Codex

- Pour chaque lot : correspondance `Figma node → route/vue code → composant(s) → DTO/API réel → tests → preuves`, avec captures représentatives.
- État précis `IMPLEMENTED / PARTIAL / BLOCKED / DEFERRED`, jamais `DONE` sans tests exécutés.
- Code et tests sur branche dédiée ; pas de push production sans consigne explicite.
- Aucune suppression de données V1 ni changement de contrat API non approuvé.
- Rapport des écarts si une maquette est incohérente avec les contraintes du backend et proposition de correction ciblée, plutôt qu'un nouveau design improvisé.

## 8. Références

- [Inventaire Figma de base, document 33](33-FIGMA-ECRANS-CODEX.md).
- [États UX et CRUD, document 34](34-FIGMA-ETATS-CRUD-ET-PROTO.md).
- [Catalogue documentaire, document 35](35-FIGMA-TEMPLATES-MANIFEST.md).
- [Réconciliation API / Android / QR / responsive, document 36](36-FIGMA-RECONCILIATION-API-QR-MEDIA.md).
- Documents normatifs : 01, 02, 05, 07, 09, 11, 23, 28, 30, 32.

**Limite de garantie :** aucun inventaire de maquettes ne prouve par lui-même que le système intégral est opérationnel. La couverture finale dépend aussi du branchement aux contrats réels, de la validation des états, des tests sur appareils et de l'acceptation métier.
