# 02 — Inventaire des écrans et parcours

## 1. Règle de statut

- **Présent** : une route ou une capacité existe dans le dépôt ; cela ne prouve pas sa qualification complète.
- **Partiel** : l'écran existe mais couvre seulement une partie du contrat V2.
- **À construire** : aucun parcours exploitable n'a été identifié.
- **Bloqué externe** : une dépendance hors frontend doit être livrée avant conception finale.

## 2. Portail Opérations — `clients/web`

| Écran | Route actuelle | Rôle principal | Statut | À modéliser |
|---|---|---|---|---|
| Connexion | `/login` | tous | présent | login harmonisé, erreur, session expirée, mot de passe requis |
| Changement mot de passe | `/change-password` | connecté | présent | formulaire guidé, exigences, sortie sûre |
| Tableau de bord | `/` | agent/superviseur/admin | présent | KPI autorisés, contexte, santé réseau, actions rapides |
| Profil et contexte | `/profile` | connecté | présent | identité, rôle, événements autorisés, sessions |
| Organisations | `/organizations` | admin | présent | liste, création, archivage, restauration, état |
| Invitations | `/invitations` | agent/admin | présent | filtres, pagination, statuts, actions par permission |
| Nouvelle invitation | `/invitations/new` | admin | présent | validation, capacité, groupe, confirmation |
| Détail invitation | `/invitations/[id]` | autorisé | présent | statut, RSVP, capacité, sessions, audit minimal |
| Modification invitation | `/invitations/[id]/edit` | admin | présent | édition sans exposer le bearer UQR |
| Import V2 | `/invitations/import` | admin/organisateur autorisé | partiel | upload local, preview, erreurs ligne, commit idempotent |
| Tables | `/tables` | agent/admin | présent | capacité, occupation, conflit, actions |
| Contrôle d'accès | `/checkins/control` | agent/superviseur/admin | partiel mais prioritaire | caméra, saisie, zone, porte, session, décision serveur |
| Historique passages | `/checkins` | agent/superviseur | présent | filtres, détails, reverse selon permission |
| Refus | `/access-refusals` | superviseur/admin | présent | motif, recherche, export métier autorisé |
| Audit | `/audit` | superviseur/admin | présent | timeline lisible, PII minimale, filtres |
| Utilisateurs | `/users` | admin | présent | cycle de vie, rôle, activation, mot de passe |
| Autorisation refusée | `/403` | tous | présent | explication sans fuite d'existence, retour contextuel |

### Parcours prioritaires

**O-01 — Prise de poste** : connexion → choix événement/session/zone/porte → vérification de l'état réseau → écran de contrôle prêt.

**O-02 — Contrôle nominal** : caméra ou saisie → résolution serveur → `ADMIT`, `DENY` ou `REVIEW` → motif et prochaine action → historique rafraîchi.

**O-03 — Incident** : caméra indisponible, token invalide, réseau lent, session expirée ou conflit → message compréhensible → reprise sûre, sans admission locale.

**O-04 — Supervision** : historique → détail → reverse avec motif → confirmation serveur → audit actualisé.

**O-05 — Import** : fichier local → prévisualisation non destructive → erreurs par ligne → correction → commit idempotent → rapport de résultat.

## 3. Portail Organisateur — `clients/web-organizer`

| Écran | Route actuelle | Statut | À modéliser |
|---|---|---|---|
| Connexion | `/login` | présent | même langage visuel, contexte organisateur |
| Onboarding | `/onboarding` | présent/à qualifier | organisation, événement, reprise de brouillon, progression |
| Sélection événements | `/events` | présent | multi-organisation, statuts, recherche, action suivante |
| Création événement | `/events/new` | présent | type, date, lieu, sessions, brouillon |
| Vue événement | `/events/[eventId]` | présent | résumé de préparation et exploitation |
| Paramètres | `/events/[eventId]/settings` | présent | profil, publication, politiques, liens |
| Planning | `/events/[eventId]/planning` | présent/partiel | lieux, sessions, horaires, conflits |
| Équipe | `/events/[eventId]/team` | présent/partiel | rôles, invitations d'équipe, révocation, délégation |
| Invitations | `/events/[eventId]/invitations` | présent | liste, détail, actions, statut RSVP |
| Import invitations | `/events/[eventId]/invitations/import` | présent/partiel | preview, dédoublonnage, quotas, commit |
| Tables | `/events/[eventId]/tables` | présent | plan, affectations, capacité |
| Accès | `/events/[eventId]/access` | présent/partiel | zones, portes, sessions et droits |
| Opérations | `/events/[eventId]/operations` | présent/partiel | tâches, ressources, réservations, synthèse |
| Réservations | `/events/[eventId]/reservations` | présent/partiel | capacité, statut et conflits |
| Billets | `/events/[eventId]/tickets` | présent/à qualifier | catégories, capacité, commandes, statut serveur |
| Commerce | `/commerce` | partiel | catalogue, devis, commande, FairScale, réconciliation |
| Profil | `/profile` | présent | session, sécurité et aide |

### Parcours prioritaires

**G-01 — Premier événement** : inscription/connexion → organisation → événement brouillon → configuration progressive → publication explicite.

**G-02 — Préparer les invités** : choix document/politique → import → preview → correction → émission → partage local autorisé.

**G-03 — Publier sans surprise** : checklist de complétude → validation des sessions/lieux/quotas → confirmation → état `ACTIVE` serveur.

**G-04 — Déléguer** : équipe → rôle borné → invitation → acceptation → révocation/expiration visible.

**G-05 — Commander** : catalogue → offre → devise/frais → devis → commande → attente FairScale → confirmation serveur ou incident.

## 4. Guest Web / PWA — `clients/web-guest`

| Écran | Route actuelle | Statut | À modéliser |
|---|---|---|---|
| Accueil | `/` | présent | explication courte, ouverture d'un lien, aide |
| Invitation et RSVP | `/i/[token]` | présent de base | invitation publique, horaires, lieu, statut, RSVP et consentement |
| Confirmation RSVP | dans `/i/[token]` | partiel | succès serveur, modification selon politique, expiration |
| Informations événement | dans `/i/[token]` | partiel | sessions, consignes, informations non sensibles |
| Billet/pass futur | non identifié | à construire après P5 | uniquement si droit et contrat existent |

### Parcours prioritaires

**V-01 — Répondre** : ouvrir le lien → comprendre l'événement → accepter la politique → RSVP → confirmation serveur.

**V-02 — Modifier** : retrouver le même lien → afficher le statut courant → modifier si autorisé → confirmation et date de mise à jour.

**V-03 — Invitation indisponible** : lien expiré, révoqué, inconnu ou déjà consommé → message non technique → aide, sans révéler de ressource cachée.

**V-04 — UQR unifié** : le même QR HTTPS ouvre la page RSVP dans un lecteur standard ; l'app terrain l'utilise pour la résolution authentifiée. Le Guest Web ne réalise jamais un check-in.

## 5. Écrans transversaux obligatoires

À décliner dans chaque portail selon le contexte :

- session expirée avec retour vers la destination ;
- 403, 404 non révélateur et erreur globale ;
- réseau hors ligne ou instable ;
- limitation de débit ;
- conflit de version ou idempotence ;
- confirmation d'action sensible ;
- aide et contact sans exposition de données internes ;
- préférences d'accessibilité et mouvement réduit.
