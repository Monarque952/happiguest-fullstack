# G2 — preuves et décisions restantes

## Périmètre

Le paiement des prestations HappiGuest et la collecte de billets pour des tiers sont deux décisions distinctes. La billetterie pour tiers reste désactivée. Aucun fonds réel ne doit transiter par le sandbox.

## Prestataires à qualifier

- [M-Pesa RDC — inscription professionnelle](https://business.m-pesa.com/vodacom-drc/onboarding-your-business-in-drc/) décrit le dossier KYC, le contrat, les essais de paiement, remboursement et rapprochement avant activation.
- [Orange Money Web Payment](https://developer.orange.com/apis/om-webpay) mentionne la RDC et exige une inscription marchand locale. La disponibilité effective et les conditions doivent être confirmées auprès de l'opérateur.

Ces sources ne prouvent pas que HappiGuest dispose d'un compte marchand. Aucun prestataire n'a été engagé.

## Preuves à obtenir

| Domaine | Preuve attendue | État |
|---|---|---|
| Exploitant | Identité légale, pouvoir de signature, licence de marque | À fournir |
| Prestataire | Contrat marchand, frais, devises, règles de remboursement, accès sandbox | À obtenir |
| Intégration | Signature selon le PSP, vérification serveur, tests de rejeu et rapprochement aux relevés | À réaliser après choix du PSP |
| Fiscalité | Mentions de facture, taxes et règles RDC revues par un professionnel | À valider |
| Données | Information, durées, sous-traitants et conditions contractuelles approuvés | À valider |
| Prestations | Disponibilité, réservation, délais et coûts terrain ou impression | Vente automatique bloquée |
| Exploitation | Sauvegarde/restauration et procédure d'incident vérifiées | Preuves G1 requises |

## Décision

G2 reste NO-GO pour la vente réelle jusqu'à collecte et validation des preuves. Après sélection du PSP, intégrer son protocole dans un environnement de test, vérifier les transactions et remboursements de bout en bout, puis obtenir l'autorisation explicite de mise en service. Ne jamais déposer de secrets dans Git.
