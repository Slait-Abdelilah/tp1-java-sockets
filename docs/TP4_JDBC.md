# TP4 — JDBC, MySQL et Swing

Énoncé : [TP4.pdf](../src/main/resources/TP4.pdf).
Le titre du PDF est TP6, mais le projet suit son nom TP4.
Le code est dans `src/main/java/tp/tp4`.

## Préparer le projet

Java 21 et Maven sont nécessaires. Maven installe le pilote MySQL Connector/J
et le copie avec ses dépendances dans `target/dependency` :

```powershell
mvn test dependency:copy-dependencies "-DincludeScope=test"
```

H2 est une dépendance de test : elle permet de vérifier JDBC sans installer un
serveur MySQL. L'application normale utilise MySQL.

## Exercice 1 — Base de données et console

Démarrer MySQL ou le serveur MariaDB de XAMPP.
Le script `src/main/resources/tp4/schema.sql` crée `dbessai`, la table
`personne(num, nom, prenom, age)` et trois personnes d'exemple.
Le champ num est une clé primaire auto-incrémentée.

Dans le client mysql, depuis la racine du projet :

```sql
SOURCE src/main/resources/tp4/schema.sql;
```

On peut aussi importer ce fichier depuis phpMyAdmin.
Le compte qui exécute le script doit avoir les droits de création nécessaires.
Le script ne supprime ni table ni base existante. Les identifiants 1, 2 et 3
déjà présents ne sont pas remplacés.

Configurer la connexion dans PowerShell si les valeurs par défaut ne conviennent pas :

```powershell
$env:TP4_DB_URL = 'jdbc:mysql://localhost:3306/dbessai?connectTimeout=3000&socketTimeout=5000'
$env:TP4_DB_USER = 'root'
$env:TP4_DB_PASSWORD = 'votre-mot-de-passe'
```

Par défaut, l'utilisateur est root et le mot de passe est vide, comme dans le PDF.
Aucun mot de passe personnel n'est enregistré dans le dépôt.

Lancer l'exercice console :

```powershell
java -cp "target/classes;target/dependency/*" tp.tp4.Testdb
```

`ExempleJdbc.loadDriver()` charge `com.mysql.cj.jdbc.Driver`, le nom actuel du
pilote fourni. `newConnection()` appelle DriverManager.
`listPersons()` récupère les personnes en ordre croissant d'âge, puis de numéro.
Les Connection, Statement et ResultSet sont fermés avec try-with-resources.

## Exercice 2 — Formulaire Swing

```powershell
java -cp "target/classes;target/dependency/*" tp.tp4.GestionBD
```

Le formulaire contient Nom, Prénom, Âge et les quatre boutons présents dans la figure :

- **Ajouter** : insérer une nouvelle personne.
- **Afficher** : recharger les données.
- **Mise à jour** : modifier la personne sélectionnée.
- **Supprimer** : supprimer la personne sélectionnée.

Cliquer sur une ligne du tableau remplit les champs et identifie précisément
la personne par son numéro. Les noms et prénoms sont requis, avec 100 caractères
au maximum ; l'âge doit être un entier positif ou nul.

Le tableau et le formulaire sont regroupés dans la même fenêtre pour faciliter
la sélection. Le tableau comporte aussi le numéro, afin de distinguer les homonymes.
Il utilise un DefaultTableModel non éditable : les modifications passent par les boutons.

Les requêtes d'ajout, de modification et de suppression sont des PreparedStatement.
Les valeurs saisies restent des paramètres, y compris lorsqu'elles contiennent
des apostrophes. Les messages d'erreur sont affichés sous le tableau.

Le code reste simple : les requêtes sont exécutées directement dans les actions
des boutons. Il convient à un petit TP local ; une requête lente peut retarder
la réponse de la fenêtre. La connexion par défaut possède des délais d'attente.

## Classes

| Classe | Rôle |
| --- | --- |
| Personne | Données d'une ligne |
| ExempleJdbc | Connexion et opérations SQL |
| Testdb | Consultation dans la console |
| Form | Champs, boutons et tableau |
| GestionBD | Ouverture de la fenêtre |

Form est un JPanel placé dans la JFrame de GestionBD.
Cette séparation permet de tester les événements sans ouvrir de fenêtre.

## Tests

`.\verifier.ps1` lance les vérifications de tous les TP.
Le TP4 utilise automatiquement une base H2 temporaire en mémoire, en mode MySQL.
Le script SQL du projet sert à créer la table et les données dans cette base.
Les instructions de création et de sélection de la base MySQL sont ignorées
uniquement pour ce test.

Les tests vérifient l'insertion, la consultation triée, la modification,
la suppression, les validations, les paramètres contenant des apostrophes
et les événements des quatre boutons.
Un aperçu est généré dans `target/tp4-verification/formulaire.png`.

Pour vérifier séparément sous Windows :

```powershell
java "-Djava.awt.headless=true" -cp "target/classes;target/test-classes;target/dependency/*" tp.tp4.VerificationJdbc
```

Sous Linux/macOS, remplacer les points-virgules du classpath par des deux-points.
Les tests sur un serveur séparé peuvent utiliser une base locale dédiée nommée
`tp4_test`, initialement vide :

```powershell
java "-Djava.awt.headless=true" -cp "target/classes;target/test-classes;target/dependency/*" tp.tp4.VerificationJdbc "jdbc:mysql://127.0.0.1:13306/tp4_test"
```

Ce mode de test utilise root sans mot de passe et écrit dans la base de test.
Pour l'application normale, utiliser les variables de connexion et le nom dbessai.

Validation effectuée avec Java 21 : **19 vérifications réussies sur H2**,
puis **19 vérifications réussies sur MariaDB 10.4** avec le pilote MySQL.
Le script SQL complet et le programme console ont aussi été exécutés sur
l'instance MariaDB isolée, arrêtée à la fin des essais.
Le script global a réussi les **357 vérifications des sept TP**.
L'aperçu du formulaire a été inspecté ; les fenêtres natives restent à essayer
dans la session graphique de l'utilisateur.
