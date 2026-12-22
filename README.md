# JustCook

Un assistant de cuisine pour Android : il connaît ton stock, propose en quelques
secondes un repas faisable, et prépare les courses pour que rien ne se perde.

L'app est en construction : il n'y a encore rien à installer. Ce qu'elle fera est
dans la [spécification](docs/specification.md), et comment elle est faite dans
l'[architecture](docs/architecture.md).

## Construire l'app

```sh
app/preparer-machine.sh                # le kit Android, sur une machine Linux neuve
./gradlew test                         # les tests
./gradlew :app:android:assembleDebug   # l'APK
```

## Licence

Copyright (C) 2026 theodubus. Le code et la documentation de JustCook sont sous
[licence publique générale GNU Affero, version 3](LICENSE) : qui le modifie et le
propose à d'autres, même par un serveur, publie ses modifications.

Des données gardent la leur :

- les photos de produits du [corpus d'essai](banc/corpus/README.md) viennent
  d'Open Food Facts, sous CC BY-SA 3.0 ;
- les durées de conservation et les masses du
  [référentiel d'aliments](docs/specs/referentiel.md) viennent de FoodKeeper et de
  FoodData Central, du ministère américain de l'agriculture, libres de droits.
