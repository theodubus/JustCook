<!-- socle: couche=demandes zone=publique -->
# D-0012 — Choisir comment l'app sollicite l'utilisateur

> date : 2026-10-31 · retirée : à la demande de Théo, chaque point se demande au moment où il sert (J-2026-10-31-M@1a8f1082) · origine : B-0010@3c15cd69 · lu : B-0036@6ce2cc06, ADR-0006@ed7a3e75

## Décision demandée

Choisir comment l'app te pose ses questions de réconciliation et te signale
ce qui périme : seulement à l'ouverture de l'app, ou aussi par
notification.

## Contexte

C'est la sixième question ouverte du cadrage. Pour que l'inventaire ne
dérive pas, l'app pose au plus deux questions courtes par jour (« il reste
encore des champignons ? »), choisies parmi les lots chers, frais ou
entamés dont la confiance a baissé. Le cadrage les place « au moment où
l'app est ouverte ». Une notification attire l'attention même les jours où
tu n'ouvres pas l'app, mais elle dérange ; sans notification, les questions
attendent que tu viennes. La même question se pose pour un produit qui
périme demain. Ta réponse fixe le comportement de la phase 1.

## Éléments cités

- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert ; d'où le retrait de cette demande.
- B-0010@3c15cd69 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la sixième.
- B-0036@6ce2cc06 — la vue du stock et les questions de réconciliation, en phase 1.
- ADR-0006@ed7a3e75 — la décision acceptée de la confiance par lot, qui choisit les questions du jour.

## Où regarder

- [La vue du stock et les questions de réconciliation](../backlog/B-0036-livrer-la-vue-du-stock-la-correction-et-les-questi.md) :
  ses critères, dont « au plus deux questions par jour ».

## Options

- **À l'ouverture seulement, aucune notification** : effort minimal, aucun
  dérangement. Risque : les jours sans ouverture, aucune question.
  Réversible.
- **Une notification pour ce qui périme demain**, les questions à
  l'ouverture : un peu d'effort ; au plus une notification par jour.
  Risque faible. Réversible.
- **Les questions aussi par notification**, à une heure que tu choisis :
  plus d'effort ; l'inventaire se tient mieux. Risque : la gêne, puis
  l'abandon. Réversible.

## Conséquences

Si tu valides, l'app ne notifie rien et pose ses questions à l'ouverture.
Si tu choisis la notification de péremption, elle s'ajoute, une par jour
au plus. Si tu choisis les notifications, les questions arrivent aussi à
l'heure dite. Si tu refuses, l'app ne pose pas de questions, ce qui laisse
le contrôle mensuel seul contre la dérive et change la spécification par
une demande. Sans réponse, rien ne change avant la phase 1, mais B-0010 ne
se clôt pas.

## Recommandation

À l'ouverture seulement, comme le cadrage. Vérifié : la règle de choix des
questions ne dépend pas du canal. Supposé : que tu ouvres l'app au moins une
fois par jour ; le contrôle mensuel dira si cela suffit.

## Réponses possibles

- `valider` — à l'ouverture de l'app seulement, aucune notification.
- `peremption` — les questions à l'ouverture, et une notification par jour au plus pour ce qui périme demain.
- `notifications` — les questions aussi par notification, à l'heure que ton texte donne.
- `refuser` — aucune question de réconciliation.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
