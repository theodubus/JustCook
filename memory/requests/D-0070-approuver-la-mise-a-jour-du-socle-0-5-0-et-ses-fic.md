<!-- socle: couche=demandes zone=publique -->
# D-0070 — Approuver la mise à jour du socle 0.5.0 et ses fichiers protégés

> date : 2026-12-24 · lu : D-0068@ef82f39f, C-0012@1ac475c0

## Décision demandée

Approuver la mise à jour du socle, de la version 0.3.3 à la version 0.5.0 : les 42 fichiers
protégés listés plus bas, chacun à son empreinte nouvelle. Aucun garde-fou n'est assoupli.

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît le stock de la
cuisine et propose un repas faisable. Il sert aussi de pilote au socle, l'outil qui tient la
mémoire du dépôt, contrôle le travail de l'agent et fait tourner la CI.

**Le chantier.** Le code de ton premier essai est dans main, et le développement est en pause
jusqu'à ton retour, vers le 29 décembre. Ce matin, tu as approuvé la version 0.3.3 du socle.
Deux versions sont sorties depuis, et tu as demandé ce soir de mettre le socle à jour, sans
reprendre les travaux. L'installeur a tourné ; il manque ton accord, puis la fusion.

**La question.** Un fichier du socle ne vaut dans ton dépôt qu'avec ton accord, et la CI
refuse la pull request jusque-là. La mise à jour en change 42 : 39 sont le code du socle, son verrou ou
ses gabarits, les trois autres sont deux modes d'emploi de l'agent et la CI du socle.

Ce qu'elle change pour toi :

1. **Les défauts du socle t'arrivent par un lien.** Je les notais au journal et te les
   signalais au fil de l'eau. Je les note maintenant au backlog, et une commande rend le lien
   d'une issue GitHub déjà remplie, que tu relis et envoies toi-même. Cette issue est
   publique. Tant que tu ne dis pas l'avoir envoyée, elle reste dans ce qui te revient.
2. **La CI du socle ne tourne plus en double.** Elle se lançait deux fois à chaque envoi, pour
   la branche et pour sa pull request. Elle ne juge plus que les pull requests et main ; une
   branche sans pull request n'est plus jugée que par les contrôles de ma machine.
3. **Moins de fausses tâches pour toi.** Une action qui t'attend, mais que quelque chose
   retient encore, ne t'est plus donnée comme à faire.
4. **Une reprise plus sûre.** Fusionner une mise à jour du socle pendant qu'une session attend
   ne bloque plus la session suivante.

Aucune permission de l'agent ne s'élargit : ses réglages dans Claude Code ne changent pas.

## Éléments cités

