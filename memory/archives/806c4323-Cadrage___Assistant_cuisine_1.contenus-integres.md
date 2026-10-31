# Cadrage – Assistant cuisine : les contenus intégrés perdus à l'export

Complément du document archivé
[806c4323-Cadrage___Assistant_cuisine_1.md](806c4323-Cadrage___Assistant_cuisine_1.md).
L'export Markdown n'a gardé de ces deux contenus qu'une ligne
« embedded content » ; ils sont relevés ici, lus le 2026-10-31 dans
l'original, sans réécriture.

- Original : l'artifact Claude « Cadrage – Assistant cuisine »,
  https://claude.ai/artifact/7hzyYWkv3qMUG7sb84DFYx#a63555a8-6c5b
  (document 36504fa1-1eac-4b09-85c2-ed778697b125, onglet a63555a8-6c5b,
  révision 15).
- Section « Architecture et hébergement » : le schéma intégré
  `node/0ba43fa4-fe61`, légende « architecture cible · téléphone, serveur
  optionnel, services externes ».
- Section « Roadmap » : le schéma intégré `node/2ca9e1b5-8424`, légende
  « roadmap · 6 phases, 5 portes d'usage réel ».

Chaque schéma est relevé deux fois : ses textes, dans l'ordre du dessin,
puis son code source tel quel (un composant qui dessine un SVG).

## Roadmap · 6 phases, 5 portes d'usage réel

Titre : « L’inventaire passe avant les recettes : sans stock fiable, rien ne
marche ». Sous-titre : « Phases enchaînées sans dates ; chaque porte exige un
usage réel avant la suite ».

