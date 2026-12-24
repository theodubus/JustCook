<!-- socle: couche=backlog zone=publique -->
# B-0091 — Le contrôle tests.creux dit sans assertion un test Kotlin qui en a une, après une chaîne brute commencée sur la ligne de son accolade

> statut : fait · origine : J-2026-12-23-B, J-2026-12-23-O · pour : socle · lu : backlog@c56ae06d · ref : ce commit

Un test Kotlin lit une réponse JSON écrite en chaîne brute, dont la première accolade est sur
la ligne qui ouvre les triples guillemets, puis finit par une assertion :

```kotlin
@Test
fun lit_un_produit() {
    val reponse = lire("""{"code": 1,
        "nom": "Lait"
    }""")
    assertEquals("Lait", reponse.nom)
}
```

`tests.creux` le refuse : « test `lit_un_produit` sans assertion : il passe sans rien
mesurer ». Attendu : rien, l'assertion est là.

La cause, vue dans `tests_reader.py` : les littéraux se masquent ligne par ligne, sans
connaître les triples guillemets. Sur la première ligne, `"{"` passe pour une chaîne et
l'accolade ouvrante disparaît ; sur la dernière, l'accolade fermante compte. Le corps du test
semble finir là, avant l'assertion. Une chaîne brute qui s'ouvre seule sur sa ligne passe, de
même que le même test écrit `= runTest { … }`.

Ce que ça coûte : à chaque fois, chercher pourquoi un test juste est refusé, puis sortir la
chaîne du test pour contenter le contrôle. Vu deux fois, à la 0.3.0.

Vu avec le socle 0.5.0.

## Satisfait quand

- [x] l'humain a envoyé l'issue
