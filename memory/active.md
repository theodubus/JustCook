<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

Questions de départ (D-0001), puis planification à la main depuis le
cadrage, sur la branche `ccr-25ca98f8-5demnw`.

Consigne de Théo pour ce chantier, texte exact :

« D'abord les questions de départ de D-0001 : pose-les-moi une par une, avec
leur réponse par défaut, et consigne chaque réponse mot pour mot. Pour la
question 6 : le cadrage est un artifact Claude, exporté en Markdown, et
l'export a perdu ce qui y était intégré (la roadmap, le schéma
d'architecture). L'original :
https://claude.ai/artifact/7hzyYWkv3qMUG7sb84DFYx#a63555a8-6c5b. Lis-le, et
archive à côté du cadrage ce que l'export avait perdu.

Ensuite la planification, à la main, depuis le cadrage. Pars des faits
supposés et des sujets que l'initialisation a posés : complète-les et
ordonne-les, n'en duplique aucun. Une spécification courte, puis une
architecture courte, dans la documentation du projet ; chaque choix en ADR,
chaque question ouverte en demande, chaque tâche en sujet du backlog avec
ses critères d'acceptation et ce qu'elle attend (après), groupées en jalons
(forme : jalon). Tu me soumets la spécification, puis l'architecture, puis
l'ordre des jalons ; j'approuve en séance, et tu consignes mon approbation. »

Consigne de Théo, valable au-delà de ce tour, texte exact (donnée en
réponse au widget qui lui soumettait la spécification) :

« Ne me pose pas de question comme ça, tu écris une demande et tu m'envoie
le lien dans le chat, comme ça moi je lis le contexte et je te reponds,
c'est illisible en texte brut dans un widget »

Donc : aucune question par widget ; chaque approbation se soumet par une
demande poussée, dont le lien se donne dans la conversation, et sa réponse
se relaie mot pour mot (`socle answer --relayed`).

Consigne de Théo pour la mise à jour du socle, extraits exacts : « Mets à
jour le socle de ce dépôt depuis la branche main de theodubus/memory, puis
ouvre une pull request vers main, sans la fusionner. » ; « Je n'ai pas de
terminal pour socle approve. » ; « Je réponds dans la conversation ;
consigne ma réponse. » ; « Ne pousse rien sur main. »

## Prochaines étapes

- Fait : D-0001 (J-2026-10-31-D), schémas du cadrage archivés
  (J-2026-10-31-E), spécification approuvée par D-0002 (J-2026-10-31-G),
  D-0003 répondue : dix ADR acceptées (J-2026-10-31-H).
- En attente de Théo : D-0004, les vingt fichiers protégés de la mise à
  jour du socle ; D-0005, ADR-0002 et ADR-0003 réexpliquées.
- La mise à jour attend dans un stash local (« mise-a-jour-socle-en-attente-
  de-D-0004 ») : les contrôles de fin de tour refusent des fichiers protégés
  changés sans validation. Si le conteneur l'a perdu, la refaire : clone
  neuf de la branche main de theodubus/memory dans /tmp/socle, puis
  l'installeur ; les empreintes doivent redonner celles de D-0004.
- Après D-0004 validée : sortir le stash, commiter la mise à jour,
  `verify --fast`, pousser, ouvrir la pull request vers main sans la
  fusionner.
- Après D-0005 : une demande par question ouverte, le backlog en jalons,
  l'ordre des jalons soumis par une demande.
