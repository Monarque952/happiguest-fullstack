# P5 — ticket access et opérations backend

Cette tranche complète le socle technique P5 sans ouvrir la billetterie réelle.

## Livré

- `V24` : credentials UQR séparés des invitations, politique de transfert,
  titulaires et historique de check-in ticket.
- Le resolver P4 reconnaît un UQR ticket, vérifie l'événement, la commande et
  l'état du billet, puis réutilise la même validation de porte/session.
- Le check-in ticket est transactionnel, à usage unique et idempotent par agent
  et identifiant client. Un billet remboursé/révoqué ne peut pas être admis.
- `V25` : tâches événementielles, prestataires, ressources capacitaires,
  réservations avec créneaux et synthèse opérationnelle.

## API

- `POST/GET/PATCH /api/v1/events/{eventId}/operations/tasks`
- `POST/GET /api/v1/events/{eventId}/operations/providers`
- `POST/GET /api/v1/events/{eventId}/operations/resources`
- `POST/GET /api/v1/events/{eventId}/operations/reservations`
- `GET /api/v1/events/{eventId}/operations/summary`
- `POST /api/v1/events/{eventId}/tickets/{ticketId}/transfer`
- `POST /api/v1/events/{eventId}/access/check-in` accepte maintenant un UQR ticket
  en plus de l'invitation, sans modifier le contrat d'admission V1.

## Limites et gate

Le checkout participant, la présentation du credential au titulaire, l'appel
FairScale/PawaPay, la réconciliation réelle, les remboursements PSP, la fraude,
les tests multi-portes et la preuve terrain restent à réaliser. G4 et G5 ne sont
pas validés ; aucune activation production ou vente de billet tiers n'est
autorisée par cette tranche.

Les réponses ne contiennent un credential brut qu'au moment de l'émission locale
autorisée d'un billet gratuit. Le hash est le seul élément conservé en base ;
aucun PDF, PNG, QR final ou archive n'est généré côté serveur.
