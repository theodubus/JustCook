# Spécification : le stock d'un lot, calculé depuis son journal

Le stock ne s'écrit jamais : il se calcule depuis les mouvements du lot
([ADR-0004](../../memory/decisions/ADR-0004-le-stock-est-la-somme-d-un-journal-de-mouvements-e.md)),
avec les types du [modèle de données](modele-de-donnees.md). La règle est
du code pur du domaine
([ADR-0002](../../memory/decisions/ADR-0002-le-domaine-metier-est-du-code-pur-isole-et-teste-a.md)) ;
ses cas sont dans [stock-journal.cas.json](stock-journal.cas.json), au
[format des cas](cas-d-essai.md).

## Ce que fait la règle

Elle reçoit un lot et ses mouvements, avec l'heure. Elle rend son stock :
une quantité précise ou un niveau, ou « épuisé ».

| Entrée | Rôle |
| --- | --- |
| `lot.mode` | `precis` ou `niveau` |
| `lot.unite` | l'unité de base d'un lot précis : `g`, `ml` ou `piece` |
| `lot.conditionnement` ? | une quantité précise, pour passer d'un niveau à une quantité |
| `mouvements` | les mouvements du lot : `id`, `type`, `quantite` ?, `annule_id` ?, `horodatage` |

| Sortie | Rôle |
| --- | --- |
| `epuise` | vrai quand il ne reste rien |
| `quantite` | dans la forme du lot ; `null` quand le lot est épuisé |

Les refus : `annulation-invalide`, `unite-incompatible`,
`forme-incompatible`, `conditionnement-inconnu`.

## Les règles

**Ordre et annulations**

1. Ne comptent que les mouvements dont l'horodatage est au plus l'heure
   donnée.
2. Les mouvements s'appliquent dans l'ordre de leur horodatage, quel que
   soit l'ordre où ils arrivent ; à horodatage égal, dans l'ordre de leur
   identifiant.
3. Un mouvement annulé ne compte pas.
4. Une annulation qui ne vise aucun mouvement compté du lot est refusée.
   Une annulation qui vise une autre annulation l'est aussi : on rétablit
   par un mouvement nouveau.

**Lot précis**

5. Le stock d'un lot précis est la somme de ses ajouts, moins ses
   consommations et ses pertes.
6. Un ajustement remplace le stock calculé par la quantité constatée ; une
   confirmation ne change pas le stock.
7. Une consommation ou une perte sans quantité retire tout ce qui reste.
8. Une sortie plus grande que le stock le ramène à zéro, sans erreur :
   l'inventaire tolère l'imprécision.
9. Un lot à zéro est épuisé, comme un lot sans mouvement compté ; un ajout
   ultérieur le remplit de nouveau.
10. Une quantité dans une autre unité que celle du lot est refusée : la
    conversion se fait à la saisie, par la [règle des conversions](conversions.md).
11. Un ajustement en niveau vaut sa fraction du conditionnement du lot
    (100 % plein, 50 % entamé, 15 % presque fini) ; sans conditionnement,
    il est refusé. Un ajout, une consommation ou une perte en niveau est
    refusé.

**Lot en niveau**

12. Un ajout ou un ajustement fixe le niveau ; en quantité précise, il est
    refusé.
13. Une sortie précise se retire du niveau converti par le conditionnement,
    et le reste revient au niveau le plus proche :
    - plein à partir de 75 % du conditionnement ;
    - entamé à partir de 32,5 % ;
    - presque fini au-dessus de zéro ;
    - épuisé sinon.

    Sans conditionnement, ou dans une autre unité que lui, la sortie est
    refusée.
14. Une sortie en niveau est refusée : un niveau constaté est un
    ajustement. Une sortie sans quantité épuise le lot, comme pour un lot
    précis.

Les seuils de 75 % et 32,5 % sont les milieux entre les fractions de la
table des niveaux : le reste prend le niveau dont il est le plus près.

## Critères d'acceptation

- Chaque règle a au moins un cas, cas limites compris : correction par
  annulation ou ajustement, unité incompatible, sortie trop grande, seuils
  de niveau.
- Tous les cas passent le vérificateur de forme, puis l'implémentation du
  domaine (B-0024).

## Ce que la règle laisse de côté

- La confiance, que la [règle de la confiance](confiance.md) calcule à part.
- La fusion des journaux de deux appareils, qui se décide avec la
  synchronisation (B-0007).
