<!-- socle: couche=demandes zone=publique -->
# D-0038 — Approuver la mise à jour du socle publiée le 22 décembre et ses fichiers protégés

> date : 2026-12-22 · lu : D-0037@d9b09d52, J-2026-11-10-C@02dd534d

## Décision demandée

Approuver la mise à jour du socle à sa publication du 22 décembre : les
fichiers protégés listés plus bas, chacun à son empreinte nouvelle, et la
clé `budgets.".claude/skills/*/SKILL.md".max_bytes`, qui passe de 8000 à
10000.

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît
le stock de la cuisine et propose un repas faisable. Il sert aussi de
pilote au socle, l'outil qui tient la mémoire du dépôt, contrôle le
travail de l'agent et fait tourner la CI.

**Le chantier.** Le 10 novembre, tu as approuvé la version du socle qui
juge deux langages, Python et Kotlin. Sa pull request, la 11, n'a jamais pu
être fusionnée : sa CI échoue sur l'installation de Java, qui réclame un
fichier Gradle que le dépôt n'a pas encore. Le socle a été republié avec
la correction.

**La question.** Tu as demandé cette mise à jour le 22 décembre, sur une
branche qui repart de la pull request 11 et la remplace. L'installeur a
tourné ; un fichier protégé ne vaut qu'avec ton accord, et la CI refuse la
pull request jusque-là.

Ce que la mise à jour change pour toi :

1. **La CI** n'installe Java que si le dépôt a un fichier Gradle, et
   affiche la suite du projet dans son résumé.
2. **Quatre skills nouveaux**, des procédures que l'agent suit : mener un
   lot de tâches, passer la main à une session neuve, tenir une revue de
   cap (un relecteur juge si le projet va vers son but), mettre à jour le
   socle.
3. **Des sessions qui s'enchaînent.** Par défaut, à la fin d'un lot en
   session cloud, l'agent crée et programme lui-même la session suivante,
   au plus deux lots de suite sans message de toi. Tu peux préférer ouvrir
   toi-même chaque session : il suffit de le dire.
4. **La mémoire.** Tes consignes durables ont leur fichier, avec ton texte
   exact. Le backlog distingue besoins, tâches, lots et jalons ; les cinq
   phases y deviennent des jalons.
5. **Les réglages de Claude Code** : une session garde jusqu'à un million
   de jetons de contexte avant de se résumer, contre 400 000 par défaut.
6. **Le contrôle des commandes de l'agent** lit bien plus de formes du
   shell, et refuse par exemple d'effacer le dossier du projet.

La clé des garde-fous : quatre skills du socle pèsent de 9 288 à 9 399
octets, au-dessus du plafond de 8 000 que le projet avait gardé. 10 000 est
la valeur du socle pour un projet neuf. Deux autres budgets changent sans
demander d'accord, parce qu'ils durcissent : le chantier actif baisse de
6 000 à 1 600 octets, et le fichier des consignes reçoit un plafond de
24 000.

## Éléments cités

- D-0037@d9b09d52 — ta validation du 10 novembre : la version précédente du socle et ses 54 fichiers protégés.
- J-2026-11-10-C@02dd534d — l'entrée du journal qui décrit l'échec de la CI sur l'installation de Java.
- 9282040 — le commit du dépôt public du socle d'où vient cette mise à jour.

Les fichiers protégés, chacun à son empreinte nouvelle :

