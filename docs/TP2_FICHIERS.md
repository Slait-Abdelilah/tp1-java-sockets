# TP2 — Entrées/sorties et fichiers

Énoncé : [TP2.pdf](../src/main/resources/TP2.pdf).
Les cinq exercices sont dans `src/main/java/tp/tp2`.

Compiler avec `mvn test`. Les chemins contenant des espaces doivent être entre guillemets.

## Exercice 1 — Moyenne

```powershell
java -cp target/classes tp.tp2.exercice1.Moyenne
```

Saisir des nombres positifs ou nuls, puis -1. Un point sépare les décimales.
Les autres nombres négatifs et les valeurs incorrectes sont ignorés.
Une saisie vide produit « Aucun nombre saisi ».

L'exemple du PDF contient une erreur de calcul : **14, 8, 10, 6 donnent 9.5**,
et non 10.0. La sentinelle -1 n'entre pas dans la moyenne.

## Exercice 2 — Arborescence

```powershell
java -cp target/classes tp.tp2.exercice2.Arborescence src
```

`lister(String)` utilise `File`, affiche récursivement les dossiers avec
une indentation et donne la date de modification et la taille en octets
des fichiers. Un ensemble de chemins canoniques évite de revisiter le même
dossier par un lien. Les dossiers inaccessibles sont signalés.

## Exercice 3 — Filtres

```powershell
java -cp target/classes tp.tp2.exercice3.Main "C:\Windows" .exe 1000
```

Le programme présente les trois méthodes demandées : sélection manuelle des
fichiers .exe, `FilenameFilter` pour .exe et classe `FiltreFichier` pour une
extension et une taille. La taille est interprétée comme un **minimum inclusif**,
en octets. Les extensions sont comparées sans tenir compte de la casse.
La recherche ne descend pas dans les sous-dossiers et exclut les dossiers.

## Exercice 4 — Copies et téléchargement

Créer d'abord le dossier de destination, par exemple `target/tp2`.
Les commandes suivantes sont des exemples à adapter aux fichiers disponibles :

```powershell
java -cp target/classes tp.tp2.exercice4.CopieFichiers octets source.bin target/tp2/copie.bin
java -cp target/classes tp.tp2.exercice4.CopieFichiers tampon source.bin target/tp2/copie.bin
java -cp target/classes tp.tp2.exercice4.CopieFichiers texte source.txt target/tp2/majuscules.txt
java -cp target/classes tp.tp2.exercice4.CopieFichiers url "https://exemple.org/fichier.pdf" target/tp2/fichier.pdf
```

Remplacer l'URL d'exemple par celle d'un vrai fichier.

- `octets` : FileInputStream et FileOutputStream, copie exacte.
- `tampon` : BufferedInputStream et BufferedOutputStream, copie exacte.
- `texte` : flux de caractères UTF-8, transformation en majuscules.
- `url` : lecture de URLConnection et écriture binaire avec un tampon.

Le mode texte réécrit les fins de ligne avec celles du système et termine
chaque ligne par un saut de ligne. Il sert à modifier du texte, pas à copier
un PDF ou une image. Les modes octets et tampon refusent une destination
désignant le même fichier, pour éviter sa troncature. Une destination existante
différente est remplacée. Les fichiers de sortie sont choisis explicitement.

Le PDF dit que `bis.read()` lit une ligne : cette méthode lit en réalité un octet.
`BufferedReader.readLine()` lit une ligne de texte.

## Exercice 5 — Sérialisation

```powershell
java -cp target/classes tp.tp2.exercice5.Ecrire
java -cp target/classes tp.tp2.exercice5.Lire
```

Ces deux programmes séparés écrivent et lisent `chaines.ser` et `personne.ser`
dans `target/tp2`. Un autre dossier peut être passé en argument aux deux.

`Stockage` fournit `sauvegarderListe()`, `lireListe()`,
`SavePersonneToFile(Personne)` et `getPersonneFromFile()`.
`Personne implements Serializable` possède ici un nom, un prénom et un âge,
car la définition du cours n'est pas incluse dans le PDF.
Les flux sont fermés automatiquement avec try-with-resources.
Les lectures d'objets limitent les types attendus avec un filtre de désérialisation.

## Vérification

`.\verifier.ps1` vérifie aussi ce TP.
Le programme `tp.tp2.VerificationFichiers` teste les calculs, les deux copies
binaires, la modification du texte, un téléchargement HTTP depuis un serveur local,
les filtres, l'arborescence et les deux formes de sérialisation.
Les fichiers temporaires des tests sont supprimés après les essais.
Validation avec Java 21 : compilation réussie et **13 vérifications réussies**.
