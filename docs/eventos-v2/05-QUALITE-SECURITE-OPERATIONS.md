# 05 — Assurance qualité, sécurité, exploitation

## Gates non négociables

**SEC-G1 — Autorisation :** IAM par organisation/événement, vérification serveur de membership actif et ownership de chaque objet ; accès inter-tenant interdit et testé pour GET/LIST/POST/PATCH/DELETE/EXPORT.

**SEC-G2 — Intégrité événement :** capacités, zones, places, quotas et droits d'accès atomiques ; pas de double admission dans toute concurrence supportée.

**SEC-G3 — Paiement :** émission exclusivement après succès prouvé du PSP, signature webhook valide et rapprochement ; répétition ou désordre des événements sans duplicata ni état régressif.

**SEC-G4 — Continuité :** preuve d'une restauration depuis une sauvegarde hors site indépendante, supervision et réseau secondaire vérifiés, scénarios de panne testés ; aucune promesse d'admission offline globale sans architecture démontrée.

**SEC-G5 — Vie privée :** confidentialité des contacts, invitations, RSVP, identifiants QR et données de paiement ; RBAC et audit ; politique de conservation/suppression et base juridique validée localement.

**SEC-G6 — Livraison :** tests automatisés vert, compatibilité Android + Web + clients API, rollout par feature flags et procédure de rollback opérationnelle.

## Catalogue initial des scénarios de test

| Cas | Scénario | Attendu |
|---|---|---|
| TEN-01 | Organisation A lit les invités de B | Rejet autorisé sans PII |
| TEN-02 | Agent A tente check-in sur événement B | Rejet systématique |
| TEN-03 | Event A assigne table de Event B | Rejet transactionnel |
| TEN-04 | Deux événements ont « Table 1 » | Autorisé séparément, unique dans chaque événement |
| TEN-05 | Membership révoqué entre session et mutation | Mutation refusée |
| TEN-06 | ADMIN global sans membership et sans mandat support explicite | Aucun accès métier silencieux |
| EVT-01 | Brouillon publié avec paramètres complets | ACTIVE/PUBLISHED selon contrat, une seule transition |
| EVT-02 | Brouillon publié incomplet | Erreur métier explicite, pas de changement d'état |
| EVT-03 | Archive puis restore | Ne peut constituer un moyen d'activation opportuniste |
| EVT-04 | Événement clos/archivé reçoit mutation interdite | Rejet correct et audité |
| QR-01 | Générer 100k QR au banc d'essai | Pas de collision observée ; génération cryptographique et contrainte DB |
| QR-02 | QR révoqué ou remplacé | Refus immédiat aux portiques |
| QR-03 | QR d'un tenant dans autre événement | Refus sans fuite d'informations |
| QR-04 | QR V2 : URL tokenisée absente des logs, analytics, Referer, erreurs, traces et paramètres de requête ; seul le QR prévu la transporte | Zéro fuite hors du QR autorisé ; tests UQR-11 et UQR-15 |
| RSVP-01 | Invité DECLINED scanné | Refus selon politique PRD-15 |
| RSVP-02 | Invitation groupe RSVP partiel | Capacité et participants cohérents |
| ADM-01 | Deux scanners arrivent au même instant | Une seule consommation quand usage unique |
| ADM-02 | Retries mêmes idempotency keys | Une seule admission logique |
| ADM-03 | Agents perdent le réseau au scan | Pas d'OK non confirmé |
| ADM-04 | Double scan simultané zones distinctes | Respect des usages et règles par zone |
| PAY-01 | Retour navigateur succès mais webhook absent | Commande non payée |
| PAY-02 | Webhook falsifié/mauvaise signature | Refus et alerte |
| PAY-03 | Webhook répliqué 10x | Un seul changement état/une seule émission |
| PAY-04 | Webhook SUCCEEDED après FAILED | Politique d'états déterministe/conciliation |
| PAY-05 | Montant/devise/provider ref erronés | Pas de PAID |
| PAY-06 | Remboursement après ticket consommé | Politique contractuelle, audit, traitement explicite |
| COM-01 | Prix catalogue modifié après devis validé | Prix commande snapshot inchangé |
| COM-02 | Émission au-delà quota acheté | Rejet, aucun compteur négatif |
| COM-03 | Service terrain à capacité épuisée | Aucune réservation ferme |
| COM-04 | Commande physique doublée par retry | Unique bon de production |
| UX-01 | Long nom et 200% zoom | Zéro superposition |
| UX-02 | 320px, 360px, tablette, desktop | Parcours sans coupure de contenu |
| OPS-01 | Restauration d'un dump offsite isolé | RPO/RTO mesurés, intégrité vérifiée |
| OPS-02 | Perte fournisseur réseau primaire pendant événement | Bascule selon runbook, alerte visible |
| OPS-03 | Déploiement mauvais build | Rollback applicatif sans downgrade DB |
| OPS-04 | Secret PSP divulgué fictivement | Rotation/neutralisation testable |

## Exigences de sécurité

