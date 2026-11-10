# 30 — Rendu strictement local : zéro fichier généré sur le serveur

**Décision ferme du propriétaire, 7 novembre 2026.** Norme obligatoire de conception pour EventOS V2. Cette politique remplace toute suggestion de rendu, stockage, cache ou livraison de PDF/image générés côté serveur dans les documents 01..29. Aucune implémentation V2 n'est prétendue existante.

## Règle absolue en production

**Aucun fichier individuel généré d'invitation, ticket, accréditation, pass ou annonce (PDF, PNG, JPEG, WebP, aperçu nominatif, impression, archive ZIP, miniature) ne doit être créé, stocké, mis en cache, sauvegardé, publié ou hébergé par un serveur HappiGuest, un stockage objet, un CDN, une file de tâches, une machine de travail ou un fournisseur de rendu tiers.** Cette interdiction couvre les répertoires temporaires, la mémoire persistée/dumps, les pièces jointes de messagerie serveur, les analytics, backups, fichiers de diagnostic et prévisualisations. Le serveur ne doit jamais être le moteur de rendu des fichiers finaux.

**Seuls les appareils clients autorisés produisent les octets du fichier final** et les sauvegardent dans un emplacement que l'utilisateur choisit ou confirme, ou les transmettent à la fonction de partage native du système. Quand le client est un navigateur, l'enregistrement dépend de son mécanisme de téléchargement/sélecteur de fichier ; ne pas affirmer une sauvegarde automatique silencieuse. Quand il s'agit d'Android, employer l'intégration système de documents ou médias appropriée.

Cette interdiction porte sur les **artefacts générés**. Le backend conserve nécessairement les **données métier structurées** et les contrôles d'accès (événement, personnes strictement nécessaires, sessions, droits, ventes, statut, révision, références du template). Les **ressources statiques et non nominatives des modèles Figma** (logos autorisés, illustrations/licences, gabarits SVG, fontes exploitables légalement, manifests de template) peuvent être packagées avec l'application ou distribuées comme ressources statiques non personnalisées. Elles ne deviennent jamais des invitations générées à un invité.

## Flux d'autorité : serveur métier / appareil générateur

1. L'organisateur prépare données, modèle, catégories, groupes et brouillon ; le backend valide autorisations/quotas/permissions et renvoie une vue métier minimale. **Aucun PDF/PNG n'est produit.**
2. Le client Web/Android, muni de ressources locales du modèle, réalise un **aperçu local** sans credential valide ni débit commercial.
3. À ISSUE, le backend vérifie droits et paiement applicables, puis crée **uniquement** l'enregistrement logique versionné, les droits d'admission et le credential selon transaction/idempotence.
4. Un client habilité demande un **payload de rendu structuré**, versionné et minimisé : schéma de données, templateId/version, sessions/lieux autorisés, documentId/revision, **unifiedQrUrl canonique tokenisée** si invitation RSVP donnant accès, credential autorisé si applicable. Réponse HTTPS no-store, permissions vérifiées, protections contre journaux ou cache partagés. Aucun fichier généré transmis par l'API.
5. Le client rend **localement** SVG/Canvas/PDF/image selon le contrat du template ; vérifie les dimensions, champs obligatoires, zone QR et décodabilité. Le rendu ne touche pas aux quotas ni au statut financier.
6. Le client écrit le document seulement sur **le support choisi par l'utilisateur** ; peut lancer un partage natif local, sans envoi automatique côté serveur. Le cache de travail local transitoire est effacé à la fin de l'opération selon politique ; l'enregistrement utilisateur reste sous sa responsabilité.
7. Pour une réédition depuis un autre appareil, l'utilisateur autorisé récupère de nouveau le **payload métier** après nouvelle vérification serveur et régénère sur cet appareil. Le serveur ne propose pas de bibliothèque de PDF antérieurs.
8. Une révocation/rotation d'accès rend un ancien QR refusé côté backend même si l'ancien fichier a été conservé ou partagé. On ne peut matériellement effacer tous les fichiers déjà transmis à des tiers ; ne jamais le promettre.

## Gestion des secrets QR et réédition

