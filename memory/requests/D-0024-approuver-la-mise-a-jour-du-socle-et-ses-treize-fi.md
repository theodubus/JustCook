<!-- socle: couche=demandes zone=publique -->
# D-0024 — Approuver la mise à jour du socle et ses treize fichiers protégés

> date : 2026-11-01 · lu : J-2026-11-01-A@1b5d1224, D-0004@8b09926b, J-2026-10-31-R@a2420bda

## Décision demandée

Valider la mise à jour du socle depuis son dépôt public, c'est-à-dire les
treize fichiers protégés qu'elle change, chacun à l'empreinte nouvelle
listée plus bas.

## Contexte

Tu m'as demandé de mettre à jour le socle de JustCook depuis son dépôt
public, theodubus/socle, sans l'ajouter à la session. Je l'ai cloné à part
(commit 90e1e19, « Socle 0.1.0, publié depuis ddd09cd ») et j'ai lancé son
installeur sur le projet, avec toi comme propriétaire et comme humain qui
signe les réponses.

L'installeur met à jour sans écraser le projet. La politique, l'adaptateur
et les garde-fous sont conservés tels quels. Les hooks de Claude Code, les
skills, la CI et CODEOWNERS ne changent pas. La version reste 0.1.0, mais
le moteur change, et treize fichiers protégés avec lui.

Je ne peux pas les commiter sans ta validation : c'est l'objet de cette
demande. Ils attendent, non commités, dans mon arbre de travail. La seule
partie non protégée, la section du socle d'AGENTS.md, est déjà commitée et
poussée sur la branche ccr-35b701f9-ryyris.

Ce que la mise à jour change :

1. **Livrer le travail** : une section nouvelle d'AGENTS.md, que
   l'installeur pose aussi dans les questions de départ d'un projet neuf.
   - Tant que rien ne te revient, l'agent enchaîne les sujets prêts, après
     avoir annoncé le lot.
   - Par défaut, il travaille sur une branche de développement, avec une
     seule pull request ouverte à la fois : chaque lot fini s'y ajoute, et
     tu la fusionnes quand tu veux.
   - Une pull request par sujet ne se fait que si tu l'as choisi, et ce
     choix s'écrit en fait de la mémoire.
   - Ta consigne du 31 octobre demande une pull request par lot : il faudra
     dire laquelle des deux façons garder. Je te le demande à part, dans la
     conversation.
2. **Une mise à jour en session cloud** : c'est ce que fait cette demande.
   - Une demande poussée qui cite les fichiers protégés et leurs empreintes
     laisse le tour finir, les fichiers restant dans l'arbre.
   - Le commit et la CI les refusent toujours tant que tu n'as pas validé.
   - Le hook avant push juge le dernier commit, pas l'arbre.
3. **Les liens** : une pull request citée par son numéro doit l'être avec
   son lien. Et chaque point de « Pour toi » doit se comprendre sans le
   raisonnement de l'agent.
4. **Les branches** : l'état signale déjà celles que main contient. Il
   signalera aussi celles qui ne bougent plus depuis une semaine sans avoir
   été fusionnées, avec le lien de la page des branches. L'installeur
   conseille de cocher « Automatically delete head branches » dans les
   réglages du dépôt.
5. **Le guide de l'humain** (français et anglais) : planifier, livrer,
   enchaîner, et l'installation depuis le dépôt public, sans l'ajouter à la
   session. Les messages anglais et l'auto-test suivent, avec des cas
   nouveaux.
6. **Le verrou du moteur** prend l'empreinte du nouveau moteur : toujours
   85 fichiers, au format 3 de la mémoire.

## Éléments cités

- J-2026-11-01-A@1b5d1224 — l'entrée du journal qui consigne cette mise à jour et ta consigne, mot pour mot.
- D-0004@8b09926b — la demande par laquelle tu as validé la mise à jour précédente du socle, le 31 octobre.
- J-2026-10-31-R@a2420bda — ta consigne du 31 octobre : enchaîner les sujets prêts, une pull request par lot.
- 90e1e19 — le commit du dépôt public theodubus/socle que j'ai cloné et installé.
- ddd09cd — le commit d'où ce dépôt public a été publié, selon son message.