1. Réexaminer les routes et services pour BOLA/IDOR, pagination et filtrage tenant, dépendances et autorisations champ par champ.
2. Rate limit auth/RSVP/paiement/QR ; se protéger du spoofing d'en-têtes proxy et ne faire confiance qu'aux proxies explicitement configurés.
3. Journaliser IDs de corrélation, pas les secrets, mots de passe, QR, tokens complets, coordonnées personnelles ou pièces de paiement.
4. Secrets chiffrés et hors dépôt ; rotation JWT, clé webhook, accès service ; configuration TLS et domaines autorisés.
5. Chiffrement en transit et au repos selon risque, contrôle de suppression/export, minimisation des PII et durée de conservation proportionnée.
6. Cookies HttpOnly/Secure/SameSite, CSRF selon architecture de routes, CSP, en-têtes de protection, protections injection/SSRF/uploads.
7. Audit append-only des mutations sensibles ; accès support « break-glass » temporaire, justifié et audité.
8. Conformité PCI examinée selon PSP et architecture ; ne pas stocker PAN/CVV ; tests de segmentation.
9. Vérifier juridiquement obligations de données personnelles et prestations événementielles en RDC et marchés futurs ; pas de label « conforme » sans avis.

## Performance et observabilité

- Définir avant charge des SLO par type d'événement et volumes pilotes : latence p95 résolution QR/check-in, taux disponibilité, délai capture paiement, latence émission, traitement RSVP.
- Tester au moins scénarios de concurrence à 2, 10 et 50 scanners sur staging, volume réaliste d'invitations et échéances d'un événement.
- Mesurer saturation DB, pool JDBC, locks, file d'outbox, timeout PSP, retries, volume logs et coûts.
- Alerter sur : erreurs check-in, sauvegarde ancienne, absence backup off-site, divergence paiement, entitlements négatifs, file DLQ, échec liaison provider et réponses 5xx.
- Publier dashboard par organisation (sans PII) pour statut des événements et qualité de service.

## Qualification d'exploitation

Avant d'accepter paiements réels et livraisons accompagnées :
- Test réel restauré de sauvegarde indépendante, plan et responsabilité RPO/RTO ;
- Instrumentation des incidents 24h avant/pendant événement et escalade sur plage vendue ;
- Réseau secondaire, chargeurs, appareils secours, procédure d'accès superviseur ;
- Vérification capacité de personnel et de sous-traitants, bon à tirer et délais imprimier ;
- Runbook incident paiement/webhook/chargeback et canal d'information organisateur ;
- Revue des contrats, licence, fournisseurs et conditions de remboursement.

## Commandes existantes indicatives

- Backend : depuis backend, lancer ./gradlew clean test puis ./gradlew build si environnement adapté.
- Android : depuis la racine, ./gradlew clean test lintDebug assembleDebug.
- Portails Web : utiliser les commandes et lockfiles propres à chaque client, plus CI correspondantes.
- Contrat : contrôler le fichier backend/src/main/resources/openapi/happiguest.yaml et ses consommateurs.
- Toute preuve d'exécution doit contenir commit SHA, commande, environnement et résultat. **Aucune de ces commandes n'a été exécutée pendant cette phase documentaire.**

## Matrice de sécurité / QA étendue — 7 novembre 2026

Aux cas déjà définis ajouter **TAX-01..10** (cérémonies, groupes, droits par session et nature du document), **MEDIA-01..12** (PDF/images, ratios, QR après compression, preview inactif, pas de double facturation), **DOM-01..10** (API, sessions, délégations, idempotence) et **UX-C01..10** (parcours). Ce sont des tests à développer, **pas des tests exécutés**.

Exiger contrôles inter-tenant sur chaque récupération de **payload JSON de rendu**. Les images nominatives et QR ne sont générés/enregistrés que sur appareil ; le serveur ne doit conserver ni fichier, ni preview, ni EXIF, ni trace binaire, ni URL d'artefact. Révocation/rotation d'accès effective même si l'image a déjà été partagée. Admission partielle groupe protégée transactionnellement sur deux scanners. Ne jamais annoncer contrôle offline global fiable sans arbitre prouvé. Voir [26](26-RENDU-PDF-IMAGE-PARTAGE.md), [29](29-GATES-ROADMAP-ET-DECISIONS.md).

## Gate supplémentaire obligatoire — zéro fichier serveur / Figma

Avant de déclarer P3/G3 puis P6/G6 validés : **NS-01..10** de [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md) (rendu et sauvegarde locaux Web/Android, jamais de fichiers dans les serveurs/objets/CDN/logs/backups) et **CAT-01..07** de [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) (30 masters, 77 frames de référence, sources Figma validées et dimensions) ; aucun test n'est réputé exécuté par ce texte.


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**QA UQR obligatoire :** UQR-01..16 prouve un QR exact sur PDF/PNG/JPEG/WebP et une page RSVP à lecteur normal ; l'app scanner reconnait le **même** lien sans ouvrir de navigateur, puis backend valide agent/event/session/droits et idempotence. Token dans URL = secret porteur ; exclure chemins tokenisés des journaux/proxy/APM/Referer et scripts tiers, no-store/noindex/no-referrer. Scanner refuse hôtes étrangers et ne confirme jamais hors ligne. Le QR n'identifie pas à lui seul physiquement le porteur. Voir [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
