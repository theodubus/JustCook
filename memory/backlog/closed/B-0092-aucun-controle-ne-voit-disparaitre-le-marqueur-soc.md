<!-- socle: couche=backlog zone=publique -->
# B-0092 — Aucun contrôle ne voit disparaître le marqueur socle:debut des instructions, et la mise à jour suivante y pose la section une seconde fois

> statut : fait · origine : J-2026-12-22-N · pour : socle · lu : backlog@c56ae06d · ref : ce commit

En réécrivant le haut d'`AGENTS.md`, sa partie propre au projet, un agent a effacé la ligne
`<!-- socle:debut … -->` qui ouvre la section du socle. Attendu : un contrôle le dit avant le
commit. Aucun ne l'a vu ; une relecture l'a trouvé.

Rejoué sur une copie, avec la 0.5.0 : la ligne retirée, `python3 .socle/socle check --stage ci`
n'en dit rien. L'installeur relancé ne trouve pas le marqueur, donc ne régénère pas la section
en place : il dit « section du socle ajoutée à AGENTS.md », et le fichier porte deux fois la
section, l'ancienne et la neuve. Le seul signe est alors le budget dépassé, dont le message
demande de resserrer la partie propre au projet, ce qui n'est pas la cause.

Ce que ça coûte : deux sections du socle dans les instructions, dont une périmée, et un
message qui envoie chercher ailleurs.

Vu avec le socle 0.5.0.

## Satisfait quand

- [x] l'humain a envoyé l'issue
