# 34 — États d'interface, dialogues CRUD et prototypes EventOS V2

**Statut : modèles Figma éditables, pas d'opérations serveur exécutées.** Référentiel au 8 novembre 2026.

**Source Figma :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt

## Objectif
Un écran ne peut pas être considéré comme pris en charge par Codex si seule sa vue READY est implémentée : utiliser les références ci-dessous pour les chemins alternatifs et les opérations CRUD. Préserver les droits backend et l'audit.

## Matrice normative commune
État de base : `LOADING`, `EMPTY`, `SUCCESS`, `VALIDATION_ERROR`, `CONFLICT`, `OFFLINE_TIMEOUT`, `FORBIDDEN`, `EXPIRED`, `CANCELED`, `SYSTEM_ERROR`, `RETRY_SAFE`.
Pour paiements, admission et émission : `PENDING`, `CONFIRMED`, `FAILED`, `REVIEW_REQUIRED` selon machines d'état métier.

| Groupe | Nombre d'écrans natifs |
|---|---:|
| 20 — Atlas états UX EventOS · Organisateurs et invités | 92 |
| 21 — Atlas états UX EventOS · Terrain, finance et administration | 120 |
| 23 — CRUD métiers · Édition, audit et actions sensibles | 80 |
| 24 — CRUD mobile · Écrans métier adaptatifs | 80 |

## Règles de sécurité et de suppression
- Les dossiers en brouillon peuvent être annulés selon droits ; les dossiers publiés/émis doivent utiliser versionnement, révocation ou archivage contrôlé.
- Les historiques d'admission, paiements, événements et changements de rôle ne sont jamais effacés pour simuler une annulation.
- Les boutons Figma de confirmation sont des spécifications d'interface ; aucune mutation n'a été accomplie. Codex doit associer chaque action à une API métier autorisée, gérer erreur et idempotence, puis naviguer en fonction du résultat réel.
- Les actions de refus, réseau indisponible, credential révoqué et porte non autorisée n'affichent jamais de succès d'admission.

## Références de chaque écran

### 20 — Atlas états UX EventOS · Organisateurs et invités

