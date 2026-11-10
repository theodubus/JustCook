<!-- socle: couche=demandes zone=publique -->
# D-0037 — Approuver la mise à jour du socle 0.2.0 et ses 54 fichiers protégés

> date : 2026-11-10 · lu : ADR-0017@a80e67cf, D-0036@46a43901, B-0020@8c06ae0f, D-0030@ef32de60, J-2026-11-08-I@da60f5d2

## Décision demandée

Valider la mise à jour du socle de 0.1.0 à 0.2.0, c'est-à-dire les 54
fichiers protégés qu'elle change ou crée, chacun à l'empreinte nouvelle
listée plus bas.

## Contexte

**Le projet.** JustCook, un assistant de cuisine pour Android, qui tient
le stock et propose des repas faisables. Il est aussi le pilote du socle,
en version bêta : il l'éprouve, et en signale les défauts.

**Le chantier.** L'app s'écrira en Kotlin avec Compose Multiplatform
(ADR-0017), à côté des outils du dépôt, en Python. Avant le squelette de
l'app, le socle doit savoir juger les deux langages (B-0020, D-0036).

**La question.** Tu m'as demandé, le 10 novembre, de passer le socle à sa
version 0.2.0, publiée dans son dépôt au commit 2f46228. Elle apporte ce
que D-0036 attendait : le socle juge désormais un projet en plusieurs
langages, avec un adaptateur par langage, et il maintient un adaptateur
Kotlin (Gradle, kotlin.test ou JUnit 5, mutation par PIT). Je l'ai clonée
à part, sans l'ajouter à la session, puis j'ai lancé son installeur avec
python-pytest et kotlin. Ses fichiers protégés attendent ta validation.

Ce que la mise à jour change :

1. **Plusieurs langages.** L'adaptateur Python reste le principal ; la
   copie Kotlin se pose à côté, identique à l'adaptateur maintenu. Chaque
   fichier est jugé par l'adaptateur de son langage ; un fichier que deux
   adaptateurs désigneraient est refusé.
2. **Deux skills nouveaux.**
   - La revue d'un lot : avant le push d'un lot qui change du code, une
     spécification ou un test, un relecteur sans contexte le relit, et mon
     récap dit ses constats.
   - La reprise après une limite d'usage : en session cloud, deux réveils
     programmés me font reprendre seul si une limite coupe un tour, et je
     les retire à la fin de chaque tour.
3. **Les branches jetables.** Une branche dont le nom commence par
   « proto/ » n'est pas jugée par la CI aux envois ; une pull request qui en
   part la juge en entier.
4. **La CI** pose Java 21 pour Kotlin. Le moteur passe de 87 à 93
   fichiers.

La partie non protégée, la section du socle d'AGENTS.md régénérée, part
dans la même pull request.

## Éléments cités

- ADR-0017@a80e67cf — la décision : l'app en Kotlin avec Compose Multiplatform.
- D-0036@46a43901 — ta demande en attente : comment le socle teste un dépôt en Kotlin et en Python ; cette mise à jour y répond, et c'est toi qui y réponds.
- B-0020@8c06ae0f — le sujet : adapter le socle au langage de l'app, qui attend D-0036.
- D-0030@ef32de60 — la demande par laquelle tu as validé la mise à jour précédente du socle.
- J-2026-11-08-I@da60f5d2 — l'entrée du journal : JustCook est le pilote du socle, en version bêta.
- 2f46228 — le commit du dépôt du socle d'où vient cette version.

Les 54 fichiers protégés, avec l'empreinte nouvelle que le contrôle
cherche dans cette demande validée :

