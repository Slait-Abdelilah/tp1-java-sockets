# TP6 — Multithreading Java

Énoncé : [TP6_multithreading.pdf](../src/main/resources/TP6_multithreading.pdf).
Le fichier porte le nom TP6, tandis que son en-tête indique « TP5 - Thread ».
On retient TP6 pour l'organisation du projet. Le dernier exercice, de nouveau
numéroté 5 dans le PDF après l'exercice 6, est appelé **exercice 7** ici.

Prérequis : Java 21 et Maven. Compiler avec `mvn test`.
Les packages commencent par `tp.tp6` pour conserver le TP7 sockets existant.
Les commandes suivantes se lancent à la racine du projet.

## Exercice 1 — Deux méthodes de création

Les deux méthodes classiques demandées sont :

1. Étendre `Thread`, redéfinir `run()`, puis appeler `start()`.
2. Implémenter `Runnable`, passer la tâche à un `Thread`, puis appeler `start()`.

```java
class MonThread extends Thread {
    @Override public void run() {
        System.out.println(Thread.currentThread().getName());
    }
}
class MaTache implements Runnable {
    @Override public void run() {
        System.out.println(Thread.currentThread().getName());
    }
}
// Dans main :
new MonThread().start();
new Thread(new MaTache(), "MonThreadRunnable").start();
```

| Héritage de Thread | Implémentation de Runnable |
| --- | --- |
| La classe représente directement un thread | La classe représente une tâche |
| Utilise l'unique héritage de classe Java | Permet d'étendre une autre classe |
| Lie le travail à son mécanisme d'exécution | Sépare la tâche du thread qui l'exécute |
| Une instance Thread ne démarre qu'une fois | Une tâche peut être confiée à plusieurs threads |

Appeler `run()` directement exécute la méthode sur le thread appelant.
`start()` crée une exécution concurrente qui appelle ensuite `run()`.
`join()` attend la fin d'un thread. L'exercice 4 montre les deux méthodes en pratique.
Une tâche partagée doit protéger son état mutable si plusieurs threads y accèdent.

## Exercice 2 — Alphabet et nombres

```powershell
java -cp target/classes tp.tp6.exercice2.Main
```

Deux tâches `Runnable` affichent respectivement les 26 lettres de a à z et les
nombres de 1 à 26. Les deux threads sont démarrés avant d'attendre leur fin.
Chaque séquence conserve son ordre ; leur entrelacement dépend de l'ordonnanceur.
Il est possible qu'une séquence s'affiche entièrement avant l'autre.
La concurrence ne garantit ni l'alternance, ni une exécution simultanée.

## Exercice 3 — Compteurs

```powershell
java -cp target/classes tp.tp6.exercice3.Main
```

Les paramètres reprennent ceux du PDF :

| Thread | Initiale | Incrément | Pause | Itérations |
| --- | ---: | ---: | ---: | ---: |
| Croissant | 0 | +1 | 30 ms | 10 |
| Décroissant | 0 | -1 | 100 ms | 10 |

Le programme affiche la valeur avant de l'incrémenter : de 0 à 9 et de 0 à -9.
Après les dix incréments, les valeurs finales sont 10 et -10.
Le compteur croissant finit généralement avant l'autre. Les pauses sont des
durées minimales de suspension, pas une garantie d'ordonnancement exact.
Les compteurs ont des états indépendants : aucun verrou commun n'est nécessaire.
Une interruption pendant une pause arrête le compteur et restaure le statut
d'interruption, au lieu d'ignorer l'exception.

## Exercice 4 — Noms, sommeil aléatoire et join

```powershell
java -cp target/classes tp.tp6.exercice4.Main
```

Le programme lance trois threads issus de `Thread`, attend leur fin, puis fait
de même avec trois threads exécutant une même tâche `Runnable` sans état mutable.
Chaque thread attend une durée aléatoire de 0 à 200 ms inclus, puis affiche son
nom, vingt fois : 60 affichages par méthode, 120 en tout.
Le message « Fin méthode … » vient après tous les affichages du groupe.

Le code du PDF est corrigé : affichage à l'intérieur de la boucle, méthode
`main` complète, syntaxe Java valide et tirage aléatoire correct.
`(int) Math.random() * 200` donne toujours zéro ; on utilise
`ThreadLocalRandom.current().nextInt(201)`.

## Exercice 5 — Compte bancaire commun

### Observer une version incorrecte

```powershell
java -cp target/classes tp.tp6.exercice5.DemonstrationIncorrecte
```

Le compte démarre à 200 DH. P1 et P2 vérifient le solde, attendent 500 ms puis
retirent 20 DH, dix tentatives chacun. Sans verrou commun, la vérification et le
retrait sont séparés : un thread peut agir sur un solde devenu obsolète.
Même avec `volatile`, `solde -= montant` n'est pas atomique. Un découvert ou des
mises à jour perdues sont possibles. Une exécution peut aussi sembler correcte :
une erreur de concurrence n'est pas obligatoirement visible à chaque lancement.

### Version synchronisée

```powershell
java -cp target/classes tp.tp6.exercice5.Main
```

`Compte` possède un solde privé initialisé à 200, `retirer()` et `getSolde()`.
Les deux threads nommés P1 et P2 partagent le même objet `Tache` et le même compte.
`effectuerRetrait()` verrouille le compte pendant toute la séquence
**vérification → pause de 500 ms → retrait**.

Les opérations du compte sont elles-mêmes synchronisées, et un retrait invalide
est refusé. Les moniteurs Java sont réentrants : une tâche qui détient le verrou
du compte peut appeler ses méthodes synchronisées.

