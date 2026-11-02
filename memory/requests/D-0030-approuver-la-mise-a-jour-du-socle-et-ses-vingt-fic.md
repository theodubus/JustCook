<!-- socle: couche=demandes zone=publique -->
# D-0030 — Approuver la mise à jour du socle et ses vingt fichiers protégés

> date : 2026-11-02 · lu : J-2026-11-02-A@50cedb7e, D-0024@fb557aaf, B-0012@7795e3a3

## Décision demandée

Valider la mise à jour du socle depuis son dépôt public, c'est-à-dire les
vingt fichiers protégés qu'elle change ou crée, chacun à l'empreinte
nouvelle listée plus bas.

## Contexte

Tu m'as demandé de mettre à jour le socle depuis la nouvelle version de
theodubus/socle. Je l'ai cloné à part, sans l'ajouter à la session (commit
3de5832, « Socle 0.1.0, publié depuis b4a2112 »), puis j'ai relancé son
installeur.

L'installeur met à jour sans écraser le projet : la politique,
l'adaptateur et les garde-fous sont conservés. La version reste 0.1.0,
mais le moteur change : 87 fichiers au lieu de 85. Dix-huit fichiers
protégés changent et deux naissent. Ils attendent, non commités, dans mon
arbre de travail. La partie non protégée est déjà poussée sur la branche
de la pull request ouverte :
- la section du socle d'AGENTS.md, régénérée ;
- tes deux déclarations dans les garde-fous.

Ce que la mise à jour change :

1. **Les fichiers de cas déclarés** (`[tests] case_paths`) : ajouter un cas
   reste libre ; changer ou retirer un cas existant exige une demande
   validée qui cite le fichier. C'est une partie de ce que visait B-0012,
   que tu m'as dit de laisser de côté.
2. **Les spécifications déclarées** (`[specs] paths`) : l'état signale
   chaque spécification qu'aucune demande ne t'a soumise. Il en signale
   trois aujourd'hui, que je te soumets par une demande à part. AGENTS.md
   le dit : une spécification se soumet avant son code.
3. **Le backlog** :
   - un sujet peut attendre une demande (`après : D-…`) jusqu'à sa
     réponse ;
   - il peut porter une priorité, haute ou basse, que l'agent ne change pas
     si c'est toi qui l'as donnée ;
   - une section « Fait quand », en cases à cocher, l'empêche de se clore
     tant qu'une case reste vide.
4. **Les questions de cadrage** : un sujet dont la spécification dépend
   d'une intention que la mémoire ne dit pas se cadre d'abord par des
   questions ouvertes (`socle new request --questions`), sur un gabarit
   nouveau.
5. **Les références** : un commit cité peut se trouver dans une pull
   request, que le contrôle récupère avant de le dire absent.
6. **Le guide de l'humain** (français et anglais), le format de la
   mémoire, les messages anglais et l'auto-test suivent ces règles. Le
   verrou prend l'empreinte du nouveau moteur.

## Éléments cités

- J-2026-11-02-A@50cedb7e — l'entrée du journal qui consigne cette mise à jour et ta consigne.
- D-0024@fb557aaf — la demande par laquelle tu as validé la mise à jour précédente du socle.
- B-0012@7795e3a3 — le contrôle des valeurs attendues des cas, laissé de côté, dont la mise à jour couvre une partie.
- 3de5832 — le commit du dépôt public theodubus/socle que j'ai cloné et installé.
- b4a2112 — le commit d'où ce dépôt public a été publié, selon son message.

Les vingt fichiers protégés, avec l'empreinte nouvelle que le contrôle
cherche dans cette demande validée :

