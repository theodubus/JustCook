<!-- socle: couche=demandes zone=publique -->
# D-0015 — Choisir la licence du projet

> date : 2026-10-31 · retirée : à la demande de Théo, chaque point se demande au moment où il sert (J-2026-10-31-M@1a8f1082) · origine : B-0009@65e82769 · lu : F-0008@51bd7ddd, F-0016@6aeb2246, B-0065@881527e3

## Décision demandée

Choisir la licence du code de JustCook, parmi les trois du cadrage : AGPL
v3, MIT ou Apache 2.0.

## Contexte

C'est l'une des cinq décisions du cadrage, et un choix de valeurs : il te
revient, avant que le dépôt devienne public. Le dépôt est privé aujourd'hui ;
la publication est prévue en phase 4.

- **AGPL v3** : quiconque modifie le code et le fait tourner pour d'autres,
  y compris sur un serveur, doit publier ses modifications. Le cadrage la
  propose si tu veux que les forks hébergés restent ouverts.
- **MIT** : tout est permis, y compris une version fermée et payante ; le
  cadrage la propose pour viser l'adoption maximale.
- **Apache 2.0** : aussi permissive que MIT, avec en plus une licence
  explicite des brevets des contributeurs.

Deux points ne dépendent pas de ce choix : les données d'Open Food Facts
restent sous ODbL, avec attribution, quelle que soit la licence du code
(F-0016) ; et des bibliothèques sous MIT ou Apache 2.0 peuvent entrer dans
un projet sous AGPL v3. Le principe du cadrage, un outil utilisable par
d'autres sans dépendre d'un service payant (F-0008), penche vers l'AGPL ;
l'adoption par d'autres projets, vers MIT ou Apache.

## Éléments cités

- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert ; d'où le retrait de cette demande.
- B-0009@65e82769 — le sujet « choisir la licence avant le premier commit public », que cette demande tranche.
- F-0008@51bd7ddd — le fait supposé du cadrage : open source, auto-hébergeable, sans service payant.
- F-0016@6aeb2246 — le fait supposé du cadrage : les données d'Open Food Facts sont sous ODbL.
- B-0065@881527e3 — la publication du dépôt en phase 4, qui attend la licence.

## Où regarder

- [La publication du dépôt](../backlog/B-0065-publier-le-depot.md) : ses critères, dont la
  licence dans le dépôt.

## Options

- **AGPL v3** : effort nul ; les forks hébergés restent ouverts. Risque :
  certaines entreprises évitent l'AGPL, d'où moins d'adoption. Réversible
  avant la publication ; après, seulement avec l'accord des contributeurs.
- **MIT** : effort nul ; adoption maximale. Risque : une version fermée et
  payante peut naître du projet. Même réversibilité.
- **Apache 2.0** : comme MIT, avec la clause des brevets. Même risque, même
  réversibilité.

## Conséquences

Si tu valides, le code passe sous AGPL v3 : j'ajoute le fichier de licence
au dépôt dès ta réponse, et B-0009 se clôt. Si tu choisis MIT ou Apache 2.0,
de même avec celle-là. Si tu refuses les trois, ton texte dit laquelle tu
veux, et une demande la pose. Sans réponse, rien ne presse avant la
phase 4, mais la publication l'attend.

## Recommandation

AGPL v3. Vérifié : elle impose de publier les modifications d'un serveur
hébergé, ce que ni MIT ni Apache 2.0 n'imposent. Supposé : que tu tiens plus
à l'ouverture des forks qu'à l'adoption maximale, ce que seul toi sais.

## Réponses possibles

- `valider` — le code passe sous AGPL v3.
- `mit` — le code passe sous MIT.
- `apache-2.0` — le code passe sous Apache 2.0.
- `refuser` — aucune des trois ; ton texte dit laquelle tu veux.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
