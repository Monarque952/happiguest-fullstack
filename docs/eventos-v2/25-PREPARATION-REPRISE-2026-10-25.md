# 25 — Revue de préparation et plan de reprise EventOS V2 (25 octobre 2026)

**Statut : revue documentaire de pré-développement, sans déploiement ni preuve de tests.**  
**Référence du code examiné :** `main` à `ba5841bd313e5d9bdb2bad41f5a3fd7b04064a5b` (21 octobre 2026).  
**Périmètre :** documentation 00–24, README, arborescence de 765 fichiers, code significatif invitations/RSVP/check-in/scanners et migrations V1–V11. La revue reste **statique** : pas de build, de tests exécutés, de base de production inspectée, de vérification de la CI ou de restauration réelle. Les validations externes demeurent ouvertes.

## 1. Décision de calendrier : protéger l'événement V1

Une cérémonie de dot utilise prochainement HappiGuest V1 pour **le contrôle d'accès uniquement**, à partir de listes de participants déjà confirmés oralement. Les QR externes seront préparés séparément, puis associés un par un aux invitations dans le **mode Préparation** actuel. Ne pas confondre ce pilote opérationnel avec une mise en production EventOS V2.

**Gel métier :** jusqu'à la clôture et au bilan de cette cérémonie, aucune migration SQL, changement backend, changement de scanner, modification du contrat QR ou bascule EventOS V2 n'est autorisée par le présent dossier. La documentation peut évoluer sur branche isolée ; aucun document de cette branche ne déclenche un déploiement. Tout correctif d'incident V1 ferait l'objet d'une décision et d'une qualification spécifiques. La date exacte et la fin du gel sont à confirmer par le responsable produit.

## 2. État et limites de la préparation

- **Déjà présents dans P0 :** PRD, ADR, architecture multi-tenant, catalogue/économie, tarifs proposés, roadmap P0–P6, P1 détaillée, flux UX, design system, API conceptuelles, migrations, sécurité, tests, exploitation, commerce, légalité, contrats en brouillon et protocole Codex.
- **V1 déjà codée, à préserver :** Kotlin/Ktor + PostgreSQL/Flyway, Android Kotlin/Compose, Next.js opérateur/organisateur/invité, invitations avec QR opaque existant, RSVP public via jetons distincts, groupes, tables, admission transactionnelle par nombre et audit.
- **Non livrés par ce dossier :** EventOS V2 exécutable, génération automatique de QR côté serveur, moteur d'entitlements universel, paiement réel, billetterie, suivi nominatif des admissions, assurance de mode offline, CGV/DPA juridiquement approuvés et qualification opérationnelle totale.
- **Blocages de preuve :** résultats des workflows Android signalés en échec ; problème de quotas rapporté par le propriétaire mais non confirmé par les logs ; aucune CI verte déductible de P0. Offsite backup/restauration, réseau secondaire, PSP, contrats, prix économiques et audit légal nécessitent vérifications externes, non inventables.

**Verdict :** dossier exploitable pour **amorcer P1-01 après l'événement**, sous vérification du HEAD, de l'environnement et des tests ; **non qualifié** pour GO commercial ni pour implémenter aveuglément tous les lots en une seule passe.

## 3. Décision produit QR universel à intégrer à V2

**Intention produit retenue pour la conception ; activation conditionnée à l'ADR de sécurité et aux tests :** une nouvelle invitation HappiGuest peut porter **un seul QR contenant une URL d'invitation HTTPS**. Lecteur QR normal : page publique de l'invitation, avec RSVP si ce service est activé pour l'événement. Application Android ou Web opérateur : extrait strictement le jeton de cette URL, l'envoie à **un endpoint d'opérateur authentifié et autorisé** et reçoit la décision de contrôle pour l'événement actif. **L'URL ne confère pas elle-même le droit de faire un check-in.**

### Contraintes impératives

