<!-- socle: couche=demandes zone=publique -->
# D-0073 — Approuver la mise à jour du socle 0.7.0 et ses fichiers protégés

> date : 2026-12-28 · lu : D-0071@fc752b76, D-0067@7f4b8911, C-0012@1ac475c0

## Décision demandée

Approuver la mise à jour du socle, de la version 0.6.0 à la version 0.7.0 : les 37 fichiers
protégés listés plus bas, chacun à son empreinte nouvelle. Elle laisse un peu plus de latitude à
l'agent, sur la fusion et pendant qu'il attend ta réponse (points 1 et 2).

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît le stock de la
cuisine et propose un repas faisable. Il sert aussi de pilote au socle, l'outil qui tient la
mémoire du dépôt, contrôle le travail de l'agent et fait tourner la CI.

**Le chantier.** Le code de ton premier essai est dans main, et le développement est en pause
jusqu'à ton retour. Tu as approuvé la version 0.6.0 du socle le 26 décembre. La 0.7.0 est sortie
le 28 décembre au soir, et tu as demandé de mettre le socle à jour, sans finir la pause.
L'installeur a tourné ; il manque ton accord, puis la fusion.

**La question.** Un fichier du socle ne vaut dans ton dépôt qu'avec ton accord, et la CI
refuse la pull request jusque-là. La mise à jour en change 37 : 35 sont le code du socle, son
verrou, ses gabarits ou sa documentation, les deux autres sont des modes d'emploi de l'agent.

Ce qu'elle change pour toi :

1. **La fusion : un contrôle sauté ne la retient plus.** Tu m'as autorisé à fusionner ma pull
   request, et un hook du socle, un script lancé avant chaque commande, le permet sans que Claude
   Code le vérifie, si GitHub dit tous les contrôles réussis. Désormais, un travail de la CI que
   sa propre condition a fait sauter ne compte plus contre la fusion, si un autre a réussi. Un
   échec, une annulation ou un contrôle en cours la retiennent toujours. Sur JustCook, aucun
   travail n'est sauté aujourd'hui : rien n'y change pour l'instant.
2. **Une question pour toi ne m'arrête plus.** Je continue ce qui n'en dépend pas, et je
   m'arrête quand tout le reste attend ta réponse. Un test qu'une demande nomme peut aussi être
   changé et poussé avant ta réponse : la CI le refuse jusque-là, donc rien n'entre dans main.
   La pause, elle, tient toujours : elle interdit de commencer un besoin de l'app.
3. **Une nouvelle version du socle s'annonce à chaque récap**, sur une ligne, jusqu'à ce que tu
   la lances ou que tu l'écartes. Avant, je la disais une seule fois.
4. **Un défaut du socle déjà reçu ne t'est plus redemandé** : la fin de tour me le refuse.
5. **Le guide est réduit à tes gestes.** Le détail passe dans deux textes nouveaux, le
   fonctionnement et la référence.
6. **Le rangement de tes sessions cloud remonte plus loin** : quand je cherche les sessions
   finies de JustCook à archiver, je lis plus de pages de la liste de ton compte, où sont aussi
   celles de tes autres projets. Je n'archive que celles de JustCook.

## Éléments cités

