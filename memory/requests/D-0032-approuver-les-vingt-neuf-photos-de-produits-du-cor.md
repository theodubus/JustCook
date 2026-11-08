<!-- socle: couche=demandes zone=publique -->
# D-0032 — Approuver les vingt-neuf photos de produits du corpus et choisir la source des tickets

> date : 2026-11-06 · origine : B-0017@d619779e · lu : D-0020@01f81f81, ADR-0008@c704b862, ADR-0014@073509b3, B-0016@ea0d0e6e, J-2026-11-06-C@fa95859b

## Décision demandée

Approuver les vingt-neuf photos de produits du corpus et leurs annotations,
ou dire ce qui change, et choisir d'où viennent les tickets de caisse.

## Contexte

Le banc d'essai note un fournisseur d'IA sur un corpus annoté : trente
photos de tickets et trente photos de produits (B-0017). Tu m'as demandé de
chercher ces photos en ligne. Il faut qu'elles soient sous licence libre,
puisque le corpus est public.

**Les produits.** Vingt-neuf photos viennent d'Open Food Facts, sous licence
CC BY-SA 3.0. Ce sont des produits courants vendus en France, choisis parmi
les plus scannés pour trente aliments, du lait aux biscottes. J'en ai écarté
une, celle de la confiture, qui montrait le dos du pot. Les autres sont
toutes dans le corpus et passent la vérification du banc.

J'ai regardé chaque photo avant de l'annoter. L'annotation dit ce qu'on lit
sur l'image, et non ce que dit la fiche du produit :
- l'aliment, en français, sans la marque ;
- la marque ;
- le nombre d'articles ;
- le contenu d'un article, quand il est lisible : c'est le cas sur
  quatorze photos ; ailleurs, il reste vide.

Quelques choix d'annotation à vérifier :
- un pack de quatre yaourts compte quatre articles de 150 g, comme une
  boîte de six œufs compte six œufs ;
- les tranches de jambon et de biscottes se comptent en pièces ;
- May Tea, une boisson au thé vert, s'annote « thé glacé ».

**Une limite.** Ce sont des photos de face, un produit chacune, et non des
courses posées sur une table ou un frigo ouvert. Le banc jugera la
reconnaissance d'un produit, pas encore le comptage de plusieurs.

**Les tickets.** Aucun pour l'instant. Wikimedia Commons, la seule source
ouverte de tickets français que je connaisse, répond « trop de requêtes »
(429) à chacun de mes essais de cette session. L'adresse réseau de sortie, qu'elle
partage avec d'autres, dépasse sans doute leur quota.

## Éléments cités

- B-0017@d619779e — le sujet du corpus du banc : trente tickets et trente photos de produits, relus par toi.
- D-0020@01f81f81 — ta réponse sur les enseignes : les enseignes françaises en général, pas tes habitudes.
- ADR-0008@c704b862 — la décision du banc d'essai : un corpus annoté dans le dépôt ; seul toi choisis les photos qui y entrent.
- ADR-0014@073509b3 — la façon de noter : le score compte les produits justes en aliment, nombre, contenu et niveau.
- B-0016@ea0d0e6e — le banc d'essai, dont le format d'annotation est celui de ces fichiers.
- J-2026-11-06-C@fa95859b — l'entrée du journal qui décrit la collecte.

## Où regarder

- [La page de relecture](https://claude.ai/artifact/QE1qiQh2R8izd2U8uQd47K) :
  chaque photo à côté de son annotation, lisible sur téléphone. À vérifier :
  le nom de l'aliment, celui qu'un utilisateur attendrait, et le contenu
  quand il est lisible.
- [Le README du corpus](https://github.com/theodubus/JustCook/blob/7cbdbd5b3cc960d7b2d63309fe0f469a4ce77bf6/banc/corpus/README.md) :
  les crédits de chaque photo, avec le lien de sa fiche.

## Options

- **Approuver les photos ; tu fournis une dizaine de tickets** (`valider`)
  - Effort : photographier une dizaine de tickets, d'enseignes variées si
    possible. Je masque carte de fidélité et adresse, puis je les annote.
  - Risque : faible. Dix tickets valent moins que trente, mais suffisent
    pour un premier passage du banc.
  - Réversible : le corpus s'étend plus tard.
- **Approuver les photos ; je retente Wikimedia plus tard** (`wikimedia`)
  - Effort : nul de ton côté.
  - Risque : rien ne garantit que la limite se lève. La tâche « ticket »
    reste sans corpus en attendant.
- **Approuver les photos, sauf ce que ton texte change** (`ajuster`) : un
  nom d'aliment à corriger, une photo à retirer. Tu dis aussi quelle source
  tu choisis pour les tickets.
- **Refuser** (`refuser`) : les photos sortent du corpus, et tu dis ce qui
  ne va pas.

## Conséquences

- **Si tu valides** : les vingt-neuf photos restent dans le corpus, et
  entrent dans main avec la pull request ouverte. Le banc peut noter un
  premier fournisseur sur la tâche « photo de produits ». Tu m'envoies tes
  tickets quand tu les as.
- **Avec `wikimedia`** : de même pour les photos ; je retente Wikimedia à
  la prochaine session.
- **Avec `ajuster`** : je change ce que ton texte nomme, puis la sélection
  reste dans la pull request.
- **Si tu refuses** : je retire les photos.
- **Sans réponse** : les photos restent dans la pull request, hors de main.

## Recommandation

Valider. Vérifié : chaque photo a été regardée, son annotation suit ce
qu'on y lit, et les vingt-neuf passent la vérification du banc. Supposé :
que les noms d'aliments choisis sont ceux qu'attendrait un utilisateur.
C'est ce que ta relecture établit.

## Réponses possibles

- `valider` — les vingt-neuf photos sont approuvées ; tu fournis une dizaine de tickets, que je masque et j'annote.
- `wikimedia` — les photos sont approuvées ; je retente Wikimedia plus tard pour les tickets.
- `ajuster` — approuvées, sauf ce que ton texte change ; ton texte dit aussi la source des tickets.
- `refuser` — les photos sortent du corpus.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
