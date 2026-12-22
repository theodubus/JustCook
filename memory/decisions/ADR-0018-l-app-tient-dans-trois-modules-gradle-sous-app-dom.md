<!-- socle: couche=decisions zone=publique -->
# ADR-0018 — L'app tient dans trois modules Gradle sous app/ : domaine, ecrans et android

> statut : acceptée · date : 2026-12-22 · lu : decisions@794a165f, ADR-0001@00a100f4, ADR-0002@166276b1, ADR-0003@ee1c8ff7, ADR-0010@7dba7a42, ADR-0011@a5309d35, ADR-0013@13bf3191, ADR-0017@a80e67cf, B-0021@fa1894bc, T-0001@5f31514c, T-0002@fa7543fc, J-2026-11-08-C@be28d3f0

## Contexte

La disposition du dépôt devait se fixer avec le squelette de l'app
(ADR-0001, ADR-0013). Trois choses la contraignent : le domaine est du code
pur, compilé et testé seul (ADR-0002) ; l'interface est dans le code commun,
pour être reprise sur iOS (ADR-0017) ; depuis sa version 9, le greffon
Android ne s'applique plus à un module multiplateforme pour produire une
app. Le prototype tenait dans un seul module, avec le greffon 8.13 et Compose
Multiplatform 1.11 (J-2026-11-08-C).

## Décision

- Le projet Gradle est à la racine du dépôt (`./gradlew`), ses modules sous
  `app/` :
  - `domaine` : les règles, en Kotlin commun, sans rien d'autre que la
    bibliothèque standard ;
  - `ecrans` : l'interface en Compose et son catalogue de textes, le
    français dans `values`, une autre langue dans `values-xx` (ADR-0011) ;
  - `android` : l'activité et l'APK, rien de plus.
- La pureté du domaine se vérifie par la tâche `verifierPurete`, que la
  commande des tests lance : une liste de modules admis, tout autre refusé,
  et aucun appel à Java, à Android ni à l'horloge du système dans ses
  sources. Une bibliothèque pure dont une règle aurait besoin s'ajoute à
  cette liste.
- Les versions sont figées dans `gradle/libs.versions.toml`, les dernières
  stables au 22 décembre 2026 : Gradle 9.9.4, greffon Android 9.5.3, Kotlin
  2.5.0, Compose Multiplatform 1.13.0. L'app vise l'API 37 d'Android et
  tourne dès Android 8 (API 26).
- Les cibles sont la JVM pour `domaine`, Android pour `ecrans`. Celles
  d'iOS s'ajouteront quand un Mac pourra les construire.
- Les tests se lancent sans téléphone : ceux du domaine sur la JVM, celui du
  lancement de l'app par Robolectric.
- L'app ne demande aucune permission, réseau compris, tant qu'aucune
  fonction n'en a besoin, et refuse la sauvegarde par Google (ADR-0010).

## Alternatives écartées

- **Un seul module, comme le prototype** : le greffon Android 9 ne le permet
  plus, et rien n'empêcherait une règle d'appeler Android.
- **Les versions du prototype** : elles marchaient, mais une app neuve
  commencerait avec une migration à faire.
- **Un dépôt à part pour l'app** : les cas d'essai (ADR-0003), les
  spécifications et la mémoire vivent ici, et l'app les rejoue.

## Conséquences

- Un module de plus se déclare dans `settings.gradle.kts`, et ses tests dans
  la tâche `test` de la racine.
- L'identifiant de l'app, `org.justcook`, ne se change plus une fois l'app
  publiée : il se confirme avec Théo avant la première publication.
- Réversible : déplacer un module ou changer une version ne touche pas au
  code des règles.
