# L'app d'essai (T-0009)

Jetable : elle mesure, sur le Galaxy A34 de Théo, le temps et la justesse de
la lecture d'un ticket et d'une phrase dite (B-0081). Cette branche ne se
fusionne pas.

1. **Le modèle.** « Télécharger » (2,5 Go, en Wi-Fi, une seule fois, reprise
   possible), puis « Charger (GPU) ». S'il ne se charge pas : « processeur ».
2. **Un ticket.** « Photographier », bien à plat, tout le ticket dans l'image.
   Deux lectures s'enchaînent. Touche chaque aliment faux pour le barrer, compte
   les oubliés avec « + », puis « Valider ». Trois à cinq tickets suffisent ;
   « Relire en JSON » ne sert qu'une fois, pour comparer à novembre.
3. **Une phrase**, comme « j'ai fini le lait » : une fois par « Dire au
   téléphone », une fois par « Dire à Gemma ». Dans les deux cas, touche
   « J'ai fini de parler » dès la fin de la phrase : la durée part de là.
   Note « Juste » ou « Faux » sous chaque résultat.
4. **Le relevé.** « Copier le relevé », puis le coller dans la conversation. Il
   ne porte que des durées et des décomptes, jamais ce qui a été lu ou dit.

Si tout marche, recommence un ticket après « Charger (GPU accéléré) ».

Construire : `./gradlew :app:essai:assembleDebug` ; tester :
`./gradlew :app:essai:testDebugUnitTest`. `essai.keystore` est une clé d'essai
sans valeur, pour qu'une correction s'installe par-dessus la version d'avant.
