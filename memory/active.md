<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

La phase 0, jalon B-0023, sur la branche `ccr-35b701f9-ryyris`, partie de
`ccr-25ca98f8-5demnw` (commit 4d5aac2), celle de la pull request 2 vers
main, ouverte et non fusionnée. B-0013 est clos : la spécification du
modèle de données est approuvée par D-0017 (J-2026-10-31-Q). Prêts :
B-0014, le format des cas d'essai, et B-0016, le banc d'essai.

Consignes de Théo, valables au-delà du tour, texte exact :

- « Ne me pose pas de question comme ça, tu écris une demande et tu m'envoie
  le lien dans le chat, comme ça moi je lis le contexte et je te reponds,
  c'est illisible en texte brut dans un widget » (J-2026-10-31-F).
- « Demande moi chaque autre point au moment ou tu en as besoin »
  (J-2026-10-31-M). Donc : une demande se pose quand le sujet qui l'attend
  devient prêt ; D-0007 à D-0015, retirées, se reprennent alors, empreintes
  relues ; un sujet qui revient à Théo prend « pour : humain » quand il
  devient prêt.
- « Ne pousse rien sur main. » ; une pull request se fait « sans la
  fusionner » (J-2026-10-31-N).
- « N'ajoute aucun autre dépôt à cette session. » (J-2026-10-31-O).
- « enchaîne les sujets prêts du backlog sans attendre mon feu vert. À
  chaque lot de travail fini, vert et poussé, ouvre une pull request vers
  main et donne-m'en le lien. Ne t'arrête que quand une décision me revient
  (une demande, avec son lien) ou quand plus rien n'est prêt. »
  (J-2026-10-31-R). Donc une branche par lot, ccr-35b701f9-ryyris-<sujet>,
  partie du lot d'avant tant qu'il n'est pas fusionné.

## Prochaines étapes

- B-0014 : le format JSON des cas d'essai d'ADR-0003 et son vérificateur
  Python, sur le modèle de docs/specs/modele-de-donnees.md.
- B-0016 : les schémas des tâches d'IA, le format du corpus, le lanceur
  Python et ses tests.
- Quand B-0016 est fait, B-0010 devient prêt : reposer à Théo les questions
  du cadrage (D-0007 à D-0012).
- Citations : `ID@empreinte` vaut pour la version actuelle de l'entrée, ou
  celle du commit où la citation paraît ; commiter avant de changer une
  entrée citée par une entrée nouvelle.
- Si la pull request 2 est fusionnée avant la suite : repartir de main sur
  la même branche.
