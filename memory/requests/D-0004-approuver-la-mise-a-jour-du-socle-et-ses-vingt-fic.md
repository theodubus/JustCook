<!-- socle: couche=demandes zone=publique -->
# D-0004 — Approuver la mise à jour du socle et ses vingt fichiers protégés

> date : 2026-10-31 · lu : D-0003@b40f242a, D-0005@8aa37097, ADR-0001@5fbc3147, ADR-0002@d29ac694, ADR-0003@9b4e7d0b, D-0001@6ae98e8d

## Décision demandée

Valider la mise à jour du socle depuis la branche main de theodubus/memory,
c'est-à-dire les vingt fichiers protégés qu'elle change, chacun à
l'empreinte nouvelle listée plus bas.

## Contexte

Tu m'as demandé de mettre à jour le socle de JustCook depuis la branche
main de theodubus/memory, où tu venais de fusionner le correctif (la pull
request 14 de ce dépôt). J'ai cloné son moteur à neuf et relancé
l'installeur, qui met à jour sans écraser le projet : la politique,
l'adaptateur et les garde-fous sont conservés tels quels. La version reste
0.1.0, mais le moteur change, et vingt fichiers protégés avec lui. Je ne
peux pas les commiter sans ta validation : c'est l'objet de cette demande.
Rien de la mise à jour n'est encore commité ; les fichiers changés
attendent dans mon arbre de travail.

Ce que la mise à jour change :

1. **Les réponses de base, les mêmes dans toute demande** : `valider` (la
   recommandation), `refuser` et `contexte-insuffisant` ; une demande de
   choix y ajoute ses options ; un synonyme d'une réponse de base
   (`approuver`, `accepter`, `oui`, `ok`, `rejeter`, `non`…) est refusé.
   Ici, seule D-0003 était en attente, et le contrôle la refusait : tu y as
   répondu dans le même message, sa réponse est consignée, et la demande qui
   la remplace (D-0005) suit le nouveau contrat. Les demandes déjà répondues
   restent gelées telles quelles.
2. **Le widget de questions de l'agent est refusé par le hook** : le hook
   de Claude Code intercepte désormais aussi cet outil, et renvoie vers une
   demande dont le lien se donne dans la conversation. C'est ta consigne de
   ce matin, mise dans le socle.
3. **Les questions de départ de `socle init`** suivent la règle :
   `valider` applique tous les défauts, `refuser` laisse chaque question
   ouverte au backlog. Sans effet sur D-0001, déjà répondue.
4. **Les décisions** : memory/decisions devient « le seul registre des
   décisions du projet », dans le gabarit des instructions et dans la
   section du socle de notre AGENTS.md, régénérée (ce fichier n'est pas
   protégé). C'est la réponse que tu attendais pour ADR-0001.
5. **Le guide, le format, le skill des demandes** (et leurs versions
   anglaises), les messages anglais et l'auto-test suivent ces règles.
6. **Le verrou du moteur** prend l'empreinte du nouveau moteur, toujours
   sur 85 fichiers et au format 3 de la mémoire.

## Éléments cités

- D-0003@b40f242a — ta demande sur l'architecture, répondue dans ce même message, que le nouveau contrat refusait.
- D-0005@8aa37097 — la demande qui remplace D-0003 et réexplique ADR-0002 et ADR-0003.
- D-0001@6ae98e8d — les questions de départ, déjà répondues, que la mise à jour ne touche pas.
- ADR-0001@5fbc3147 — la décision sur l'emplacement de la documentation, que la règle du point 4 tranche.
- La pull request 14 de theodubus/memory — le correctif du socle que tu as fusionné sur sa branche main.

Les vingt fichiers protégés changés, avec l'empreinte nouvelle que le
contrôle cherche dans cette demande validée :