- `.claude/skills/socle-direction-review/SKILL.md` sha256:7c9436a070dbe0da
- `.claude/skills/socle-request/SKILL.md` sha256:d038dd232c4cbda7
- `.socle/engine.lock` sha256:5894d5d4bd2ebcce
- `.socle/engine/socle/CHANGES.en.md` sha256:e97295ad69396121
- `.socle/engine/socle/CHANGES.md` sha256:2a686b2e844fd7a0
- `.socle/engine/socle/FORMAT.md` sha256:82bd19b1a3d65316
- `.socle/engine/socle/HELP.en.md` sha256:e0ead8d65fc5cd12
- `.socle/engine/socle/HELP.md` sha256:99de133a3fc5c646
- `.socle/engine/socle/HOW-IT-WORKS.en.md` sha256:c7e355ebb577214e
- `.socle/engine/socle/HOW-IT-WORKS.md` sha256:aeac620bc3f9d8b9
- `.socle/engine/socle/REFERENCE.en.md` sha256:e85742b20751da3a
- `.socle/engine/socle/REFERENCE.md` sha256:1e21d7b344037880
- `.socle/engine/socle/__init__.py` sha256:6008ce80b665154a
- `.socle/engine/socle/adapters/README.md` sha256:7be90470a8b8ecc6
- `.socle/engine/socle/checks_tests.py` sha256:1242bccbacb36a7e
- `.socle/engine/socle/cli.py` sha256:a2a65c9797492335
- `.socle/engine/socle/defects.py` sha256:96d1189eb517fdc5
- `.socle/engine/socle/direction.py` sha256:7ff6c3f343f21858
- `.socle/engine/socle/handoff.py` sha256:fb07543acd81a759
- `.socle/engine/socle/hooks.py` sha256:94a2e8926bacf1f3
- `.socle/engine/socle/installer.py` sha256:792175b843e25ddf
- `.socle/engine/socle/language.py` sha256:5d2f0a9d6012b6ea
- `.socle/engine/socle/memory.py` sha256:1d3233246c64f67c
- `.socle/engine/socle/messages_en.py` sha256:47933e8d8ac75e40
- `.socle/engine/socle/public_copy.py` sha256:4b9360c890be0f27
- `.socle/engine/socle/selftest.py` sha256:4a56c4195b4577ff
- `.socle/engine/socle/sessions.py` sha256:1229df88ced830a2
- `.socle/engine/socle/state.py` sha256:27671cea08079a03
- `.socle/engine/socle/templates/AGENTS.en.md` sha256:9476e50476f57fec
- `.socle/engine/socle/templates/AGENTS.md` sha256:db4429db27ff9473
- `.socle/engine/socle/templates/handoff-steps.en.md` sha256:6c4428fa1b61c652
- `.socle/engine/socle/templates/handoff-steps.md` sha256:5d6693daf99ba7a9
- `.socle/engine/socle/templates/skills/socle-direction-review/SKILL.en.md` sha256:ae64a0ca7bb02337
- `.socle/engine/socle/templates/skills/socle-direction-review/SKILL.md` sha256:7c9436a070dbe0da
- `.socle/engine/socle/templates/skills/socle-request/SKILL.en.md` sha256:a9abdf7ae4dc5320
- `.socle/engine/socle/templates/skills/socle-request/SKILL.md` sha256:d038dd232c4cbda7
- `.socle/engine/socle/versions.py` sha256:a89460a86f85f985

Les décisions et les commits d'où vient cette demande :

- D-0071@fc752b76 — ta validation du 26 décembre : la version 0.6.0 du socle et ses 31 fichiers protégés.
- D-0067@7f4b8911 — ta décision du 23 décembre : le développement en pause jusqu'à ton retour.
- C-0012@1ac475c0 — ta consigne du 22 décembre : l'agent fusionne lui-même sa pull request.
- 7987a64 — le commit du dépôt public du socle qui publie la version 0.6.0, celle du projet aujourd'hui.
- 13d5514 — le commit du dépôt public du socle qui publie la version 0.7.0, celle à approuver.

## Où regarder

- [Les notes de version](https://github.com/theodubus/socle/blob/13d5514107d847c108728e6699e5411d1f52131d/socle/CHANGES.md) :
  les sept premières entrées, de « 2026-12-28-g » à « 2026-12-28-a ». Celle de la fusion est
  « 2026-12-28-f ».
- [Les changements, ligne à ligne](https://github.com/theodubus/socle/compare/7987a645b774c76504fb7e45d4ae7c78e8a87775...13d5514107d847c108728e6699e5411d1f52131d) :
  entre les deux versions du socle ; à vérifier, les conditions de la fusion :
  `controles_reussis` dans `state.py`, et `fusion_autorisee` dans `hooks.py`.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché. GitHub exige toujours la CI du socle
    verte sur main, et une fusion s'annule par un commit.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : aucun de ton côté ; je retire la mise à jour de la branche.
  - Risque : faible aussi. La version 0.6.0 marche, et aucun défaut connu n'y gêne JustCook.
  - Réversible : oui, la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** : je fusionne la pull request une fois la CI verte, et la pause continue
  jusqu'à ton retour. Je ne programme aucune session.
- **Si tu refuses** : la mise à jour est retirée, et le projet garde la version 0.6.0.
- **Sans réponse** : la mise à jour attend, refusée par la CI. Rien d'autre ne l'attend
  pendant la pause ; à ton retour, elle ne retient pas l'app.

## Recommandation

`valider`.

Vérifié : la copie posée dans le projet est identique à celle que publie le dépôt du socle ;
l'installeur n'a changé ni la politique, ni les garde-fous, ni les réglages de Python, de
Kotlin, de Claude Code et de la CI ; l'app se compile, ses tests et ceux de Python passent avec
le socle neuf ; aucun contrôle n'est sauté sur le dernier commit de main.

Vérifié par lecture du code seulement : les conditions de la fusion autorisée par le hook, et
le reste du code changé.

Supposé, jusqu'à la CI : qu'elle donne le même résultat que ma machine, et que l'auto-test du
socle, que je n'ai pas lancé ici, y passe.

## Réponses possibles

- `valider` — je consigne ta réponse, j'attends la CI verte et je fusionne la mise à jour.
- `refuser` — je retire la mise à jour de la branche, et le projet garde la version 0.6.0.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
