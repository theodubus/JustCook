<!-- socle: couche=demandes zone=publique -->
# D-0071 — Approuver la mise à jour du socle 0.6.0 et ses fichiers protégés

> date : 2026-12-26 · lu : D-0070@9eec4daf, C-0012@1ac475c0

## Décision demandée

Approuver la mise à jour du socle, de la version 0.5.0 à la version 0.6.0 : les 31 fichiers
protégés listés plus bas, chacun à son empreinte nouvelle. Elle élargit un droit de l'agent :
fusionner sa pull request sans que Claude Code le vérifie (point 1).

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît le stock de la
cuisine et propose un repas faisable. Il sert aussi de pilote au socle, l'outil qui tient la
mémoire du dépôt, contrôle le travail de l'agent et fait tourner la CI.

**Le chantier.** Le code de ton premier essai est dans main, et le développement est en pause
jusqu'à ton retour, vers le 29 décembre. Tu as approuvé la version 0.5.0 du socle le
24 décembre. La 0.6.0 est sortie ce matin, et tu as demandé de mettre le socle à jour, sans
finir la pause. L'installeur a tourné ; il manque ton accord, puis la fusion.

**La question.** Un fichier du socle ne vaut dans ton dépôt qu'avec ton accord, et la CI
refuse la pull request jusque-là. La mise à jour en change 31 : 29 sont le code du socle, son
verrou ou ses gabarits, les deux autres sont des modes d'emploi de l'agent.

Ce qu'elle change pour toi :

1. **Je fusionne ma pull request sans second contrôle de Claude Code.** Tu m'as autorisé à
   fusionner la mienne. En mode automatique, Claude Code juge quand même chaque fusion et,
   disent les notes, la refuse parfois. Un hook du socle, un script lancé avant chaque commande,
   l'autorise maintenant à sa place, si tout est réuni : ta politique le permet, la commande
   est exactement celle prévue, le commit a été poussé depuis cette session, et GitHub dit
   tous ses contrôles réussis. Le hook ne vérifie ni que la revue est faite, ni qu'aucune
   demande n'attend ta réponse : là-dessus, tu te fies à moi. Pour reprendre la fusion, tu
   retires la ligne `tools` de `.socle/policy.toml`.
2. **Les quatre défauts que tu as envoyés sont corrigés** : un test juste refusé, une section
   d'`AGENTS.md` posée en double, une consigne levée dont l'empreinte changeait, et un
   avertissement Kotlin sans objet.
3. **Moins de choses te reviennent.** Un défaut du socle déjà envoyé ne t'est plus redonné, et
   une branche que le backlog dit gardée non plus, comme celle de l'app d'essai.
4. **Une parole qui ne vaut que pour une session n'est plus gardée comme règle durable.**

## Éléments cités

- `.claude/skills/socle-batch/SKILL.md` sha256:7c81c137b2188cd9
- `.claude/skills/socle-request/SKILL.md` sha256:59f5708231508fa0
- `.socle/engine.lock` sha256:4dba58fe36e29802
- `.socle/engine/socle/CHANGES.en.md` sha256:2771ab50825fe01c
- `.socle/engine/socle/CHANGES.md` sha256:db109328b7e659ca
- `.socle/engine/socle/FORMAT.md` sha256:80244669249896fe
- `.socle/engine/socle/HELP.en.md` sha256:8cdf017484fa2840
- `.socle/engine/socle/HELP.md` sha256:bd9d707be50b3112
- `.socle/engine/socle/__init__.py` sha256:db100fe262885809
- `.socle/engine/socle/adapters/README.md` sha256:cd8bb2dd01e79629
- `.socle/engine/socle/branches.py` sha256:ecda5b3dfaada832
- `.socle/engine/socle/checks_memory.py` sha256:d447bc8d7a80716a
- `.socle/engine/socle/cli.py` sha256:b9d9de7a44e4c017
- `.socle/engine/socle/config.py` sha256:1a133d58b96accdf
- `.socle/engine/socle/defects.py` sha256:b319302566a8f23a
- `.socle/engine/socle/handoff.py` sha256:5195aa4048fedf48
- `.socle/engine/socle/hooks.py` sha256:90e6fb45f98bc349
- `.socle/engine/socle/human.py` sha256:0b998ab46da9eb58
- `.socle/engine/socle/installer.py` sha256:cd42438e5b6060bc
- `.socle/engine/socle/memory.py` sha256:c30901225ad3eaf6
- `.socle/engine/socle/messages_en.py` sha256:59a3148db70560df
- `.socle/engine/socle/selftest.py` sha256:7a1c080ac26e0ac9
- `.socle/engine/socle/state.py` sha256:75e9a77b8db244d7
- `.socle/engine/socle/templates/AGENTS.en.md` sha256:231b8a8adb1d186a
- `.socle/engine/socle/templates/AGENTS.md` sha256:cba4431d455d486a
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.en.md` sha256:9944806e3881688c
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.md` sha256:7c81c137b2188cd9
- `.socle/engine/socle/templates/skills/socle-request/SKILL.en.md` sha256:d223b8bb0243c2bf
- `.socle/engine/socle/templates/skills/socle-request/SKILL.md` sha256:59f5708231508fa0
- `.socle/engine/socle/tests_reader.py` sha256:d8e7f246181b8285
- `.socle/engine/socle/versions.py` sha256:7044a04f0f7acc7c