- `.socle/engine.lock` — sha256:8f4beb7dff0bed08 — le verrou du moteur, à sa nouvelle empreinte, sur 87 fichiers.
- `.socle/engine/socle/FORMAT.md` — sha256:4d059bc80a25ccf1 — le format de la mémoire : priorités, « Fait quand », `après` vers une demande.
- `.socle/engine/socle/HELP.en.md` — sha256:23dca48b8470a3f8 — le guide de l'humain, en anglais.
- `.socle/engine/socle/HELP.md` — sha256:7c1c63cc88de0608 — le guide de l'humain, en français.
- `.socle/engine/socle/checks_memory.py` — sha256:99e2b38baccd4cfe — les contrôles de la mémoire : ordre, priorités, cases à cocher.
- `.socle/engine/socle/checks_ratchet.py` — sha256:215091756d2b8ebf — le cliquet des garde-fous, avec les fichiers de cas et les spécifications.
- `.socle/engine/socle/checks_tests.py` — sha256:aff87fe508ab3ace — le contrôle des valeurs attendues, étendu aux fichiers de cas.
- `.socle/engine/socle/cli.py` — sha256:df8d18aa33a11d4b — la commande, dont `new request --questions`.
- `.socle/engine/socle/human.py` — sha256:682824029334aef3 — ce qui revient à l'humain, dont les spécifications jamais soumises.
- `.socle/engine/socle/language.py` — sha256:95554fd9032afd4f — les mots du format : priorité, « Fait quand ».
- `.socle/engine/socle/memory.py` — sha256:6da709fb9c14fd03 — la lecture de la mémoire, avec les nouveaux champs.
- `.socle/engine/socle/messages_en.py` — sha256:2e102312ac734257 — les messages du moteur, en anglais.
- `.socle/engine/socle/selftest.py` — sha256:4236f461d1930cc5 — l'auto-test du socle, avec les cas nouveaux.
- `.socle/engine/socle/templates/AGENTS.en.md` — sha256:88689d5dc7aa2973 — le gabarit anglais de la section du socle des instructions.
- `.socle/engine/socle/templates/AGENTS.md` — sha256:c922d3c4f08937c9 — le gabarit français de la section du socle des instructions.
- `.socle/engine/socle/templates/guardrails.en.toml` — sha256:acf24b18ea07c8e1 — le gabarit anglais des garde-fous, avec les deux déclarations nouvelles.
- `.socle/engine/socle/templates/guardrails.toml` — sha256:48961dfaf2af3394 — le gabarit français des garde-fous, idem.
- .socle/engine/socle/templates/questions.en.md — sha256:20243fe177e62e36 — nouveau : le gabarit anglais des questions de cadrage.
- .socle/engine/socle/templates/questions.md — sha256:a89cd011b925d544 — nouveau : le gabarit français des questions de cadrage.
- `.socle/engine/socle/utils.py` — sha256:3f92e347172e0def — les outils du moteur, dont la récupération d'un commit de pull request.

## Où regarder

- [AGENTS.md tel que la mise à jour le régénère](https://github.com/theodubus/JustCook/blob/5dd86af655a8248c62634eca72327fa80e3fd662/AGENTS.md) :
  la politique, point 2 (les fichiers de cas), et la fin de « Demandes de
  décision humaine » (les questions de cadrage).
- [Les garde-fous](https://github.com/theodubus/JustCook/blob/5dd86af655a8248c62634eca72327fa80e3fd662/.socle/guardrails.toml) :
  tes deux déclarations, sous `[tests]` et `[specs]`.
- [Le moteur publié](https://github.com/theodubus/socle/tree/3de583223b77f3505ec87ddb812e61613d932131/socle) :
  la version qui s'installe. À vérifier : c'est bien celle que tu veux.

## Options

- **Valider**
  - Effort : nul.
  - Risque : faible. L'auto-test du nouveau moteur passe en entier, ainsi
    que les 417 tests du projet.
  - Réversible : en réinstallant l'ancien moteur, avec une autre
    validation.
- **Refuser** : les vingt fichiers reviennent à leur version d'avant, et
  AGENTS.md aussi, par un commit nouveau. Les deux déclarations des
  garde-fous restent, mais l'ancien moteur les ignore.

## Conséquences

- **Si tu valides** : je consigne ta réponse mot pour mot, je commite les
  vingt fichiers avec cette demande pour preuve, et je pousse dans la pull
  request ouverte.
- **Si tu refuses** : la mise à jour est défaite.
- **Sans réponse** : les fichiers restent dans mon arbre de travail, non
  commités ; la pull request ne porte que la partie non protégée.

## Recommandation

Valider. Vérifié : après l'installation, seul le contrôle des fichiers
protégés échoue, en attendant cette demande ; l'auto-test et les tests du
projet passent. Supposé : que le moteur publié est la version que tu
voulais, ce que seule ta relecture établit.

## Réponses possibles

- `valider` — les vingt fichiers protégés sont validés à leur empreinte nouvelle ; je les commite avec ta réponse et je pousse.
- `refuser` — la mise à jour est défaite ; les fichiers reviennent à leur version d'avant, AGENTS.md aussi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
