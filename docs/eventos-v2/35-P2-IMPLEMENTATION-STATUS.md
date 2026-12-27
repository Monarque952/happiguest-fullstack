# P2 — État de réalisation

## Décisions

- P2-01 : inscription par preuve de contact à usage unique, expiration de 30 minutes, limitation distribuée par adresse et création transactionnelle de l'organisation et de son propriétaire. Récupération réservée aux contacts vérifiés. SMTP nécessite une configuration explicite.
- P2-02 : brouillon gratuit, type et fuseau IANA enregistrés. Publication explicite existante.
- P2-03 : catalogue versionné publié par administrateur, montants entiers et devis à durée limitée. Aucun tarif réel n'est publié par migration. Les offres assistées et physiques nécessitent validation d'éligibilité avant commercialisation.
- P2-04 : commandes idempotentes et registre de règlement sandbox isolé de la production. Le webhook sandbox exige une signature HMAC horodatée. Aucun PSP réel ni webhook de production opérationnel à ce stade.
- P2-05 : crédits et consommations transactionnels, remboursement sandbox refusé après consommation. Consommation intégrée à la création d'invitation pour les organisations propriétaires en libre-service.
- P2-06 : vues organisateur inscription, brouillon, devis et commandes. Justificatifs fiscaux et conformité contractuelle restent à valider.
- P2-07 : activation du paiement par organisation, désactivée par défaut. Événements de parcours sans données d'invités ni QR.

## Configuration et limites

SMTP utilise ONBOARDING_SMTP_HOST, ONBOARDING_SMTP_PORT, ONBOARDING_SMTP_FROM, ONBOARDING_SMTP_USER, ONBOARDING_SMTP_PASSWORD et ONBOARDING_WEB_ORIGIN (origine HTTPS du portail). Les liens sont à usage unique. L'envoi réel nécessite une configuration et une vérification de livraison.

Le sandbox est disponible uniquement avec APP_ENV=test et COMMERCE_SANDBOX_ENABLED=true. Un opérateur de plateforme doit publier un catalogue et activer le flag de l'organisation. Aucun règlement réel n'est possible par ce mécanisme.

Le webhook sandbox est exposé uniquement si COMMERCE_SANDBOX_WEBHOOK_SECRET contient au moins 32 caractères. La signature hexadécimale HMAC-SHA256 porte sur le timestamp Unix, un point et le corps UTF-8. Les requêtes hors de la fenêtre de cinq minutes sont refusées.

## Gate G2

NO-GO commercial. Un PSP contractuel, la validation des webhooks et de la réconciliation réelle, les conditions fiscales et contractuelles, les règles d'éligibilité des prestations et les preuves opérationnelles G1 restent nécessaires. Les tests automatisés ne remplacent pas ces validations. Ne pas activer de vente réelle sur la base du sandbox.
