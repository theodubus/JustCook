<!-- socle: couche=demandes zone=publique -->
# D-0068 — Approuver la mise à jour du socle 0.3.3 et ses fichiers protégés

> date : 2026-12-24 · origine : B-0090@a114f4e9 · lu : D-0067@7f4b8911, D-0051@4f8b7d66, C-0012@1ac475c0

## Décision demandée

Approuver la mise à jour du socle, de la version 0.3.0 à la version 0.3.3 : les 66 fichiers
protégés listés plus bas, chacun à son empreinte nouvelle. Aucun garde-fou n'est assoupli.

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android : il connaît le stock de la
cuisine et propose un repas faisable. Il sert aussi de pilote au socle, l'outil qui tient la
mémoire du dépôt, contrôle le travail de l'agent et fait tourner la CI.

**Le chantier.** Le code de ton premier essai est dans main, et le développement est en pause
jusqu'à ton retour, vers le 29 décembre. Le 23 décembre, tu as voulu une seule chose avant
cette pause : mettre à jour le socle, une fois publiée la version qui corrige un défaut. Tu
as dit de le faire aujourd'hui. L'installeur a tourné ; il manque ton accord, puis la fusion.

**La question.** Un fichier du socle ne vaut dans ton dépôt qu'avec ton accord, et la CI
refuse la pull request jusque-là. La mise à jour en change 66, dont 61 sont le code du socle
lui-même ou ses gabarits.

Ce qu'elle change pour toi :

1. **Le défaut de la pull request 26 est corrigé.** Un correctif doit livrer un test qui
   échoue sans lui. Seule la CI le vérifiait, donc trop tard : tu avais dû m'autoriser à
   republier la branche. Le contrôle se fait maintenant avant l'envoi. Et si un tel commit
   part quand même, une demande que tu valides suffit à le débloquer.
2. **Une CI plus courte.** Un envoi plus récent annule les contrôles du précédent, et le
   socle ne se teste plus lui-même à chaque envoi, seulement quand il a changé et sur main.
3. **La mémoire privée disparaît du socle.** JustCook ne s'en servait pas.
4. **Moins de messages répétés.** Un échec que je t'ai déjà dit ne me fait plus te le redire
   à chaque tour.

Trois permissions de l'agent s'élargissent, à regarder de plus près :

- **la fusion est autorisée d'avance** dans les réglages de Claude Code, pour ce dépôt et
  cette seule commande : l'application ne te demandera plus de la confirmer. Tu m'avais déjà
  donné le droit de fusionner mes pull requests le 22 décembre ; le socle vérifie toujours
  que c'est bien la mienne ;
- **je peux demander à GitHub de fusionner seul** ma pull request, une fois ses contrôles
  verts. C'est sans effet aujourd'hui : ce réglage est coupé sur ton dépôt ;
- **je peux défaire une mise à jour du socle jamais envoyée**, donc que tu n'as pas pu lire.

## Éléments cités

