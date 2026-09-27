# Contrat organisateur multi-événements — Design

## Objectif

Rendre le client organisateur réellement exploitable sans contourner l’autorité backend : gestion d’équipe événementielle, mutations invitations/tables autorisées par membership, et validation HTTP contre le PostgreSQL de test.

## Contraintes

- `main`, Android, l’ancien back-office et la production restent inchangés.
- Aucun token ou secret ne doit être ajouté au dépôt.
- Toute autorisation sensible est décidée côté serveur à partir de l’utilisateur courant et de son membership actif.
- Les mutations restent strictement limitées à l’événement sélectionné via `X-Event-ID`.
- Les rôles globaux `AGENT`, `SUPERVISOR`, `ADMIN` restent compatibles avec les usages existants.

## Décisions

1. Le backend conserve les endpoints memberships existants et expose les informations minimales nécessaires (`userId`, rôle, état, expiration). Le client peut donc révoquer ou ajouter un membre sans inventer d’identité.
2. L’accès aux mutations invitations/tables est accordé à `ADMIN` global ou à un membership actif possédant `MANAGE_EVENT` (`PLATFORM_ADMIN`, `ORG_ADMIN`, `EVENT_OWNER`, `EVENT_MANAGER`). Les lectures restent contrôlées par membership actif.
3. L’autorisation est centralisée dans un helper Ktor afin que création, modification, suppression et archivage utilisent la même règle.
4. Le client organisateur ajoute les actions d’équipe et les formulaires de mutation uniquement pour les réponses API autorisées. Toute erreur API reste visible et réessayable.
5. Les tests d’intégration HTTP utilisent le PostgreSQL/Testcontainers déjà configuré. Aucune mutation de production n’est utilisée.

## Critères d’acceptation

- Un owner événementiel peut gérer les memberships de son événement, mais pas celui d’un autre.
- Un owner événementiel peut créer/modifier/supprimer invitations et tables de son événement.
- Un membre non manager reçoit `403` pour ces mutations.
- Un utilisateur global ADMIN conserve ses droits existants.
- Le client affiche `userId`/username quand l’API les fournit et permet l’ajout/révocation avec confirmation.
- Les tests backend HTTP et les tests client passent ; le client existant et Android restent inchangés.
- La branche finale est propre, documentée et prête pour PR ; aucun déploiement n’est inclus.