- `.claude/settings.json` sha256:24552811508afc10
- `.claude/skills/socle-batch/SKILL.md` sha256:5b8a0f85e16dfe94
- `.claude/skills/socle-direction-review/SKILL.md` sha256:2331440bd2566078
- `.claude/skills/socle-handoff/SKILL.md` sha256:d55780836cceae44
- `.claude/skills/socle-request/SKILL.md` sha256:8ab3177dcaa1b642
- `.claude/skills/socle-resume/SKILL.md` sha256:efa032342b1a6d9b
- `.claude/skills/socle-review/SKILL.md` sha256:2b367282daa81747
- `.claude/skills/socle-update/SKILL.md` sha256:4bcb4befbbb2ee70
- `.github/workflows/socle-mutation.yml` sha256:b0607c8b70029a9a
- `.github/workflows/socle.yml` sha256:d27389bf0065e272
- `.socle/adapters/kotlin.toml` sha256:6c2dc4be8df202e5
- `.socle/engine.lock` sha256:49d09935b858b92e
- `.socle/engine/socle/CHANGES.en.md` sha256:f5d059eb8e84cec5
- `.socle/engine/socle/CHANGES.md` sha256:2f971a60ef82eaac
- `.socle/engine/socle/FORMAT.md` sha256:d0a86ef2ebb519ff
- `.socle/engine/socle/HELP.en.md` sha256:bdaf77dc42ae53bf
- `.socle/engine/socle/HELP.md` sha256:cb2d575300d6fbe5
- `.socle/engine/socle/adapters/README.md` sha256:ad64f9881e76bed3
- `.socle/engine/socle/adapters/csharp.toml` sha256:040883c6df86141c
- `.socle/engine/socle/adapters/java.toml` sha256:ee5c55e4a8dddb7f
- `.socle/engine/socle/adapters/javascript.toml` sha256:e57e7e10fb61a4ce
- `.socle/engine/socle/adapters/kotlin.toml` sha256:6c2dc4be8df202e5
- `.socle/engine/socle/adapters/php.toml` sha256:60b234a089dde423
- `.socle/engine/socle/adapters/python.toml` sha256:a468c2d3b91e3257
- `.socle/engine/socle/archive.py` sha256:53c842a3a77728a7
- `.socle/engine/socle/branches.py` sha256:874c96ba22db08a1
- `.socle/engine/socle/checks_docs.py` sha256:2ca60578bf4dd4ed
- `.socle/engine/socle/checks_memory.py` sha256:fbbf2985b521bbc9
- `.socle/engine/socle/checks_ratchet.py` sha256:c7f5740ea648d7b5
- `.socle/engine/socle/checks_tests.py` sha256:8266387dc9130290
- `.socle/engine/socle/cli.py` sha256:4f0a49969d27907c
- `.socle/engine/socle/commands.py` sha256:2b0805150e482ad3
- `.socle/engine/socle/config.py` sha256:276b67027dc05aa7
- `.socle/engine/socle/consumption.py` sha256:3666d71ee29b14f0
- `.socle/engine/socle/context.py` sha256:c010fa051a51dfc8
- `.socle/engine/socle/direction.py` sha256:fae27fdb0d5e6bc9
- `.socle/engine/socle/fingerprint.py` sha256:7e31d78a45c31b57
- `.socle/engine/socle/handoff.py` sha256:24d31a8c50bcbf48
- `.socle/engine/socle/hooks.py` sha256:164c256dbd777f04
- `.socle/engine/socle/human.py` sha256:e5f48b7778ee8c33
- `.socle/engine/socle/identifiers.py` sha256:6f00d010cbb9d17d
- `.socle/engine/socle/initialization.py` sha256:eaaecd160ab23b31
- `.socle/engine/socle/installer.py` sha256:e31fabccdee61260
- `.socle/engine/socle/language.py` sha256:8f79256fec95a5df
- `.socle/engine/socle/links.py` sha256:9da081095aaed1b2
- `.socle/engine/socle/memory.py` sha256:be33500a291dc960
- `.socle/engine/socle/messages.py` sha256:5ec872e1216d31ee
- `.socle/engine/socle/messages_en.py` sha256:b9d42d2daae1ca6a
- `.socle/engine/socle/migration.py` sha256:458f9e9680f6fa88
- `.socle/engine/socle/move.py` sha256:16870d89b46cb77e
- `.socle/engine/socle/private.py` sha256:babddd5f11a0de96
- `.socle/engine/socle/readings.py` sha256:1c28d225434c62e7
- `.socle/engine/socle/report.py` sha256:1ebcc91a87d4c92e
- `.socle/engine/socle/requests.py` sha256:219ba72a01cd9daa
- `.socle/engine/socle/review.py` sha256:bafe849ed5edc569
- `.socle/engine/socle/roadmap.py` sha256:2c5c6858980be25d
- `.socle/engine/socle/selftest.py` sha256:ea91a393921a2c24
- `.socle/engine/socle/sessions.py` sha256:fa3521a754b98327
- `.socle/engine/socle/state.py` sha256:8063881dca0ef4c3
- `.socle/engine/socle/templates/AGENTS.en.md` sha256:47790d82c0a51ddc
- `.socle/engine/socle/templates/AGENTS.md` sha256:36c6e8305e7a65b0
- `.socle/engine/socle/templates/guardrails.en.toml` sha256:d5d83b97fac2eb96
- `.socle/engine/socle/templates/guardrails.toml` sha256:31591e6e0b5bbe01
- `.socle/engine/socle/templates/handoff-steps.en.md` sha256:4b69d012834f8fb2
- `.socle/engine/socle/templates/handoff-steps.md` sha256:f466946a894ce75e
- `.socle/engine/socle/templates/initialization.en.md` sha256:b1b5b85f0d0de676
- `.socle/engine/socle/templates/initialization.md` sha256:af914b99244cf639
- `.socle/engine/socle/templates/memory/directives.en.md` sha256:177dee67d8ba926a
- `.socle/engine/socle/templates/memory/directives.md` sha256:157e291de7a043c4
- `.socle/engine/socle/templates/policy.en.toml` sha256:a1b5bfbe6c6267a0
- `.socle/engine/socle/templates/policy.toml` sha256:1a4829594e29590e
- `.socle/engine/socle/templates/questions.en.md` sha256:ae3558afbbf7075e
- `.socle/engine/socle/templates/questions.md` sha256:f55b5f6203da6b96
- `.socle/engine/socle/templates/settings.json` sha256:00fbc70d2b18f8f9
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.en.md` sha256:194ce4f548468c1f
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.md` sha256:5b8a0f85e16dfe94
- `.socle/engine/socle/templates/skills/socle-direction-review/SKILL.en.md` sha256:f05bbb020491bab2
- `.socle/engine/socle/templates/skills/socle-direction-review/SKILL.md` sha256:2331440bd2566078
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.en.md` sha256:8227e9c44dfdf309
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.md` sha256:d55780836cceae44
- `.socle/engine/socle/templates/skills/socle-request/SKILL.en.md` sha256:32dc48a2bcc65858
- `.socle/engine/socle/templates/skills/socle-request/SKILL.md` sha256:8ab3177dcaa1b642
- `.socle/engine/socle/templates/skills/socle-resume/SKILL.en.md` sha256:af2e278c659b9f86
- `.socle/engine/socle/templates/skills/socle-resume/SKILL.md` sha256:efa032342b1a6d9b
- `.socle/engine/socle/templates/skills/socle-review/SKILL.en.md` sha256:54b64ce061757ce6
- `.socle/engine/socle/templates/skills/socle-review/SKILL.md` sha256:2b367282daa81747
- `.socle/engine/socle/templates/skills/socle-update/SKILL.en.md` sha256:e20b419fdb91f2fc
- `.socle/engine/socle/templates/skills/socle-update/SKILL.md` sha256:4bcb4befbbb2ee70
- `.socle/engine/socle/templates/socle.en.yml` sha256:0b3391227a7d6bd6
- `.socle/engine/socle/templates/socle.yml` sha256:0b18bb9700cdf176
- `.socle/engine/socle/tests_reader.py` sha256:bdc0c9693e4ae135
- `.socle/engine/socle/utils.py` sha256:e410b25cc101bda1
- `.socle/engine/socle/verification.py` sha256:1f76035a16cffb4d

