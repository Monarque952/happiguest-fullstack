# Spécification — Identifiants insensibles à la casse et sessions persistantes

## Objectif

Garantir une expérience d’authentification cohérente pour le backend, le portail Web, le portail Organizer et l’application Android :

- un identifiant utilisateur est reconnu indépendamment de la casse et des espaces périphériques ;
- un utilisateur reste connecté tant que sa session de renouvellement est valide ;
- les utilisateurs existants continuent de fonctionner sans réinitialisation ni réécriture de leurs données ;
- une déconnexion explicite, une désactivation de compte ou une révocation invalide toujours la session.

Le site publique/marketing est hors périmètre.

## Règles fonctionnelles

1. Le mot de passe reste sensible à la casse et n’est jamais normalisé.
2. La clé d’identification utilisateur est `trim(username)` puis comparée en casse indépendante avec `Locale.ROOT` côté Kotlin et `lower(btrim(username))` côté PostgreSQL.
3. La casse actuellement stockée est conservée pour l’affichage, les audits, les réponses API et les claims JWT.
4. Les nouvelles créations stockent un identifiant débarrassé de ses espaces périphériques ; deux identifiants qui ne diffèrent que par la casse ou les espaces sont refusés.
5. La clé du limiteur de tentatives est normalisée de la même manière afin qu’une variation de casse ne contourne pas la protection.
6. Les cookies de renouvellement Web ont une durée de 30 jours, alignée sur `REFRESH_TOKEN_TTL_DAYS`; l’access token reste court et est renouvelé automatiquement après un `401`.
7. Android conserve les tokens dans son stockage chiffré, restaure la session au démarrage, renouvelle silencieusement après expiration de l’access token et ne supprime la session qu’en cas d’échec définitif d’authentification.

## Migration des utilisateurs existants

Une migration Flyway ajoute une unicité sur `lower(btrim(username))` après un contrôle de collision. Elle ne réécrit pas les lignes existantes. Le contrôle de production effectué avant implémentation a donné : une ligne utilisateur, une valeur normalisée distincte, zéro collision et zéro identifiant entouré d’espaces.

## Hors périmètre

- normalisation des mots de passe ;
- politique Unicode/confusables plus stricte que la politique actuelle ;
- modification de l’identité visuelle ou du site publique ;
- modification de la durée de vie métier des refresh tokens backend ;
- distribution automatique d’un nouvel APK.

## Critères d’acceptation

- le même compte peut se connecter avec plusieurs variantes de casse et d’espaces autour de l’identifiant ;
- deux comptes normalisés identiques ne peuvent pas être créés ;
- les tentatives ratées sont comptées dans un même compartiment normalisé ;
- un navigateur réutilise une session valide après rechargement/redémarrage et renouvelle l’access token sans formulaire ;
- Organizer ne force pas une reconnexion avant l’expiration réelle du refresh token ;
- Android restaure une session valide après redémarrage et survit à une rotation de refresh token ;
- logout, compte désactivé et révocation continuent à exiger une nouvelle connexion ;
- tests backend, Web, Organizer et Android passent avant déploiement.
