<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

La phase 0, jalon B-0023. Une branche par lot (J-2026-10-31-R), chacune
partie de la précédente : B-0013 sur `ccr-35b701f9-ryyris` (pull request
3, empilée sur la 2) ; B-0014 sur `ccr-35b701f9-ryyris-b0014` (pull
request 4) ; B-0016, le banc d'essai, fait sur `ccr-35b701f9-ryyris-b0016`
(J-2026-10-31-T). Prêts ensuite : B-0010, les questions du cadrage à
reposer à Théo, et B-0015, les règles et leurs cas.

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

- B-0010 : reposer à Théo les six questions du cadrage, chacune en demande
  nouvelle qui remplace la retirée (D-0007 à D-0012), empreintes relues.
- B-0015 : une spécification par règle (stock, conversions, DLC,
  confiance) avec ses cas au format de docs/specs/cas-d-essai.md, soumise à
  Théo par une demande.
- Citations : `ID@empreinte` vaut pour la version actuelle de l'entrée, ou
  celle du commit où la citation paraît ; commiter avant de changer une
  entrée citée par une entrée nouvelle.
- Si la pull request 2 est fusionnée avant la suite : repartir de main sur
  la même branche.
