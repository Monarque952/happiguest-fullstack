# HappiGuest — plan d'implémentation du site public

> Exécution prévue dans `monarque/public-marketing-site`, sans modification des
> clients V1 existants.

## Objectif de sortie

Livrer `clients/web-marketing`, une landing page Next.js autonome et premium,
testée, construite en conteneur, validée par CI et prête à être routée vers
`happinesskolwezi.com`.

## Contraintes de travail

- Ne pas réutiliser les données ou sessions des clients métier.
- Ne pas introduire de secret ni d'appel backend.
- Réutiliser les conventions Next.js/TypeScript déjà présentes sans copier des
  composants métier inutiles.
- Chaque tâche doit produire une preuve de validation avant le commit suivant.

## Tâche 1 — Scaffolding et contrat de page

Créer `clients/web-marketing` avec `package.json`, lockfile, `next.config.ts`,
TypeScript, PostCSS/Tailwind ou CSS local, layout App Router et scripts
`test`, `typecheck`, `lint`, `build`.

Ajouter les métadonnées globales, `public/favicon.svg`, `public/robots.txt`,
`public/sitemap.xml` et les types/constants des liens externes.

Test initial : un test de contrat vérifie les trois destinations CTA et le
texte principal attendu. Validation : `npm ci`, `npm test`, `npm run typecheck`.

## Tâche 2 — Système visuel et primitives

Créer les tokens CSS (ivoire, bleu, terracotta, encre, bordures), la grille
fluide, les styles de focus et les primitives réutilisables : `Container`,
`ButtonLink`, `Eyebrow`, `SectionHeading`, `FeatureCard`, `PortalCard` et
`SectionDivider`.

Ajouter un logo SVG simple et les formes décoratives CSS/SVG sans asset externe.
Respecter `prefers-reduced-motion` et vérifier le contraste des couples de
couleurs utilisés.

Validation : tests de rendu des primitives et revue visuelle des états normal,
hover, focus, disabled/non-interactif.

## Tâche 3 — Construction de la landing page

Implémenter `src/app/page.tsx` en sections dédiées : `Header`, `Hero`,
`ProofStrip`, `HowItWorks`, `ProductSurfaces`, `EventTimeline`,
`TrustSection`, `FinalCta` et `Footer`.

Le menu mobile doit fonctionner au clavier et fermer après sélection. Les CTA
doivent être de vrais liens avec des libellés explicites et des indicateurs de
lien externe quand nécessaire.

Ajouter les aperçus d'interface en HTML/CSS/SVG afin de montrer l'écosystème
sans capturer ni exposer de données de production.

Validation : tests de présence des sections, des liens et du menu ; typecheck,
lint et build.

## Tâche 4 — SEO, accessibilité et responsive QA

Ajouter metadata, Open Graph, canonical, langue `fr`, robots et sitemap.
Vérifier les largeurs 320, 375, 768, 1024, 1440 et 1920 px : aucune sortie
latérale, aucun texte tronqué, CTA accessibles et hiérarchie lisible.

Ajouter un test de non-régression des hrefs et des titres, puis capturer une
revue visuelle locale sur mobile/tablette/desktop avant intégration.

## Tâche 5 — Packaging et CI

Créer `clients/web-marketing/Dockerfile` standalone, un smoke test HTTP et
`.github/workflows/marketing-web-ci.yml` sur Node 20 avec `npm ci`, tests,
typecheck, lint, build et `docker build`.

Ajouter les éléments de déploiement séparés : service `marketing-web` dans les
fichiers Compose de production uniquement si la configuration actuelle le
permet sans modifier les services V1, exemple d'environnement et fragment
Nginx pour `happinesskolwezi.com` avec redirection HTTP→HTTPS.

La configuration sera isolée : aucune route `/api`, aucun cookie applicatif et
aucune dépendance au proxy des clients métier.

## Tâche 6 — Revue finale et intégration

Exécuter la suite complète du client et vérifier le conteneur. Refaire la revue
visuelle et le contrôle des liens. Vérifier `git diff --check` et l'absence de
secrets ou de données de production.

Créer une PR dédiée, attendre la CI verte, fusionner dans `main`, créer un tag
du site public et fournir la commande de promotion séparée. Le déploiement DNS
et certificat sera exécuté seulement lorsque le serveur sera explicitement
préparé pour `happinesskolwezi.com`.

## Critères de sortie

- Landing page complète en français et responsive.
- CTA vers les trois espaces existants fonctionnels.
- 0 secret, 0 appel métier, 0 modification des clients V1.
- Tests, typecheck, lint, build et Docker CI verts.
- Accessibilité clavier et focus vérifiés.
- PR fusionnée et release du site documentée.
