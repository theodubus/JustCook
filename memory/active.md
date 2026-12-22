<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

Socle 0.2.0 installé et validé (D-0037), sur `ccr-35b701f9-ryyris`,
pull request 11 encore ouverte : sa CI reste rouge sur l'étape setup-java,
qui exige un fichier Gradle (B-0076). Le socle a été republié avec la
correction (J-2026-12-22-A) : mettre JustCook à jour selon la procédure de
J-2026-11-10-A (installeur avec les adaptateurs python-pytest et kotlin,
puis une demande pour les fichiers protégés changés) débloque la pull
request. D-0036 attend Théo ; `socle` lui est proposé (J-2026-11-10-B).
Ensuite B-0020 : adapter les commandes Gradle de la copie Kotlin à
l'organisation Compose Multiplatform de l'app, par une demande, avec
B-0021.

Rien n'est installé dans la machine (neuve au 22 décembre) : ni kit
Android, ni Flutter, ni modèles, ni miroir de Maven Central. Le code des
prototypes est sur `prototype-flutter` et `prototype-kotlin` ; leur
installation se refait avec le squelette (J-2026-11-08-C).

B-0017 et B-0074, le corpus du banc : vingt-neuf photos de produits
approuvées (D-0032) ; les tickets et les photos de plusieurs produits
viendront de Théo, masqués, dans le dépôt public (D-0033) ; il les
rassemble, d'ici quelques jours (J-2026-11-08-I).

Consignes de Théo, valables au-delà du tour, texte exact :

- « il se trouve que le socle est en version beta et que justcook (cette
  session) est le pilote pour éprouver le socle, l'améliorer et mettre en
  évidence ses défauts. je gère tout ça dans une autre session »
  (J-2026-11-08-I). Donc : signaler à Théo chaque défaut du socle
  rencontré, avec sa preuve, plutôt que le contourner en silence ; ne pas
  toucher au moteur d'ici.
- « un prototype que tu ne comptes pas fusionner se fait désormais sur une
  branche `proto/…`, que la CI du socle ne juge pas aux envois »
  (J-2026-11-10-A).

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
- « arrête de faire par rapoort a "mes habitudes" [...] je finirais par le
  publier l'outil donc trop le personnaliser a mes habitudes est contre
  productif, il faut qu'il convienne à tout le monde » (J-2026-11-01-C).
  Donc : aucune question ni aucun choix réglé sur l'usage personnel de
  Théo ; on demande ce qui convient aux utilisateurs en général.
- « Aussi penser a faire tester les fonctionnalité à l'utilisateur (moi)
  de temps en temps quand on a beaucoup avancé, me faire tester un ensemble
  de facture pour voir si j'approuve le parcours utilisateur (pas encore
  pour tout de suite mais y penser) » (J-2026-11-01-E). Donc : quand un
  ensemble de fonctions se tient, proposer à Théo une séance d'essai de
  leurs parcours, par une demande.
- « enchaîne les sujets prêts du backlog sans attendre mon feu vert. [...]
  Ne t'arrête que quand une décision me revient (une demande, avec son
  lien) ou quand plus rien n'est prêt. » (J-2026-10-31-R). La livraison,
  elle, suit D-0025 : « oui une pr à la fois maintenant » ; une seule pull
  request ouverte, sur `ccr-35b701f9-ryyris`, chaque lot s'y ajoute
  (J-2026-11-01-B).

## Prochaines étapes

- B-0012 : laissé de côté sur consigne de Théo, « Laisse B-0012 de côté
  pour l'instant (les 111 sorties attendues non vérifiées) : on y
  reviendra. » (J-2026-11-02-A). Le contrôle des fichiers de cas du socle
  en couvre déjà une partie.
- B-0076 : mettre JustCook à jour vers la republication du socle, puis
  vérifier que la CI de la pull request 11 passe et que `socle state`
  relit la mémoire.
- B-0020 : à la réponse de Théo à D-0036, proposer par une demande les
  commandes Gradle de la copie Kotlin, avec le squelette de l'app
  (B-0021).
- B-0017 et B-0074 : masquer et annoter les photos que Théo envoie, puis
  les lui faire relire avant le commit.
- Citations : `ID@empreinte` vaut pour la version actuelle de l'entrée, ou
  celle du commit où la citation paraît ; commiter avant de changer une
  entrée citée par une entrée nouvelle.
- Une fois une pull request fusionnée, la branche suivante repart de main.
- Les branches distantes : n'en supprimer aucune soi-même (consigne de
  Théo, J-2026-11-01-A).