1. Préserver l'acceptation des **QR historiques opaques non-URL** pendant une période de compatibilité explicitement testée ; ne jamais réécrire les migrations Flyway appliquées ni recycler leurs secrets.
2. Prévoir un **jeton invité à forte entropie (>=128 bits, 256 bits déjà utilisés par V1 RSVP)**, stocké côté serveur sous empreinte/forme approuvée. Un jeton extrait d'une URL n'est pas une identité d'agent, une signature d'admission ou un jeton de session opérateur.
3. Parsing allowlist de l'origine HTTPS de confiance et du chemin prévu (y compris normalisation/décodage unique contrôlés), refus des domaines imitants, query parasites et redirects non autorisés. Ne jamais ouvrir une URL scannée côté opérateur ni émettre une requête réseau vers un domaine fourni par le QR : **pas de SSRF**.
4. Authentifier l'opérateur et vérifier son événement, appartenance active, mission de porte/zone, capacité, statut du droit et politique RSVP **à chaque scan**, côté serveur. Aucun check-in via endpoint public, aucune admission décidée par la page invitée.
5. **Confidentialité inhérente aux URL porteuses de jeton :** accès invité et possibilité de RSVP doivent être traités comme une capacité transmissible. Désactiver analytics tiers, les referrers externes, l'indexation, le cache partagé et la divulgation dans logs/proxies/traces ; appliquer `Referrer-Policy: no-referrer`, `Cache-Control: no-store`, limites de débit et tests de fuites. Le lien ouvre déjà le parcours invité V1 ; la réutilisation dans un QR élargit sa surface d'exposition et doit être explicitement acceptée.
6. Rotation/révocation : l'ancienne URL et son QR imprimé deviennent inutilisables pour l'ouverture publique et la validation terrain **selon la politique de révocation** ; l'organisateur est averti qu'une réémission/remise aux invités peut être nécessaire. Ne jamais déclencher une rotation à l'insu des personnes.
7. Une invitation couvre 1..N bénéficiaires. Conserver dans un premier temps le compteur transactionnel V1, puis rendre le **check-in nominatif** explicite en P4 pour les groupes (invités confirmés ou non, arrivée fractionnée, sorties, reverse, concurrence, droits/capacités). Ne jamais annoncer un suivi nominatif déjà existant.
8. RSVP facultatif selon configuration événement ; l'absence de réponse ne doit pas être interprétée comme un refus sans politique explicite. Le code V1 ignore aujourd'hui le RSVP au check-in ; PRD-15 propose de refuser un `DECLINED` dans V2. **P1-06 doit fixer et tester la règle, avec migration compatible des événements historiques.**
9. Mode online-first pour admissions ; pas de validation offline multi-appareils présumée sécurisée.

### Tests supplémentaires obligatoires

- **QRU-01** QR URL ouvert en navigateur -> invitation liée ; mêmes octets scannés Android et Web -> résolution de la même invitation après authentification opérateur.
- **QRU-02** QR historique opaque -> même résultat de résolution qu'en V1 ; éviter régression.
- **QRU-03** Jeton URL inconnu, falsifié, expiré, révoqué ou remplacé -> aucun accès et aucune fuite de données ; imprimé ancien signalé.
- **QRU-04** Scanner sur mauvais événement/zone, opérateur sans membership ou session expirée -> refus, y compris avec une URL invitée authentique.
- **QRU-05** Domaine imitateur, protocole non HTTPS, slash/encodage altéré, URL externe et paramètres non autorisés -> rejet sans sortie réseau vers la cible.
- **QRU-06** Lien ou jeton dans logs, analytics, referrers, caches partagés, métadonnées publiques ou diagnostics -> aucune fuite au périmètre contrôlé ; parcours invité protégé.
- **QRU-07** Groupe partiellement admis, scans simultanés de 2/10/50 agents, retry, reverse et politique RSVP -> aucune admission interdite ni double consommation.
- **QRU-08** Réémission/rotation après impression -> ancien QR refusé, nouveau valide, communication/réimpression explicite.

**Dépendances :** P1-06 (politique RSVP), P3-01/03/04 (émission, lien, QR, partage), P4-01/03/04 (entitlements, scanners et admissions), P6-01 (E2E). ADR-006 est amendée dans le document 02 ; les tests QR-04 distinguent le **QR historique secret hors URL** du **nouveau QR qui EST intentionnellement une URL protégée**.

## 4. Corrections de cohérence documentaire

