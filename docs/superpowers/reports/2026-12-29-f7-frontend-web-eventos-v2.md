# F7 — Frontend Web EventOS V2

## Objectif

Rendre les surfaces Web cohérentes avec les contrats P5 déjà livrés, sans simuler un paiement, sans exposer de bearer UQR et sans modifier le backend financier FairScale/PawaPay.

## Livré sur `feat/f7-ticketing-guest-web`

- Portail organisateur : navigation vers Billetterie, Opérations et Réservations.
- Billetterie : création de catégories, capacité, prix/devise, commandes, annulation autorisée et émission gratuite. Une commande payante reste explicitement `PENDING` tant que FairScale n’a pas confirmé le règlement côté serveur.
- Billetterie : les références publiques et statuts sont affichés ; le champ sensible `credentialUrl` retourné par l’API n’est ni rendu ni persisté par le Web.
- Opérations : synthèse, tâches, prestataires et ressources raccordés aux routes `/operations` existantes.
- Réservations : création idempotente et liste, avec capacité/chevauchement contrôlés par le backend.
- Contrôle d’accès Web : l’admission n’est plus conditionnée uniquement à `invitationId`; les billets résolus avec `ticketId` peuvent suivre le même check-in serveur.
- Guest Web : un lien `/i/{token}` peut résoudre un billet émis et afficher une projection sûre (événement, catégorie, référence, statut, titulaire facultatif), sans renvoyer le token ni fabriquer un QR côté serveur.
- Protection : résolution ticket limitée par la même fenêtre de rate-limit que les liens publics RSVP.
- OpenAPI et test négatif de résolution ticket ajoutés.

## Limites honnêtes

- Le backend actuel ne fournit pas de contrat public distinct pour `PASS`/`ACCREDITATION`/`ANNOUNCEMENT`; aucune interface fictive n’a été créée.
- L’interface organisateur ne lance pas de checkout participant : FairScale reste l’unique voie de confirmation et aucune route navigateur ne marque `PAID`.
- La politique de transfert existe dans le backend mais n’est pas encore une action dédiée dans cette tranche Web; elle doit être ajoutée avec une UX titulaire et une preuve d’autorisation.
- Le remboursement/chargeback dépend du worker/webhook FairScale et n’est pas déclenché par le portail.
- Les tests exécutés sont locaux. Aucun parcours authentifié de production, appareil réel, test de charge, test multi-portes ni preuve de restauration n’a été exécuté dans cette tranche.

## Validation exécutée

- `backend\\gradlew.bat ktlintCheck test --no-daemon` — BUILD SUCCESSFUL.
- `clients/web-organizer`: `npm run typecheck`, `npm run lint`, `npm run build` — succès.
- `clients/web-guest`: `npm run typecheck`, `npm run lint`, `npm run build` — succès.
- `git diff --check` — succès.

## État de sortie

`READY_FOR_REVIEW`, pas `VALIDATED`: l’intégration locale est compilée et testée, mais F7 ne peut pas être déclaré terminé à 100 % tant que les limites externes et la recette Web/authentifiée ne sont pas levées.
