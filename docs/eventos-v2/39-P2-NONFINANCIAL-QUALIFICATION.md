# P2 — qualification non financière

**Date :** 28 décembre 2026
**État :** `READY_FOR_REVIEW` pour le périmètre non financier ; l'intégration FairScale est livrée dans `main`, mais P2 global reste ouvert pour les preuves d'exploitation, contractuelles et commerciales.

## Périmètre vérifié

Cette qualification couvre le portail organisateur et les fondations backend indépendantes de FairScale :

- planning événementiel ;
- lieux réutilisables ;
- création et modification de sessions ;
- annulation et restauration de sessions ;
- suppression protégée des lieux ;
- contrôle d’accès organisation/événement déjà livré par P1 ;
- compatibilité API/OpenAPI et régression du backend.

La PR #88 a été rebasée sur le `main` courant puis fusionnée avec le commit `16a14075511cb52b02b2278ba7f9621019869c50`.

## Preuves exécutées

Sur le `main` fusionné :

```text
backend/./gradlew ktlintCheck test build
BUILD SUCCESSFUL

clients/web-organizer/npm run lint
PASS

clients/web-organizer/npm run typecheck
PASS

clients/web-organizer/npm run test -- --run
14 fichiers de test, 37 tests réussis

clients/web-organizer/npm run build
PASS
```

La CI de la PR #88 a également validé `Merge gate`, le backend, Android, les clients TypeScript/Kotlin et le portail organisateur avant fusion.

## Décisions de périmètre

- FairScale reste l'autorité des paiements ; aucune nouvelle logique PawaPay directe ne doit être ajoutée à `main`.
- La PR #84 PawaPay directe a été fermée comme supersédée ; son historique reste consultable pour audit.
- Les PR FairScale #86, #87 et #89 sont fusionnées dans `main` ; elles livrent l'intégration FairScale, le checkout ponctuel et la configuration Compose. Cette qualification ne modifie pas leur code.
- Aucun déploiement de ce lot n'est déclaré ici.

## Limites restantes

Cette preuve ne clôt pas P2 ni G2. Restent notamment :

- validation complète de l'onboarding SMTP et de la livraison des messages ;
- qualification opérationnelle indépendante de P1-05 ;
- sauvegarde hors VPS et restauration depuis une source indépendante ;
- validation contractuelle, fiscale et juridique ;
- preuve d'un cycle FairScale réel de réconciliation et de remboursement, selon les capacités et contrats du fournisseur ;
- tests E2E terrain et validation visuelle multi-écrans.

Le statut commercial reste `NO-GO` jusqu'à production de ces preuves.
