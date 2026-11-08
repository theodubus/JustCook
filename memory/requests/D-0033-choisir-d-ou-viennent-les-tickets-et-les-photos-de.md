<!-- socle: couche=demandes zone=publique -->
# D-0033 — Choisir d'où viennent les tickets et les photos de plusieurs produits du banc, et où les garder

> date : 2026-11-08 · origine : B-0017@0a10ac17 · lu : D-0032@2a2772f0, B-0074@823bf8ed, ADR-0008@c704b862, ADR-0016@cb634f75, B-0018@81cbe394, B-0019@7c1b2993, B-0034@38fb9db7, D-0020@01f81f81, J-2026-11-08-A@a41da789

## Décision demandée

Choisir où se gardent les photos que toi seul peux fournir au banc
d'essai, une dizaine de tickets de caisse et une dizaine de photos de
plusieurs produits à la fois : dans le dépôt public, masquées, ou hors de
lui.

## Contexte

Tu as approuvé les vingt-neuf photos de produits (D-0032). Il manque au
corpus du banc deux choses que je ne trouve pas en ligne :
- des tickets de caisse : Wikimedia Commons refuse toujours la session ;
- des photos de plusieurs produits à la fois (courses posées sur une table,
  une étagère, le frigo ouvert) : c'est ce que l'app reconnaîtra chez toi,
  et le corpus ne le mesure pas encore (B-0074).

Les deux viendront de toi. Tu m'as demandé si le test des tickets ne sert
qu'une fois : dans ce cas, rien n'obligerait à les garder dans le dépôt,
ni à se soucier de licence.

**Le banc ne sert pas qu'une fois.** Il note chaque fournisseur d'IA et
chaque changement de consigne donnée au modèle (ADR-0008). Il servira au
moins :
- aux deux prototypes, qui envoient une photo de ticket au modèle du
  téléphone (B-0018, B-0019) ;
- au choix du modèle de la saisie par ticket, en phase 1 (B-0034) ;
- à chaque nouvelle version d'un modèle, et pour chaque niveau d'IA :
  téléphone, cloud, auto-hébergé (ADR-0016).

Le corpus doit donc durer d'une session à l'autre. Or ma machine est
effacée à la fin de chaque session : ce qui n'est pas poussé disparaît.

**La licence ne contraint pas tes photos.** Tu en es l'auteur : elles
peuvent entrer dans le dépôt public. La licence ne pesait que sur les
photos des autres, trouvées en ligne. Pour les tiennes, ce qui compte, ce
sont tes données personnelles :
- un ticket porte ta carte de fidélité, parfois la fin de ta carte
  bancaire, l'adresse du magasin, la date et l'heure ;
- une photo de frigo ou d'étagère montre un coin de chez toi.

Je masque ce que tu veux avant tout commit. Les photos m'arrivent dans la
conversation, en pièce jointe, et jamais directement sur GitHub, où une
photo non masquée serait publique.

**Les enseignes.** Tes tickets viendront de tes magasins, alors que D-0020
vise les enseignes françaises en général. Une dizaine suffit pour un
premier passage ; le corpus s'étendra ensuite à d'autres enseignes.

## Éléments cités

- B-0017@0a10ac17 — le sujet du corpus du banc : des tickets et des photos de produits, relus par toi.
- D-0032@2a2772f0 — ta réponse : les vingt-neuf photos de produits sont approuvées, la source des tickets reste ouverte.
- B-0074@823bf8ed — le sujet nouveau : une dizaine de photos de plusieurs produits à la fois, annotées.
- ADR-0008@c704b862 — la décision du banc d'essai : un corpus dans le dépôt, rejoué contre chaque fournisseur et chaque changement de consigne ; tu choisis les photos qui y entrent.
- ADR-0016@cb634f75 — les trois niveaux d'IA : le téléphone d'abord, le cloud avec la clé de l'utilisateur, l'auto-hébergé plus tard.
- B-0018@81cbe394 — le prototype Flutter, qui envoie une photo de ticket au modèle du téléphone.
- B-0019@7c1b2993 — le prototype Kotlin, de même.
- B-0034@38fb9db7 — la saisie par photo de ticket, en phase 1, dont le modèle se choisit sur le banc.
- D-0020@01f81f81 — ta réponse sur les enseignes : les enseignes françaises en général, pas tes habitudes.
- J-2026-11-08-A@a41da789 — l'entrée du journal qui consigne ton message et ces questions.

