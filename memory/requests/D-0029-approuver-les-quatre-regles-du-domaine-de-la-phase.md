<!-- socle: couche=demandes zone=publique -->
# D-0029 — Approuver les quatre règles du domaine de la phase 0 et leurs cas

> date : 2026-11-01 · origine : B-0015@31acddc3 · lu : ADR-0003@08664c8d, ADR-0004@88391ca8, ADR-0005@bd329df0, ADR-0006@ed7a3e75, D-0023@29dad177, B-0024@558bcd03, B-0025@d16c769c, B-0026@8ede1bf3, B-0027@fa1f4c2a, B-0028@3e036e55, B-0012@7795e3a3, B-0017@21af451a

## Décision demandée

Approuver les quatre règles du domaine et leurs 111 cas d'essai, avec
leurs choix chiffrés, ou dire ce qui doit changer.

## Contexte

B-0015 écrit, avant tout code, les quatre règles sur lesquelles repose
l'inventaire de la phase 1. Chaque règle a sa spécification sous
docs/specs, et ses cas d'essai en données, que toute implémentation
rejouera, celle de l'app comme celle du serveur. Les 111 cas passent le
vérificateur de forme.

Une fois approuvés, ces cas deviennent la référence : changer une sortie
attendue demandera ta validation.

| Règle | Ce qu'elle décide | Cas |
| --- | --- | --- |
| Le stock depuis le journal | l'ordre des mouvements, les annulations, l'ajustement, la sortie sans quantité, les lots en niveau | 35 |
| Les conversions | kg, cl, l… ; densité ; poids d'une pièce ; cuillères ; niveaux ; ce qui se refuse | 25 |
| La date de péremption | DLC réelle ou estimée, ce qui presse, le doute, l'ouverture, le fuseau | 19 |
| La confiance et les questions du jour | la confiance selon la source et le temps, le degré, le choix parcimonieux des questions | 17 et 15 |

Les choix chiffrés à valider, tous de moi, sauf ceux de D-0023 :

1. **Niveaux** : après une sortie précise, un lot en niveau prend le niveau
   le plus proche. Il est plein à partir de 75 % du conditionnement, entamé
   à partir de 32,5 %, presque fini au-dessus de zéro.
2. **Sortie trop grande** : elle ramène le stock à zéro, sans erreur,
   parce que l'inventaire tolère l'imprécision.
3. **Annulation** : on ne peut pas annuler une annulation ; on rétablit
   par un mouvement nouveau.
4. **Cuillères** : sans équivalence propre à l'aliment, la cuillère à
   soupe vaut 15 ml et la cuillère à café 5 ml.
5. **DLC** : un lot presse dès deux jours avant sa DLC.
   - Avec une DLC estimée, le doute vient après la durée maximale de
     conservation.
   - Avec une DLC réelle, il vient le lendemain.
   - Une fois le lot ouvert, sa durée de conservation ouvert peut
     raccourcir la DLC, jamais la rallonger.
6. **Confiance par source** :

   | Source | Confiance |
   | --- | --- |
   | code-barres, réconciliation | 1 |
   | ticket, saisie | 0,95 |
   | photo, voix | 0,9 |
   | recette cuisinée | 0,85 |
   | estimation | 0,6 |

   Elle baisse ensuite de moitié à chaque demi-vie de la catégorie : 3
   jours pour le frais, 7 pour les laitages et les fruits et légumes,
   jusqu'à 180 pour les conserves.
7. **Degrés de confiance** : sûr à partir de 0,8, probable à partir de 0,5.
8. **Questions du jour**, qui appliquent D-0023 :
   - au plus deux par jour, jamais sur un lot sûr ;
   - seulement sur ce qui périme vite (une demi-vie de 7 jours au plus),
     ce qui est entamé ou ce qui est cher ;
   - pas deux fois en trois jours sur le même lot ;
   - les lots douteux d'abord, puis la confiance la plus basse.

## Éléments cités