- `.claude/skills/socle-request/SKILL.md` — sha256:39d97f7bcbef768a — le skill des demandes, mis à jour.
- .claude/skills/socle-resume/SKILL.md — sha256:7e6afad165b66aca — nouveau : le skill de reprise après une limite d'usage, en session cloud.
- .claude/skills/socle-review/SKILL.md — sha256:e2da29beea4e79c5 — nouveau : le skill de la revue d'un lot par un relecteur sans contexte.
- `.github/workflows/socle-mutation.yml` — sha256:33268ceba4b228c8 — le balayage de mutation hebdomadaire, qui pose aussi Java 21 pour Kotlin.
- `.github/workflows/socle.yml` — sha256:5bfecea6584ea5d0 — la CI du socle : Java 21 pour Kotlin, et les branches proto/ non jugées aux envois.
- .socle/adapters/kotlin.toml — sha256:4cb20a8b6db94ec2 — nouveau : la copie de l'adaptateur Kotlin du projet, identique au maintenu.
- `.socle/engine.lock` — sha256:9ed0ef97f307ce46 — le verrou du moteur 0.2.0, sur 93 fichiers.
- `.socle/engine/socle/FORMAT.md` — sha256:05914c41b5da1313 — le format de la mémoire.
- `.socle/engine/socle/HELP.en.md` — sha256:75c4648c923275c9 — le guide de l'humain, en anglais.
- `.socle/engine/socle/HELP.md` — sha256:882896f1feda7135 — le guide de l'humain, en français, dont le projet en plusieurs langages.
- `.socle/engine/socle/__init__.py` — sha256:0f93a196510d4714 — la version du moteur, 0.2.0.
- `.socle/engine/socle/adapters/README.md` — sha256:60bf60cf06ae1cd7 — la spécification des adaptateurs, dont « Un projet en plusieurs langages ».
- .socle/engine/socle/adapters/kotlin.toml — sha256:4cb20a8b6db94ec2 — nouveau : l'adaptateur Kotlin maintenu (Gradle, kotlin.test ou JUnit 5, PIT).
- `.socle/engine/socle/checks_memory.py` — sha256:5014fe0fd5b2257b — les contrôles de la mémoire.
- `.socle/engine/socle/checks_ratchet.py` — sha256:bbf89f13ec57407c — le cliquet des garde-fous, dont les branches jetables.
- `.socle/engine/socle/checks_tests.py` — sha256:eac248955203decf — les contrôles des tests, une fois par adaptateur.
- `.socle/engine/socle/cli.py` — sha256:f15ffb95d13482ee — la commande du socle.
- `.socle/engine/socle/config.py` — sha256:2e0bb2115418273d — la lecture de la configuration, avec plusieurs adaptateurs.
- `.socle/engine/socle/context.py` — sha256:d6db145bc173a680 — le contexte d'une commande.
- `.socle/engine/socle/hooks.py` — sha256:0a62ac4647f69587 — les hooks de l'agent et de git.
- `.socle/engine/socle/human.py` — sha256:0fa9c465def57883 — ce qui revient à l'humain.
- `.socle/engine/socle/initialization.py` — sha256:f6f797ec866ee042 — l'initialisation d'un projet.
- `.socle/engine/socle/installer.py` — sha256:f3db74023f7fae06 — l'installeur, qui pose un adaptateur par langage.
- `.socle/engine/socle/language.py` — sha256:53a01c512fcbdaab — les mots du format.
- `.socle/engine/socle/links.py` — sha256:77542a2b5af268fc — le contrôle des liens.
- `.socle/engine/socle/memory.py` — sha256:a65f75b7d06eec54 — la lecture de la mémoire et l'ordre du backlog.
- `.socle/engine/socle/messages_en.py` — sha256:d83e11a5e7eea117 — les messages du moteur, en anglais.
- `.socle/engine/socle/mutation.py` — sha256:5c65a4d1d4fd6088 — la mutation, par adaptateur.
- `.socle/engine/socle/readings.py` — sha256:8e12cbe2cabd001f — les empreintes de lecture.
- `.socle/engine/socle/requests.py` — sha256:e4ec21f4d86ad683 — le contrat des demandes.
- .socle/engine/socle/review.py — sha256:19039e5f2dbb1f6e — nouveau : la revue d'un lot.
- `.socle/engine/socle/selftest.py` — sha256:3bd0ae3dcc669ca6 — l'auto-test du socle.
- `.socle/engine/socle/state.py` — sha256:4f94662360203e62 — l'état dérivé, socle state.
- `.socle/engine/socle/templates/AGENTS.en.md` — sha256:c4b0ea2594f6dff8 — le gabarit anglais : la section du socle des instructions.
- `.socle/engine/socle/templates/AGENTS.md` — sha256:569895d3a5247969 — le gabarit français : la section du socle des instructions.
- `.socle/engine/socle/templates/guardrails.en.toml` — sha256:2860f6d59edf57c8 — le gabarit anglais : les garde-fous, avec le réglage des branches jetables.
- `.socle/engine/socle/templates/guardrails.toml` — sha256:d11b2490f3450b3f — le gabarit français : les garde-fous, avec le réglage des branches jetables.
- `.socle/engine/socle/templates/questions.en.md` — sha256:f501a27c5419cfe9 — le gabarit anglais : les questions de cadrage.
- `.socle/engine/socle/templates/questions.md` — sha256:b4dbe0f238ea3212 — le gabarit français : les questions de cadrage.
- `.socle/engine/socle/templates/request.en.md` — sha256:4a5fa95caef38867 — le gabarit anglais : une demande.
- `.socle/engine/socle/templates/request.md` — sha256:f5f17ba0679c879e — le gabarit français : une demande.
- `.socle/engine/socle/templates/skills/socle-request/SKILL.en.md` — sha256:e54e959c04801276 — le gabarit d'un skill du socle, en anglais.
- `.socle/engine/socle/templates/skills/socle-request/SKILL.md` — sha256:39d97f7bcbef768a — le gabarit d'un skill du socle.
- .socle/engine/socle/templates/skills/socle-resume/SKILL.en.md — sha256:1c0e43548e47b20d — nouveau : le gabarit d'un skill du socle, en anglais.
- .socle/engine/socle/templates/skills/socle-resume/SKILL.md — sha256:7e6afad165b66aca — nouveau : le gabarit d'un skill du socle.
- .socle/engine/socle/templates/skills/socle-review/SKILL.en.md — sha256:d20b39a03be0f7f2 — nouveau : le gabarit d'un skill du socle, en anglais.
- .socle/engine/socle/templates/skills/socle-review/SKILL.md — sha256:e2da29beea4e79c5 — nouveau : le gabarit d'un skill du socle.
- `.socle/engine/socle/templates/socle.en.yml` — sha256:1b6e1426302e50c5 — le gabarit anglais : la CI du socle.
- `.socle/engine/socle/templates/socle.yml` — sha256:43d4fef9e47d3d8b — le gabarit français : la CI du socle.
- `.socle/engine/socle/templates/starting-questions.en.md` — sha256:02837e3a517e69a6 — le gabarit anglais : les questions de démarrage.
- `.socle/engine/socle/templates/starting-questions.md` — sha256:8f52f04c4319b9d1 — le gabarit français : les questions de démarrage.
- `.socle/engine/socle/tests_reader.py` — sha256:f3c71c3348f61257 — la lecture des tests, par langage.
- `.socle/engine/socle/utils.py` — sha256:c03b82b059fa9d2f — les outils du moteur.
- `.socle/engine/socle/verification.py` — sha256:8fd2d385f0866425 — verify, qui lance les capacités de chaque adaptateur.