| Identifiant de frame | État / opération | Ouvrir dans Figma |
|---|---|---|
| `ST-AUTH-LOADING` | Compte et connexion / LOADING | [135:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-16) |
| `ST-AUTH-EMPTY` | Compte et connexion / EMPTY | [135:79](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-79) |
| `ST-AUTH-SUCCESS` | Compte et connexion / SUCCESS | [135:144](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-144) |
| `ST-AUTH-VALIDATION_ERROR` | Compte et connexion / VALIDATION_ERROR | [135:209](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-209) |
| `ST-AUTH-CONFLICT` | Compte et connexion / CONFLICT | [135:274](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-274) |
| `ST-AUTH-OFFLINE_TIMEOUT` | Compte et connexion / OFFLINE_TIMEOUT | [135:339](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-339) |
| `ST-AUTH-FORBIDDEN` | Compte et connexion / FORBIDDEN | [135:404](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-404) |
| `ST-AUTH-EXPIRED` | Compte et connexion / EXPIRED | [135:469](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-469) |
| `ST-AUTH-CANCELED` | Compte et connexion / CANCELED | [135:534](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-534) |
| `ST-AUTH-SYSTEM_ERROR` | Compte et connexion / SYSTEM_ERROR | [135:599](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-599) |
| `ST-AUTH-RETRY_SAFE` | Compte et connexion / RETRY_SAFE | [135:664](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-664) |
| `ST-ORG-LOADING` | Organisation active / LOADING | [135:729](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-729) |
| `ST-ORG-EMPTY` | Organisation active / EMPTY | [135:792](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-792) |
| `ST-ORG-SUCCESS` | Organisation active / SUCCESS | [135:857](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-857) |
| `ST-ORG-VALIDATION_ERROR` | Organisation active / VALIDATION_ERROR | [135:922](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-922) |
| `ST-ORG-CONFLICT` | Organisation active / CONFLICT | [135:987](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-987) |
| `ST-ORG-OFFLINE_TIMEOUT` | Organisation active / OFFLINE_TIMEOUT | [135:1052](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1052) |
| `ST-ORG-FORBIDDEN` | Organisation active / FORBIDDEN | [135:1117](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1117) |
| `ST-ORG-EXPIRED` | Organisation active / EXPIRED | [135:1182](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1182) |
| `ST-ORG-CANCELED` | Organisation active / CANCELED | [135:1247](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1247) |
| `ST-ORG-SYSTEM_ERROR` | Organisation active / SYSTEM_ERROR | [135:1312](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1312) |
| `ST-ORG-RETRY_SAFE` | Organisation active / RETRY_SAFE | [135:1377](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1377) |
| `ST-EVENT-LOADING` | Création d'événement / LOADING | [135:1442](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1442) |
| `ST-EVENT-EMPTY` | Création d'événement / EMPTY | [135:1505](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1505) |
| `ST-EVENT-SUCCESS` | Création d'événement / SUCCESS | [135:1570](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1570) |
| `ST-EVENT-VALIDATION_ERROR` | Création d'événement / VALIDATION_ERROR | [135:1635](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1635) |
| `ST-EVENT-CONFLICT` | Création d'événement / CONFLICT | [135:1700](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1700) |
| `ST-EVENT-OFFLINE_TIMEOUT` | Création d'événement / OFFLINE_TIMEOUT | [135:1765](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1765) |
| `ST-EVENT-FORBIDDEN` | Création d'événement / FORBIDDEN | [135:1830](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1830) |
| `ST-EVENT-EXPIRED` | Création d'événement / EXPIRED | [135:1895](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1895) |
| `ST-EVENT-CANCELED` | Création d'événement / CANCELED | [135:1960](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-1960) |
| `ST-EVENT-SYSTEM_ERROR` | Création d'événement / SYSTEM_ERROR | [135:2025](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2025) |
| `ST-EVENT-RETRY_SAFE` | Création d'événement / RETRY_SAFE | [135:2090](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2090) |
| `ST-SESS-LOADING` | Sessions et lieux / LOADING | [135:2155](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2155) |
| `ST-SESS-EMPTY` | Sessions et lieux / EMPTY | [135:2218](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2218) |
| `ST-SESS-SUCCESS` | Sessions et lieux / SUCCESS | [135:2283](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2283) |
| `ST-SESS-VALIDATION_ERROR` | Sessions et lieux / VALIDATION_ERROR | [135:2348](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2348) |
| `ST-SESS-CONFLICT` | Sessions et lieux / CONFLICT | [135:2413](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2413) |
| `ST-SESS-OFFLINE_TIMEOUT` | Sessions et lieux / OFFLINE_TIMEOUT | [135:2478](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2478) |
| `ST-SESS-FORBIDDEN` | Sessions et lieux / FORBIDDEN | [135:2543](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2543) |
| `ST-SESS-EXPIRED` | Sessions et lieux / EXPIRED | [135:2608](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2608) |
| `ST-SESS-CANCELED` | Sessions et lieux / CANCELED | [135:2673](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2673) |
| `ST-SESS-SYSTEM_ERROR` | Sessions et lieux / SYSTEM_ERROR | [135:2738](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2738) |
| `ST-SESS-RETRY_SAFE` | Sessions et lieux / RETRY_SAFE | [135:2803](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2803) |
| `ST-PEOPLE-LOADING` | Participants et tables / LOADING | [135:2868](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2868) |
| `ST-PEOPLE-EMPTY` | Participants et tables / EMPTY | [135:2931](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2931) |
| `ST-PEOPLE-SUCCESS` | Participants et tables / SUCCESS | [135:2996](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-2996) |
| `ST-PEOPLE-VALIDATION_ERROR` | Participants et tables / VALIDATION_ERROR | [135:3061](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3061) |
| `ST-PEOPLE-CONFLICT` | Participants et tables / CONFLICT | [135:3126](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3126) |
| `ST-PEOPLE-OFFLINE_TIMEOUT` | Participants et tables / OFFLINE_TIMEOUT | [135:3191](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3191) |
| `ST-PEOPLE-FORBIDDEN` | Participants et tables / FORBIDDEN | [135:3256](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3256) |
| `ST-PEOPLE-EXPIRED` | Participants et tables / EXPIRED | [135:3321](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3321) |
| `ST-PEOPLE-CANCELED` | Participants et tables / CANCELED | [135:3386](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3386) |
| `ST-PEOPLE-SYSTEM_ERROR` | Participants et tables / SYSTEM_ERROR | [135:3451](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3451) |
| `ST-PEOPLE-RETRY_SAFE` | Participants et tables / RETRY_SAFE | [135:3516](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3516) |
| `ST-EDITOR-LOADING` | Atelier et modèles / LOADING | [135:3581](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3581) |
| `ST-EDITOR-EMPTY` | Atelier et modèles / EMPTY | [135:3644](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3644) |
| `ST-EDITOR-SUCCESS` | Atelier et modèles / SUCCESS | [135:3709](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3709) |
| `ST-EDITOR-VALIDATION_ERROR` | Atelier et modèles / VALIDATION_ERROR | [135:3774](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3774) |
| `ST-EDITOR-CONFLICT` | Atelier et modèles / CONFLICT | [135:3839](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3839) |
| `ST-EDITOR-OFFLINE_TIMEOUT` | Atelier et modèles / OFFLINE_TIMEOUT | [135:3904](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3904) |
| `ST-EDITOR-FORBIDDEN` | Atelier et modèles / FORBIDDEN | [135:3969](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-3969) |
| `ST-EDITOR-EXPIRED` | Atelier et modèles / EXPIRED | [135:4034](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4034) |
| `ST-EDITOR-CANCELED` | Atelier et modèles / CANCELED | [135:4099](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4099) |
| `ST-EDITOR-SYSTEM_ERROR` | Atelier et modèles / SYSTEM_ERROR | [135:4164](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4164) |
| `ST-EDITOR-RETRY_SAFE` | Atelier et modèles / RETRY_SAFE | [135:4229](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4229) |
| `ST-ISSUE-LOADING` | Émission et exports locaux / LOADING | [135:4294](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4294) |
| `ST-ISSUE-EMPTY` | Émission et exports locaux / EMPTY | [135:4357](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4357) |
| `ST-ISSUE-SUCCESS` | Émission et exports locaux / SUCCESS | [135:4422](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4422) |
| `ST-ISSUE-VALIDATION_ERROR` | Émission et exports locaux / VALIDATION_ERROR | [135:4487](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4487) |
| `ST-ISSUE-CONFLICT` | Émission et exports locaux / CONFLICT | [135:4552](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4552) |
| `ST-ISSUE-OFFLINE_TIMEOUT` | Émission et exports locaux / OFFLINE_TIMEOUT | [135:4617](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4617) |
| `ST-ISSUE-FORBIDDEN` | Émission et exports locaux / FORBIDDEN | [135:4682](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4682) |
| `ST-ISSUE-EXPIRED` | Émission et exports locaux / EXPIRED | [135:4747](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4747) |
| `ST-ISSUE-CANCELED` | Émission et exports locaux / CANCELED | [135:4812](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4812) |
| `ST-ISSUE-SYSTEM_ERROR` | Émission et exports locaux / SYSTEM_ERROR | [135:4877](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4877) |
| `ST-ISSUE-RETRY_SAFE` | Émission et exports locaux / RETRY_SAFE | [135:4942](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-4942) |
| `ST-RSVP-LOADING` | Invitation et RSVP / LOADING | [135:5007](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5007) |
| `ST-RSVP-EMPTY` | Invitation et RSVP / EMPTY | [135:5070](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5070) |
| `ST-RSVP-SUCCESS` | Invitation et RSVP / SUCCESS | [135:5135](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5135) |
| `ST-RSVP-VALIDATION_ERROR` | Invitation et RSVP / VALIDATION_ERROR | [135:5200](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5200) |
| `ST-RSVP-CONFLICT` | Invitation et RSVP / CONFLICT | [135:5265](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5265) |
| `ST-RSVP-OFFLINE_TIMEOUT` | Invitation et RSVP / OFFLINE_TIMEOUT | [135:5330](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5330) |
| `ST-RSVP-FORBIDDEN` | Invitation et RSVP / FORBIDDEN | [135:5395](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5395) |
| `ST-RSVP-EXPIRED` | Invitation et RSVP / EXPIRED | [135:5460](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5460) |
| `ST-RSVP-CANCELED` | Invitation et RSVP / CANCELED | [135:5525](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5525) |
| `ST-RSVP-SYSTEM_ERROR` | Invitation et RSVP / SYSTEM_ERROR | [135:5590](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5590) |
| `ST-RSVP-RETRY_SAFE` | Invitation et RSVP / RETRY_SAFE | [135:5655](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5655) |
| `ST-ISSUE-PENDING` | Émission et exports locaux / PENDING | [136:3263](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=136-3263) |
| `ST-ISSUE-CONFIRMED` | Émission et exports locaux / CONFIRMED | [136:3291](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=136-3291) |
| `ST-ISSUE-FAILED` | Émission et exports locaux / FAILED | [136:3319](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=136-3319) |
| `ST-ISSUE-REVIEW_REQUIRED` | Émission et exports locaux / REVIEW_REQUIRED | [136:3347](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=136-3347) |