- B-0015@31acddc3 — la tâche « écrire les règles et les cas du stock, des conversions, des DLC et de la confiance », que cette approbation clôt.
- ADR-0003@08664c8d — la décision : les cas d'essai du domaine s'écrivent en données, hors de tout langage.
- ADR-0004@88391ca8 — la décision : le stock est la somme d'un journal de mouvements en ajout seul.
- ADR-0005@bd329df0 — la décision : l'aliment est séparé du produit, et une quantité est précise ou un niveau.
- ADR-0006@ed7a3e75 — la décision : chaque lot porte une confiance, qui baisse avec le temps et remonte à chaque confirmation.
- D-0023@29dad177 — ta réponse : aucune notification, des questions à l'ouverture, rares et utiles.
- B-0024@558bcd03 — la livraison du stock calculé, en phase 1, qui rejouera ces cas.
- B-0025@d16c769c — la livraison des unités et des conversions, en phase 1.
- B-0026@8ede1bf3 — le référentiel d'aliments, d'où viendront les demi-vies, les durées de conservation et la marque « chère ».
- B-0027@fa1f4c2a — la livraison des dates de péremption, en phase 1.
- B-0028@3e036e55 — la livraison de la confiance et du choix des questions, en phase 1.
- B-0012@7795e3a3 — le contrôle à venir, qui fera échouer la CI si une sortie attendue change sans ta validation.
- B-0017@21af451a — le corpus du banc d'essai, dont je cherche les photos en attendant ta réponse.

## Où regarder

- [Le stock depuis le journal](https://github.com/theodubus/JustCook/blob/e163282f45c00e05c87b3f322914e3319332d91c/docs/specs/stock-journal.md) :
  les règles 11 à 14 sur les lots en niveau, et le choix 1.
- [Les conversions](https://github.com/theodubus/JustCook/blob/e163282f45c00e05c87b3f322914e3319332d91c/docs/specs/conversions.md) :
  la règle 4 sur les mesures de cuisine.
- [La date de péremption](https://github.com/theodubus/JustCook/blob/e163282f45c00e05c87b3f322914e3319332d91c/docs/specs/dlc.md) :
  les règles 3 à 6.
- [La confiance et les questions du jour](https://github.com/theodubus/JustCook/blob/e163282f45c00e05c87b3f322914e3319332d91c/docs/specs/confiance.md) :
  le tableau des sources, les demi-vies, et les règles 5 à 9 des
  questions.
- Les cas d'une règle, par exemple
  [ceux du stock](https://github.com/theodubus/JustCook/blob/e163282f45c00e05c87b3f322914e3319332d91c/docs/specs/stock-journal.cas.json) :
  chaque cas donne sa règle en une phrase, son entrée et sa sortie
  attendue.

## Options

- **Approuver telles quelles** (`valider`)
  - Effort : nul de ton côté.
  - Risque : faible. Les chiffres se jugeront à l'usage, par le contrôle
    mensuel O3.
  - Réversible : un chiffre se change par une demande, qui nomme les cas
    touchés.
- **Approuver, sauf les chiffres que ton texte change** (`ajuster`) : je
  change les règles et les cas visés, puis je te soumets le résultat par
  une demande nouvelle.
- **Refuser** (`refuser`) : tu dis ce qui ne va pas ; les règles se
  réécrivent.

## Conséquences

- **Si tu valides** : B-0015 se clôt, et les cas deviennent la référence
  des implémentations de la phase 1. B-0012 suit, pour protéger leurs
  sorties attendues.
- **Avec `ajuster`** : je change ce que ton texte nomme, puis je te soumets
  le résultat ; B-0015 reste en cours.
- **Si tu refuses, ou sans réponse** : B-0015 reste en cours. Je travaille
  en attendant sur B-0017, la recherche de photos pour le corpus, et sur
  B-0012.

## Recommandation

Valider. Vérifié : les 111 cas passent le vérificateur. Leurs sorties ont
été calculées par un programme de travail, puis revues à la main sur les
cas limites. Supposé : que ces chiffres tiennent à l'usage. Ce sont des
valeurs de départ ; le contrôle mensuel dira s'il faut les régler.

## Réponses possibles

- `valider` — les quatre règles et leurs 111 cas sont approuvés tels quels ; B-0015 se clôt.
- `ajuster` — approuvés, sauf les chiffres ou les règles que ton texte change ; le résultat revient par une demande.
- `refuser` — les règles se réécrivent selon ton texte.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
