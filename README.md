# Travaux pratiques Java — TP1 à TP7

Ce dépôt regroupe les **TP1 collections**, **TP2 fichiers**, **TP3 Swing**, **TP4 JDBC**, **TP5 RMI**,
**TP6 multithreading** et **TP7 sockets TCP**.
Java 21 et Maven sont nécessaires. Le TP4 utilise le pilote MySQL fourni par Maven.

## TP1 — Livres et collections

Les quatre exercices sont dans `src/main/java/tp/tp1`.
Voir le [guide TP1](docs/TP1_COLLECTIONS.md) et [l'énoncé](src/main/resources/TP1-POO.pdf).
Après compilation :

```powershell
java -cp target/classes tp.tp1.exercice1.TestLivre
java -cp target/classes tp.tp1.exercice2.Main
java -cp target/classes tp.tp1.exercice3.Main
java -cp target/classes tp.tp1.exercice4.Main
```

## TP2 — Entrées/sorties et fichiers

Les cinq exercices sont dans `src/main/java/tp/tp2`.
Voir le [guide TP2](docs/TP2_FICHIERS.md) et [l'énoncé](src/main/resources/TP2.pdf).
Après compilation, exemples de lancement :

```powershell
java -cp target/classes tp.tp2.exercice1.Moyenne
java -cp target/classes tp.tp2.exercice2.Arborescence src
java -cp target/classes tp.tp2.exercice3.Main . .pdf 0
java -cp target/classes tp.tp2.exercice5.Ecrire
java -cp target/classes tp.tp2.exercice5.Lire
```

Le guide donne aussi les commandes de copie et de téléchargement de l'exercice 4.

## TP3 — Interfaces graphiques Swing

Les six exercices sont dans `src/main/java/tp/tp3`.
Voir le [guide TP3](docs/TP3_SWING.md) et [l'énoncé](src/main/resources/TP3.pdf).
Après compilation, lancer séparément :

```powershell
java -cp target/classes tp.tp3.exercice1.FenetreSimple
java -cp target/classes tp.tp3.exercice2.CompteurClics
java -cp target/classes tp.tp3.exercice3.Decouverte
java -cp target/classes tp.tp3.exercice4.Calculatrice
java -cp target/classes tp.tp3.exercice5.Dessin
java -cp target/classes tp.tp3.exercice6.ImagePanneau
```

## TP4 — JDBC, MySQL et formulaire Swing

Les deux exercices sont dans `src/main/java/tp/tp4`.
Voir le [guide TP4](docs/TP4_JDBC.md) et [l'énoncé](src/main/resources/TP4.pdf).
Importer `src/main/resources/tp4/schema.sql` dans MySQL ou MariaDB,
puis configurer la connexion selon le guide.

```powershell
mvn test dependency:copy-dependencies "-DincludeScope=test"
java -cp "target/classes;target/dependency/*" tp.tp4.Testdb
java -cp "target/classes;target/dependency/*" tp.tp4.GestionBD
```

Le formulaire permet d'ajouter, afficher, modifier et supprimer des personnes.

## TP5 — Java RMI

Un client utilise à distance un compte bancaire : crédit, débit et consultation du solde.
Les quatre classes sont dans `src/main/java/tp/tp5`.
Voir le [guide TP5](docs/TP5_RMI.md) et [l'énoncé](src/main/resources/TP5.pdf).

Après compilation, démarrer le serveur dans un premier terminal :

```powershell
java -cp target/classes tp.tp5.Serveur
```

Puis lancer le client dans un deuxième terminal :

```powershell
java -cp target/classes tp.tp5.Client localhost 1099 solde
java -cp target/classes tp.tp5.Client localhost 1099 crediter 10
java -cp target/classes tp.tp5.Client localhost 1099 debiter 5
```

Le solde initial est de 15.50 DH. Le registre RMI est créé automatiquement.
Le guide explique le lancement depuis un autre répertoire et une autre machine.

## TP6 — Multithreading

Les solutions sont dans `src/main/java/tp/tp6`, un package par exercice.
Voir le [compte rendu TP6](docs/TP6_MULTITHREADING.md) pour les réponses,
les explications et les expériences, ainsi que [l'énoncé](src/main/resources/TP6_multithreading.pdf).
L'exercice 1 est théorique ; l'exercice 4 illustre les deux méthodes de création.
Le dernier exercice du PDF est numéroté 7 ici pour éviter le doublon de numéro 5.

Après compilation, lancer chaque exercice séparément :

```powershell
java -cp target/classes tp.tp6.exercice2.Main
java -cp target/classes tp.tp6.exercice3.Main
java -cp target/classes tp.tp6.exercice4.Main
java -cp target/classes tp.tp6.exercice5.DemonstrationIncorrecte
java -cp target/classes tp.tp6.exercice5.Main
java -cp target/classes tp.tp6.exercice6.Main 10
java -cp target/classes tp.tp6.exercice7.Main 20 10 1000 1000
```

Le TP7 conserve ses packages et commandes de lancement ci-dessous.

## Compiler et vérifier

Depuis la racine du projet :

```powershell
mvn test dependency:copy-dependencies "-DincludeScope=test"
.\verifier.ps1
```

`mvn test` compile les sources et les programmes de vérification.
Le script `verifier.ps1` exécute ensuite les tests de tous les TP réalisés.
Sous Linux/macOS, après `mvn test dependency:copy-dependencies -DincludeScope=test` :

```bash
java -cp target/classes:target/test-classes tp.VerificationIntegration
java -cp target/classes:target/test-classes tp.tp6.VerificationMultithreading
java -cp target/classes:target/test-classes tp.tp5.VerificationRmi
java -cp target/classes:target/test-classes tp.tp1.VerificationCollections
java -cp target/classes:target/test-classes tp.tp2.VerificationFichiers
java -Djava.awt.headless=true -cp target/classes:target/test-classes tp.tp3.VerificationSwing
java -Djava.awt.headless=true -cp 'target/classes:target/test-classes:target/dependency/*' tp.tp4.VerificationJdbc
```

Dans IntelliJ IDEA : ouvrir le `pom.xml` comme projet Maven, sélectionner le JDK 21,
puis exécuter le `main` du serveur avant celui du client.
Les arguments se règlent dans **Run > Edit Configurations > Program arguments**.

## TP7 — Exercice 1 : phrase et accusé de réception

Ouvrir deux terminaux à la racine du projet.

Terminal serveur :

```powershell
java -cp target/classes tp.exercice1.SocketServeur 10000
```

Terminal client :

```powershell
java -cp target/classes tp.exercice1.SocketClient localhost 10000
```

Le client envoie « ma première socket » ; le serveur affiche la phrase et
l'adresse du client, puis répond « bien reçu ».
Phrase personnalisée :

```powershell
java -cp target/classes tp.exercice1.SocketClient localhost 10000 "Bonjour serveur"
```

Le code des deux classes est commenté. Le serveur traite une connexion, puis s'arrête.

## TP7 — Exercice 2 : objet voiture

Terminal serveur (ajout de 50 litres) :

```powershell
java -cp target/classes tp.exercice2.ServeurVoiture 10000 50
```

Terminal client :

```powershell
java -cp target/classes tp.exercice2.ClientVoiture localhost 10000 Berline Renault
```

La voiture part avec 0 litre et revient avec 50/300 litres. Le serveur appelle
`setCarburant()`, puis retourne l'objet modifié au client.
Pour constater le débordement, relancer le serveur avec `350` au lieu de `50`,
puis relancer le client : résultat 300/300 litres et 50 litres débordés.
Le serveur traite une connexion, puis s'arrête.

## TP7 — Exercice 3 : personnes et identifiant

Terminal serveur :

```powershell
java -cp target/classes tp.exercice3.ServeurPersonnes 10000
```

Terminal client :

```powershell
java -cp target/classes tp.exercice3.ClientPersonnes localhost 10000 20 Amine 22 Sara
```

Chaque paire est composée d'un âge puis d'un nom. Mettre un nom contenant des
espaces entre guillemets. Sans paire, le client utilise Amine, 20 ans.
Chaque personne reçoit en réponse l'identifiant de sa connexion cliente.
Amine et Sara reçoivent donc tous deux 1. Un second lancement du client reçoit 2.
Le serveur reste actif ; arrêter avec **Ctrl+C**. Pour le limiter à deux clients :

```powershell
java -cp target/classes tp.exercice3.ServeurPersonnes 10000 2
```

## Tester sur deux machines

1. Installer Java 21 sur les deux machines et copier le projet compilé, ou le compiler sur chacune.
2. Relier les machines au même réseau accessible.
3. Sur le serveur, exécuter `ipconfig` (Windows) et relever son IPv4,
   par exemple `192.168.1.20`.
4. Démarrer le serveur de l'exercice choisi sur le port 10000.
5. Si nécessaire, autoriser Java ou le port TCP 10000 dans le pare-feu du serveur
   pour le réseau privé utilisé.
6. Sur l'autre machine, lancer le client en remplaçant `localhost` par cette IPv4 :

```powershell
java -cp target/classes tp.exercice1.SocketClient 192.168.1.20 10000
java -cp target/classes tp.exercice2.ClientVoiture 192.168.1.20 10000 Berline Renault
java -cp target/classes tp.exercice3.ClientPersonnes 192.168.1.20 10000 20 Amine
```

Ces commandes sont trois essais séparés : lancer le serveur correspondant avant chacun.
Le port doit être identique des deux côtés. Les serveurs écoutent sur les interfaces
disponibles. Les essais sur deux machines demandent une seconde machine et restent
à effectuer dans votre environnement.

## Dépannage

- **Connection refused** : démarrer d'abord le serveur et vérifier l'adresse et le port.
- **Address already in use** : arrêter le serveur précédent ou choisir un autre port.
- **Connect timed out** : vérifier le réseau, l'IPv4 et le pare-feu.
- **Read timed out** : le correspondant n'a pas envoyé les données attendues en 15 secondes.
- **ClassNotFoundException** : exécuter les commandes depuis la racine après compilation.
- Le délai de connexion client est de 5 secondes. Le délai de lecture est de 15 secondes.
  L'attente d'une nouvelle connexion par le serveur n'a pas de limite de temps.

## Compte rendu et GitHub

Voir [le compte rendu](docs/COMPTE_RENDU.md) pour les protocoles, schémas et choix.
Le projet est disponible dans le dépôt
[Slait-Abdelilah/tp1-java-sockets](https://github.com/Slait-Abdelilah/tp1-java-sockets).
Pour le récupérer :

```powershell
git clone https://github.com/Slait-Abdelilah/tp1-java-sockets.git
cd tp1-java-sockets
mvn test
```
