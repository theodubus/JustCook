<!-- socle: couche=demandes zone=publique -->
# D-0031 — Approuver après coup la convention des spécifications, le format des cas, le banc d'essai et ADR-0014

> date : 2026-11-02 · lu : ADR-0014@073509b3, ADR-0001@5fbc3147, ADR-0003@08664c8d, ADR-0008@c704b862, ADR-0013@9283351d, D-0003@b40f242a, B-0014@6f78d7b6, B-0016@ea0d0e6e, J-2026-11-02-A@50cedb7e

## Décision demandée

Approuver, après coup, trois spécifications qui ne t'ont jamais été
soumises et la décision ADR-0014, ou dire ce qui doit y changer :
- la convention des spécifications, dans le README de docs/specs ;
- le format des cas d'essai du domaine ;
- le banc d'essai de l'IA ;
- ADR-0014, la façon de noter un fournisseur d'IA.

## Contexte

La convention veut qu'une spécification soit approuvée par toi avant son
code (ADR-0001). Pourtant, trois spécifications ne t'ont jamais été
soumises. J'ai écrit le code de deux d'entre elles, parce que leurs sujets
(B-0014 et B-0016) ne demandaient pas d'approbation. Depuis la mise à jour
du socle, l'état te les signale. Les voici, chacune résumée.

**1. La convention, le README de docs/specs.** Montrée dans D-0003, dont ta
réponse ne portait que sur les ADR. Elle dit :
- une spécification par fonction de la spécification du produit, écrite et
  approuvée par toi avant son code ;
- chacune dit en une page ce que fait la fonction et le nombre de gestes
  de son parcours, les règles du domaine avec leurs cas en données à côté,
  les tâches d'IA avec leur schéma, ses critères d'acceptation, et ce
  qu'elle laisse de côté ;
- le fichier porte le nom de la fonction ; le sujet du backlog et la
  demande qui l'approuve renvoient à elle.

Un point à trancher : elle parle des fonctions du produit, alors que le
format des cas et le banc sont des outils du dépôt. Je propose qu'elle les
couvre aussi, ce que le socle fait déjà en déclarant tout docs/specs.

**2. Le format des cas d'essai** (B-0014), qui applique ADR-0003.
- Un fichier de cas par règle, à côté de sa spécification. Il donne le
  format (1), le nom de la règle, sa spécification, et la liste des cas.
- Un cas donne :
  - un identifiant stable ;
  - la règle éprouvée, en une phrase ;
  - l'heure, en UTC ;
  - l'entrée ;
  - soit la sortie attendue, avec une tolérance facultative sur les
    nombres, soit le refus attendu.
- Le JSON est strict : une clé en double, NaN ou Infinity le rendent
  invalide.
- La spécification dit aussi comment une implémentation rejoue un cas. Elle
  précise que changer une sortie attendue demande ta validation.
- **Code déjà écrit** : le vérificateur de forme, sous src/cas_essai, et ses
  tests. La CI échoue sur un cas mal formé.

**3. Le banc d'essai de l'IA** (B-0016), qui applique ADR-0008.
- Les schémas JSON des tâches « ticket » et « photo de produits », version
  1, sous ia/taches, dans un sous-ensemble de JSON Schema qu'un validateur
  maison contrôle, sans dépendance (ADR-0013).
- Le corpus : un dossier par tâche sous banc/corpus. Chaque photo y a son
  annotation : format, tâche, nom de la photo, sortie attendue, note
  facultative.
- Les fournisseurs :
  - `rejeu` relit des sorties produites ailleurs, sans réseau ni clé ;
  - une fabrique Python peut en charger d'autres.
- Deux commandes : `verifier` contrôle la forme, `noter` rend un score par
  tâche et liste les rejets.
- **Code déjà écrit** : src/banc_ia et ses tests ; la CI vérifie la forme
  des schémas et du corpus.

**4. ADR-0014**, que j'ai décidée seul : comment le banc note une sortie.
- Une sortie qui échoue, n'est pas du JSON ou sort de son schéma vaut 0, et
  compte comme un rejet.
- Sinon, son score est le F1 entre éléments attendus et rendus (lignes de
  ticket, produits vus). Un élément n'est juste que si tous ses champs
  notés le sont :
  - pour le ticket : aliment, nombre, conditionnement ;
  - pour la photo de produits : les mêmes, plus le niveau.
- Le libellé imprimé et la marque ne sont pas notés.
- L'IA rend le conditionnement tel qu'imprimé ; le code le ramène en unités
  de base avant de comparer.
