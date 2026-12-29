# P2 — État de réalisation

## Décisions

- P2-01 : inscription par preuve de contact à usage unique, expiration de 30 minutes, limitation distribuée par adresse et création transactionnelle de l'organisation et de son propriétaire. Récupération réservée aux contacts vérifiés. SMTP nécessite une configuration explicite.
- P2-02 : brouillon gratuit, type et fuseau IANA enregistrés. Publication explicite existante.
- P2-03 : catalogue versionné publié par administrateur, lecture des offres publiées normalisée par pays/devise, montants entiers et devis à durée limitée avec snapshot du prix. Aucun tarif réel n'est publié par migration. Les devis automatiques des offres assistées et physiques sont bloqués en attente d'une réservation vérifiée.
- P2-04 : commandes idempotentes et intégration FairScale livrée. HappiGuest délègue l'initialisation du paiement à FairScale, vérifie les événements webhook signés et conserve un registre idempotent local. HappiGuest n'appelle jamais PawaPay directement. Le chemin sandbox historique reste isolé de la production.
- P2-05 : crédits et consommations transactionnels, remboursement sandbox refusé après consommation. Consommation intégrée à la création d'invitation pour les organisations propriétaires en libre-service.
- P2-06 : vues organisateur inscription, brouillon, devis et commandes. Justificatifs fiscaux et conformité contractuelle restent à valider.
- P2-07 : activation du paiement par organisation, désactivée par défaut, complétée par des feature flags organisationnels avec rollout déterministe, audit et mutation réservée à l'administrateur. Événements de parcours sans données d'invités ni QR.
- P2-08 : sessions et lieux réutilisables par organisation, avec contrôle d'appartenance composite. Délégation d'agence limitée à EVENT_MANAGER, acceptée par le délégué, expirante et révocable. Un délégué ne peut pas créer une nouvelle délégation.

## Configuration et limites

SMTP utilise ONBOARDING_SMTP_HOST, ONBOARDING_SMTP_PORT, ONBOARDING_SMTP_FROM, ONBOARDING_SMTP_USER, ONBOARDING_SMTP_PASSWORD et ONBOARDING_WEB_ORIGIN (origine HTTPS du portail). Les liens sont à usage unique. L'envoi réel nécessite une configuration et une vérification de livraison.

### Preuve opérationnelle SMTP — 2026-12-29

- Configuration installée sur le VPS sans exposer le secret ; le fichier d'environnement réel est détenu par `root` et protégé en mode `0600`.
- L'API a été recréée après injection des variables SMTP et est revenue à l'état `healthy`.
- `https://guest-api.happinesskolwezi.com/health` et `/ready` répondent `200`.
- Un message de vérification a été reçu dans la boîte Hostinger `contact@happinesskolwezi.com`.
- La configuration Compose production a été corrigée pour transmettre explicitement les variables SMTP au conteneur API.

Cette preuve clôt la vérification opérationnelle de la livraison SMTP de P2-01. Elle ne constitue pas une validation du gate commercial G2.

Le sandbox historique est disponible uniquement avec APP_ENV=test et COMMERCE_SANDBOX_ENABLED=true. Un opérateur de plateforme doit publier un catalogue et activer le flag de l'organisation. Il ne constitue pas le chemin de règlement FairScale livré.

L'intégration FairScale est fournie par les merges #86, #87 et #89 : abonnements, checkout de commandes ponctuelles, webhook signé/idempotent et configuration Compose. Les secrets et l'activation effective restent des paramètres d'exploitation ; aucune valeur sensible n'est versionnée.

Le webhook sandbox est exposé uniquement si COMMERCE_SANDBOX_WEBHOOK_SECRET contient au moins 32 caractères. La signature hexadécimale HMAC-SHA256 porte sur le timestamp Unix, un point et le corps UTF-8. Les requêtes hors de la fenêtre de cinq minutes sont refusées.

## Gate G2

NO-GO commercial. Un PSP contractuel, la validation des webhooks et de la réconciliation réelle, les conditions fiscales et contractuelles, les règles d'éligibilité des prestations et les preuves opérationnelles G1 restent nécessaires. Les tests automatisés ne remplacent pas ces validations. Ne pas activer de vente réelle sur la base du sandbox.

Le contrôle interne compare commandes, tentatives, événements et droits. Il ne remplace pas le rapprochement avec les relevés du PSP. Les offres assistées et imprimées restent bloquées jusqu'à la mise en place des réservations, des règles de disponibilité et des conditions validées.

## État après les lots P2-03 et P2-07

Le lot P2-03 expose désormais le catalogue publié aux clients via le contrat OpenAPI `GET /api/v1/commerce/catalog`, avec sélection de la version publiée la plus récente par SKU et distinction explicite `reservationRequired`. Le lot P2-07 est livré avec persistance, rollout déterministe par organisation/sujet, audit et tests négatifs d'autorisation.

Ces livraisons ferment le code de ces deux lots ; elles ne lèvent pas les gates externes P1-05/G1 ni G2. Aucun déploiement de vente réelle n'est autorisé par cette mise à jour.
