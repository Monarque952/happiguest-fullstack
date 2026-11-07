# 25 — Taxonomie des événements, documents et droits d'accès

**Statut : norme fonctionnelle V2 proposée, datée du 7 novembre 2026.** Conception uniquement, aucune fonctionnalité supplémentaire réputée livrée. Ce texte complète 01/02/09 ; les contrôles de sécurité et le code existant restent prioritaires pour la V1.

## Décision majeure : ne jamais assimiler événement, invitation et billet

Trois axes indépendants gouvernent chaque parcours :

1. **Nature de l'événement (eventKind)** : PRIVATE_CEREMONY, SOCIAL_GATHERING, CORPORATE, CONFERENCE, EDUCATION, RELIGIOUS_CEREMONY, CULTURAL_SHOW, CONCERT_FESTIVAL, EXHIBITION_FAIR, FUNDRAISING, OTHER. Cette classification assiste l'UX sans figer la mécanique métier ; un type personnalisé ne crée pas de permissions implicites.
2. **Mode d'admission (admissionMode)** : INVITATION_ONLY, TICKETED, HYBRID, ACCREDITED, OPEN_WITH_REGISTRATION. Il détermine l'origine des droits et les contraintes, pas le graphisme.
3. **Nature de la pièce (documentKind)** : INVITATION, TICKET, ACCREDITATION, ACCESS_PASS, ANNOUNCEMENT. Une annonce et un RSVP ne sont pas une preuve d'accès. Un document visuel n'est jamais lui-même l'autorité d'admission : le backend décide via AccessEntitlement et Credential.

Un événement privé peut comporter des billets payants pour une session séparée ; un concert peut comporter des invités VIP sans paiement. Ne pas déduire le mode commercial à partir du libellé « mariage », « conférence » ou « concert ».

| Pièce | Origine commerciale | Destinataire / audience | Réponse | Accès et révocation |
|---|---|---|---|---|
| Invitation | Droit d'émission ou prestation organisateur ; pas nécessairement paiement du destinataire | Personne, couple, famille/groupe borné | RSVP possible, individuel ou groupé | Quota de personnes et sessions autorisées ; révocable |
| Ticket | Vente vérifiée ou allocation gratuite approuvée | Titulaire ou porteur selon politique | Gestion commande, transfert éventuel ; RSVP facultatif | Usage/session/zone/catégorie ; remboursement ou contestation ajuste les droits |
| Accréditation | Attribution administrative vérifiée | Staff, presse, prestataire, VIP | Acceptation facultative ; validation de statut et durée | Droits par rôle, zone, plage horaire ; révocation immédiate |
| Pass | Allocation de visites/entrées récurrentes | Titulaire autorisé | Selon événement | Nombre d'usages, règle de réentrée et expirations explicites |
| Annonce / faire-part sans accès | Communication seulement | Destinataire identifié ou public | RSVP facultatif sans admission automatique | Aucun Credential actif / aucun droit d'accès |

Les termes peuvent être personnalisés en interface, jamais les invariants d'autorisation. Ne jamais convertir silencieusement un RSVP accepté en billet payé.

## Profils métier par catégorie (configuration, pas flux codés en dur)

| Contexte | Composition suggérée | Particularités obligatoires à prévoir |
|---|---|---|
| Mariage, dot, cérémonies familiales | Événement parent + 1..n cérémonies, lieux et horaires | Invitations couple/famille ; accès différenciés par cérémonie ; tables éventuelles ; modifications tardives |
| Anniversaire, réception, gala | 1..n sessions, invitation privée | Invités accompagnants, catégories VIP, capacité, menus/tables si requis |
| Conférence, séminaire, formation | Sessions, éventuellement billets ou inscriptions | Sessions horaires, catégories, badges, check-in par session |
| Concert, festival, spectacle | Billetterie et invitations VIP en mode hybride | Paiement et jauges par catégorie/zone, accès multi-portes, remboursements, antifraude |
| Exposition, foire | Ticket ou pass sur plages / jours | Réentrée contrôlée, exposants accrédités, zones et sessions |
| Événement institutionnel ou religieux | Invitations, inscriptions ou accréditations selon organisation | Confidentialité, accès délégué, programmes et places parfois non attribuées |
| Remise de diplômes, événement scolaire | Invitations familiales + accréditations | Groupes bornés et espaces réservés |
| Autres | Configuration générique sûre | Aucun comportement caché lié à une catégorie inconnue |

N'ajouter des champs sensibles (religion, santé, biométrie, etc.) ni des attributs réglementaires que si le cas d'usage, la base légale et les permissions sont explicitement approuvés.

## Événement multi-cérémonies et multi-lieux

- Event parent : organisation, fuseau IANA, responsables, statut, capacité globale facultative, règles par défaut.
- EventSession : libellé métier configurable (« cérémonie », « séance », « journée »), début/fin, statut propre, jauge, type d'accès.
- Venue : lieu, adresse texte, coordonnées facultatives, URI d'itinéraire approuvée, accessibilité et notes logistiques ; chaque session choisit son lieu.
- EventZone / Gate : ensemble de zones et portes attribuées à une session ou un lieu ; la notion de table/siège reste distincte d'une zone d'entrée.
- Invitation/Ticket : droits explicites pour la ou les sessions ; aucune propagation automatique à toutes les sessions.
- Événement multi-lieux : chaque participant voit UNIQUEMENT les informations des sessions auxquelles il est autorisé si elles sont privées.
- Changements de date/lieu : produire une révision, revalider ou notifier selon règles, préserver l'historique et les droits déjà émis, jamais écraser silencieusement.
- Le lieu sur le document et le lieu dans la règle d'accès dérivent d'une même version métier publiée ; écarter les fichiers obsolètes suivant une politique explicite.