### 21 — Atlas états UX EventOS · Terrain, finance et administration

| Identifiant de frame | État / opération | Ouvrir dans Figma |
|---|---|---|
| `ST-TICKET-LOADING` | Billetterie et paiement / LOADING | [135:5721](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5721) |
| `ST-TICKET-EMPTY` | Billetterie et paiement / EMPTY | [135:5784](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5784) |
| `ST-TICKET-SUCCESS` | Billetterie et paiement / SUCCESS | [135:5849](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5849) |
| `ST-TICKET-VALIDATION_ERROR` | Billetterie et paiement / VALIDATION_ERROR | [135:5914](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5914) |
| `ST-TICKET-CONFLICT` | Billetterie et paiement / CONFLICT | [135:5979](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5979) |
| `ST-TICKET-OFFLINE_TIMEOUT` | Billetterie et paiement / OFFLINE_TIMEOUT | [135:6044](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6044) |
| `ST-TICKET-FORBIDDEN` | Billetterie et paiement / FORBIDDEN | [135:6109](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6109) |
| `ST-TICKET-EXPIRED` | Billetterie et paiement / EXPIRED | [135:6174](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6174) |
| `ST-TICKET-CANCELED` | Billetterie et paiement / CANCELED | [135:6239](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6239) |
| `ST-TICKET-SYSTEM_ERROR` | Billetterie et paiement / SYSTEM_ERROR | [135:6304](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6304) |
| `ST-TICKET-RETRY_SAFE` | Billetterie et paiement / RETRY_SAFE | [135:6369](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6369) |
| `ST-TICKET-PENDING` | Billetterie et paiement / PENDING | [135:6434](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6434) |
| `ST-TICKET-CONFIRMED` | Billetterie et paiement / CONFIRMED | [135:6499](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6499) |
| `ST-TICKET-FAILED` | Billetterie et paiement / FAILED | [135:6564](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6564) |
| `ST-TICKET-REVIEW_REQUIRED` | Billetterie et paiement / REVIEW_REQUIRED | [135:6629](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6629) |
| `ST-ACC-LOADING` | Accréditations et pass / LOADING | [135:6694](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6694) |
| `ST-ACC-EMPTY` | Accréditations et pass / EMPTY | [135:6757](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6757) |
| `ST-ACC-SUCCESS` | Accréditations et pass / SUCCESS | [135:6822](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6822) |
| `ST-ACC-VALIDATION_ERROR` | Accréditations et pass / VALIDATION_ERROR | [135:6887](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6887) |
| `ST-ACC-CONFLICT` | Accréditations et pass / CONFLICT | [135:6952](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-6952) |
| `ST-ACC-OFFLINE_TIMEOUT` | Accréditations et pass / OFFLINE_TIMEOUT | [135:7017](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7017) |
| `ST-ACC-FORBIDDEN` | Accréditations et pass / FORBIDDEN | [135:7082](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7082) |
| `ST-ACC-EXPIRED` | Accréditations et pass / EXPIRED | [135:7147](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7147) |
| `ST-ACC-CANCELED` | Accréditations et pass / CANCELED | [135:7212](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7212) |
| `ST-ACC-SYSTEM_ERROR` | Accréditations et pass / SYSTEM_ERROR | [135:7277](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7277) |
| `ST-ACC-RETRY_SAFE` | Accréditations et pass / RETRY_SAFE | [135:7342](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7342) |
| `ST-ACC-PENDING` | Accréditations et pass / PENDING | [135:7407](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7407) |
| `ST-ACC-CONFIRMED` | Accréditations et pass / CONFIRMED | [135:7472](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7472) |
| `ST-ACC-FAILED` | Accréditations et pass / FAILED | [135:7537](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7537) |
| `ST-ACC-REVIEW_REQUIRED` | Accréditations et pass / REVIEW_REQUIRED | [135:7602](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7602) |
| `ST-SCAN-LOADING` | Contrôle terrain / LOADING | [135:7667](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7667) |
| `ST-SCAN-EMPTY` | Contrôle terrain / EMPTY | [135:7730](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7730) |
| `ST-SCAN-SUCCESS` | Contrôle terrain / SUCCESS | [135:7795](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7795) |
| `ST-SCAN-VALIDATION_ERROR` | Contrôle terrain / VALIDATION_ERROR | [135:7860](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7860) |
| `ST-SCAN-CONFLICT` | Contrôle terrain / CONFLICT | [135:7925](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7925) |
| `ST-SCAN-OFFLINE_TIMEOUT` | Contrôle terrain / OFFLINE_TIMEOUT | [135:7990](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-7990) |
| `ST-SCAN-FORBIDDEN` | Contrôle terrain / FORBIDDEN | [135:8055](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8055) |
| `ST-SCAN-EXPIRED` | Contrôle terrain / EXPIRED | [135:8120](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8120) |
| `ST-SCAN-CANCELED` | Contrôle terrain / CANCELED | [135:8185](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8185) |
| `ST-SCAN-SYSTEM_ERROR` | Contrôle terrain / SYSTEM_ERROR | [135:8250](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8250) |
| `ST-SCAN-RETRY_SAFE` | Contrôle terrain / RETRY_SAFE | [135:8315](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8315) |
| `ST-SCAN-PENDING` | Contrôle terrain / PENDING | [135:8380](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8380) |
| `ST-SCAN-CONFIRMED` | Contrôle terrain / CONFIRMED | [135:8445](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8445) |
| `ST-SCAN-FAILED` | Contrôle terrain / FAILED | [135:8510](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8510) |
| `ST-SCAN-REVIEW_REQUIRED` | Contrôle terrain / REVIEW_REQUIRED | [135:8575](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8575) |
| `ST-RESOURCE-LOADING` | Prestations terrain / LOADING | [135:8640](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8640) |
| `ST-RESOURCE-EMPTY` | Prestations terrain / EMPTY | [135:8703](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8703) |
| `ST-RESOURCE-SUCCESS` | Prestations terrain / SUCCESS | [135:8768](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8768) |
| `ST-RESOURCE-VALIDATION_ERROR` | Prestations terrain / VALIDATION_ERROR | [135:8833](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8833) |
| `ST-RESOURCE-CONFLICT` | Prestations terrain / CONFLICT | [135:8898](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8898) |
| `ST-RESOURCE-OFFLINE_TIMEOUT` | Prestations terrain / OFFLINE_TIMEOUT | [135:8963](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-8963) |
| `ST-RESOURCE-FORBIDDEN` | Prestations terrain / FORBIDDEN | [135:9028](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9028) |
| `ST-RESOURCE-EXPIRED` | Prestations terrain / EXPIRED | [135:9093](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9093) |
| `ST-RESOURCE-CANCELED` | Prestations terrain / CANCELED | [135:9158](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9158) |
| `ST-RESOURCE-SYSTEM_ERROR` | Prestations terrain / SYSTEM_ERROR | [135:9223](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9223) |
| `ST-RESOURCE-RETRY_SAFE` | Prestations terrain / RETRY_SAFE | [135:9288](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9288) |
| `ST-RESOURCE-PENDING` | Prestations terrain / PENDING | [135:9353](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9353) |
| `ST-RESOURCE-CONFIRMED` | Prestations terrain / CONFIRMED | [135:9418](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9418) |
| `ST-RESOURCE-FAILED` | Prestations terrain / FAILED | [135:9483](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9483) |
| `ST-RESOURCE-REVIEW_REQUIRED` | Prestations terrain / REVIEW_REQUIRED | [135:9548](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9548) |
| `ST-FINANCE-LOADING` | Finance et devis / LOADING | [135:9613](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9613) |
| `ST-FINANCE-EMPTY` | Finance et devis / EMPTY | [135:9676](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9676) |
| `ST-FINANCE-SUCCESS` | Finance et devis / SUCCESS | [135:9741](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9741) |
| `ST-FINANCE-VALIDATION_ERROR` | Finance et devis / VALIDATION_ERROR | [135:9806](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9806) |
| `ST-FINANCE-CONFLICT` | Finance et devis / CONFLICT | [135:9871](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9871) |
| `ST-FINANCE-OFFLINE_TIMEOUT` | Finance et devis / OFFLINE_TIMEOUT | [135:9936](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-9936) |
| `ST-FINANCE-FORBIDDEN` | Finance et devis / FORBIDDEN | [135:10001](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10001) |
| `ST-FINANCE-EXPIRED` | Finance et devis / EXPIRED | [135:10066](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10066) |
| `ST-FINANCE-CANCELED` | Finance et devis / CANCELED | [135:10131](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10131) |
| `ST-FINANCE-SYSTEM_ERROR` | Finance et devis / SYSTEM_ERROR | [135:10196](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10196) |
| `ST-FINANCE-RETRY_SAFE` | Finance et devis / RETRY_SAFE | [135:10261](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10261) |
| `ST-FINANCE-PENDING` | Finance et devis / PENDING | [135:10326](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10326) |
| `ST-FINANCE-CONFIRMED` | Finance et devis / CONFIRMED | [135:10391](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10391) |
| `ST-FINANCE-FAILED` | Finance et devis / FAILED | [135:10456](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10456) |
| `ST-FINANCE-REVIEW_REQUIRED` | Finance et devis / REVIEW_REQUIRED | [135:10521](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10521) |
| `ST-SUPPORT-LOADING` | Assistance et incidents / LOADING | [135:10586](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10586) |
| `ST-SUPPORT-EMPTY` | Assistance et incidents / EMPTY | [135:10649](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10649) |
| `ST-SUPPORT-SUCCESS` | Assistance et incidents / SUCCESS | [135:10714](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10714) |
| `ST-SUPPORT-VALIDATION_ERROR` | Assistance et incidents / VALIDATION_ERROR | [135:10779](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10779) |
| `ST-SUPPORT-CONFLICT` | Assistance et incidents / CONFLICT | [135:10844](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10844) |
| `ST-SUPPORT-OFFLINE_TIMEOUT` | Assistance et incidents / OFFLINE_TIMEOUT | [135:10909](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10909) |
| `ST-SUPPORT-FORBIDDEN` | Assistance et incidents / FORBIDDEN | [135:10974](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-10974) |
| `ST-SUPPORT-EXPIRED` | Assistance et incidents / EXPIRED | [135:11039](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11039) |
| `ST-SUPPORT-CANCELED` | Assistance et incidents / CANCELED | [135:11104](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11104) |
| `ST-SUPPORT-SYSTEM_ERROR` | Assistance et incidents / SYSTEM_ERROR | [135:11169](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11169) |
| `ST-SUPPORT-RETRY_SAFE` | Assistance et incidents / RETRY_SAFE | [135:11234](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11234) |
| `ST-SUPPORT-PENDING` | Assistance et incidents / PENDING | [135:11299](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11299) |
| `ST-SUPPORT-CONFIRMED` | Assistance et incidents / CONFIRMED | [135:11364](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11364) |
| `ST-SUPPORT-FAILED` | Assistance et incidents / FAILED | [135:11429](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11429) |
| `ST-SUPPORT-REVIEW_REQUIRED` | Assistance et incidents / REVIEW_REQUIRED | [135:11494](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11494) |
| `ST-AGENCY-LOADING` | Mandats d'agence / LOADING | [135:11559](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11559) |
| `ST-AGENCY-EMPTY` | Mandats d'agence / EMPTY | [135:11622](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11622) |
| `ST-AGENCY-SUCCESS` | Mandats d'agence / SUCCESS | [135:11687](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11687) |
| `ST-AGENCY-VALIDATION_ERROR` | Mandats d'agence / VALIDATION_ERROR | [135:11752](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11752) |
| `ST-AGENCY-CONFLICT` | Mandats d'agence / CONFLICT | [135:11817](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11817) |
| `ST-AGENCY-OFFLINE_TIMEOUT` | Mandats d'agence / OFFLINE_TIMEOUT | [135:11882](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11882) |
| `ST-AGENCY-FORBIDDEN` | Mandats d'agence / FORBIDDEN | [135:11947](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-11947) |
| `ST-AGENCY-EXPIRED` | Mandats d'agence / EXPIRED | [135:12012](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12012) |
| `ST-AGENCY-CANCELED` | Mandats d'agence / CANCELED | [135:12077](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12077) |
| `ST-AGENCY-SYSTEM_ERROR` | Mandats d'agence / SYSTEM_ERROR | [135:12142](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12142) |
| `ST-AGENCY-RETRY_SAFE` | Mandats d'agence / RETRY_SAFE | [135:12207](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12207) |
| `ST-AGENCY-PENDING` | Mandats d'agence / PENDING | [135:12272](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12272) |
| `ST-AGENCY-CONFIRMED` | Mandats d'agence / CONFIRMED | [135:12337](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12337) |
| `ST-AGENCY-FAILED` | Mandats d'agence / FAILED | [135:12402](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12402) |
| `ST-AGENCY-REVIEW_REQUIRED` | Mandats d'agence / REVIEW_REQUIRED | [135:12467](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12467) |
| `ST-ADMIN-LOADING` | Administration de plateforme / LOADING | [135:12532](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12532) |
| `ST-ADMIN-EMPTY` | Administration de plateforme / EMPTY | [135:12595](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12595) |
| `ST-ADMIN-SUCCESS` | Administration de plateforme / SUCCESS | [135:12660](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12660) |
| `ST-ADMIN-VALIDATION_ERROR` | Administration de plateforme / VALIDATION_ERROR | [135:12725](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12725) |
| `ST-ADMIN-CONFLICT` | Administration de plateforme / CONFLICT | [135:12790](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12790) |
| `ST-ADMIN-OFFLINE_TIMEOUT` | Administration de plateforme / OFFLINE_TIMEOUT | [135:12855](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12855) |
| `ST-ADMIN-FORBIDDEN` | Administration de plateforme / FORBIDDEN | [135:12920](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12920) |
| `ST-ADMIN-EXPIRED` | Administration de plateforme / EXPIRED | [135:12985](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-12985) |
| `ST-ADMIN-CANCELED` | Administration de plateforme / CANCELED | [135:13050](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13050) |
| `ST-ADMIN-SYSTEM_ERROR` | Administration de plateforme / SYSTEM_ERROR | [135:13115](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13115) |
| `ST-ADMIN-RETRY_SAFE` | Administration de plateforme / RETRY_SAFE | [135:13180](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13180) |
| `ST-ADMIN-PENDING` | Administration de plateforme / PENDING | [135:13245](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13245) |
| `ST-ADMIN-CONFIRMED` | Administration de plateforme / CONFIRMED | [135:13310](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13310) |
| `ST-ADMIN-FAILED` | Administration de plateforme / FAILED | [135:13375](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13375) |
| `ST-ADMIN-REVIEW_REQUIRED` | Administration de plateforme / REVIEW_REQUIRED | [135:13440](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-13440) |

