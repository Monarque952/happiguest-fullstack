# Journal des versions

## 1.1.3 — 2026-10-28

- Verrouillage de l’application en orientation portrait, y compris en mode auto-rotation.
- Conservation de l’orientation portrait sur Android 16 pour les grands écrans via le mode de compatibilité documenté.

## Prochaine release — Guest Web RSVP

- Ajout du portail public invité/PWA sur `invite.happinesskolwezi.com`.
- Ajout des liens invités opaques, rotation/révocation, RSVP idempotent et résumé Organizer.
- Ajout du parcours français responsive : présence, personnes confirmées, préférences, récapitulatif et modification.
- Ajout du service Guest Web séparé, du proxy API serveur, du manifest PWA et du service worker sans cache des mutations.
- Ajout de la configuration Compose/Nginx et des smoke-tests dédiés.

## 1.1.0 — 2026-10-02

- Ajout d’une sélection d’événement unique dans les paramètres Android.
- Affichage de l’événement actif sur les écrans opérationnels.
- Blocage guidé des écrans opérationnels lorsqu’aucun événement n’est sélectionné.
- Nettoyage des caches avant changement de contexte pour éviter le mélange de données.
- Tableau de bord débarrassé des informations d’événement codées en dur.
- Rafraîchissement immédiat puis périodique des données après changement d’événement.

La release conserve le contrat API existant et ne modifie pas les sauvegardes.
