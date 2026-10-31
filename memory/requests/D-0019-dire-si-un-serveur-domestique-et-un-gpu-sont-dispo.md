<!-- socle: couche=demandes zone=publique -->
# D-0019 — Dire si un serveur domestique et un GPU sont disponibles

> date : 2026-10-31 · origine : D-0008@531ea5e2 · lu : B-0010@413d83a6, B-0006@b9ee089f, ADR-0007@e7cb6fe1, ADR-0008@c704b862, B-0060@8366f8d9, D-0013@e27179c4, B-0016@ea0d0e6e

## Décision demandée

Dire quel matériel tu peux consacrer au serveur optionnel et à l'IA
serveur : rien, un serveur sans carte graphique, ou un serveur avec une
carte graphique.

## Contexte

C'est la deuxième question ouverte du cadrage. Elle remplace D-0008,
retirée sur ta consigne de demander chaque point au moment où il sert : ce
moment est venu. Le banc d'essai de l'IA est prêt (B-0016), et le sujet qui
tient les six questions (B-0010) démarre ; les prototypes du framework et
le corpus du banc attendent ses réponses. L'architecture prévoit trois
niveaux d'IA interchangeables : sur le téléphone, sur un serveur personnel
par Ollama, et chez un fournisseur cloud avec ta clé. Le deuxième niveau
demande une machine allumée chez toi (NAS, mini-PC) et, pour les modèles de
vision de 8 milliards de paramètres que cite le cadrage, une carte
graphique de 8 à 16 Go de mémoire. Ta réponse dit si ce niveau te servira à
toi, et où le banc d'essai peut faire tourner les modèles : sa CI n'a ni
modèle ni clé, ces passages se lancent à la main ou sur ta machine. Elle ne
tranche pas l'hébergement, qui sera posé à part (D-0013) : le serveur reste
optionnel pour tout le monde. Ce qu'il me faut : la machine, et si elle a
une carte graphique, sa mémoire.

## Éléments cités

- D-0008@531ea5e2 — la demande retirée que celle-ci remplace ; son texte est repris, mis à jour.
- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert.
- B-0010@413d83a6 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la deuxième.
- B-0016@ea0d0e6e — le banc d'essai de l'IA, fait : schémas des tâches, format du corpus et lanceur.
- B-0006@b9ee089f — le sujet « décider l'hébergement », que cette réponse éclaire sans le trancher.
- ADR-0007@e7cb6fe1 — la décision acceptée des trois niveaux d'IA interchangeables.
- ADR-0008@c704b862 — la décision acceptée du banc d'essai, dont les passages avec modèle se lancent hors CI.
- B-0060@8366f8d9 — l'IA serveur par Ollama, en phase 4.
- D-0013@e27179c4 — la demande sur l'hébergement, retirée elle aussi ; elle se reposera quand le sujet de l'hébergement démarrera.

## Où regarder

- [L'IA serveur par Ollama](https://github.com/theodubus/JustCook/blob/9a2506ec1c48d30d43d140ad3ebf3a4a317d4612/memory/backlog/B-0060-livrer-l-ia-serveur-par-ollama.md) : ce que ce
  matériel servirait, en phase 4.

## Options

- **Rien pour l'instant** : effort nul ; le banc mesure le téléphone et le
  cloud, et l'IA serveur attend la phase 4. Risque : le deuxième niveau
  d'IA n'est pas mesuré avant longtemps. Réversible à tout moment.
- **Un serveur sans carte graphique** : effort, le décrire ; la
  synchronisation et l'interface web te serviront. Risque : l'IA serveur y
  reste lente. Réversible.
- **Un serveur avec carte graphique** : effort, le décrire, puis y lancer le
  banc ; le deuxième niveau d'IA se mesure dès la phase 1. Risque : une
  machine de plus à tenir allumée. Réversible.

## Conséquences

Si tu valides, rien ne suppose de serveur avant la phase 4, et le banc
mesure le téléphone et le cloud. Si tu as un serveur, avec ou sans carte
graphique, ton texte en donne le détail, et le banc l'ajoute à ses mesures.
Si tu refuses de répondre maintenant, la question reste ouverte et B-0010
ne se clôt pas. Sans réponse, de même.

## Recommandation

Répondre ce que tu as ; à défaut, valider « rien pour l'instant ». Vérifié :
l'app ne dépend d'aucun serveur, et le banc tourne sans. Supposé : qu'un
modèle de vision de 8 milliards de paramètres demande 8 à 16 Go de mémoire
graphique, comme le dit le cadrage.

## Réponses possibles

- `valider` — rien pour l'instant : aucun serveur n'est supposé avant la phase 4.
- `serveur-avec-gpu` — ton texte décrit la machine et la mémoire de sa carte graphique.
- `serveur-sans-gpu` — ton texte décrit la machine.
- `refuser` — la question reste ouverte.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