### 23 — CRUD métiers · Édition, audit et actions sensibles

| Identifiant de frame | État / opération | Ouvrir dans Figma |
|---|---|---|
| `CRUD-ORG-CREATE` | Créer organisation | [138:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-16) |
| `CRUD-ORG-READ` | Consulter organisation | [138:82](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-82) |
| `CRUD-ORG-UPDATE` | Modifier organisation | [138:145](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-145) |
| `CRUD-ORG-DELETE` | Retirer ou annuler organisation | [138:211](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-211) |
| `CRUD-MEMBER-CREATE` | Créer collaborateur | [138:274](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-274) |
| `CRUD-MEMBER-READ` | Consulter collaborateur | [138:340](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-340) |
| `CRUD-MEMBER-UPDATE` | Modifier collaborateur | [138:403](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-403) |
| `CRUD-MEMBER-DELETE` | Retirer ou annuler collaborateur | [138:469](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-469) |
| `CRUD-EVENT-CREATE` | Créer événement | [138:532](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-532) |
| `CRUD-EVENT-READ` | Consulter événement | [138:598](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-598) |
| `CRUD-EVENT-UPDATE` | Modifier événement | [138:661](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-661) |
| `CRUD-EVENT-DELETE` | Retirer ou annuler événement | [138:727](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-727) |
| `CRUD-SESSION-CREATE` | Créer cérémonie ou session | [138:790](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-790) |
| `CRUD-SESSION-READ` | Consulter cérémonie ou session | [138:856](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-856) |
| `CRUD-SESSION-UPDATE` | Modifier cérémonie ou session | [138:919](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-919) |
| `CRUD-SESSION-DELETE` | Retirer ou annuler cérémonie ou session | [138:985](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-985) |
| `CRUD-VENUE-CREATE` | Créer lieu | [138:1048](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1048) |
| `CRUD-VENUE-READ` | Consulter lieu | [138:1114](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1114) |
| `CRUD-VENUE-UPDATE` | Modifier lieu | [138:1177](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1177) |
| `CRUD-VENUE-DELETE` | Retirer ou annuler lieu | [138:1243](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1243) |
| `CRUD-ZONE-CREATE` | Créer zone d'accès | [138:1306](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1306) |
| `CRUD-ZONE-READ` | Consulter zone d'accès | [138:1372](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1372) |
| `CRUD-ZONE-UPDATE` | Modifier zone d'accès | [138:1435](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1435) |
| `CRUD-ZONE-DELETE` | Retirer ou annuler zone d'accès | [138:1501](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1501) |
| `CRUD-GATE-CREATE` | Créer porte d'entrée | [138:1564](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1564) |
| `CRUD-GATE-READ` | Consulter porte d'entrée | [138:1630](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1630) |
| `CRUD-GATE-UPDATE` | Modifier porte d'entrée | [138:1693](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1693) |
| `CRUD-GATE-DELETE` | Retirer ou annuler porte d'entrée | [138:1759](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1759) |
| `CRUD-PERSON-CREATE` | Créer participant | [138:1822](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1822) |
| `CRUD-PERSON-READ` | Consulter participant | [138:1888](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1888) |
| `CRUD-PERSON-UPDATE` | Modifier participant | [138:1951](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-1951) |
| `CRUD-PERSON-DELETE` | Retirer ou annuler participant | [138:2017](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2017) |
| `CRUD-GROUP-CREATE` | Créer groupe de bénéficiaires | [138:2080](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2080) |
| `CRUD-GROUP-READ` | Consulter groupe de bénéficiaires | [138:2146](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2146) |
| `CRUD-GROUP-UPDATE` | Modifier groupe de bénéficiaires | [138:2209](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2209) |
| `CRUD-GROUP-DELETE` | Retirer ou annuler groupe de bénéficiaires | [138:2275](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2275) |
| `CRUD-TABLE-CREATE` | Créer table de réception | [138:2338](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2338) |
| `CRUD-TABLE-READ` | Consulter table de réception | [138:2404](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2404) |
| `CRUD-TABLE-UPDATE` | Modifier table de réception | [138:2467](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2467) |
| `CRUD-TABLE-DELETE` | Retirer ou annuler table de réception | [138:2533](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2533) |
| `CRUD-SEAT-CREATE` | Créer affectation de table | [138:2596](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2596) |
| `CRUD-SEAT-READ` | Consulter affectation de table | [138:2662](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2662) |
| `CRUD-SEAT-UPDATE` | Modifier affectation de table | [138:2725](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2725) |
| `CRUD-SEAT-DELETE` | Retirer ou annuler affectation de table | [138:2791](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2791) |
| `CRUD-TEMPLATE-CREATE` | Créer modèle de document | [138:2854](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2854) |
| `CRUD-TEMPLATE-READ` | Consulter modèle de document | [138:2920](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2920) |
| `CRUD-TEMPLATE-UPDATE` | Modifier modèle de document | [138:2983](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-2983) |
| `CRUD-TEMPLATE-DELETE` | Retirer ou annuler modèle de document | [138:3049](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3049) |
| `CRUD-INVITE-CREATE` | Créer invitation logique | [138:3112](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3112) |
| `CRUD-INVITE-READ` | Consulter invitation logique | [138:3178](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3178) |
| `CRUD-INVITE-UPDATE` | Modifier invitation logique | [138:3241](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3241) |
| `CRUD-INVITE-DELETE` | Retirer ou annuler invitation logique | [138:3307](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3307) |
| `CRUD-TICKET-CREATE` | Créer catégorie de billets | [138:3370](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3370) |
| `CRUD-TICKET-READ` | Consulter catégorie de billets | [138:3436](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3436) |
| `CRUD-TICKET-UPDATE` | Modifier catégorie de billets | [138:3499](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3499) |
| `CRUD-TICKET-DELETE` | Retirer ou annuler catégorie de billets | [138:3565](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3565) |
| `CRUD-ACCRED-CREATE` | Créer accréditation | [138:3628](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3628) |
| `CRUD-ACCRED-READ` | Consulter accréditation | [138:3694](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3694) |
| `CRUD-ACCRED-UPDATE` | Modifier accréditation | [138:3757](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3757) |
| `CRUD-ACCRED-DELETE` | Retirer ou annuler accréditation | [138:3823](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3823) |
| `CRUD-PASS-CREATE` | Créer pass d'accès | [138:3886](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3886) |
| `CRUD-PASS-READ` | Consulter pass d'accès | [138:3952](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-3952) |
| `CRUD-PASS-UPDATE` | Modifier pass d'accès | [138:4015](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4015) |
| `CRUD-PASS-DELETE` | Retirer ou annuler pass d'accès | [138:4081](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4081) |
| `CRUD-TASK-CREATE` | Créer mission | [138:4144](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4144) |
| `CRUD-TASK-READ` | Consulter mission | [138:4210](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4210) |
| `CRUD-TASK-UPDATE` | Modifier mission | [138:4273](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4273) |
| `CRUD-TASK-DELETE` | Retirer ou annuler mission | [138:4339](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4339) |
| `CRUD-VENDOR-CREATE` | Créer prestataire | [138:4402](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4402) |
| `CRUD-VENDOR-READ` | Consulter prestataire | [138:4468](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4468) |
| `CRUD-VENDOR-UPDATE` | Modifier prestataire | [138:4531](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4531) |
| `CRUD-VENDOR-DELETE` | Retirer ou annuler prestataire | [138:4597](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4597) |
| `CRUD-SUPPORT-CREATE` | Créer ticket d'assistance | [138:4660](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4660) |
| `CRUD-SUPPORT-READ` | Consulter ticket d'assistance | [138:4726](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4726) |
| `CRUD-SUPPORT-UPDATE` | Modifier ticket d'assistance | [138:4789](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4789) |
| `CRUD-SUPPORT-DELETE` | Retirer ou annuler ticket d'assistance | [138:4855](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4855) |
| `CRUD-QUOTE-CREATE` | Créer devis commercial | [138:4918](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4918) |
| `CRUD-QUOTE-READ` | Consulter devis commercial | [138:4984](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-4984) |
| `CRUD-QUOTE-UPDATE` | Modifier devis commercial | [138:5047](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-5047) |
| `CRUD-QUOTE-DELETE` | Retirer ou annuler devis commercial | [138:5113](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-5113) |

