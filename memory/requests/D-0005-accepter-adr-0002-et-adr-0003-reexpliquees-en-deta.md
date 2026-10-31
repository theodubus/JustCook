<!-- socle: couche=demandes zone=publique -->
# D-0005 — Accepter ADR-0002 et ADR-0003, réexpliquées en détail

> date : 2026-10-31 · origine : D-0003@b40f242a · lu : ADR-0002@d29ac694, ADR-0003@9b4e7d0b, F-0010@427f48d2, F-0014@5487e2e7

## Décision demandée

Accepter les deux décisions d'architecture que tu as voulu voir réexpliquées
(ADR-0002 : un domaine métier en code pur ; ADR-0003 : ses cas d'essai écrits
en données), les deux, une seule, ou aucune.

## Contexte

Tu as répondu à la demande sur l'architecture (D-0003) : tu valides les ADR
4 à 12, la première est tranchée par la mise à jour du socle, et tu veux
voir la deuxième et la troisième réexpliquées plus en détail. Les voici,
avec des exemples. Les dix autres sont acceptées ; ces deux-là restent
« proposées » jusqu'à ta réponse.

### La deuxième décision : le domaine métier est du code pur, isolé et testé (ADR-0002)

**Ce qu'est le domaine.** Les règles de calcul de l'app, celles que le
cadrage refuse de confier à l'IA (F-0010) : le stock d'un lot depuis ses
mouvements ; les conversions (un œuf ≈ 60 g, une cuillère de farine ≈ 10 g) ;
la DLC estimée (viande hachée : 1 à 2 jours ; raccourcie à l'ouverture) ; la
confiance d'un lot ; plus tard le score des recettes, le plan de la semaine
et la liste de courses.

**Ce que veut dire « code pur ».** Une fonction dont le résultat ne dépend
que de ce qu'on lui donne : elle ne lit pas la base de données, n'appelle ni
le réseau ni l'IA, ne lit pas l'horloge. Par exemple :

- `stock(mouvements)` rend « 150 g » à partir de « ajout 250 g,
  consommation 60 g, perte 40 g », sans savoir d'où viennent ces mouvements ;
- `dlc_estimée(aliment, acheté_le, ouvert_le, maintenant)` rend une date.

L'app fait le reste autour : elle lit les mouvements dans la base, appelle
la fonction, affiche le résultat, enregistre les nouveaux mouvements. L'IA
aussi reste autour : elle transforme une photo en lignes, que l'utilisateur
valide, et qui deviennent des mouvements ; elle ne calcule jamais un stock.

**Pourquoi l'heure passée en paramètre.** « Le lait périme demain » dépend
du jour où l'on pose la question. Si la fonction lisait l'horloge, un test
écrit aujourd'hui échouerait la semaine prochaine. Avec `maintenant` en
paramètre, le même cas donne le même résultat, toujours.

**Pourquoi isolé, et testé avant les écrans.** Trois raisons :

1. Un chiffre faux dans le stock fausse toutes les propositions, et c'est le
   risque principal du projet. Ces règles doivent être sûres avant qu'on
   construise dessus.
2. Le code est écrit en grande partie par un agent : des tests sur les règles
   attrapent une régression qu'aucune relecture d'écran ne verrait.
3. Les écrans changeront souvent ; les règles, rarement. Séparées, un
   changement d'écran ne peut pas casser un calcul.

**Ce que ça coûte.** Une couche de plus : un paquet « domaine » qui n'importe
rien du framework (en Flutter, un paquet Dart sans import de Flutter ; en
Kotlin, un module commun sans import d'Android). La règle se vérifie
mécaniquement : la CI peut refuser une dépendance interdite dans ce paquet.

**Ce que ça change pour toi.** La phase 1 commence par des tâches de domaine
(stock, conversions, DLC, confiance), testables sans téléphone, avant le
premier écran. Tu approuves chaque règle par sa spécification et ses
exemples.

**Sans elle.** La logique irait dans les écrans : plus rapide au début,
mais intestable sans lancer l'app, liée au framework, et à réécrire pour
iOS ou le serveur. Revenir dessus après coup reviendrait à extraire la
logique de chaque écran : une réécriture partielle.

### La troisième décision : les cas d'essai du domaine s'écrivent en données (ADR-0003)

**Ce qu'est un cas.** Un petit fichier JSON par exemple de règle, lisible
sans savoir programmer :

```json
{
  "regle": "Le stock d'un lot est la somme de ses mouvements ; une perte le diminue comme une consommation.",
  "maintenant": "2026-11-03T19:00:00+01:00",
  "entree": { "mouvements": [
    { "type": "ajout",        "quantite": { "valeur": 250, "unite": "g" } },
    { "type": "consommation", "quantite": { "valeur": 60,  "unite": "g" } },
    { "type": "perte",        "quantite": { "valeur": 40,  "unite": "g" } }
  ] },
  "attendu": { "quantite": { "valeur": 150, "unite": "g" } }
}
```

**Qui les lit.** Trois lecteurs, pour les mêmes fichiers :

- les tests de l'app, dans le langage du framework, rejouent chaque cas :
  ils appellent la fonction avec `entree` et `maintenant`, et comparent à
  `attendu` ;
- le serveur, s'il existe un jour, fait de même dans son langage ;
- un petit script Python vérifie en CI que chaque cas est bien formé (champs
  présents, unités connues). C'est du Python : le socle le teste dès
  maintenant, avec l'adaptateur que tu as gardé.

**Pourquoi.** Quatre raisons :

1. **Avancer avant le framework.** Les règles et leurs exemples s'écrivent
   et se valident en phase 0, avant le choix entre Flutter et Kotlin
   (B-0005) ; le code viendra les rejouer.
2. **Le même stock partout.** Le téléphone et le serveur d'un foyer doivent
   calculer exactement le même stock depuis le même journal (F-0014). Les
   mêmes cas, rejoués des deux côtés, le garantissent ; deux suites de tests
   écrites séparément divergeraient.
3. **Tu lis la règle, pas le code.** Pour valider « une perte diminue le
   stock », tu lis l'exemple, et non une fonction en Dart ou en Kotlin.
4. **Un changement se voit.** Changer une valeur attendue est un diff de
   données, visible à la relecture.

**Ce que ça coûte, et une limite.** Un format de cas à tenir, et dans chaque
implémentation un petit test qui lit les fichiers. Ces cas complètent les
tests écrits dans le langage de l'app, ils ne les remplacent pas. Limite :
le contrôle du socle qui protège les valeurs attendues ne regarde que les
fonctions de test, pas ces fichiers JSON ; tant qu'aucun contrôle ne les
couvre, leur protection repose sur la revue. Je propose d'ouvrir un sujet au
backlog pour qu'un contrôle les couvre.

**Sans elle.** Les tests s'écriraient dans le seul langage de l'app : pas
avant le choix du framework, et à refaire pour le serveur. Réversible à
tout moment : un cas se convertit en test natif.

### Ce qui lie les deux

ADR-0003 sert ADR-0002 : un domaine pur se teste par des entrées et des
sorties, et c'est exactement ce que décrit un cas. Sans ADR-0002, des cas en
données n'auraient pas de fonctions pures à rejouer. Accepter ADR-0003 seule
n'a donc pas de sens ; accepter ADR-0002 seule, si.

## Éléments cités

- D-0003@b40f242a — ta demande sur l'architecture et ses douze ADR, à laquelle tu as répondu ; celle-ci la remplace pour ses deux ADR restantes.
- ADR-0002@d29ac694 — la décision proposée d'un domaine métier en code pur, isolé et testé avant toute interface.
- ADR-0003@9b4e7d0b — la décision proposée d'écrire les cas d'essai du domaine en données JSON, hors de tout langage.
- F-0010@427f48d2 — le fait supposé du cadrage : l'IA ne fait que percevoir et créer, les calculs sont du code testé.
- F-0014@5487e2e7 — le fait supposé du cadrage : le stock est la somme d'un journal de mouvements.
- B-0005@67399b18 — le sujet ouvert « décider le framework mobile ».

## Où regarder

- [ADR-0002, telle que proposée](https://github.com/theodubus/JustCook/blob/70c5bccab02ae6db7f1d89f7fe001c115bc345da/memory/decisions/ADR-0002-le-domaine-metier-est-du-code-pur-isole-et-teste-a.md)
  et [ADR-0003, telle que proposée](https://github.com/theodubus/JustCook/blob/70c5bccab02ae6db7f1d89f7fe001c115bc345da/memory/decisions/ADR-0003-les-cas-d-essai-du-domaine-s-ecrivent-en-donnees-h.md) :
  le texte que tu accepterais. Cette demande en donne les exemples ; les
  ADR elles-mêmes ne changent pas.
- [La brique « Domaine » de l'architecture](https://github.com/theodubus/JustCook/blob/70c5bccab02ae6db7f1d89f7fe001c115bc345da/docs/architecture.md#les-briques) :
  la place du domaine parmi les autres briques.

## Options

- **Les deux** (`valider`) : la phase 1 commence par le domaine, et ses
  règles s'écrivent avec leurs cas dès la phase 0. Effort : un format de
  cas et un petit lanceur Python. Réversible pour ADR-0003 ; coûteux à
  défaire pour ADR-0002 une fois le code écrit.
- **ADR-0002 seule** (`adr-0002-seule`) : un domaine pur, mais testé
  seulement dans le langage de l'app, une fois le framework choisi.
  ADR-0003 passe à « rejetée ». Moins de format à tenir ; le serveur
  écrira ses propres tests, et rien ne garantit qu'il calcule le même
  stock.
- **Aucune** (`refuser`) : les deux passent à « rejetée » ; la logique se
  range où le framework la met. Plus rapide au début ; le risque d'un
  stock faux et la dette du code généré restent sans parade.

## Conséquences

Si tu valides, ADR-0002 et ADR-0003 passent à « acceptée », je consigne ta
réponse mot pour mot et j'ouvre au backlog le sujet du contrôle des cas. Si
tu choisis ADR-0002 seule, ADR-0003 passe à « rejetée », et les cas en
données sortent de l'architecture et du backlog. Si tu refuses, les deux
passent à « rejetée » et l'architecture est réécrite sur ce point, avant le
backlog. Sans réponse, les deux restent « proposées », et les tâches de
domaine du backlog attendent.

## Recommandation

Les deux (`valider`). Vérifié : le cadrage exige des règles déterministes et
testées (F-0010) et un stock tiré d'un journal (F-0014) ; le framework n'est
pas choisi. Supposé : que le serveur verra le jour, et que les cas en données
coûteront moins qu'ils ne rapportent ; rien n'est encore mesuré.

## Réponses possibles

- `valider` — les deux ADR passent à « acceptée » ; la recommandation.
- `adr-0002-seule` — ADR-0002 passe à « acceptée », ADR-0003 à « rejetée ».
- `refuser` — les deux passent à « rejetée » ; l'architecture est réécrite sur ce point.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