## Où regarder

- [ADR-0008](https://github.com/theodubus/JustCook/blob/9106908e811b69a08b1a419ac334efb1301c09b9/memory/decisions/ADR-0008-un-banc-d-essai-de-l-ia-versionne-dans-le-depot-ju.md) :
  la section « Décision ». À vérifier : le corpus y est dans le dépôt, et
  le dernier point dit que tu choisis ce qui y entre.
- [Le README du corpus](https://github.com/theodubus/JustCook/blob/9106908e811b69a08b1a419ac334efb1301c09b9/banc/corpus/README.md) :
  comment une photo et son annotation se rangent, et les crédits des
  photos d'Open Food Facts.

## Options

- **Dans le dépôt public, masquées** (`valider`)
  - Effort : une dizaine de tickets et une dizaine de photos de plusieurs
    produits, envoyés dans la conversation quand tu les as. Je masque et
    j'annote, tu relis chaque photo masquée avant le commit.
  - Risque : faible, si ta relecture est attentive. Une donnée oubliée dans
    un masque serait publique.
  - Peu réversible : une photo publiée reste dans l'historique du dépôt,
    même retirée.
  - Chaque session, et quiconque, peut rejouer le banc.
- **Hors du dépôt public** (`prive`)
  - Effort : le même, plus un lieu. Soit un dépôt privé à toi, que tu
    m'autoriserais à ajouter aux sessions qui en ont besoin ; soit un
    dossier sur ton ordinateur, où le banc tourne déjà (son option
    `--corpus`).
  - Risque : moyen. Une session ne rejoue le banc que si elle a accès à ce
    lieu, et les scores publiés ne se vérifient pas de l'extérieur.
  - ADR-0008 change : une décision nouvelle dit que le corpus a une part
    privée.
  - Réversible : une photo privée peut entrer dans le dépôt plus tard.
- **Un essai ponctuel, rien de gardé** (`ponctuel`)
  - Je compare les fournisseurs une fois, sur des photos envoyées dans la
    conversation ; elles disparaissent avec la session.
  - Risque : élevé. Chaque prototype et chaque choix de modèle te
    redemandera des photos, et aucune mesure ne se compare à la suivante.
    Je le déconseille.
- **Refuser** (`refuser`) : ton texte dit ce que tu veux à la place.

## Conséquences

- **Si tu valides** :
  - B-0017 et B-0074 attendent tes photos ; je les marque « pour toi » ;
  - je masque et j'annote ce que tu envoies, puis je te soumets les photos
    masquées avant de les commiter ;
  - les prototypes (B-0018, B-0019) avancent sans attendre : sur ton
    téléphone, ils photographient un ticket en direct.
- **Avec `prive`** : de même, mais je pose aussi une ADR qui remplace en
  partie ADR-0008, et tu me dis le lieu.
- **Avec `ponctuel`** : B-0017 se clôt sans tickets, et B-0074 est
  abandonné ; le banc ne note que les vingt-neuf photos de produits.
- **Si tu refuses** : je suis ton texte.
- **Sans réponse** : le corpus reste aux vingt-neuf photos de produits, et
  la tâche « ticket » sans entrée.

## Recommandation

Valider. Vérifié : ADR-0008 prévoit le corpus dans le dépôt, et le banc
se rejouera au moins pour les deux prototypes et pour la saisie par
ticket. Supposé : que tu acceptes de publier une dizaine de tickets
masqués et quelques photos de chez toi. Si ce n'est pas le cas, `prive`
garde l'essentiel.

## Réponses possibles

- `valider` — tes photos entrent dans le dépôt public, masquées et relues par toi ; tu les envoies dans la conversation quand tu les as.
- `prive` — tes photos restent hors du dépôt public, dans un lieu que ton texte nomme ; une ADR le dit.
- `ponctuel` — un seul essai sur des photos envoyées dans la conversation, rien de gardé ; B-0074 est abandonné.
- `refuser` — ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
