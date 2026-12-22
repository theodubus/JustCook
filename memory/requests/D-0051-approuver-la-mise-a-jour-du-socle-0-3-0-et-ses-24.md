<!-- socle: couche=demandes zone=publique -->
# D-0051 — Approuver la mise à jour du socle 0.3.0 et ses 24 fichiers protégés

> date : 2026-12-22 · lu : D-0050@21d3cf30, D-0038@40e7fbe8

## Décision demandée

Approuver la mise à jour du socle, de la publication que tu as validée le
22 décembre à la version 0.3.0 : les 24 fichiers protégés listés plus bas,
chacun à son empreinte nouvelle. Aucun garde-fou n'est assoupli.

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît
le stock de la cuisine et propose un repas faisable. Il sert aussi de
pilote au socle, l'outil qui tient la mémoire du dépôt, contrôle le travail
de l'agent et fait tourner la CI.

**Le chantier.** Le stockage local de l'app est livré et fusionné. Tu as
voulu que cette session, que tu as lancée toi-même, ne fasse que la mise à
jour du socle, et que le travail sur l'app reprenne après. L'installeur a
tourné ; il ne manque que ton accord, puis la CI et la fusion.

**La question.** Un fichier du socle ne vaut dans ton dépôt qu'avec ton
accord, et la CI refuse la pull request jusque-là. La mise à jour en change
24.

Ce qu'elle change pour toi :

1. **Des versions numérotées.** Au démarrage d'une session, le socle regarde
   sur son dépôt public si une version plus récente est sortie, et l'agent
   te le dit en une ligne quand elle vaut la peine. Il ne la lance pas sans
   toi.
2. **« Manuel » ou « auto », pour une fois.** Dire l'un de ces mots à la fin
   d'une session vaut pour cette fois seulement ; ta façon habituelle de
   passer d'une session à l'autre ne change que si tu parles du défaut.
3. **Tes paroles mieux gardées.** Une entrée de la mémoire restée vide,
   parce que l'écriture de son texte a échoué, est maintenant refusée au
   lieu de passer inaperçue.
4. **Le ménage des sessions.** Une session ouverte sans passation archive
   les sessions finies du projet, sauf celles où une réponse de toi est
   attendue.

Deux permissions de l'agent s'élargissent, à regarder de plus près :

- il peut corriger le titre et la description d'une pull request de ce
  dépôt ; la fermer, la rouvrir ou changer sa cible reste refusé ;
- il peut pousser sur sa branche un garde-fou assoupli, si une demande qui
  le nomme attend ta réponse ; la CI reste rouge, donc rien ne se fusionne,
  jusqu'à ce que tu répondes. Avant, il le gardait sur sa machine et tu
  répondais sans pouvoir le lire.

## Éléments cités

- `.claude/skills/socle-handoff/SKILL.md` sha256:19994f63730dfe0a
- `.claude/skills/socle-update/SKILL.md` sha256:3123e42aa5c72341
- `.socle/engine.lock` sha256:ca3490c487ef1293
- `.socle/engine/socle/CHANGES.en.md` sha256:33e78e817da31cbc
- `.socle/engine/socle/CHANGES.md` sha256:8a11988daaa5f3be
- `.socle/engine/socle/FORMAT.md` sha256:a96e2e45363f1fc0
- `.socle/engine/socle/HELP.en.md` sha256:6da0ad8958fe2cae
- `.socle/engine/socle/HELP.md` sha256:991ff7323f2f98ed
- `.socle/engine/socle/__init__.py` sha256:62fb3dddc9ad91d6
- `.socle/engine/socle/checks_memory.py` sha256:ba24b739df9b6a9c
- `.socle/engine/socle/checks_ratchet.py` sha256:3ef7ff2ac4445a8d
- `.socle/engine/socle/cli.py` sha256:62755a593143a308
- `.socle/engine/socle/config.py` sha256:ea34ec2f605a490c
- `.socle/engine/socle/handoff.py` sha256:8010a1aeb5afa5b9
- `.socle/engine/socle/hooks.py` sha256:d2820ca745a5c48e
- `.socle/engine/socle/installer.py` sha256:a6024b7dcbcb9f24
- `.socle/engine/socle/messages_en.py` sha256:8c1895da2b50a79a
- `.socle/engine/socle/selftest.py` sha256:1edd83052cc010ac
- `.socle/engine/socle/state.py` sha256:2d2ec897e6ae86d8
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.en.md` sha256:b7d0b21b7d4103bc
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.md` sha256:19994f63730dfe0a
- `.socle/engine/socle/templates/skills/socle-update/SKILL.en.md` sha256:8489a41d347aa4b8
- `.socle/engine/socle/templates/skills/socle-update/SKILL.md` sha256:3123e42aa5c72341
- `.socle/engine/socle/versions.py` sha256:ccefb919e78e479a

Les décisions d'où vient cette demande :

- D-0050@21d3cf30 — ta parole du 22 décembre : la prochaine session, que tu lances toi-même, met à jour le socle, et le travail reprend après.
- D-0038@40e7fbe8 — ta validation du 22 décembre : la publication précédente du socle et ses 93 fichiers protégés.
- 9282040 — le commit du dépôt public du socle d'où vient la copie que le projet a aujourd'hui.
- fcc7aba — le commit du dépôt public du socle qui publie la version 0.3.0.

## Où regarder

- [Les notes de version](https://github.com/theodubus/socle/blob/fcc7abac824974d42f70587b1f765d6c72cf2aaa/socle/CHANGES.md) :
  les huit premières entrées, de « 2026-12-22-j » à « 2026-12-22-c », disent
  chacune ce qui change et pourquoi ; le reste, tu l'as déjà.
- [Les changements, ligne à ligne](https://github.com/theodubus/socle/compare/92820409d5638293f23b332cc40cfc4849ac267b...fcc7abac824974d42f70587b1f765d6c72cf2aaa) :
  entre les deux publications du socle ; à vérifier dans `hooks.py`, les deux
  permissions élargies.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché ; un défaut du socle
    gênerait mon travail, pas l'app.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : je remets les fichiers de la publication précédente.
  - Risque : aucun aujourd'hui ; l'écart avec le socle grandit, et une mise à
    jour plus tardive sera plus longue à lire.
  - Réversible : oui, la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** : la CI peut passer au vert, je fusionne la pull request
  de la mise à jour, et le travail sur l'app reprend par le référentiel
  d'aliments.
- **Si tu refuses** : la mise à jour est retirée de la branche, et le travail
  sur l'app reprend de même.
- **Sans réponse** : la mise à jour reste en attente, refusée par la CI. Elle
  ne bloque pas l'app : si le travail doit reprendre avant, je la retire de
  la branche, comme tu l'as demandé le 22 décembre pour toute mise à jour du
  socle qui traîne.

## Recommandation

`valider`.

Vérifié : la copie posée dans le projet est identique à celle que publie le
dépôt du socle ; l'installeur n'a changé ni la politique, ni les garde-fous,
ni les réglages de Python et de Kotlin ; les contrôles du socle et les tests
Python passent, hors ce qui attend ta réponse.

Supposé, jusqu'à la CI : que l'app se compile et que ses tests passent comme
avant. Aucun de ses fichiers ne change, mais je n'ai pas pu la construire
dans cette session, dont le réseau refuse le site d'où vient le kit Android.

## Réponses possibles

- `valider` — les 24 fichiers listés sont approuvés à leur empreinte ; je fusionne une fois la CI verte.
- `refuser` — la mise à jour est retirée de la branche ; ton texte dit la suite.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
