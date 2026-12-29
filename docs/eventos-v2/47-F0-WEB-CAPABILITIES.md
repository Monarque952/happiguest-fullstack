# 47 — F0 : contrat de capabilities frontend Web

**Statut :** `READY_FOR_REVIEW` — contrat de travail frontend, à aligner avec les claims réellement émis par le backend  
**Référence :** [46 — baseline et traçabilité](46-F0-FRONTEND-BASELINE-TRACEABILITY.md)

## Règle d’autorité

Les clients Web ne décident jamais seuls d’une permission. Le backend vérifie l’utilisateur, l’organisation, l’événement, l’appartenance et l’état de la ressource. Le frontend utilise les capabilities uniquement pour :

- afficher ou masquer une action ;
- guider l’utilisateur ;
- éviter une action manifestement impossible ;
- présenter une erreur `403` explicite si l’autorité backend refuse.

Une capability ne doit jamais être déduite uniquement du libellé d’un rôle local.

## Capabilities canoniques proposées

| Capability | Opérations | Organisateur | Invité | Mutations concernées |
|---|---|---|---|---|
| `event.read` | oui | oui | données publiques autorisées | aucune |
| `event.create` | plateforme/organisation autorisée | oui selon contrat | non | création événement |
| `event.publish` | selon rôle backend | oui selon appartenance | non | publication |
| `event.manage_settings` | selon rôle backend | oui selon appartenance | non | paramètres |
| `membership.manage` | admin autorisé | oui selon organisation | non | ajout, modification, révocation |
| `invitation.read` | oui | oui | invitation liée uniquement | aucune |
| `invitation.create` | admin autorisé | oui selon contrat | non | création |
| `invitation.update` | admin autorisé | oui selon contrat | non | modification |
| `invitation.block` | superviseur/admin | rôle événementiel autorisé | non | blocage/déblocage |
| `invitation.cancel` | admin | rôle événementiel autorisé | non | annulation irréversible |
| `invitation.import` | à confirmer | organisateur autorisé | non | preview/commit |
| `invitation.uqr.read` | agent autorisé, valeur complète selon règle | organisateur autorisé | jamais le bearer brut | lecture protégée |
| `invitation.uqr.rotate` | admin autorisé | propriétaire autorisé | non | rotation explicite |
| `rsvp.read` | consultation autorisée | consultation autorisée | invitation liée | aucune |
| `rsvp.write` | non | configuration selon rôle | oui pour son invitation | réponse RSVP |
| `access.resolve` | agent/superviseur/admin | rôle d’accès autorisé | non | résolution UQR |
| `access.admit` | agent/superviseur/admin | rôle d’accès autorisé | non | admission idempotente |
| `access.refuse` | agent/superviseur/admin | rôle d’accès autorisé | non | refus motivé |
| `access.reverse` | superviseur/admin | rôle autorisé | non | reverse check-in |
| `access.zone.manage` | admin autorisé | manager autorisé | non | zones/portes |
| `session.manage` | admin autorisé | manager autorisé | non | sessions et lieux |
| `table.read` | agent autorisé | oui | non | aucune |
| `table.manage` | admin autorisé | rôle autorisé | non | création, modification, suppression |
| `user.manage` | admin autorisé | selon organisation | non | utilisateurs |
| `audit.read` | superviseur/admin | rôle autorisé | non | aucune |
| `commerce.catalog.read` | autorisé | oui | non | aucune |
| `commerce.quote.create` | non | organisateur autorisé | non | devis |
| `commerce.order.create` | non | organisateur autorisé | non | commande |
| `commerce.payment.status.read` | non | organisateur autorisé | non | lecture état serveur |
| `ticket.category.manage` | non | organisateur autorisé | non | catégories |
| `ticket.order.manage` | non | organisateur autorisé | non | commandes de billets |
| `ticket.transfer` | non | selon politique | bénéficiaire autorisé | transfert |
| `operations.manage` | superviseur/admin | manager autorisé | non | tâches, ressources, réservations |
| `analytics.read` | rôle autorisé | organisateur autorisé | non | lecture analytics |

## Mapping provisoire des rôles historiques

| Rôle local rencontré | Mapping provisoire | Décision requise |
|---|---|---|
| `AGENT` | capabilities d’accès limitées | confirmer avec le contrat backend actuel |
| `SUPERVISOR` | accès + supervision + audit/reverse | confirmer les limites par événement |
| `ADMIN` | administration V1 | distinguer admin plateforme et admin organisation |
| `ORG_ADMIN` | administration d’organisation | vérifier claims et routes autorisées |
| `EVENT_OWNER` | propriétaire événement | vérifier publication, commerce et équipe |
| `EVENT_MANAGER` | gestion événementielle | vérifier délégation et limites |
| `CHECKIN_AGENT` | contrôle des entrées | aligner avec `AGENT` sans fusion implicite |
| `VENDOR` | accès opérations borné | interdire par défaut les données invitées |

## Règles d’implémentation F1

- Un composant reçoit une capability, jamais une liste arbitraire de rôles métier.
- Une réponse `403` reste possible même si l’action était affichée.
- Une action irréversible exige confirmation et motif lorsque le contrat le prévoit.
- Les capabilities ne doivent pas être conservées dans un stockage durable côté navigateur comme source d’autorité.
- Un changement d’événement réinitialise les données, les mutations en cours et les caches dépendants.
- Toute nouvelle capability doit être ajoutée à cette table, au contrat API, aux tests positifs et négatifs et au registre de traçabilité.

## Gate

Ce document est prêt pour revue. Il devient contractuel après comparaison avec les claims et les règles d’autorisation du backend, puis ajout des tests négatifs par capability.
