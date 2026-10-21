# Instructions de contribution — HappiGuest

Ce dépôt est une plateforme propriétaire de gestion événementielle. Cette page complète les conventions actuelles, elle ne remplace ni la documentation technique ni les tests existants.

## Lecture obligatoire avant toute modification

1. README.md et LICENSE.
2. docs/eventos-v2/README.md puis 00-BASELINE-RISQUES.md, 01-PRODUCT-PRD.md, 02-ARCHITECTURE-ADR.md, 04-ROADMAP-ACCEPTATION.md, 05-QUALITE-SECURITE-OPERATIONS.md et 19-TRACEABILITY-GATES.md.
3. docs/eventos-v2/07-CODEX-HANDOFF.md et 08-BACKLOG-P1.md pour l'ordre de réalisation ; 20-CODEX-START-P1-01.md pour le premier lot.

## Contraintes d'architecture

- Préserver Kotlin/JDK21/Ktor/PostgreSQL/Flyway/JDBC et les verrous transactionnels du backend, Android Jetpack Compose/CameraX/ML Kit, les portails Next.js, l'OpenAPI et les clients API.
- Travailler par lots P1-01 à P6 en PR séparées. Ne pas commencer les fonctionnalités de paiement ou billetterie sans les prérequis de sécurité et d'intégrité du P1.
- Toutes les autorisations se vérifient côté backend, tenant par tenant et événement par événement ; jamais uniquement via header client ou composant UI.
- Les mutations critiques d'admission, émission, quota, commande et paiement doivent être transactionnelles, idempotentes et auditées.
- Ne pas modifier rétrospectivement les migrations Flyway appliquées. Ajouter des migrations compatibles après diagnostics legacy et tests sur clone.
- La confirmation de paiement provient d'une vérification serveur et de flux fournisseur authentifiés, jamais d'un retour de page navigateur.
- Ne jamais journaliser ni exposer QR secrets, access tokens, credentials de PSP, listes privées d'invités, données carte ou secrets.
- Ne pas introduire des dépendances obligatoires de type Firebase/CDN pour résoudre rapidement un problème d'interface.
- En coupure réseau, ne pas afficher admission acceptée sans autorité en mesure de valider et coordonner tous les points de scan.
- Séparer invitation facturée, bénéficiaire admis, billet, quota commercial et prestation d'accompagnement physique.
- Aucune promesse de support, ressources terrain, impression ou frais de transaction non contractualisés.

## Qualité et sécurité

- Vérifier tests backend, Android et Web applicables, ainsi que contrats API/SDK à chaque changement pertinent ; fournir commandes et résultats réels.
- Ajouter les tests de sécurité négatifs et les scénarios de concurrence avant d'affirmer qu'une correction fonctionne.
- Les maquettes doivent être flat, lisibles et respecter les tokens existants : brand/happiguest-web-tokens.css et brand/happiguest-mark.svg ; pas d'éléments superposés/rognés à 320 px, zoom 200 %.
- Aucun déploiement production, migration destructive, modification de secrets ni traitement de données réelles sans accord explicite de l'exploitant et preuves de backup/restauration.
- Les échecs GitHub Actions du 21/10/2026 ont été attribués aux quotas par le propriétaire ; ne pas relancer automatiquement des workflows avant sa résolution et ne pas affirmer CI verte.

## Propriété intellectuelle

Respecter LICENSE et docs/legal ; code original réservé au titulaire identifié dans le dépôt. L'exploitation commerciale de MonarQue Group SAS via LTEX nécessite un contrat de licence séparé, pas de transfert de droits implicite.

## Restitution par lot

1. Résumé exact ; 2. fichiers et contrats changés ; 3. tests exécutés/résultats et cas non testés ; 4. migration/rollback ; 5. risques et compatibilité ; 6. statut READY FOR REVIEW ou BLOCKED ; 7. prochaine dépendance. Ne pas écrire « terminé » sans critères d'acceptation prouvés.