1. **IDs canoniques :** le document 04 utilise P2-01..07, P3-01..06, P4-01..05, P5-01..06, P6-01..06 ; le document 16 utilisait A..F/A..E et omettait des lots. **Le document 04 prévaut** : les briefs d'exécution doivent employer/relier ses IDs, détailler les lots manquants et ne pas perdre P2-07, P3-06, P5-06, P6-06.
2. **Catalogue :** les identifiants `INVITE-DIGITAL-SELF`/`INVITE-DIGITAL-ASSISTED`/`INVITE-PHYSICAL-PREMIUM` du doc 03 sont des appellations de cadrage ; utiliser exclusivement les SKU canoniques `HG-INV-SELF`/`HG-INV-ASSIST`/`HG-INV-PRINT` du doc 10 pour les contrats V2, avec mapping de migration explicite. Les prix 1,30/2,50/5 USD demeurent **hypothétiques/conditionnels**, pas un barème contractuel validé.
3. **États :** les états cibles PRD et ADR (READY, PUBLISHED, PAUSED, COMPLETED, REVOKED RSVP) ne sont pas automatiquement des colonnes/valeurs SQL actuelles. Les transitions définitives et leur migration constituent P1-02/P1-06 ; ne pas ajouter des enums cibles sans inventaire.
4. **Contrats :** le blueprint du document 11 n'est pas un OpenAPI exécuté ; toute livraison requiert sync OpenAPI + clients TypeScript/Kotlin + Android/Web et tests contractuels.
5. **Finances :** le modèle marchand et les flux d'argent de tiers restent à arbitrer avant la billetterie payante ; ne pas présenter sandbox/fake paiement comme intégré en production.
6. **PII :** le RSVP public V1 sait sélectionner des `guestIds`, mais `check_ins` comptabilise actuellement `persons_count` ; la traçabilité nominative demande une migration/conception spécifique, avec minimisation et durée de conservation.

## 5. Matrice de disponibilité à la reprise

| Niveau | Condition | État au 25/10/2026 |
|---|---|---|
| P0 documentaire | Dossier présent, écarts identifiés, branche revue | **À réviser et approuver** (présent, addendum créé) |
| Démarrer P1-01 **en branche après cérémonie** | Fin du gel V1 confirmée ; HEAD/CI/versions/migrations recontrôlés, tests locaux disponibles | **Conditionnel** |
| Appliquer des migrations en production | Inventaire DB, anonymisation/clone, backup indépendant restauré, rollback/canary, autorisation | **Non prouvé** |
| Déclarer G1 | Tests inter-tenants et état/publish, intégrité tables/check-ins, exploitation vérifiée | **Non prouvé** |
| Lancer offre numérique payante | G1–G3, vrai PSP, facturation et juridique, tests et prix viable | **Non prouvé** |
| Ouvrir ticketing tiers | G1–G5, PSP/flux tiers/legal, double scan/chargeback, pilotes | **Non prouvé** |
| Annoncer EventOS V2 commercialement complet | G6 avec preuves et signature par lot/zone | **Non prouvé** |

## 6. Reprise opérationnelle après la cérémonie

1. Fermer et analyser l'événement V1 : taux de scan, admissions refusées, QR illisibles, incident réseau, re-scans, tables/groupes, retours d'agent ; **pas de données nominatives dans le rapport de développement**.
2. Relever le HEAD de `main`, les migrations, l'OpenAPI, les versions de clients, l'état CI et des sauvegardes. Refaire la baseline si changement.
3. Relire README, AGENTS et documents 00–25 ; valider les décisions ouvertes et la matrice de lots. Conserver les blocages externes explicites.
4. Créer une branche isolée pour **P1-01 uniquement** ; reproduire violations avant correction, tests inter-tenants négatifs/positifs ; une PR ciblée à la fois ; pas de toucher production.
5. Poursuivre P1-02 à P1-07 selon dépendances et gates, puis les phases P2–P6 ; implémenter QR universel **en P3/P4**, derrière feature flag, avec compatibilité QR V1 et les tests QRU.
6. Mettre à jour ce registre à chaque ADR et lot ; demander la signature formelle produit/technique des gates, sans substituer planning à preuve.

## 7. Décisions externes non substituables par documentation

Propriétaire produit : valider **formellement** politique `DECLINED`/`PENDING`/non-RSVP ; limite groupe et check-in nominatif ; règles de rotation/revocation des QR imprimés ; périmètre des invitations URL ; modèle de facturation/quotas et disponibilité du mode sans paiement pour pilotes.

Partenaires et cadre opérationnel : accord PSP/RDC, moyens/commissions/frais, rôle encaisseur de billets tiers, conformité juridique/fiscale et licence d'exploitation, CGV/DPA finalisées, tarifs réels de terrain/imprimeurs, sauvegarde offsite restaurée, réseau de secours, CI disponible, données de test anonymisées représentatives.

**Aucune de ces validations ne doit être réputée obtenue uniquement parce qu'elle figure ici.**