Une colonne verticale, de haut en bas ; une porte (losange) entre deux
phases. La phase 1 est mise en avant (couleur d'accent) ; la dernière est en
pointillés.

| Étape | Contenu, ligne 1 | Contenu, ligne 2 |
| --- | --- | --- |
| Phase 0 · Fondations | Prototypes Flutter et IA embarquée sur ton téléphone, choix du framework | Modèle de données, CI, banc d’essai IA, CLAUDE.md et premières fiches de décision |
| Porte | Choix techniques tranchés et écrits | |
| Phase 1 · Inventaire sans friction | Code-barres, photo de ticket, voix, validation en un geste, DLC estimées | Niveau de confiance, questions de réconciliation, inventaire initial guidé |
| Porte | Inventaire tenu 2 semaines, écart jugé acceptable | |
| Phase 2 · Repas du soir | Recettes favorites et import par URL, requête en langage naturel | Score selon stock et péremption, recette générée, décrément après cuisson |
| Porte | Utilisé au moins 3 soirs par semaine pendant 2 semaines | |
| Phase 3 · Semaine et courses | Menus de la semaine qui partagent les produits frais, restes de conditionnement | Liste de courses par rayon, connecteur Bring!, achats cochés vers le stock |
| Porte | Une semaine planifiée et achetée de bout en bout | |
| Phase 4 · Partage et publication | Serveur optionnel, foyer à plusieurs, version iOS | Documentation d’installation, dépôt GitHub public, licence |
| Porte | Une autre personne installe l’app sans aide | |
| Plus tard · Régimes et nutrition | Régimes, allergènes, valeurs nutritionnelles, cuisine guidée pas à pas | Profils par membre du foyer |

Texte exact des portes dans le dessin : « Porte : choix techniques tranchés
et écrits », « Porte : inventaire tenu 2 semaines, écart jugé acceptable »,
« Porte : utilisé au moins 3 soirs par semaine pendant 2 semaines »,
« Porte : une semaine planifiée et achetée de bout en bout », « Porte : une
autre personne installe l’app sans aide ».

## Architecture cible · téléphone, serveur optionnel, services externes

Titre : « L’app fonctionne seule ; le serveur ajoute le partage et l’IA
lourde ».

Trois cadres empilés, de haut en bas.

**Téléphone : Android d’abord, iOS ensuite** (cadre plein, teinté)

| Bloc | Ligne 1 | Ligne 2 |
| --- | --- | --- |
| App Flutter | Saisie : photo, ticket, code-barres, voix | Proposition du soir, inventaire, planning |
| Domaine métier, code pur et testé | Stock, conversions d’unités, DLC estimées | Score des recettes, liste de courses |
| Base locale SQLite | Journal de mouvements en ajout seul | Utilisable hors ligne et sans serveur |
| IA embarquée | Gemma 4 E2B ou E4B via LiteRT-LM | Voix et texte libre vers JSON validé |

**Serveur auto-hébergé, optionnel (Docker)** (cadre en pointillés)

| Bloc | Ligne 1 | Ligne 2 |
| --- | --- | --- |
| API et synchronisation | FastAPI, plusieurs appareils, foyer | Sauvegardes chiffrées |
| IA serveur via Ollama | Modèle vision 8B : tickets, photos | Modèle 26B et plus : recettes inventées |
| Connecteurs | Bring! (bibliothèque non officielle) | Import de recettes depuis une URL |
| Interface web | Planification de la semaine | Bibliothèque de recettes |

**Services externes** (cadre plein)

| Bloc | Ligne 1 |
| --- | --- |
| Open Food Facts | Produits par code-barres |
| Fournisseur BYOK | Claude, OpenAI, Gemini |
| Bring! et recettes | Liste partagée, pages web |

Les liens :

| De | Vers | Trait | Libellé |
| --- | --- | --- | --- |
| Téléphone | Serveur | plein, flèche dans les deux sens | « synchronisation du journal, partage du foyer » |
| Serveur | Services externes | plein, une flèche | « appels sortants » |
| Téléphone | Services externes | pointillés, par la marge gauche | « accès direct sans serveur » |

## Code source de la roadmap, tel quel

```jsx
export default () => { const sx = 48, bx = 80, bw = 656, bh = 72, edge = 'var(--cds-chart-axis)', accent = 'var(--cds-chart-categorical-1)', ink = 'var(--cds-text-primary)', quiet = 'var(--cds-text-secondary)'; const phase = (y, main, later) => <g><line x1={sx} y1={y + 36} x2={bx} y2={y + 36} stroke={main ? accent : edge} strokeWidth='1.25'/><circle cx={sx} cy={y + 36} r='5' fill={main ? accent : 'var(--cds-chart-reference-tint)'} stroke={main ? accent : edge} strokeWidth='1.25'/><rect x={bx} y={y} width={bw} height={bh} rx='8' fill={main ? accent : 'none'} fillOpacity={main ? 0.12 : 1} stroke={main ? accent : edge} strokeWidth={main ? 2 : 1.25} strokeDasharray={later ? '6 4' : 'none'}/></g>; const gate = y => <path d={`M${sx} ${y - 8}l8 8l-8 8l-8 -8z`} fill={edge}/>; return <svg viewBox='0 0 760 728' role='img' aria-label='Roadmap par phases, inventaire en premier' fontSize='13'><text data-claude-text-id='title' x='24' y='30' fontSize='15' fontWeight='600' fill={ink}>L’inventaire passe avant les recettes : sans stock fiable, rien ne marche</text><text data-claude-text-id='subtitle' x='24' y='50' fontSize='11.5' fill={quiet}>Phases enchaînées sans dates ; chaque porte exige un usage réel avant la suite</text><g data-claude-anchor='spine'><line x1={sx} y1='108' x2={sx} y2='668' stroke={edge} strokeWidth='1.25'/></g><g data-claude-anchor='phase-0'>{phase(72, false, false)}<text data-claude-text-id='p0-name' x='96' y='96' fontWeight='600' fill={ink}>Phase 0 · Fondations</text><text data-claude-text-id='p0-l1' x='96' y='112' fontSize='11.5' fill={quiet}>Prototypes Flutter et IA embarquée sur ton téléphone, choix du framework</text><text data-claude-text-id='p0-l2' x='96' y='128' fontSize='11.5' fill={quiet}>Modèle de données, CI, banc d’essai IA, CLAUDE.md et premières fiches de décision</text></g><g data-claude-anchor='gate-0'>{gate(164)}<text data-claude-text-id='g0' x='96' y='168' fontSize='11.5' fill={quiet}>Porte : choix techniques tranchés et écrits</text></g><g data-claude-anchor='phase-1'>{phase(184, true, false)}<text data-claude-text-id='p1-name' x='96' y='208' fontWeight='600' fill={ink}>Phase 1 · Inventaire sans friction</text><text data-claude-text-id='p1-l1' x='96' y='224' fontSize='11.5' fill={ink}>Code-barres, photo de ticket, voix, validation en un geste, DLC estimées</text><text data-claude-text-id='p1-l2' x='96' y='240' fontSize='11.5' fill={ink}>Niveau de confiance, questions de réconciliation, inventaire initial guidé</text></g><g data-claude-anchor='gate-1'>{gate(276)}<text data-claude-text-id='g1' x='96' y='280' fontSize='11.5' fill={quiet}>Porte : inventaire tenu 2 semaines, écart jugé acceptable</text></g><g data-claude-anchor='phase-2'>{phase(296, false, false)}<text data-claude-text-id='p2-name' x='96' y='320' fontWeight='600' fill={ink}>Phase 2 · Repas du soir</text><text data-claude-text-id='p2-l1' x='96' y='336' fontSize='11.5' fill={quiet}>Recettes favorites et import par URL, requête en langage naturel</text><text data-claude-text-id='p2-l2' x='96' y='352' fontSize='11.5' fill={quiet}>Score selon stock et péremption, recette générée, décrément après cuisson</text></g><g data-claude-anchor='gate-2'>{gate(388)}<text data-claude-text-id='g2' x='96' y='392' fontSize='11.5' fill={quiet}>Porte : utilisé au moins 3 soirs par semaine pendant 2 semaines</text></g><g data-claude-anchor='phase-3'>{phase(408, false, false)}<text data-claude-text-id='p3-name' x='96' y='432' fontWeight='600' fill={ink}>Phase 3 · Semaine et courses</text><text data-claude-text-id='p3-l1' x='96' y='448' fontSize='11.5' fill={quiet}>Menus de la semaine qui partagent les produits frais, restes de conditionnement</text><text data-claude-text-id='p3-l2' x='96' y='464' fontSize='11.5' fill={quiet}>Liste de courses par rayon, connecteur Bring!, achats cochés vers le stock</text></g><g data-claude-anchor='gate-3'>{gate(500)}<text data-claude-text-id='g3' x='96' y='504' fontSize='11.5' fill={quiet}>Porte : une semaine planifiée et achetée de bout en bout</text></g><g data-claude-anchor='phase-4'>{phase(520, false, false)}<text data-claude-text-id='p4-name' x='96' y='544' fontWeight='600' fill={ink}>Phase 4 · Partage et publication</text><text data-claude-text-id='p4-l1' x='96' y='560' fontSize='11.5' fill={quiet}>Serveur optionnel, foyer à plusieurs, version iOS</text><text data-claude-text-id='p4-l2' x='96' y='576' fontSize='11.5' fill={quiet}>Documentation d’installation, dépôt GitHub public, licence</text></g><g data-claude-anchor='gate-4'>{gate(612)}<text data-claude-text-id='g4' x='96' y='616' fontSize='11.5' fill={quiet}>Porte : une autre personne installe l’app sans aide</text></g><g data-claude-anchor='phase-5'>{phase(632, false, true)}<text data-claude-text-id='p5-name' x='96' y='656' fontWeight='600' fill={ink}>Plus tard · Régimes et nutrition</text><text data-claude-text-id='p5-l1' x='96' y='672' fontSize='11.5' fill={quiet}>Régimes, allergènes, valeurs nutritionnelles, cuisine guidée pas à pas</text><text data-claude-text-id='p5-l2' x='96' y='688' fontSize='11.5' fill={quiet}>Profils par membre du foyer</text></g></svg>; };
```

## Code source du schéma d'architecture, tel quel

```jsx
export default () => { const L = 56, CW = 680, BW = 316, EW = 205, c1 = 72, c2 = 404, edge = 'var(--cds-chart-axis)', ink = 'var(--cds-text-primary)', quiet = 'var(--cds-text-secondary)', tint = 'var(--cds-chart-reference-tint)'; const box = (x, y, w, h) => <rect x={x} y={y} width={w} height={h} rx='8' fill='none' stroke={edge} strokeWidth='1.25'/>; return <svg viewBox='0 0 760 712' role='img' aria-label='Architecture : application autonome, serveur optionnel' fontSize='13'><defs><marker id='arch-arrow' viewBox='0 0 10 10' refX='9' refY='5' markerWidth='6' markerHeight='6' orient='auto-start-reverse'><path d='M0 0L10 5L0 10z' fill={edge}/></marker></defs><text data-claude-text-id='title' x='24' y='32' fontSize='15' fontWeight='600' fill={ink}>L’app fonctionne seule ; le serveur ajoute le partage et l’IA lourde</text><g data-claude-anchor='telephone'><rect x={L} y='56' width={CW} height='208' rx='8' fill={tint} stroke={edge} strokeWidth='1.25'/><text data-claude-text-id='tel-name' x='72' y='78' fontWeight='600' fill={ink}>Téléphone : Android d’abord, iOS ensuite</text></g><g data-claude-anchor='app'>{box(c1, 88, BW, 72)}<text data-claude-text-id='app-name' x='84' y='112' fontWeight='600' fill={ink}>App Flutter</text><text data-claude-text-id='app-l1' x='84' y='128' fontSize='11.5' fill={quiet}>Saisie : photo, ticket, code-barres, voix</text><text data-claude-text-id='app-l2' x='84' y='144' fontSize='11.5' fill={quiet}>Proposition du soir, inventaire, planning</text></g><g data-claude-anchor='domaine'>{box(c2, 88, BW, 72)}<text data-claude-text-id='dom-name' x='416' y='112' fontWeight='600' fill={ink}>Domaine métier, code pur et testé</text><text data-claude-text-id='dom-l1' x='416' y='128' fontSize='11.5' fill={quiet}>Stock, conversions d’unités, DLC estimées</text><text data-claude-text-id='dom-l2' x='416' y='144' fontSize='11.5' fill={quiet}>Score des recettes, liste de courses</text></g><g data-claude-anchor='base-locale'>{box(c1, 176, BW, 72)}<text data-claude-text-id='db-name' x='84' y='200' fontWeight='600' fill={ink}>Base locale SQLite</text><text data-claude-text-id='db-l1' x='84' y='216' fontSize='11.5' fill={quiet}>Journal de mouvements en ajout seul</text><text data-claude-text-id='db-l2' x='84' y='232' fontSize='11.5' fill={quiet}>Utilisable hors ligne et sans serveur</text></g><g data-claude-anchor='ia-embarquee'>{box(c2, 176, BW, 72)}<text data-claude-text-id='ia-name' x='416' y='200' fontWeight='600' fill={ink}>IA embarquée</text><text data-claude-text-id='ia-l1' x='416' y='216' fontSize='11.5' fill={quiet}>Gemma 4 E2B ou E4B via LiteRT-LM</text><text data-claude-text-id='ia-l2' x='416' y='232' fontSize='11.5' fill={quiet}>Voix et texte libre vers JSON validé</text></g><g data-claude-anchor='serveur'><rect x={L} y='320' width={CW} height='208' rx='8' fill='none' stroke={edge} strokeWidth='1.25' strokeDasharray='6 4'/><text data-claude-text-id='srv-name' x='72' y='342' fontWeight='600' fill={ink}>Serveur auto-hébergé, optionnel (Docker)</text></g><g data-claude-anchor='api-sync'>{box(c1, 352, BW, 72)}<text data-claude-text-id='api-name' x='84' y='376' fontWeight='600' fill={ink}>API et synchronisation</text><text data-claude-text-id='api-l1' x='84' y='392' fontSize='11.5' fill={quiet}>FastAPI, plusieurs appareils, foyer</text><text data-claude-text-id='api-l2' x='84' y='408' fontSize='11.5' fill={quiet}>Sauvegardes chiffrées</text></g><g data-claude-anchor='ia-serveur'>{box(c2, 352, BW, 72)}<text data-claude-text-id='ollama-name' x='416' y='376' fontWeight='600' fill={ink}>IA serveur via Ollama</text><text data-claude-text-id='ollama-l1' x='416' y='392' fontSize='11.5' fill={quiet}>Modèle vision 8B : tickets, photos</text><text data-claude-text-id='ollama-l2' x='416' y='408' fontSize='11.5' fill={quiet}>Modèle 26B et plus : recettes inventées</text></g><g data-claude-anchor='connecteurs'>{box(c1, 440, BW, 72)}<text data-claude-text-id='conn-name' x='84' y='464' fontWeight='600' fill={ink}>Connecteurs</text><text data-claude-text-id='conn-l1' x='84' y='480' fontSize='11.5' fill={quiet}>Bring! (bibliothèque non officielle)</text><text data-claude-text-id='conn-l2' x='84' y='496' fontSize='11.5' fill={quiet}>Import de recettes depuis une URL</text></g><g data-claude-anchor='web'>{box(c2, 440, BW, 72)}<text data-claude-text-id='web-name' x='416' y='464' fontWeight='600' fill={ink}>Interface web</text><text data-claude-text-id='web-l1' x='416' y='480' fontSize='11.5' fill={quiet}>Planification de la semaine</text><text data-claude-text-id='web-l2' x='416' y='496' fontSize='11.5' fill={quiet}>Bibliothèque de recettes</text></g><g data-claude-anchor='externes'><rect x={L} y='584' width={CW} height='104' rx='8' fill='none' stroke={edge} strokeWidth='1.25'/><text data-claude-text-id='ext-name' x='72' y='606' fontWeight='600' fill={ink}>Services externes</text></g><g data-claude-anchor='off'>{box(72, 616, EW, 56)}<text data-claude-text-id='off-name' x='84' y='640' fontWeight='600' fill={ink}>Open Food Facts</text><text data-claude-text-id='off-l1' x='84' y='656' fontSize='11.5' fill={quiet}>Produits par code-barres</text></g><g data-claude-anchor='byok'>{box(293, 616, EW, 56)}<text data-claude-text-id='byok-name' x='305' y='640' fontWeight='600' fill={ink}>Fournisseur BYOK</text><text data-claude-text-id='byok-l1' x='305' y='656' fontSize='11.5' fill={quiet}>Claude, OpenAI, Gemini</text></g><g data-claude-anchor='bring-web'>{box(514, 616, EW, 56)}<text data-claude-text-id='bring-name' x='526' y='640' fontWeight='600' fill={ink}>Bring! et recettes</text><text data-claude-text-id='bring-l1' x='526' y='656' fontSize='11.5' fill={quiet}>Liste partagée, pages web</text></g><g data-claude-anchor='connectors' fill='none' stroke={edge} strokeWidth='1.25'><path d='M396 264V320' markerStart='url(#arch-arrow)' markerEnd='url(#arch-arrow)'/><path d='M396 528V584' markerEnd='url(#arch-arrow)'/><path d='M56 236H36V652H56' strokeDasharray='4 4' markerEnd='url(#arch-arrow)'/></g><text data-claude-text-id='sync-label' x='408' y='296' fontSize='11.5' fill={quiet}>synchronisation du journal, partage du foyer</text><text data-claude-text-id='out-label' x='408' y='560' fontSize='11.5' fill={quiet}>appels sortants</text><text data-claude-text-id='direct-label' x='26' y='444' transform='rotate(-90 26 444)' textAnchor='middle' fontSize='11.5' fill={quiet}>accès direct sans serveur</text></svg>; };
```
