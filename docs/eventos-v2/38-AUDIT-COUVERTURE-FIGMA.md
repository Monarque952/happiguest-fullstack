# 38 — Rapport de couverture et contrôle Figma EventOS V2

**Établi le 8 novembre 2026.** Le rapport porte sur les **maquettes Figma** et les artefacts de passation ; il ne certifie ni déploiement, ni exécution d'APIs, ni conformité juridique ou bancaire.

**Fichier Figma :** https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt

## 1. Inventaire des écrans réellement présents

| Ensemble | Référence Figma | Écrans ou références |
|---|---|---:|
| Parcours métier de base (pages 01–14, 17–19) | [Page 01](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=2-2) ; [page 17](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=99-15) | 343 |
| Exploitation de la base et API actuelle | [Page 26](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-300) | 20 |
| Android terrain et cas limites invités | [Page 27](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-4438) | 20 |
| QR unique, RSVP et rendu local V2 | [Page 29](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=157-3157) | 16 |
| États UX réutilisables | [Pages 20](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-15) / [21](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=135-5720) | 212 |
| Dialogues CRUD desktop | [Page 23](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=138-15) | 80 |
| Dialogues CRUD mobile | [Page 24](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=141-15) | 80 |
| Variantes de largeur critique 320/360 | [Page 25](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=150-15) | 20 |
| **Total de frames applicatives** | | **791** |
| Masters de documents | [Page 06](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=2-7) | **30 composants / 77 cadres** |
| Cartographie de parcours | [Page 22](https://www.figma.com/design/T6c2zDOQW0mgk2AiegP3kt?node-id=137-13370) | **9 parcours / 97 liens de navigation** |

Les décomptes de frames représentent des vues et des variantes d'état. Ils ne correspondent pas au nombre de pages Next.js ni de destinations Android nécessaires. Les vues CRUD et états peuvent être composées avec des composants réutilisables et des variations de données.

## 2. Contrôles statiques effectués dans Figma

- Inventaire par page et par préfixe de frame, avec recherche de collision de codes. Les 16 flux spécialisés initialement en collision avec le préfixe `26` ont été renommés **29A–29P**, et leurs références sur la cartographie ont été corrigées.
- Contrôle des textes dépassant leur frame racine, et des coupes par des conteneurs à `clipsContent`. Corrections apportées aux lignes de statut de la page 29, à la hauteur du cas RSVP fermé et aux quatre titres/descriptions de parcours de la page 22.
- Vérification des champs de saisie Figma éditables et des libellés (dont 120 instances sur la page CRUD mobile et 60 sur la page 320/360). Les contrôles géométriques effectués après correction n'ont pas relevé de défaut sur ces pages.
- La page 22 a été vérifiée après ajustement : **9 parcours et 97 liens**, sans texte hors planche selon le contrôle structurel.
- Les pages 26, 27 et 29 ont été inspectées. Les nouvelles pages spécialisées montrent explicitement les états autorisés, en attente, refusés et hors-ligne.
- Captures visuelles vérifiées sur des exemples desktop, mobile, Android, catalogue documentaire et page d'accueil. Ce contrôle par échantillonnage n'équivaut pas à un examen pixel par pixel des 791 frames.

## 3. Limites non résolues par Figma

- **Comportement réel** : Figma ne garantit ni les interactions fonctionnelles ni la présence des routes, des contrôleurs et des DTOs requis.
- **Responsive réel à zoom 200 %** : les spécimens 320/360 sont créés, mais les tests du navigateur, du clavier virtuel, du lecteur d'écran, des noms longs et de l'agrandissement restent à exécuter sur un véritable build.
- **Android** : la caméra, les permissions Android, le réseau intermittent, le retour haptique, les performances et les décisions serveur ne peuvent être validés par un design statique.
- **Paiements** : aucune preuve PSP réelle, aucune réconciliation ou opération de remboursement n'a été effectuée ici.
- **QR physique** : les 77 cadres et emplacements sont des références de composition ; la décodabilité du QR réel après compression et impression ne peut être affirmée sans tests physiques.
- **Médias** : le moteur de génération locale PDF/PNG/JPEG/WebP doit être développé et soumis aux tests NS-01..10 ; aucun rendu personnel serveur ne doit être ajouté.
- **Conformité et lancement** : les gates P1, la confidentialité et les textes contractuels approuvés restent déterminants. Aucune certification de mise en production n'est délivrée.

## 4. Traitement attendu des écarts au développement

Pour chaque écran référencé dans 33, 34, 35 et 36 :

1. Identifier le composant Figma, son contenu métier et ses variantes ; **réutiliser le design validé**, sans redessin arbitraire.
2. Relier les interactions au contrat OpenAPI **réel**, vérifié dans le dépôt. Refuser de déclarer qu'une fonction est disponible sur la seule base d'un blueprint.
3. Exécuter tests normatifs UX-T01..10, UX-C01..10, UQR-01..16, NS-01..10, tests de paiements et de rôles ; conserver les preuves d'exécution.
4. En cas d'incompatibilité code↔Figma, rapporter l'écran précis et le contrat concerné ; demander une décision de conception ciblée, sans refaire tout le parcours.
5. Respecter l'ordre de livraison P1-01 puis phases approuvées : cet inventaire ne contourne aucun gate existant.

## 5. Références de passation

- [33 — Inventaire 343 écrans](33-FIGMA-ECRANS-CODEX.md)
- [34 — États et CRUD](34-FIGMA-ETATS-CRUD-ET-PROTO.md)
- [35 — Catalogue de documents](35-FIGMA-TEMPLATES-MANIFEST.md)
- [36 — Réconciliation API, Android, QR](36-FIGMA-RECONCILIATION-API-QR-MEDIA.md)
- [37 — Contrat d'implémentation Codex](37-CODEX-CONTRATS-UX-ET-RECETTE.md)

**Conclusion limitée au design :** les parcours et les états ont une source Figma explicite et le handoff est traçable ; la complétude fonctionnelle **ne peut pas être garantie** avant l'implémentation, les tests d'intégration et les validations métier.
