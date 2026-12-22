<!-- socle: couche=consignes zone=publique -->
# Consignes

Les consignes durables de l'humain : une règle, une préférence, une
interdiction qui vaut au-delà du tour. Une par entrée : sa ligne de résumé
en titre, que le démarrage donne à chaque session, sa source, et son texte
exact, cité mot pour mot, qui ne change jamais. Seule la parole de
l'humain, une demande qu'il a validée, lève une consigne.

## C-0001 — Soumettre toute approbation par une demande et son lien, jamais par un widget de questions

> statut : en vigueur · source : J-2026-10-31-F · date : 2026-10-31

> « Ne me pose pas de question comme ça, tu écris une demande et tu
> m'envoie le lien dans le chat, comme ça moi je lis le contexte et je te
> reponds, c'est illisible en texte brut dans un widget »

## C-0002 — Poser chaque point à Théo au moment où il sert, pas avant

> statut : en vigueur · source : J-2026-10-31-M · date : 2026-10-31

> « Demande moi chaque autre point au moment ou tu en as besoin »

Une demande se pose quand l'entrée qui l'attend devient prête ; D-0007 à
D-0015, retirées ce jour-là, se reprennent alors, empreintes relues. Une
entrée qui revient à Théo prend « pour : humain » quand elle devient prête.

## C-0004 — N'ajouter aucun autre dépôt à la session

> statut : en vigueur · source : J-2026-10-31-O · date : 2026-10-31

> « N'ajoute aucun autre dépôt à cette session. »

Donnée pour la session du jour, puis gardée au chantier actif comme
durable. Un dépôt public se clone à part.

## C-0005 — Enchaîner le travail prêt sans attendre de feu vert ; s'arrêter sur une décision de Théo

> statut : en vigueur · source : J-2026-10-31-R · date : 2026-10-31

> « Consigne durable, à écrire dans ta mémoire : enchaîne les sujets prêts
> du backlog sans attendre mon feu vert. À chaque lot de travail fini,
> vert et poussé, ouvre une pull request vers main et donne-m'en le lien.
> Ne t'arrête que quand une décision me revient (une demande, avec son
> lien) ou quand plus rien n'est prêt. Commence par ouvrir la pull request
> du travail de B-0013. »

La part « une pull request par lot » est remplacée depuis par C-0006
(D-0025) ; le reste tient.

## C-0006 — Une seule pull request ouverte à la fois

> statut : en vigueur · source : J-2026-11-01-B · date : 2026-11-01

> « Valider d0024, oui une pr à la fois maintenant, j'ai supprimé les
> branches »

Consignée aussi en décision de séance (D-0025) : chaque lot s'ajoute à la
pull request ouverte.

## C-0007 — Ne supprimer aucune branche distante : lister à Théo celles qui peuvent l'être

> statut : en vigueur · source : J-2026-11-01-A, J-2026-11-02-A · date : 2026-11-01

> « Ne supprime rien toi-même. »
>
> « 5. Liste-moi les branches qui peuvent se supprimer, sans en supprimer
> aucune. »

`socle prune-branches`, venu depuis, ne se lance donc pas.

## C-0008 — Ne rien régler sur les habitudes de Théo : l'outil doit convenir à tout le monde

> statut : en vigueur · source : J-2026-11-01-C · date : 2026-11-01

> « D0020 arrête de faire par rapoort a "mes habitudes", je parle francais
> donc prend les enseignes françaises point barre (voire plus tard us, uk
> etc non prio si besoin), je finirais par le publier l'outil donc trop le
> personnaliser a mes habitudes est contre productif, il faut qu'il
> convienne à tout le monde »

Aucune question ni aucun choix réglé sur son usage personnel : on demande ce
qui convient aux utilisateurs en général.

## C-0009 — Proposer à Théo une séance d'essai des parcours quand un ensemble de fonctions se tient

> statut : en vigueur · source : J-2026-11-01-E · date : 2026-11-01

> « Aussi penser a faire tester les fonctionnalité à l'utilisateur (moi)
> de temps en temps quand on a beaucoup avancé, me faire tester un
> ensemble de facture pour voir si j'approuve le parcours utilisateur (pas
> encore pour tout de suite mais y penser) »

La séance d'essai se propose par une demande.

## C-0010 — JustCook est le pilote du socle : signaler ses défauts à Théo, sans toucher au moteur

> statut : en vigueur · source : J-2026-11-08-I · date : 2026-11-08

> « il se trouve que le socle est en version beta et que justcook (cette
> session) est le pilote pour éprouver le socle, l'améliorer et mettre en
> évidence ses défauts. je gère tout ça dans une autre session »

Chaque défaut rencontré se signale avec sa preuve, plutôt que d'être
contourné en silence.

## C-0011 — Un prototype à ne pas fusionner va sur une branche proto/…

> statut : en vigueur · source : J-2026-11-10-A · date : 2026-11-10

> « un prototype que tu ne comptes pas fusionner se fait désormais sur une
> branche `proto/…`, que la CI du socle ne juge pas aux envois, et sa pull
> request la juge en entier si elle doit être fusionnée. »

## C-0012 — Fusionner soi-même sa pull request, dès que la politique le permet ; ne rien pousser sur main

> statut : en vigueur · source : D-0040 · date : 2026-12-22

> « Pourquoi a moi de fusionner ? La politique te l'interdit ? Si oui alors
> il faut te l'autoriser donne moi la procédure »
>
> « Ne pousse rien sur main. »

La seconde phrase, du 2026-10-31, vient de C-0003@24667511, que celle-ci remplace ; la
politique permet la fusion une fois B-0077 fait.

## C-0013 — Un besoin du produit n'attend jamais un sujet du socle ; une mise à jour du socle se fait entre deux lots

> statut : en vigueur · source : D-0048 · date : 2026-12-22

> « C. Ok »

En réponse à la suggestion C de la revue de cap : « Ne plus laisser une mise
à jour du socle bloquer l'app. » Une mise à jour du socle dont la CI reste
rouge se retire de la branche du produit, au lieu de l'y retenir. Le rôle de
pilote (C-0010@2b71dcf5) n'est pas en cause.