Les décisions et les commits d'où vient cette demande :

- D-0070@9eec4daf — ta validation du 24 décembre : la version 0.5.0 du socle et ses 42 fichiers protégés.
- C-0012@1ac475c0 — ta consigne du 22 décembre : l'agent fusionne lui-même sa pull request.
- 39aed01 — le commit du dépôt public du socle qui publie la version 0.5.0, celle du projet aujourd'hui.
- 7987a64 — le commit du dépôt public du socle qui publie la version 0.6.0, celle à approuver.

## Où regarder

- [Les notes de version](https://github.com/theodubus/socle/blob/7987a645b774c76504fb7e45d4ae7c78e8a87775/socle/CHANGES.md) :
  les treize premières entrées, de « 2026-12-26-e » à « 2026-12-24-k ». La première est celle
  de la fusion, la seule qui touche à un droit de l'agent.
- [Les changements, ligne à ligne](https://github.com/theodubus/socle/compare/39aed0122c117f79091498974bbabe0b4f201d8b...7987a645b774c76504fb7e45d4ae7c78e8a87775) :
  entre les deux versions du socle ; à vérifier, les conditions de la fusion : `fusion_autorisee`
  dans `hooks.py`, et `controles_reussis` dans `state.py`.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché. Sur la fusion, un garde de moins ; la
    CI du socle verte reste exigée par GitHub sur main, et une fusion s'annule par un commit.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : aucun de ton côté ; je retire la mise à jour de la branche.
  - Risque : faible aussi. La version 0.5.0 marche ; les quatre défauts y restent.
  - Réversible : oui, la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** : je fusionne la pull request une fois la CI verte, et la pause continue
  jusqu'à ton retour. Je ne programme aucune session.
- **Si tu refuses** : la mise à jour est retirée, et le projet garde la version 0.5.0.
- **Sans réponse** : la mise à jour attend, refusée par la CI. Rien d'autre ne l'attend
  pendant la pause ; à ton retour, elle ne retient pas l'app.

## Recommandation

`valider`.

Vérifié : la copie posée dans le projet est identique à celle que publie le dépôt du socle ;
l'installeur n'a changé ni la politique, ni les garde-fous, ni les réglages de Python, de
Kotlin, de Claude Code et de la CI ; l'app se compile, ses tests et ceux de Python passent avec
le socle neuf ; les quatre défauts, rejoués sur cette version, n'y sont plus.

Vérifié par lecture du code seulement : les conditions de la fusion autorisée par le hook.

Supposé, jusqu'à la CI : qu'elle donne le même résultat que ma machine, et que l'auto-test du
socle, que je n'ai pas lancé ici, y passe.

## Réponses possibles

- `valider` — je consigne ta réponse, j'attends la CI verte et je fusionne la mise à jour.
- `refuser` — je retire la mise à jour de la branche, et le projet garde la version 0.5.0.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
