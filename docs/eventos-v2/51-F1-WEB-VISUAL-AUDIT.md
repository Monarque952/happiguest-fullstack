# F1 — Audit visuel et accessibilité du socle Web

Date de contrôle : 29 décembre 2026

## Contrôles réellement exécutés

- `http://localhost:3100/login` ouvert dans Edge avec lecture de l’arbre
  d’accessibilité et capture d’écran ;
- navigation directe vers `http://localhost:3100/checkins/control` ;
- vérification de la redirection vers `/login` en absence de session ;
- contrôle des titres, labels, champs, bouton de connexion et texte de sécurité
  dans l’arbre accessible.

## Résultat observé

Le login Opérations présente une composition en deux zones sans débordement
visible sur le viewport desktop utilisé : identité et contexte à gauche,
connexion à droite. Les deux champs sont nommés, le bouton est exposé comme
bouton accessible et l’information « droits vérifiés par le backend » est
visible. La route de contrôle est protégée et ne rend pas le poste sans session.

## Limite assumée

Le navigateur ne disposait pas d’une session HappiGuest authentifiée utilisable
pour ce contrôle. Le rendu authentifié du poste F2, la caméra réelle et les
réponses backend live restent donc à valider avec un compte opérationnel et un
événement contenant une zone et une porte actives. Aucun test n’est marqué
réussi sur ces points.