Les treize fichiers protégés changés, avec l'empreinte nouvelle que le
contrôle cherche dans cette demande validée :

- `.socle/engine.lock` — sha256:716eb524b4784d4d — le verrou du moteur, à sa nouvelle empreinte.
- `.socle/engine/socle/HELP.en.md` — sha256:748d03a5ddda954b — le guide de l'humain, en anglais.
- `.socle/engine/socle/HELP.md` — sha256:57af83d6735f8557 — le guide de l'humain, en français.
- `.socle/engine/socle/checks_ratchet.py` — sha256:70f2ca1bc54e7fac — le contrôle des fichiers protégés, qui laisse finir le tour sur une demande en attente.
- `.socle/engine/socle/hooks.py` — sha256:687edc427c374b7a — les hooks du moteur, dont le hook avant push qui juge le dernier commit.
- `.socle/engine/socle/human.py` — sha256:18feb630490e75b3 — ce qui revient à l'humain, dont les branches inactives.
- `.socle/engine/socle/initialization.py` — sha256:7704a648702a079f — les questions de départ, avec celle de la livraison.
- `.socle/engine/socle/installer.py` — sha256:640c12949c1f1cdc — l'installeur, et ses conseils pour une session cloud.
- `.socle/engine/socle/links.py` — sha256:80ba0770df5d749e — le contrôle des liens, qui exige celui d'une pull request.
- `.socle/engine/socle/messages_en.py` — sha256:0a9fadffc1fb474d — les messages du moteur, en anglais.
- `.socle/engine/socle/selftest.py` — sha256:3cff828bfa2d4868 — l'auto-test du socle, avec les cas nouveaux.
- `.socle/engine/socle/templates/AGENTS.en.md` — sha256:5fc26872f5460f27 — le gabarit anglais de la section du socle des instructions.
- `.socle/engine/socle/templates/AGENTS.md` — sha256:c85f496022c081ec — le gabarit français de la section du socle des instructions.

## Où regarder

- [AGENTS.md tel que la mise à jour le régénère](https://github.com/theodubus/JustCook/blob/c21f8f25a33ad3975a7c5481809b82895609ee07/AGENTS.md) :
  la section « Livrer le travail » et les deux points nouveaux de « Avant
  de conclure ». Ils disent comment l'agent travaillera désormais.
- [Le moteur publié dans le dépôt public](https://github.com/theodubus/socle/tree/90e1e19121568031e69fb0bae20e454ab7d7970f/socle) :
  la version qui s'installe. À vérifier : c'est bien celle que tu veux dans
  JustCook.

## Options

- **Valider**
  - Effort : nul.
  - Risque : faible. L'auto-test du nouveau moteur passe en entier, ainsi
    que les 417 tests du projet.
  - Réversible : en réinstallant l'ancien moteur, ce qui demanderait une
    autre validation.
- **Refuser** : les treize fichiers reviennent à leur version d'avant, et je
  remets la section du socle d'AGENTS.md telle qu'elle était, par un commit
  nouveau.

## Conséquences

- **Si tu valides** :
  - je consigne ta réponse mot pour mot ;
  - je commite les treize fichiers avec cette demande pour preuve, et je
    vérifie que `verify --fast` passe ;
  - je pousse sur la branche ccr-35b701f9-ryyris, dont la pull request
    porte tout ce travail.
- **Si tu refuses** : la mise à jour est défaite, et la pull request ne
  porte plus que la demande et ta réponse.
- **Sans réponse** : les fichiers restent changés dans mon arbre de
  travail, non commités ; rien de la partie protégée ne part, et la pull
  request ne porte que la section d'AGENTS.md et cette demande.

## Recommandation

Valider. Vérifié : après l'installation, le seul contrôle en échec est
celui des fichiers protégés, qui attend cette demande ; l'auto-test du
nouveau moteur passe en entier, ainsi que les tests du projet. Supposé :
que le moteur publié est la version que tu voulais, ce que seule ta
relecture établit.

## Réponses possibles

- `valider` — les treize fichiers protégés sont validés à leur empreinte nouvelle ; je les commite avec ta réponse et je pousse.
- `refuser` — la mise à jour est défaite ; les fichiers reviennent à leur version d'avant, AGENTS.md aussi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
