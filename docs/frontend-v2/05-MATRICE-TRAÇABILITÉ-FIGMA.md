# 05 — Matrice de traçabilité Figma → produit

## 1. Mode d'emploi

Une ligne correspond à une capacité ou un parcours qui doit être designé puis implémenté. Le statut ne progresse que par preuve :

`TODO` → `IN_DESIGN` → `DESIGN_REVIEW` → `READY_FOR_IMPLEMENTATION` → `IMPLEMENTED` → `VALIDATED`.

Valeurs réservées : `BLOCKED_CONTRACT`, `BLOCKED_EXTERNAL`, `DEFERRED`. Un écran peut être `READY_FOR_IMPLEMENTATION` sans que la capacité backend soit livrée.

## 2. Matrice initiale

| ID | Phase | Capacité | Client | Route / écran | Rôle | États minimum | Contrat dépendant | Statut design |
|---|---|---|---|---|---|---|---|---|
| UX-AUTH-01 | F1 | connexion et session | tous métier | login | connecté selon rôle | loading, invalid, disabled, expired | auth login/refresh/me | TODO |
| UX-SHELL-01 | F1 | contexte et navigation | tous métier | AppShell | tous | loading, context-change, forbidden | memberships/events | TODO |
| UX-OPS-01 | F2 | prise de poste | Opérations | dashboard/access | agent | no-context, network, ready | events, sessions, zones, gates | TODO |
| UX-OPS-02 | F2 | scanner caméra | Opérations | `/checkins/control` | agent | unavailable, scanning, invalid, error | resolve-qr | TODO |
| UX-OPS-03 | F2 | décision d'accès | Opérations | decision panel | agent/supervisor | ADMIT, DENY, REVIEW, conflict | check-in/refusal | TODO |
| UX-OPS-04 | F2 | historique et reverse | Opérations | `/checkins` | supervisor/admin | empty, filtered, reverse | check-ins/reverse/audit | TODO |
| UX-INV-01 | F3 | import invitations | Opérations/Organisateur | import | admin/owner | preview, row-errors, duplicate, commit | import preview/commit | TODO |
| UX-INV-02 | F3 | groupes et capacité | Organisateur | invitations/detail | owner/manager | available, partial, full, revoked | invitations/capacity | TODO |
| UX-EVT-01 | F4 | onboarding événement | Organisateur | onboarding/events/new | organizer | draft, resumed, invalid, published | signup/org/event/publish | TODO |
| UX-EVT-02 | F4 | sessions et lieux | Organisateur | planning/access | manager | empty, conflict, archived | venues/sessions/zones/gates | TODO |
| UX-TEAM-01 | F4 | équipe et délégation | Organisateur | team | owner/manager | invite, pending, active, revoked | memberships/delegations | TODO |
| UX-COM-01 | F5 | catalogue et devis | Organisateur | commerce | owner | empty, quote, expired, conflict | catalog/offers/quotes | TODO |
| UX-COM-02 | F5 | commande FairScale | Organisateur | commerce/checkout | owner | pending, confirmed, failed, review | FairScale contract | BLOCKED_CONTRACT |
| UX-GUEST-01 | F6 | invitation publique | Guest | `/i/[token]` | invité | loading, valid, expired, revoked | public resolve | TODO |
| UX-GUEST-02 | F6 | RSVP et consentement | Guest | RSVP action | invité | consent, pending, success, conflict | RSVP write | TODO |
| UX-UQR-01 | F6/F2 | QR unique RSVP/accès | Guest/Opérations | preview + scanner | invité/agent | same QR, no token leak | UQR-01..16 | BLOCKED_CONTRACT |
| UX-TICKET-01 | F7 | catégories et billets | Organisateur/Guest | tickets | owner/participant | capacity, pending, confirmed | ticket contracts | DEFERRED |
| UX-OPS5-01 | F7 | tâches et ressources | Organisateur/Opérations | operations | manager/supervisor | empty, conflict, reserved | P5 operations | DEFERRED |
| UX-RENDER-01 | F8 | rendu local | Organisateur/Guest | preview/export | authorized | preview, reflow, export, error | local payload + Figma | BLOCKED_EXTERNAL |

## 3. Colonnes à compléter par l'agent Figma

Pour chaque ligne, ajouter dans le fichier Figma ou son handoff :

- lien vers le frame principal et les variantes ;
- breakpoints couverts ;
- composants et tokens utilisés ;
- texte final ou texte à valider ;
- rôle et capability nécessaires ;
- état serveur représenté ;
- action primaire et action de secours ;
- erreurs et conditions de sortie ;
- annotations accessibilité ;
- risque contractuel ou dépendance backend ;
- décision `READY_FOR_IMPLEMENTATION` ou blocage explicite.

## 4. Règles de passage au développement

Un flow est transférable quand :

1. le nominal et les états critiques sont présents ;
2. les capacités backend sont identifiées, sans endpoint inventé ;
3. la permission de chaque mutation est indiquée ;
4. le mobile 320/360 px et le desktop sont lisibles ;
5. le contenu long et les erreurs ont été testés ;
6. les contraintes de sécurité UQR, paiement et PII sont annotées ;
7. le prototype distingue les écrans réels des concepts futurs ;
8. un responsable produit valide le périmètre, puis l'équipe technique valide la faisabilité.