- Le score d'une tâche est la moyenne de ses entrées. Deux mesures
  d'appoint l'accompagnent sans rien décider : le F1 des seuls aliments, et
  l'en-tête du ticket.

ADR-0013, la disposition des outils Python sous src, est elle aussi de moi.
Elle tient à une contrainte de l'adaptateur protégé ; dis-le si tu veux la
revoir.

## Éléments cités

- ADR-0014@073509b3 — la décision : le banc note chaque sortie par le F1 de ses éléments justes en tous leurs champs, et une sortie hors schéma vaut zéro.
- ADR-0001@5fbc3147 — la décision sur l'emplacement de la documentation, qui pose la règle : une spécification approuvée avant son code.
- ADR-0003@08664c8d — la décision : les cas d'essai du domaine s'écrivent en données, hors de tout langage.
- ADR-0008@c704b862 — la décision : un banc d'essai de l'IA, versionné dans le dépôt, juge chaque fournisseur et chaque changement de prompt.
- ADR-0013@9283351d — la décision : les outils Python du dépôt vivent sous src, leurs tests sous tests, sans dépendance hors de pytest.
- D-0003@b40f242a — la demande sur l'architecture, qui montrait la convention sans la faire approuver.
- B-0014@6f78d7b6 — la tâche du format des cas et de son vérificateur, close sans approbation de la spécification.
- B-0016@ea0d0e6e — la tâche du banc d'essai, close de même.
- J-2026-11-02-A@50cedb7e — l'entrée du journal qui consigne ta demande de soumettre ces spécifications.

## Où regarder

- [La convention](https://github.com/theodubus/JustCook/blob/4c7cdfe9a74654ff147c13b3e65725c35814d305/docs/specs/README.md) :
  ce qu'une spécification doit dire, et la liste des spécifications
  écrites.
- [Le format des cas d'essai](https://github.com/theodubus/JustCook/blob/4c7cdfe9a74654ff147c13b3e65725c35814d305/docs/specs/cas-d-essai.md) :
  les tables du fichier et d'un cas, « Rejouer un cas », « Changer un
  cas ».
- [Le banc d'essai de l'IA](https://github.com/theodubus/JustCook/blob/4c7cdfe9a74654ff147c13b3e65725c35814d305/docs/specs/banc-d-essai.md) :
  les schémas, le corpus annoté, la note, les fournisseurs.
- [Le schéma de la tâche « ticket »](https://github.com/theodubus/JustCook/blob/4c7cdfe9a74654ff147c13b3e65725c35814d305/ia/taches/ticket.schema.json) :
  ce que l'IA doit rendre d'un ticket de caisse.
- [ADR-0014](https://github.com/theodubus/JustCook/blob/4c7cdfe9a74654ff147c13b3e65725c35814d305/memory/decisions/ADR-0014-le-banc-note-chaque-sortie-par-le-f1-de-ses-elemen.md) :
  la note, et les alternatives écartées.

## Options

- **Approuver les quatre telles quelles** (`valider`)
  - Effort : nul de ton côté.
  - Risque : faible ; le code et ses tests sont déjà en place.
  - Réversible : chaque point se change par une demande.
  - La convention couvre alors les spécifications d'outils.
- **Approuver, sauf ce que ton texte change** (`ajuster`) : je change les
  spécifications, le code et les tests visés, puis je te soumets le
  résultat par une demande nouvelle.
- **Refuser** (`refuser`) : tu dis ce qui ne va pas ; les spécifications se
  réécrivent, puis le code les suit.

## Conséquences

- **Si tu valides** :
  - l'état cesse de signaler ces trois spécifications ;
  - ADR-0014 garde son statut, désormais approuvé ;
  - la convention gagne une phrase : elle couvre aussi les outils du dépôt.
- **Avec `ajuster`** : je change ce que ton texte nomme, puis je reviens par
  une demande.
- **Si tu refuses, ou sans réponse** : l'état continue de te les signaler,
  et le code déjà écrit reste en place en attendant.

## Recommandation

Valider. Vérifié : le code des deux outils est couvert par ses tests, et
ses modules ne laissent aucun survivant au balayage de mutation. Supposé :
que la note d'ADR-0014 juge bien ce qui compte pour l'utilisateur ; le
premier passage du banc sur un vrai corpus le dira.

## Réponses possibles

- `valider` — les trois spécifications et ADR-0014 sont approuvées ; la convention couvre aussi les outils du dépôt.
- `ajuster` — approuvées, sauf ce que ton texte change ; le résultat revient par une demande.
- `refuser` — les spécifications se réécrivent selon ton texte, et le code les suit.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
