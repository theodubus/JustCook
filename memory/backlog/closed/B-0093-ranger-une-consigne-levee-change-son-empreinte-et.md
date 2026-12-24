<!-- socle: couche=backlog zone=publique -->
# B-0093 — Ranger une consigne levée change son empreinte, et la décision qui la lève en la citant est alors refusée

> statut : fait · origine : J-2026-12-24-D · pour : socle · lu : backlog@c56ae06d · ref : ce commit

L'humain lève une consigne dans la conversation. L'agent suit le skill `socle-request` : une
décision en séance, la consigne passée `levée`, puis `python3 .socle/socle archive`, qui la
range dans le journal.

Rejoué sur une copie, avec la 0.5.0 :

- `python3 .socle/socle decision "Lever C-NNNN" --unprompted …` refuse le titre : « le titre
  cite C-NNNN, que le texte de l'humain ne cite pas : le citer avec son empreinte » ;
- le même titre, avec l'empreinte que donne `socle show`, est accepté ;
- la consigne levée garde son empreinte ; une fois rangée, elle en a une autre, sans que son
  texte ait changé, et `memoire.lectures` refuse la décision : son empreinte « ne correspond
  pas à la version actuelle […] (lue avant un changement, ou inventée) ».

Une décision répondue est gelée : son titre ne se corrige plus. Attendu : lever une consigne
en la citant comme la commande le demande passe les contrôles, une fois la consigne rangée.

Ce que ça coûte : un titre qui dit la consigne sans son identifiant, trouvé après deux refus.

Vu avec le socle 0.5.0.

## Satisfait quand

- [x] l'humain a envoyé l'issue