## Invitation de groupe et admissions partielles

- Distinguer InvitationDocument, RecipientGroup, Person (facultative tant que non requise) et AccessEntitlement.
- Une invitation peut représenter de 1 à N bénéficiaires, N borné par SKU et politique de l'événement. Stocker la capacité contractuelle indépendamment de la quantité de documents.
- RSVP peut accepter 0..N personnes sans créer automatiquement N droits nouveaux. Définir RSVP_UNKNOWN, ACCEPTED_PARTIAL, ACCEPTED, DECLINED et REVOKED, et conserver les décisions individuelles lorsque l'identité est collectée.
- À la porte : présenter la capacité totale, consommée, restante et, si nécessaire, le nombre à admettre maintenant. Refuser un nombre supérieur au solde ; deux scanners concurrents ne peuvent consommer le même solde.
- Deux personnes arrivent d'abord, deux plus tard : deux transactions d'admission atomiques, même pièce possible si politique de groupe partagée ; pas de fausse duplication ou suppression du document.
- Groupes avec billets individuels : préférer un droit par ticket / personne ; une seule image contenant plusieurs tickets ne change pas les règles de consommation.
- Transfert, duplicata, remplacement, sortie/réentrée, changement de nom et fusion de groupes sont des opérations distinctes, autorisées, tracées et limitées.
- Éviter la collecte obligatoire du nom de chaque enfant/accompagnant lorsqu'un simple quota suffit au contrôle.

## Règles de politique d'accès configurables et testables

AccessPolicy versionnée : EVENT/SESSION/ZONE/GATE, fenêtres horaires avec timezone, one-time/multi-use, réentrée, capacité, catégories, identité requise ou non, statut RSVP applicable, no-show, transfert, contrôle d'âge uniquement lorsque justifié. Refus motivé sans fuite de PII.

Toute émission crée ou référence un AccessEntitlement distinct du Credential (QR) et du **fichier PDF/image généré localement sur l'appareil** ; aucun DocumentArtifact binaire côté serveur. La décision ADMIT/DENY/REVIEW vient du serveur, en transaction ; le rendu graphique n'attribue aucun droit. Un QR partagé hors de son contexte reste un secret porteur potentiellement transmissible : prévoir révocation et vérification de politique, ne pas promettre l'impossibilité de toute fraude.

## Contrôles d'acceptation TAX

- TAX-01 : mariage avec trois cérémonies à deux lieux, invitations à portée différente, infos et QR cohérents.
- TAX-02 : conférence multi-jours, accès à une seule session, refus hors session.
- TAX-03 : concert hybride avec ticket payé, ticket gratuit et invitation VIP ; quotas financiers distincts.
- TAX-04 : famille de quatre : deux admis puis deux admis, aucune cinquième personne, même avec requêtes concurrentes.
- TAX-05 : accréditation staff révocable sans annuler les billets invités.
- TAX-06 : annonce graphique sans droit d'accès : un scanner ne peut pas l'admettre.
- TAX-07 : RSVP décliné ou partiel : droits et politique cohérents avec P1-06.
- TAX-08 : déplacement d'une cérémonie : historique, versions, communication et fichiers précédents traités.
- TAX-09 : deux organisations et deux sessions homonymes : aucune lecture croisée.
- TAX-10 : événements de catégorie OTHER utilisent les mêmes garde-fous.

**Dépendances :** règles métier dès P0 ; fondation session/venue minimale introduite de façon compatible en P2/P3 selon revue SQL ; tickets et accréditations enrichies en P4/P5. Aucune modification implicite des admissions V1.

## Règles complémentaires prioritaires — 7 novembre 2026

La nature de l'événement et le type de document déterminent uniquement **les données, les champs et les droits** ; l'export PDF/image est une mise en page **locale** sur l'appareil, et non un fichier détenu par la plateforme. Les gabarits initiaux Figma sont catalogués dans [31](31-CATALOGUE-FIGMA-INITIAL-30-MODELES.md) ; rendu local strict dans [30](30-RENDU-LOCAL-ZERO-FICHIER-SERVEUR.md).


## QR unifié RSVP / accès — norme prioritaire du 7 novembre 2026

**UQR :** sur invitation RSVP donnant accès, le **même QR URL** sert à l'ouverture d'une page RSVP publique **sans privilège d'admission** et au contrôle par lecteur HappiGuest authentifié. Chaque session autorisée est vérifiée côté serveur ; un groupe peut confirmer partiellement et n'est admis que dans ses limites transactionnelles. Billets, badges et passes peuvent partager le principe URL, mais conservent leurs cycles propres ; annonce sans admission n'a pas de QR d'accès. [32](32-QR-UNIFIE-DOUBLE-USAGE-RSVP-ACCES.md).