- `.claude/settings.json` sha256:07da1a275409d87d
- `.claude/skills/socle-handoff/SKILL.md` sha256:47a12a8bf74902a6
- `.claude/skills/socle-private-memory/SKILL.md` supprimé
- `.claude/skills/socle-update/SKILL.md` sha256:0c4dc5fbf9ec16d1
- `.github/workflows/socle.yml` sha256:d5c8d3eed345b1ee
- `.socle/engine.lock` sha256:7a89464f7c3d24af
- `.socle/engine/socle/CHANGES.en.md` sha256:c2c5e3bb25309c0c
- `.socle/engine/socle/CHANGES.md` sha256:2cd5613df0541f27
- `.socle/engine/socle/FORMAT.md` sha256:ae76d22609e87526
- `.socle/engine/socle/HELP.en.md` sha256:4cb9a95537c7abbe
- `.socle/engine/socle/HELP.md` sha256:119c83a18b76d1dc
- `.socle/engine/socle/__init__.py` sha256:8e797e821f47d914
- `.socle/engine/socle/adapters/README.md` sha256:d71be4bbebfb9704
- `.socle/engine/socle/archive.py` sha256:2e01fa6c2ebbdda2
- `.socle/engine/socle/checks_docs.py` sha256:984f482277d5eb87
- `.socle/engine/socle/checks_memory.py` sha256:759ed484193c3458
- `.socle/engine/socle/checks_ratchet.py` sha256:6596886a7bfed7cc
- `.socle/engine/socle/checks_tests.py` sha256:231eb51f5777b4f8
- `.socle/engine/socle/cli.py` sha256:e39d9e344af41766
- `.socle/engine/socle/config.py` sha256:8ceefae3a8a015b2
- `.socle/engine/socle/context.py` sha256:6a7749aa46d38970
- `.socle/engine/socle/direction.py` sha256:31b2158188abf3a6
- `.socle/engine/socle/fingerprint.py` sha256:41cd824ccd22116a
- `.socle/engine/socle/handoff.py` sha256:800f66ad0d25e2f3
- `.socle/engine/socle/hooks.py` sha256:7b5a2624551448e6
- `.socle/engine/socle/identifiers.py` sha256:e6b150d28ed408c4
- `.socle/engine/socle/initialization.py` sha256:e7fa92446274fcd0
- `.socle/engine/socle/installer.py` sha256:364f8e703d268eaf
- `.socle/engine/socle/language.py` sha256:009abb572313eae2
- `.socle/engine/socle/links.py` sha256:b39d16dcc70af9bb
- `.socle/engine/socle/memory.py` sha256:07c8668eab48a560
- `.socle/engine/socle/messages_en.py` sha256:bf1da0c4e5741903
- `.socle/engine/socle/migration.py` sha256:b55a722361a39881
- `.socle/engine/socle/move.py` supprimé
- `.socle/engine/socle/mutation.py` sha256:c79d04998e3b1c27
- `.socle/engine/socle/private.py` sha256:116ab6955849de50
- `.socle/engine/socle/private_setup.py` supprimé
- `.socle/engine/socle/public_copy.py` sha256:3b813a1995ec6fe8
- `.socle/engine/socle/readings.py` sha256:ffc87417c2d124ef
- `.socle/engine/socle/requests.py` sha256:63156dcced7a2a6b
- `.socle/engine/socle/review.py` sha256:e8bee275cb6a32e2
- `.socle/engine/socle/selftest.py` sha256:5f2f87976e4fc6e2
- `.socle/engine/socle/sessions.py` sha256:119b824b937b1b31
- `.socle/engine/socle/state.py` sha256:0b2cf842b668384d
- `.socle/engine/socle/templates/AGENTS.en.md` sha256:9d88c9658e464aa9
- `.socle/engine/socle/templates/AGENTS.md` sha256:73bbd83d129d2418
- `.socle/engine/socle/templates/guardrails.en.toml` sha256:f3e12d6f8e2797a9
- `.socle/engine/socle/templates/guardrails.toml` sha256:afe2daf5ad759b01
- `.socle/engine/socle/templates/handoff-steps.en.md` sha256:d1be0b8753cfba27
- `.socle/engine/socle/templates/handoff-steps.md` sha256:0171af7fdec815a8
- `.socle/engine/socle/templates/policy.en.toml` sha256:880dbdc89ace186e
- `.socle/engine/socle/templates/policy.toml` sha256:db6250f637ef6dd7
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.en.md` sha256:163cc8e1a48bfe26
- `.socle/engine/socle/templates/skills/socle-handoff/SKILL.md` sha256:47a12a8bf74902a6
- `.socle/engine/socle/templates/skills/socle-private-memory/SKILL.en.md` supprimé
- `.socle/engine/socle/templates/skills/socle-private-memory/SKILL.md` supprimé
- `.socle/engine/socle/templates/skills/socle-update/SKILL.en.md` sha256:afa4168855a7be0b
- `.socle/engine/socle/templates/skills/socle-update/SKILL.md` sha256:0c4dc5fbf9ec16d1
- `.socle/engine/socle/templates/socle-copy.en.yml` sha256:3d7da0a740ee9fa0
- `.socle/engine/socle/templates/socle-copy.yml` sha256:a56c1d23e524daf6
- `.socle/engine/socle/templates/socle-with-copy.en.yml` sha256:c17c111b4f12f1a4
- `.socle/engine/socle/templates/socle-with-copy.yml` sha256:9266ada950c9b6b7
- `.socle/engine/socle/templates/socle.en.yml` sha256:f3b7a3f3e1a0fdfe
- `.socle/engine/socle/templates/socle.yml` sha256:6ee25e634804d5f5
- `.socle/engine/socle/tests_reader.py` sha256:76feea2f0cce4cd2
- `.socle/engine/socle/utils.py` sha256:3ae185df3a30ee96

Les décisions et les commits d'où vient cette demande :

- B-0090@a114f4e9 — le besoin qui attendait cette version du socle, pour corriger le défaut de la pull request 26.
- D-0067@7f4b8911 — ta parole du 23 décembre : mettre à jour le socle quand il est prêt, puis la pause jusqu'à ton retour.
- D-0051@4f8b7d66 — ta validation du 22 décembre : la version 0.3.0 du socle et ses 24 fichiers protégés.
- C-0012@1ac475c0 — ta consigne du 22 décembre : l'agent fusionne lui-même sa pull request.
- la pull request 26 — celle du premier essai, que ce défaut a bloquée le 23 décembre.
- fcc7aba — le commit du dépôt public du socle qui publie la version 0.3.0, celle du projet aujourd'hui.
- aea4a41 — le commit du dépôt public du socle qui publie la version 0.3.3, celle à approuver.

## Où regarder

- [Les notes de version](https://github.com/theodubus/socle/blob/aea4a417ead542bb8d6192bf5ce99a7ccdb6a1b5/socle/CHANGES.md) :
  les dix-neuf premières entrées, de « 2026-12-23-p » à « 2026-12-22-k » ; aucune ne demande
  de geste. Pour le défaut corrigé, « 2026-12-23-m » ; pour les permissions, « 2026-12-22-k »,
  « 2026-12-23-j » et « 2026-12-22-m ».
- [Les changements, ligne à ligne](https://github.com/theodubus/socle/compare/fcc7abac824974d42f70587b1f765d6c72cf2aaa...aea4a417ead542bb8d6192bf5ce99a7ccdb6a1b5) :
  entre les deux versions du socle ; à vérifier dans `hooks.py`, les permissions élargies.

## Options

- **Approuver** (`valider`)
  - Effort : aucun de ton côté ; je consigne ta réponse et la CI rejuge.
  - Risque : faible. Le code de l'app n'est pas touché ; un défaut du socle gênerait mon
    travail, pas l'app.
  - Réversible : oui, en remettant les fichiers d'avant par une demande.
- **Ne pas mettre à jour** (`refuser`)
  - Effort : aucun de ton côté ; je retire la mise à jour de la branche.
  - Risque : le défaut de la pull request 26 peut revenir au premier correctif mal découpé.
  - Réversible : oui, la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** : je fusionne la pull request une fois la CI verte, et le projet reste en
  pause jusqu'à ton retour. Je ne programme aucune session.
- **Si tu refuses** : la mise à jour est retirée, et la pause commence avec la version 0.3.0.
- **Sans réponse** : la mise à jour attend, refusée par la CI. Rien d'autre ne l'attend
  pendant la pause ; à ton retour, elle ne retient pas l'app.

## Recommandation

`valider`.

Vérifié : la copie posée dans le projet est identique à celle que publie le dépôt du socle ;
l'installeur n'a changé ni la politique, ni les garde-fous, ni les réglages de Python et de
Kotlin ; l'app se compile, ses tests et ceux de Python passent avec le socle neuf ; dans une
copie jetable, le commit même qui avait bloqué la pull request 26 est refusé avant l'envoi,
et le message dit comment le refaire.

Supposé, jusqu'à la CI : qu'elle donne le même résultat que ma machine, et que l'auto-test du
socle, que je n'ai pas lancé ici, y passe. Je n'ai pas essayé le déblocage par une demande
validée.

## Réponses possibles

- `valider` — je consigne ta réponse, j'attends la CI verte et je fusionne la mise à jour.
- `refuser` — je retire la mise à jour de la branche, et le projet garde la version 0.3.0.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