- `.claude/skills/socle-batch/SKILL.md` sha256:3785d6f712897846
- `.claude/skills/socle-update/SKILL.md` sha256:f27a809f7763292a
- `.github/workflows/socle.yml` sha256:edd84f29f1313563
- `.socle/engine.lock` sha256:17e8be8927f8d9d4
- `.socle/engine/socle/CHANGES.en.md` sha256:c57bbd93399cc61b
- `.socle/engine/socle/CHANGES.md` sha256:378c59d45eef3ae4
- `.socle/engine/socle/FORMAT.md` sha256:6fd8b0f0e79851eb
- `.socle/engine/socle/HELP.en.md` sha256:7cb76f0ce3be4d3b
- `.socle/engine/socle/HELP.md` sha256:e93cfbcb70d908e3
- `.socle/engine/socle/__init__.py` sha256:7ebd3589400f0ac4
- `.socle/engine/socle/adapters/README.md` sha256:0eeed68ea0d2f67e
- `.socle/engine/socle/checks_memory.py` sha256:990978faabca2f24
- `.socle/engine/socle/checks_ratchet.py` sha256:e0da06a33d098876
- `.socle/engine/socle/cli.py` sha256:e0afe552d5769385
- `.socle/engine/socle/consumption.py` sha256:ded0791d3b4a7d40
- `.socle/engine/socle/defects.py` sha256:072e0b7cf36a6f92
- `.socle/engine/socle/handoff.py` sha256:a7d4761e3a2d2fb3
- `.socle/engine/socle/hooks.py` sha256:22c57a01b4473c96
- `.socle/engine/socle/human.py` sha256:72f153a3a7f2fb7f
- `.socle/engine/socle/installer.py` sha256:361e2b6fc1ca56e5
- `.socle/engine/socle/language.py` sha256:3447422b765c97f5
- `.socle/engine/socle/memory.py` sha256:fe68a6f35e2cb397
- `.socle/engine/socle/messages_en.py` sha256:f5540cf2392eb24b
- `.socle/engine/socle/public_copy.py` sha256:85df12330265ef8d
- `.socle/engine/socle/report.py` sha256:b6d19b7721f5cb83
- `.socle/engine/socle/roadmap.py` sha256:ab40f5823cc49eb7
- `.socle/engine/socle/selftest.py` sha256:58304e670114adae
- `.socle/engine/socle/state.py` sha256:18336183383ca7ad
- `.socle/engine/socle/templates/AGENTS.en.md` sha256:2f2fa0aad888a7f7
- `.socle/engine/socle/templates/AGENTS.md` sha256:d16379c44bc9edb0
- `.socle/engine/socle/templates/handoff-steps.en.md` sha256:11e15879f01702b6
- `.socle/engine/socle/templates/handoff-steps.md` sha256:dbf4f2d3511e2237
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.en.md` sha256:6df480ef257f3ee7
- `.socle/engine/socle/templates/skills/socle-batch/SKILL.md` sha256:3785d6f712897846
- `.socle/engine/socle/templates/skills/socle-update/SKILL.en.md` sha256:cce5aa0b26fa906c
- `.socle/engine/socle/templates/skills/socle-update/SKILL.md` sha256:f27a809f7763292a
- `.socle/engine/socle/templates/socle-with-copy.en.yml` sha256:1c77ca12f273ea61
- `.socle/engine/socle/templates/socle-with-copy.yml` sha256:fc09f111cc949621
- `.socle/engine/socle/templates/socle.en.yml` sha256:4799104846fc8533
- `.socle/engine/socle/templates/socle.yml` sha256:81068a4aab296a72
- `.socle/engine/socle/tests_reader.py` sha256:113ea9fbf94989e6
- `.socle/engine/socle/utils.py` sha256:78897a2a2b9bd5cc

Les décisions et les commits d'où vient cette demande :

- D-0068@ef82f39f — ta validation du 24 décembre au matin : la version 0.3.3 du socle et ses 66 fichiers protégés.
- C-0012@1ac475c0 — ta consigne du 22 décembre : l'agent fusionne lui-même sa pull request.
- aea4a41 — le commit du dépôt public du socle qui publie la version 0.3.3, celle du projet aujourd'hui.
- 39aed01 — le commit du dépôt public du socle qui publie la version 0.5.0, celle à approuver.

## Où regarder

- [Les notes de version](https://github.com/theodubus/socle/blob/39aed0122c117f79091498974bbabe0b4f201d8b/socle/CHANGES.md) :
  les dix premières entrées, de « 2026-12-24-j » à « 2026-12-24-a ». La première dit comment
  les défauts du socle te parviennent, « 2026-12-24-g » ce que la CI ne juge plus.
- [Les changements, ligne à ligne](https://github.com/theodubus/socle/compare/aea4a417ead542bb8d6192bf5ce99a7ccdb6a1b5...39aed0122c117f79091498974bbabe0b4f201d8b) :
  entre les deux versions du socle ; à vérifier dans `defects.py`, l'adresse où part l'issue
  et ce qu'elle contient.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché ; un défaut du socle gênerait mon
    travail, pas l'app.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : aucun de ton côté ; je retire la mise à jour de la branche.
  - Risque : faible aussi. La version 0.3.3 marche ; la CI du socle reste jouée en double.
  - Réversible : oui, la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** : je fusionne la pull request une fois la CI verte, et la pause continue
  jusqu'à ton retour. Je ne programme aucune session.
- **Si tu refuses** : la mise à jour est retirée, et le projet garde la version 0.3.3.
- **Sans réponse** : la mise à jour attend, refusée par la CI. Rien d'autre ne l'attend
  pendant la pause ; à ton retour, elle ne retient pas l'app.

## Recommandation

`valider`.

Vérifié : la copie posée dans le projet est identique à celle que publie le dépôt du socle ;
l'installeur n'a changé ni la politique, ni les garde-fous, ni les réglages de Python, de
Kotlin et de Claude Code ; l'app se compile, ses tests et ceux de Python passent avec le socle
neuf.

Vérifié aussi, contre cette version : quatre petits défauts déjà vus y restent, sans gravité.
Je les note comme elle le demande, et t'en donne le lien à la fin de la mise à jour.

Supposé, jusqu'à la CI : qu'elle donne le même résultat que ma machine, et que l'auto-test du
socle, que je n'ai pas lancé ici, y passe.

## Réponses possibles

- `valider` — je consigne ta réponse, j'attends la CI verte et je fusionne la mise à jour.
- `refuser` — je retire la mise à jour de la branche, et le projet garde la version 0.3.3.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
