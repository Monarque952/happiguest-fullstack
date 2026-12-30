# HappiGuest EventOS V2 — dossier de conception UI/UX Web

**Statut :** cadrage prêt pour modélisation Figma (`READY_FOR_DESIGN_REVIEW`)

**Périmètre :** `clients/web`, `clients/web-organizer` et `clients/web-guest`.

**Hors périmètre :** le site public `clients/web-marketing` reste inchangé et sert uniquement de référence éditoriale et esthétique ; le backend, Android et FairScale ne sont pas modifiés par ce dossier.

## But du dossier

Donner à un seul designer/agent Figma une vision suffisamment précise pour concevoir l'ensemble des futures interfaces Web EventOS V2, sans transformer la maquette en faux produit ni enfermer la créativité dans une copie pixel par pixel du site public.

Le dossier sépare :

- les capacités observées dans le dépôt ;
- les capacités prévues par la roadmap EventOS V2 ;
- les dépendances backend qui doivent être stabilisées avant l'implémentation ;
- les décisions UX obligatoires ;
- les choix visuels laissés à l'exploration créative.

## Documents

1. [01 — Brief produit et direction UX](01-BRIEF-PRODUIT-UX.md)
2. [02 — Inventaire des écrans et parcours](02-INVENTAIRE-ECRANS-PARCOURS.md)
3. [03 — Système visuel et composants Figma](03-SYSTEME-VISUEL-COMPOSANTS-FIGMA.md)
4. [04 — États, accessibilité et critères de réception](04-ETATS-ACCESSIBILITE-RECEPTION.md)
5. [05 — Matrice de traçabilité Figma → produit](05-MATRICE-TRAÇABILITE-FIGMA.md)

## Sources de vérité

- `docs/eventos-v2/45-PLAN-FRONTEND-WEB-EVENTOS-V2.md` : phasage frontend.
- `docs/eventos-v2/46-F0-FRONTEND-BASELINE-TRACEABILITY.md` : routes et couverture actuelle.
- `docs/eventos-v2/47-F0-WEB-CAPABILITIES.md` : capacités et rôles provisoires.
- `docs/eventos-v2/48-F0-WEB-ENDPOINT-COVERAGE.md` : couverture API.
- `docs/eventos-v2/49-F0-WEB-UI-STATES.md` : états obligatoires.
- `docs/eventos-v2/14-DESIGN-SYSTEM-UX-QUALITY.md` et `23-DESIGN-SYSTEM-NORMATIF.md` : identité et qualité.
- `docs/eventos-v2/25-TAXONOMIE-EVENEMENTS-DROITS.md` à `32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md` : modèle métier V2, documents, UQR et rendu local.

## Règle de lecture importante

Une maquette Figma représente une intention d'interface, pas une preuve de capacité backend. Une capacité marquée `à construire`, `partielle` ou `bloquée externe` ne doit pas être présentée comme disponible dans un prototype sans étiquette `concept`.