Résultat attendu : 20 tentatives au total, 10 retraits de 20 DH acceptés,
10 refus et un solde final de 0 DH. La répartition des retraits entre P1 et P2
n'est pas garantie équitable. `sleep()` conserve le verrou : ici c'est un choix
pédagogique pour reprendre exactement la séquence demandée.
L'exécution dure environ cinq secondes pour les dix retraits acceptés.

## Exercice 6 — Producteur/consommateur, une case

```powershell
java -cp target/classes tp.tp6.exercice6.Main 10
```

Les classes sont `FileAttente`, `Producteur` et `Consommateur`.
Le producteur dépose les entiers de 0 à 9 ; le consommateur les retire et les
affiche dans cet ordre. Un booléen indique si la case est occupée.

- File pleine : le producteur appelle `wait()`.
- File vide : le consommateur appelle `wait()`.
- Après chaque changement d'état : `notifyAll()` réveille les threads en attente.

`wait()` libère le verrou, puis le reprend avant de retourner. Les conditions
sont vérifiées dans un `while` pour gérer les réveils intempestifs ou la concurrence
avec d'autres threads. `notifyAll()` ne libère pas immédiatement le verrou.

Le premier code fourni ne distingue pas une case pleine d'une case vide : il
peut relire une ancienne valeur ou écraser une valeur non consommée.
Le deuxième utilise `if` autour de `wait()` et ignore les interruptions : la
solution remplace `if` par `while`, propage l'interruption jusqu'au travailleur
et utilise `notifyAll()`.

Les boucles infinies du PDF sont remplacées par un nombre fini d'échanges,
identique des deux côtés, pour terminer proprement avec `join()`.
Les threads sont démarrés dans `main`, pas depuis leurs constructeurs.

## Exercice 7 — Buffer circulaire

```powershell
java -cp target/classes tp.tp6.exercice7.Main 20 10 1000 1000
```

Arguments : **capacité**, **nombre d'objets**, **pause maximale du producteur**,
**pause maximale du consommateur** (en ms). Valeurs par défaut : 20, 10, 1000, 1000.
Chaque pause est tirée aléatoirement entre 0 et son maximum inclus, dans la
limite de 1000 ms. La capacité doit être strictement positive et le nombre
d'objets positif ou nul.

`FileAttente<T>` contient un tableau d'objets, deux indices et un compteur.
Le dépôt stocke l'objet avant d'avancer l'indice ; le prélèvement le récupère,
libère sa case et avance son indice. Les indices reviennent au début avec
le modulo de la capacité. Le buffer conserve l'ordre FIFO.

Le code incomplet du PDF ne stockait pas l'objet et retournait une variable
non définie. Cette version stocke les objets, bloque quand nécessaire et se termine
après consommation de tous les éléments.

### Expériences à effectuer

```powershell
# Petit buffer et consommateur lent : le producteur attend souvent.
java -cp target/classes tp.tp6.exercice7.Main 1 10 0 1000

# Producteur lent : le consommateur attend souvent une nouvelle valeur.
java -cp target/classes tp.tp6.exercice7.Main 2 10 1000 0

# Buffer plus grand : davantage de production anticipée est possible.
java -cp target/classes tp.tp6.exercice7.Main 20 10 0 1000
```

Ces comportements sont des tendances : les pauses sont aléatoires.
Un grand buffer absorbe les pointes de production mais ne rend pas un consommateur
lent plus rapide. Le nombre d'objets reste toujours compris entre zéro et la capacité.
Avec un seul consommateur, les valeurs consommées restent 0, 1, 2, etc.
Les traces « déposé » et « prélevé » sont imprimées après les opérations :
leur ordre visuel peut différer de l'ordre des opérations, en raison de
l'ordonnancement entre la sortie du verrou et l'affichage.

```mermaid
sequenceDiagram
    participant P as Producteur
    participant F as FileAttente
    participant C as Consommateur
    C->>F: prendre()
    Note over C,F: File vide : wait() libère le verrou
    P->>F: mettre(objet)
    Note over F: Stockage, mise à jour des indices, notifyAll()
    F-->>C: Réveil et retour de l'objet
    Note over P,F: Si pleine : le producteur attend un prélèvement
```

## Tests et limites

`.\verifier.ps1` compile le projet puis vérifie le TP7 sockets et le TP6.
`mvn test` seul compile les programmes de vérification sans les lancer.
Sous Linux/macOS, lancer ensuite :

```bash
java -cp target/classes:target/test-classes tp.VerificationIntegration
java -cp target/classes:target/test-classes tp.tp6.VerificationMultithreading
```

Les tests TP6 exécutent les six programmes principaux dans des JVM distinctes.
Validation effectuée avec Java 21 : compilation Maven réussie,
**77 vérifications TP6 réussies** et **27 vérifications TP7 réussies**.
Ils vérifient les nombres d'affichages, l'ordre interne des séquences et
l'attente de fin des threads. Les modèles sont également testés pour :

- les retraits concurrents, le solde final et les retraits invalides ;
- le blocage et le réveil sur une file vide ou pleine ;
- 300 objets FIFO sans perte ni doublon, avec des capacités de 1, 2 et 20 ;
- l'interruption des attentes et du compteur ;
- le refus d'une capacité nulle.

La démonstration bancaire incorrecte n'est pas soumise à un résultat fixe :
son comportement dépend précisément d'une concurrence non maîtrisée.
Les tests ne prouvent pas toutes les exécutions possibles ; les invariants sont
protégés par les moniteurs dans les versions correctes.
Les démonstrations utilisent un producteur et un consommateur avec le même
nombre d'objets : elles ne définissent pas un protocole général de fermeture
d'une file en présence de travailleurs annulés.