L'émission doit produire des secrets imprévisibles et leur vérification reste serveur. Une réédition sur un second appareil **requiert** un mécanisme explicite : soit récupération autorisée d'un credential **chiffré au repos** (clé sous contrôle, journalisation de l'accès, rotation et limitation de débit), soit rotation/réémission d'un nouveau credential avec invalidation de l'ancien, soit réutilisation d'un fichier local par son propriétaire. Ne pas prétendre récupérer un secret depuis son hash cryptographique si seule l'empreinte existe. Un secret QR rendu visible au client peut être copié : limiter l'exposition par les permissions, la durée et les garde-fous de scan.

Les photographies privées fournies au client pour personnalisation restent **locales par défaut** ; si une synchronisation de source photo devait être demandée ultérieurement, elle exige une décision distincte et ne peut servir à contourner l'interdiction de stockage des documents générés.

## Contrat technique candidat (sans endpoint de fichier)

- `GET .../documents/{id}/render-payload?revision=...` : en-têtes `Cache-Control: no-store`, identité et tenant contrôlés, réponse **JSON de données** avec template/version, documentKind, champ sémantique, locale, paramètres de profil et credential sécurisé seulement si acteur habilité.
- `POST .../documents/{id}/issue` : mutation métier autorisée et idempotente ; retourne identifiants/état, non un fichier.
- `POST .../documents/{id}/reissue` : effets document/droits/credential explicitement annoncés et auditables.
- Aucun `/render-jobs`, `/artifacts/download`, bucket de fichiers générés, rendu PDF côté API, ni tâche asynchrone de rendu sur un worker distant.
- Journaux : identifiant de document, statut de transaction, profil de client et code d'erreur *non sensible* ; aucun contenu de document final, aucun QR ou image en pièce jointe. N'utiliser aucune télémétrie ou outil crash qui téléverse des captures contenant des invitations.

## Web, Android et exploitation

- **Web/desktop navigateur :** rendu local via un moteur déterministe chargé dans le client ; PDF et PNG/JPEG/WebP en mémoire du navigateur, puis sauvegarde par téléchargement ou sélecteur si disponible ; fallback si API de fichiers non supportée. Vérifier compatibilité mobile, polices, création PDF vectoriel ou texte net et limites mémoire. Référence de conception : MDN File System API, https://developer.mozilla.org/en-US/docs/Web/API/File_System_API .
- **Android natif :** rendu local dans l'application et sauvegarde par mécanisme système `ACTION_CREATE_DOCUMENT` ou accès média adapté, sans permission excessive ; sélecteur et autorisation utilisateur. Référence : Android Developers, https://developer.android.com/training/data-storage/shared/documents-files .
- **Compatibilité des rendus :** partage d'un même schéma JSON et tests de rendu cross-plateforme avec jeux de données identiques. Une seule implémentation logique des règles de contenu ; si moteurs Web/Android différents, des tests d'égalité sémantique et visuelle et version de template explicites sont obligatoires.
- **Figma** : la maquette est **source de gabarit/design**, jamais la génération des documents finaux de production. Les ressources exportées du modèle sont non personnelles ; runtime local substitue les données autorisées.
- **PDF physique :** le client crée localement le document et l'utilisateur le transmet volontairement à son imprimeur. Aucun serveur HappiGuest ne conserve une pièce imprimable nominative.
- **Partage :** le destinataire reçoit un fichier par canal choisi, hors du serveur HappiGuest. La présence d'un document sur un service de messagerie tiers dépend du choix utilisateur ; l'interdiction vise les serveurs contrôlés par HappiGuest et ses sous-traitants utilisés pour générer/archiver.
- **Données sauvegardées :** les sauvegardes du backend contiennent données métier et secrets protégés, jamais les PDF/images personnalisés. La restauration de la base ne restitue pas les fichiers téléchargés précédemment ; les utilisateurs doivent pouvoir régénérer à partir des droits et versions accessibles.

## Tests NONSTORAGE (bloquants)

- NS-01 : en génération PDF/PNG/JPEG/WebP, sur Web et Android, aucun fichier émis par API/worker/stockage objet, même temporairement.
- NS-02 : inspection serveurs/logs/proxy/caches/backup/snapshots/traceurs : zéro octet de contenu PDF/image ou aperçu nominatif généré.
- NS-03 : génération d'un même document sur deux appareils autorisés depuis payload métier : droits et QR corrects sans transfert de fichier par backend.
- NS-04 : client non autorisé ou agence révoquée ne peut récupérer payload ni credential ; aucun endpoint de fichier.
- NS-05 : arrêt de sauvegarde local ou espace insuffisant : erreur affichée, pas de faux « enregistré », aucun nouveau quota débité.
- NS-06 : navigateur sans API avancée : téléchargement fallback effectif ou message de limitation explicite, pas de fallback serveur.
- NS-07 : Android document picker : bon type MIME, chemin choisi, aucun upload de fichier rendu.
- NS-08 : capture crash/télémétrie/backup serveur ne contient ni preview ni QR ni rendu.
- NS-09 : rotation d'un credential rend une ancienne image enregistrée localement non admissible côté serveur.
- NS-10 : asset Figma statique autorisé côté client, mais aucun document nominatif déguisé en « template » ou mis dans un cache partagé.

**Go/No-Go :** NS-01 à NS-10, tests QR/compression et sécurité inter-tenant requis avant mise à disposition du premier export. Si le runtime ciblé ne permet pas un rendu local sûr, désactiver le format dans ce client plutôt que le produire sur serveur.


## Exigence prioritaire de QR unifié à double usage — 7 novembre 2026

**Rendu QR unifié :** le payload JSON autorisé fournit l'**URL canonique HTTPS à token opaque** une fois l'émission métier validée ; le client compose **localement** la matrice du seul QR RSVP+entrée, identique sur PDF/PNG/JPEG/WebP. Le token dans l'URL est sensible et ne doit pas apparaître dans logs, captures, Referer ou télémétrie ; les PDFs/images ne sont jamais produits/storés sur serveur. Scanner Android vérifie l'URL sous authentification, le portail invité RSVP ne crée aucun check-in. La résolution V1 du QR brut et les anciens liens RSVP doivent rester compatibles. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
