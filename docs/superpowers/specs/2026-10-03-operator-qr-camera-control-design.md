# Scanner QR caméra du portail opérateur — conception

Date : 2026-10-03
Statut : conception proposée, prête pour revue

## Objectif

Transformer le parcours « Contrôle & Scanner QR » du portail opérateur en un
poste de contrôle utilisable sur le terrain depuis un navigateur moderne,
avec lecture caméra et saisie manuelle de secours, sans modifier le contrat
API ni contourner les contrôles métier du backend.

## Contexte vérifié

- Le backend résout déjà un QR opaque et sensible à la casse via
  `POST /api/v1/invitations/resolve`.
- Le portail transmet actuellement la valeur par un champ texte.
- Le composant actuel affiche un QR de référence de test dans l’interface.
- Les mutations d’admission et de refus utilisent déjà l’idempotence côté
  client et côté backend.
- Les rôles et les décisions d’accès restent déterminés par le backend.

## Résultat attendu

Un opérateur doit pouvoir :

1. ouvrir le poste de contrôle depuis un téléphone, une tablette ou un
   ordinateur ;
2. autoriser la caméra et démarrer la lecture ;
3. scanner une invitation sans saisir sa valeur ;
4. voir immédiatement le résultat de la résolution ;
5. poursuivre vers l’admission ou le refus selon les règles existantes ;
6. reprendre la saisie manuelle lorsque la caméra est indisponible ou refusée ;
7. recommencer rapidement avec une nouvelle invitation.

## Conception fonctionnelle

### Mode caméra

- Le mode caméra est présenté comme l’action principale sur le poste de
  contrôle.
- Le flux vidéo reste dans le navigateur et n’est jamais envoyé au backend.
- La lecture est limitée aux codes QR.
- Après une détection, le flux est suspendu avant l’appel de résolution afin
  d’éviter les doubles lectures.
- Une seule résolution est autorisée à la fois.
- Après réinitialisation du résultat, l’opérateur peut relancer un scan.
- Le changement de caméra est proposé lorsque plusieurs périphériques sont
  exposés par le navigateur.
- La lampe torche est optionnelle et uniquement affichée lorsque le navigateur
  indique qu’elle est disponible.

### Mode manuel

- La saisie manuelle reste toujours disponible comme solution de secours.
- La valeur est trimée uniquement en bordure ; sa casse et son contenu interne
  ne sont jamais modifiés.
- Le QR n’est jamais placé dans l’URL ni dans un message de journalisation.
- Le bouton de QR de référence est supprimé de l’interface de production.

### Permissions et indisponibilité

Les états suivants doivent être explicites et actionnables :

- permission caméra à demander ;
- permission refusée ;
- caméra absente ou indisponible ;
- navigateur non compatible ;
- caméra active ;
- QR détecté et en cours de résolution ;
- erreur de résolution ;
- réseau indisponible.

Dans tous les cas empêchant la caméra, l’opérateur doit pouvoir basculer vers
la saisie manuelle sans quitter la page.

### Résultats métier

Le nouveau scanner réutilise strictement les callbacks et services existants
pour les cas suivants :

- invitation inconnue ;
- invitation bloquée ;
- invitation annulée ;
- invitation déjà consommée ;
- capacité restante insuffisante ;
- invitation résolue avec succès ;
- refus officiel et admission.

Aucune règle de décision ne sera réimplémentée dans le navigateur.

## Choix technique

La solution recommandée est une bibliothèque de lecture QR côté navigateur,
avec une API React isolée dans un composant dédié. L’implémentation ne doit
pas dépendre uniquement de `BarcodeDetector`, dont la disponibilité varie
selon les navigateurs et les appareils.

Le composant caméra devra exposer une interface comportementale claire :

- démarrer et arrêter le flux ;
- sélectionner une caméra ;
- signaler la disponibilité de la torche lorsqu’elle est supportée ;
- émettre une valeur QR une seule fois par session de lecture ;
- remonter les erreurs de permission, compatibilité et périphérique.

Le composant de résolution restera responsable de l’appel API et des erreurs
métier. Cette séparation permet de tester la caméra indépendamment du contrat
HappiGuest.

## Sécurité et confidentialité

- Aucun flux caméra ne quitte le navigateur.
- Aucune valeur QR brute ne sera écrite dans l’URL, le stockage persistant ou
  les logs applicatifs.
- Le QR reste opaque, exact et sensible à la casse.
- Les permissions d’admission et de refus restent celles du backend.
- Les actions critiques conservent leurs clés d’idempotence.
- La fonctionnalité caméra ne doit pas affaiblir les contrôles de session ou
  de contexte événementiel.

## Hors périmètre de cette étape

- mode admission offline ou file d’attente locale ;
- modification des endpoints backend ;
- remplacement de l’application Android ;
- ajout de WebSockets ;
- refonte complète de toutes les pages authentifiées ;
- génération de nouveaux QR codes.

Ces sujets pourront être traités dans les objectifs suivants après
stabilisation du parcours de contrôle.

## Critères d’acceptation

- Un QR valide peut être lu avec la caméra sur un navigateur Android moderne.
- Un QR valide peut toujours être saisi manuellement.
- Un refus de permission ne bloque pas le parcours manuel.
- Une détection unique ne déclenche pas plusieurs résolutions API.
- Un mauvais QR affiche le parcours d’invitation inconnue existant.
- Les états bloqué, annulé, déjà utilisé et capacité dépassée restent affichés
  par le parcours métier existant.
- La caméra peut être arrêtée avant de quitter la page.
- Aucun bouton ou QR de démonstration n’est visible en production.
- Le rendu reste utilisable sur mobile, tablette et desktop.
- Les tests unitaires, typecheck, lint et build du portail passent.
- Les scénarios critiques sont vérifiés avec les rôles autorisés.

## Stratégie de vérification

Les tests couvriront au minimum :

- détection d’un QR et émission unique de la valeur ;
- arrêt du flux après détection ;
- permission refusée ;
- caméra absente ou navigateur incompatible ;
- bascule vers la saisie manuelle ;
- double lecture pendant une résolution en cours ;
- conservation exacte de la casse du QR ;
- absence de QR de test dans le rendu de production.

Une validation manuelle sera ensuite faite sur les tailles mobile, tablette et
desktop. La production ne sera touchée qu’après validation locale complète et
contrôle du diff Git.