### 24 — CRUD mobile · Écrans métier adaptatifs

| Identifiant de frame | État / opération | Ouvrir dans Figma |
|---|---|---|
| `CRUDM-ORG-CREATE` | Créer organisation | [141:16](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-16) |
| `CRUDM-ORG-READ` | Consulter organisation | [141:85](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-85) |
| `CRUDM-ORG-UPDATE` | Modifier organisation | [141:151](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-151) |
| `CRUDM-ORG-DELETE` | Retirer ou annuler organisation | [141:220](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-220) |
| `CRUDM-MEMBER-CREATE` | Créer collaborateur | [141:286](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-286) |
| `CRUDM-MEMBER-READ` | Consulter collaborateur | [141:355](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-355) |
| `CRUDM-MEMBER-UPDATE` | Modifier collaborateur | [141:421](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-421) |
| `CRUDM-MEMBER-DELETE` | Retirer ou annuler collaborateur | [141:490](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-490) |
| `CRUDM-EVENT-CREATE` | Créer événement | [141:556](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-556) |
| `CRUDM-EVENT-READ` | Consulter événement | [141:625](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-625) |
| `CRUDM-EVENT-UPDATE` | Modifier événement | [141:691](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-691) |
| `CRUDM-EVENT-DELETE` | Retirer ou annuler événement | [141:760](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-760) |
| `CRUDM-SESSION-CREATE` | Créer session | [141:826](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-826) |
| `CRUDM-SESSION-READ` | Consulter session | [141:895](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-895) |
| `CRUDM-SESSION-UPDATE` | Modifier session | [141:961](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-961) |
| `CRUDM-SESSION-DELETE` | Retirer ou annuler session | [141:1030](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1030) |
| `CRUDM-VENUE-CREATE` | Créer lieu | [141:1096](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1096) |
| `CRUDM-VENUE-READ` | Consulter lieu | [141:1165](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1165) |
| `CRUDM-VENUE-UPDATE` | Modifier lieu | [141:1231](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1231) |
| `CRUDM-VENUE-DELETE` | Retirer ou annuler lieu | [141:1300](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1300) |
| `CRUDM-ZONE-CREATE` | Créer zone | [141:1366](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1366) |
| `CRUDM-ZONE-READ` | Consulter zone | [141:1435](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1435) |
| `CRUDM-ZONE-UPDATE` | Modifier zone | [141:1501](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1501) |
| `CRUDM-ZONE-DELETE` | Retirer ou annuler zone | [141:1570](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1570) |
| `CRUDM-GATE-CREATE` | Créer porte | [141:1636](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1636) |
| `CRUDM-GATE-READ` | Consulter porte | [141:1705](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1705) |
| `CRUDM-GATE-UPDATE` | Modifier porte | [141:1771](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1771) |
| `CRUDM-GATE-DELETE` | Retirer ou annuler porte | [141:1840](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1840) |
| `CRUDM-PERSON-CREATE` | Créer participant | [141:1906](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1906) |
| `CRUDM-PERSON-READ` | Consulter participant | [141:1975](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-1975) |
| `CRUDM-PERSON-UPDATE` | Modifier participant | [141:2041](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2041) |
| `CRUDM-PERSON-DELETE` | Retirer ou annuler participant | [141:2110](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2110) |
| `CRUDM-GROUP-CREATE` | Créer groupe | [141:2176](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2176) |
| `CRUDM-GROUP-READ` | Consulter groupe | [141:2245](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2245) |
| `CRUDM-GROUP-UPDATE` | Modifier groupe | [141:2311](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2311) |
| `CRUDM-GROUP-DELETE` | Retirer ou annuler groupe | [141:2380](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2380) |
| `CRUDM-TABLE-CREATE` | Créer table | [141:2446](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2446) |
| `CRUDM-TABLE-READ` | Consulter table | [141:2515](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2515) |
| `CRUDM-TABLE-UPDATE` | Modifier table | [141:2581](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2581) |
| `CRUDM-TABLE-DELETE` | Retirer ou annuler table | [141:2650](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2650) |
| `CRUDM-SEAT-CREATE` | Créer affectation | [141:2716](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2716) |
| `CRUDM-SEAT-READ` | Consulter affectation | [141:2785](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2785) |
| `CRUDM-SEAT-UPDATE` | Modifier affectation | [141:2851](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2851) |
| `CRUDM-SEAT-DELETE` | Retirer ou annuler affectation | [141:2920](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2920) |
| `CRUDM-TEMPLATE-CREATE` | Créer modèle | [141:2986](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-2986) |
| `CRUDM-TEMPLATE-READ` | Consulter modèle | [141:3055](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3055) |
| `CRUDM-TEMPLATE-UPDATE` | Modifier modèle | [141:3121](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3121) |
| `CRUDM-TEMPLATE-DELETE` | Retirer ou annuler modèle | [141:3190](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3190) |
| `CRUDM-INVITE-CREATE` | Créer invitation | [141:3256](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3256) |
| `CRUDM-INVITE-READ` | Consulter invitation | [141:3325](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3325) |
| `CRUDM-INVITE-UPDATE` | Modifier invitation | [141:3391](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3391) |
| `CRUDM-INVITE-DELETE` | Retirer ou annuler invitation | [141:3460](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3460) |
| `CRUDM-TICKET-CREATE` | Créer billet | [141:3526](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3526) |
| `CRUDM-TICKET-READ` | Consulter billet | [141:3595](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3595) |
| `CRUDM-TICKET-UPDATE` | Modifier billet | [141:3661](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3661) |
| `CRUDM-TICKET-DELETE` | Retirer ou annuler billet | [141:3730](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3730) |
| `CRUDM-ACCRED-CREATE` | Créer accréditation | [141:3796](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3796) |
| `CRUDM-ACCRED-READ` | Consulter accréditation | [141:3865](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3865) |
| `CRUDM-ACCRED-UPDATE` | Modifier accréditation | [141:3931](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-3931) |
| `CRUDM-ACCRED-DELETE` | Retirer ou annuler accréditation | [141:4000](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4000) |
| `CRUDM-PASS-CREATE` | Créer pass | [141:4066](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4066) |
| `CRUDM-PASS-READ` | Consulter pass | [141:4135](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4135) |
| `CRUDM-PASS-UPDATE` | Modifier pass | [141:4201](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4201) |
| `CRUDM-PASS-DELETE` | Retirer ou annuler pass | [141:4270](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4270) |
| `CRUDM-TASK-CREATE` | Créer mission | [141:4336](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4336) |
| `CRUDM-TASK-READ` | Consulter mission | [141:4405](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4405) |
| `CRUDM-TASK-UPDATE` | Modifier mission | [141:4471](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4471) |
| `CRUDM-TASK-DELETE` | Retirer ou annuler mission | [141:4540](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4540) |
| `CRUDM-VENDOR-CREATE` | Créer prestataire | [141:4606](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4606) |
| `CRUDM-VENDOR-READ` | Consulter prestataire | [141:4675](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4675) |
| `CRUDM-VENDOR-UPDATE` | Modifier prestataire | [141:4741](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4741) |
| `CRUDM-VENDOR-DELETE` | Retirer ou annuler prestataire | [141:4810](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4810) |
| `CRUDM-SUPPORT-CREATE` | Créer ticket support | [141:4876](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4876) |
| `CRUDM-SUPPORT-READ` | Consulter ticket support | [141:4945](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-4945) |
| `CRUDM-SUPPORT-UPDATE` | Modifier ticket support | [141:5011](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5011) |
| `CRUDM-SUPPORT-DELETE` | Retirer ou annuler ticket support | [141:5080](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5080) |
| `CRUDM-QUOTE-CREATE` | Créer devis | [141:5146](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5146) |
| `CRUDM-QUOTE-READ` | Consulter devis | [141:5215](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5215) |
| `CRUDM-QUOTE-UPDATE` | Modifier devis | [141:5281](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5281) |
| `CRUDM-QUOTE-DELETE` | Retirer ou annuler devis | [141:5350](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-5350) |

## Cartographie des parcours cliquables
Le fichier Figma contient sept lignes de parcours intégrés qui pointent vers les vrais écrans sources. Les boutons de navigation de ces cartographies ouvrent le nœud Figma, ils ne réalisent pas d'action serveur.
[Ouvrir la cartographie dans Figma](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=137-13371)

Les sept trajets documentés : self-service organisateur ; mariage/multi-cérémonies ; conférence/accréditation ; concert/billetterie ; agence déléguée ; prestations terrain/impression ; incidents/supervision.

## Acceptation minimale
- Chaque CRUD est raccordé à la permission et à la validation serveur applicables ; la suppression de données actives déclenche une revue d'impact explicite.
- Chaque scénario alternatif est testable sans inventer d'interface au moment du code ; les contenus fictifs de Figma sont remplacés par des données structurées.
- Zoom 200 %, largeurs 320/360/390, clavier mobile, Android réel, accès limité : test obligatoire, non validé par l'existence des frames.
- Aucun QR n'est rendu actif ni aucun paiement considéré confirmé par les prototypes seuls.
