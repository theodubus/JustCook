<!-- socle: couche=demandes zone=publique -->
# D-0053 — Choisir la licence de JustCook, pour rendre le dépôt public dès maintenant

> date : 2026-12-22 · origine : B-0009@c2ddbf34 · lu : B-0065@114e2b46, B-0084@edf421de, D-0015@75377574, F-0008@f0c1a325, F-0016@026c55e0

## Décision demandée

Choisir la licence du code de JustCook, la seule chose qui manque avant que
tu puisses rendre le dépôt public.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît
le stock de la maison, propose un repas faisable et prépare les courses. Tu
veux le publier en open source.

**Le chantier.** La publication était prévue en phase 4, la dernière, et la
licence avec elle : le 31 octobre, tu as demandé que chaque point se pose au
moment où il sert, et j'ai retiré la demande de licence.

**La question.** Le 22 décembre, GitHub a cessé de lancer les contrôles
automatiques, pour une raison de facturation. Tu demandes si rendre le dépôt
public les débloquerait, et si quelque chose l'empêche. La licence sert donc
maintenant.

**Ce que j'ai vérifié avant de te répondre.** Tout l'historique, soit 169
commits et 1 244 versions de fichiers, les 21 pull requests et 682 journaux
des contrôles : aucune clé d'accès à un service, aucune adresse électronique à
toi. Une seule clé s'y trouve, sans valeur : celle qui signe l'app d'essai, avec
son mot de passe, sur la branche `proto/essai-lecture`. Elle ne signera jamais
une version publiée. Les photos n'ont ni lieu ni date cachés.

**Ce qui deviendra lisible par tous**, sans être secret :
- toute la mémoire du projet, avec tes réponses mot pour mot ;
- tes deux modèles de téléphone, et le fait que l'un est géré par un
  administrateur ;
- le fait que tu n'es pas chez toi avant le 29 décembre environ. Aucune
  adresse n'est dans le dépôt. Si cela te gêne, publie à ton retour.

**Sans licence**, un dépôt public se lit, mais personne n'a le droit de
réutiliser le code. Rien ne l'interdit, et ce n'est pas de l'open source.

## Éléments cités

- B-0009@c2ddbf34 — le sujet « choisir la licence avant le premier commit public », que cette demande tranche.
- B-0065@114e2b46 — le sujet « publier le dépôt » : licence présente, historique sans donnée personnelle ni clé, puis ton geste.
- B-0084@edf421de — les contrôles de GitHub arrêtés par la facturation de ton compte.
- D-0015@75377574 — la première demande de licence, retirée le 31 octobre à ta demande.
- F-0008@f0c1a325 — le principe du cadrage : open source, installable chez soi, sans service payant.
- F-0016@026c55e0 — les données d'Open Food Facts gardent leur propre licence, quelle que soit celle du code.

## Où regarder

- [Le sujet de la publication](../backlog/B-0065-publier-le-depot.md) : ses trois
  critères ; l'examen de l'historique y est consigné.
- [Les licences comparées par GitHub](https://choosealicense.com/licenses/) :
  un résumé de chacune, en anglais.

## Options

- **AGPL v3** (`valider`) : qui modifie le code et le fait tourner pour
  d'autres, même sur un serveur, publie ses modifications. Effort nul pour
  toi. Risque : des entreprises évitent cette licence, donc moins d'adoption.
- **MIT** (`mit`) : tout est permis, y compris une version fermée et payante.
  Effort nul. Risque : cette version fermée peut naître du projet.
- **Apache 2.0** (`apache-2.0`) : comme MIT, avec une clause sur les brevets.
  Même effort, même risque.
- **Publier sans licence pour l'instant** (`plus-tard`) : le dépôt devient
  public, tous droits réservés. Risque faible : une contribution reçue
  entre-temps compliquerait le choix.

**Réversibilité, la même pour toutes** : tant que tu es le seul auteur, tu
peux changer de licence pour la suite. Ce qui est déjà publié sous une
licence le reste. Et ce qui a été public a pu être copié : repasser en privé
ne l'efface pas.

## Conséquences

- **Si tu valides**, ou choisis MIT ou Apache 2.0 : j'ajoute le fichier de
  licence. Tu rends ensuite le dépôt public, dans ses réglages sur GitHub.
- **Avec `plus-tard`** : tu peux le rendre public aussitôt.
- **Si tu refuses** : le dépôt reste privé, et les contrôles attendent ta
  facturation.
- **Sans réponse** : de même. Je continue à travailler, sans rien fusionner.

## Recommandation

AGPL v3. Vérifié : elle oblige à publier les modifications d'un serveur
hébergé, ce que ni MIT ni Apache 2.0 ne font. Supposé : que l'ouverture des
versions dérivées compte plus pour toi que l'adoption maximale ; c'est un
choix de valeurs, qui te revient.

## Réponses possibles

- `valider` — le code passe sous AGPL v3.
- `mit` — le code passe sous MIT.
- `apache-2.0` — le code passe sous Apache 2.0.
- `plus-tard` — le dépôt peut devenir public sans licence, qui se choisira ensuite.
- `refuser` — le dépôt reste privé ; ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