## Où regarder

- [Les changements de la branche](https://github.com/theodubus/JustCook/compare/main...claude/gifted-goodall-gquy1n) :
  tous les fichiers, protégés ou non, sauf quatre skills (mener un lot,
  passer la main, poser une demande, reprendre après une limite) et la
  clé. Au-dessus du plafond actuel, ils ne peuvent être poussés qu'avec ta
  réponse ; [leur texte est dans le dépôt du
  socle](https://github.com/theodubus/socle/tree/92820409d5638293f23b332cc40cfc4849ac267b/socle/templates/skills).
- [Les notes de version du socle](https://github.com/theodubus/socle/blob/92820409d5638293f23b332cc40cfc4849ac267b/socle/CHANGES.md) :
  ce que chaque changement fait, la plus récente d'abord.
- [Le skill qui enchaîne les sessions](https://github.com/theodubus/socle/blob/92820409d5638293f23b332cc40cfc4849ac267b/socle/templates/skills/socle-handoff/SKILL.md) :
  à vérifier, ses deux modes et ses bornes.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché ; l'enchaînement
    des sessions change ma façon de travailler, et s'arrête sur un mot.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : je remets les fichiers à leur version du 10 novembre.
  - Risque : la CI reste rouge sur l'installation de Java, donc rien ne se
    fusionne tant que le dépôt n'a pas de fichier Gradle.
  - Réversible : oui, la mise à jour se relance.

## Conséquences

- **Si tu valides** : la CI peut passer au vert ; tu fusionnes la nouvelle
  pull request, et la 11 n'a plus d'objet.
- **Si tu refuses** : la mise à jour est retirée de la branche, et je suis
  ton texte pour la suite.
- **Sans réponse** : la pull request reste ouverte et refusée par la CI ;
  le squelette de l'app attend.

## Recommandation

`valider`. Vérifié : l'installeur n'a changé ni la politique ni
l'adaptateur Python, et la copie de l'adaptateur Kotlin ne diffère de celle
que tu as approuvée que par la condition sur Gradle et son commentaire.
Supposé, jusqu'à la CI de cette branche : que cette condition suffise à la
faire passer.

## Réponses possibles

- `valider` — les fichiers listés sont approuvés à leur empreinte, et le plafond des skills passe à 10000.
- `refuser` — la mise à jour est retirée de la branche ; ton texte dit la suite.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