- `.claude/settings.json` — sha256:c5bf42137e4fe404 — les hooks de Claude Code, qui interceptent maintenant le widget de questions.
- `.claude/skills/socle-request/SKILL.md` — sha256:09f8209b23e0ade8 — le skill des demandes, avec les réponses de base.
- `.socle/engine.lock` — sha256:a6c5ca43e9e15650 — le verrou du moteur, à sa nouvelle empreinte.
- `.socle/engine/socle/FORMAT.md` — sha256:a764b30154a163c0 — le format de la mémoire, section des demandes.
- `.socle/engine/socle/HELP.en.md` — sha256:05f8c29f4e36f7f5 — le guide de l'humain, en anglais.
- `.socle/engine/socle/HELP.md` — sha256:004ac9682b002f8f — le guide de l'humain, en français.
- `.socle/engine/socle/hooks.py` — sha256:c68d819c9d0093ed — les hooks du moteur, qui refusent le widget de questions.
- `.socle/engine/socle/language.py` — sha256:828a4e09a9be290f — les mots du format, dont la liste des synonymes refusés.
- `.socle/engine/socle/messages_en.py` — sha256:231a9daa5ec0d7cd — les messages du moteur, en anglais.
- `.socle/engine/socle/requests.py` — sha256:e39ede6cabe26eaf — le contrôle des demandes, qui exige les réponses de base.
- `.socle/engine/socle/selftest.py` — sha256:33f66dd8bffd17d6 — l'auto-test du socle, avec les cas nouveaux.
- `.socle/engine/socle/templates/AGENTS.en.md` — sha256:9a62642c9856feb7 — le gabarit anglais de la section du socle des instructions.
- `.socle/engine/socle/templates/AGENTS.md` — sha256:604bfbf8c86c616b — le gabarit français de la section du socle des instructions.
- `.socle/engine/socle/templates/request.en.md` — sha256:cc7522293ec3c431 — le gabarit anglais d'une demande.
- `.socle/engine/socle/templates/request.md` — sha256:4887fc2f541a03c6 — le gabarit français d'une demande.
- `.socle/engine/socle/templates/settings.json` — sha256:c5bf42137e4fe404 — le gabarit des hooks de Claude Code, identique au fichier posé.
- `.socle/engine/socle/templates/skills/socle-request/SKILL.en.md` — sha256:d4c857bac1770052 — le gabarit anglais du skill des demandes.
- `.socle/engine/socle/templates/skills/socle-request/SKILL.md` — sha256:09f8209b23e0ade8 — le gabarit français du skill des demandes, identique au fichier posé.
- `.socle/engine/socle/templates/starting-questions.en.md` — sha256:93645f88530b04d6 — le gabarit anglais des questions de départ.
- `.socle/engine/socle/templates/starting-questions.md` — sha256:1fb5272b17a95453 — le gabarit français des questions de départ.

## Où regarder

- Le correctif, avec son diff complet :
  [la pull request 14 de theodubus/memory](https://github.com/theodubus/memory/pull/14).
  À vérifier : que c'est bien la version que tu veux dans JustCook.
- Les instructions de JustCook telles que la mise à jour les régénère :
  la section du socle d'AGENTS.md, sur la branche de travail une fois la
  mise à jour commitée ; d'ici là, le point 4 ci-dessus en donne le seul
  changement de fond.

## Options

- **Valider** : effort nul ; risque faible, l'auto-test du nouveau moteur
  passe (122 cas) et tous les autres contrôles aussi ; réversible, en
  réinstallant l'ancienne version du moteur, ce qui demanderait une autre
  validation.
- **Refuser** : les vingt fichiers reviennent à leur version d'avant et
  rien de la mise à jour n'est commité ; les demandes nouvelles suivent
  quand même les réponses de base, que l'ancien moteur accepte aussi.

## Conséquences

Si tu valides, je consigne ta réponse mot pour mot, je commite la mise à
jour avec cette demande pour preuve, je vérifie que `verify --fast` passe,
je pousse sur ma branche de travail et j'ouvre la pull request vers main,
sans la fusionner. Si tu refuses, je remets les vingt fichiers à leur
version d'avant, et la pull request n'est pas ouverte. Sans réponse, les
fichiers restent changés dans mon arbre de travail, non commités, et rien de
la mise à jour ne part.

## Recommandation

Valider. Vérifié : après l'installation, le seul contrôle en échec est
celui des fichiers protégés, qui attend cette demande ; l'auto-test du
nouveau moteur passe en entier. Supposé : que le moteur de main est la
version que tu voulais, ce que seule ta relecture du correctif établit.

## Réponses possibles

- `valider` — les vingt fichiers protégés sont validés à leur empreinte nouvelle ; je commite la mise à jour, je pousse et j'ouvre la pull request vers main.
- `refuser` — la mise à jour est annulée ; les fichiers reviennent à leur version d'avant.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