## Où regarder

- [Un projet en plusieurs langages](https://github.com/theodubus/socle/blob/2f46228fadd727e343423ea5d65a2336310a3c41/socle/adapters/README.md) :
  la section de ce titre ; à vérifier : où vivent les adaptateurs, qui
  juge quel fichier.
- [L'adaptateur Kotlin maintenu](https://github.com/theodubus/socle/blob/2f46228fadd727e343423ea5d65a2336310a3c41/socle/adapters/kotlin.toml) :
  ses commandes Gradle et ce qu'il reconnaît comme test.
- [Le guide de l'humain](https://github.com/theodubus/socle/blob/2f46228fadd727e343423ea5d65a2336310a3c41/socle/HELP.md) :
  la version que tu publies ; à vérifier : c'est bien celle que tu veux
  installer ici.

## Options

- **Valider** (`valider`)
  - Effort : nul de ton côté.
  - Risque : faible. Seul le contrôle des fichiers protégés échoue, en
    attendant cette demande.
  - Réversible : en réinstallant l'ancien moteur, par une autre demande.
- **Refuser** (`refuser`) : les fichiers reviennent à la version 0.1.0, et
  la section d'AGENTS.md aussi, par un commit nouveau.
  - Réversible : la mise à jour se relance quand tu veux.

## Conséquences

- **Si tu valides** :
  - je consigne ta réponse mot pour mot ;
  - la CI de la pull request repasse au vert ;
  - je déclare dans les garde-fous les branches jetables, à leur valeur
    par défaut (« proto/ »), ce qui ne relâche rien ;
  - B-0020 peut avancer, une fois ta réponse à D-0036 donnée.
- **Si tu refuses** : la mise à jour est défaite.
- **Sans réponse** : les fichiers restent dans la pull request, hors de
  main, et la CI la refuse.

## Recommandation

Valider. Vérifié : après l'installation, seul le contrôle des fichiers
protégés échoue ; la copie Kotlin est identique à l'adaptateur maintenu.
Supposé : que le moteur publié est la version que tu voulais, ce que ta
relecture établit.

## Réponses possibles

- `valider` — les 54 fichiers protégés sont validés à leur empreinte nouvelle ; la CI de la pull request repasse au vert.
- `refuser` — la mise à jour est défaite ; les fichiers reviennent à la version 0.1.0.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
