## TP 07

### Étapes 4-5 — Durée du workflow

| Run     | Heure | Durée | Lien du run |
| ------- | ----- | ----- | ----------- |
| prévu   | 09:03 | 45 s  | —           |
| 1er run | 09:15 | 27 s  | https://github.com/Salaggg/demo-cicd-molina/actions/runs/50008160113/attempts/1 |
| 2e run  | 09:28 | 16 s  | https://github.com/Salaggg/demo-cicd-molina/actions/runs/50008160113/attempts/2 |

- Cache 1er run : `maven cache is not found`
- Cache 2e run : `Cache hit for: setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f`
- Cause :au 1er run le cache Maven n'existait pas, donc toutes les dépendances ont été téléchargées puis sauvegardées en fin de job ; au 2e run le cache a été restauré, plus besoin de télécharger, d'où 27 s → 16 s. 

### Étape 7 — Échec volontaire (maven.compiler.release = 25)

- Prédiction :  build (25) restera vert, build (21) échouera car un JDK 21 ne peut pas compiler pour une version plus récente (25). 
- Erreur exacte : `[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.15.0:compile (default-compile) on project demo-cicd: Fatal error compiling: error: release version 25 not supported -> [Help 1]`

### Étape 10 — Upload sans fichier (sans if-no-files-found: error)

- Prédiction :job 25 plante 
- Ligne affichée par l'upload : `No files were found with the provided path: dossier-inexistant/. No artifacts will be uploaded.`
- Résultat : job vert avec un warning, aucun artifact publié dans le run.

## TP 08

### Étape 7 — Seuil JaCoCo 80 % sur Version

- Prédiction : le build échouera ; aucun test n'appelle nextPatch(), et les deux cas d'erreur (nombre négatif, lettres) ne sont jamais déclenchés.
- Verdict JaCoCo : `Rule violated for class org.sebsy.cicd.Version: instructions covered ratio is 0.77, but expected minimum is 0.80` → BUILD FAILURE, prédiction juste.

### Étape 12 — SpotBugs attrape un bug volontaire

- Ligne : `[ERROR] Low: Comparison of String objects using == or != in org.sebsy.cicd.App.health(HttpExchange) [org.sebsy.cicd.App] At App.java:[line 38] ES_COMPARING_STRINGS_WITH_EQ`
- Run rouge : https://github.com/Salaggg/demo-cicd-molina/actions/runs/50101612535/job/154474471763?pr=2
- Ce que la règle reproche : `==` compare l'adresse mémoire des deux String et non leur contenu, donc HEALTH=down pourrait ne jamais être reconnu ; il faut `equals` / `equalsIgnoreCase`.
- Verdict local identique à la CI (BUILD FAILURE sur la même règle).
