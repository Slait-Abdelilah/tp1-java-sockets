# TP5 — Gestion d'un compte bancaire avec Java RMI

Énoncé : [TP5.pdf](../src/main/resources/TP5.pdf).
Le PDF est nommé TP5 mais son titre indique « TP6 - RMI ».
Le projet utilise le nom TP5 pour le distinguer du TP6 multithreading.

Le code est dans `src/main/java/tp/tp5`. Il utilise quatre classes simples,
des conditions, des méthodes synchronisées et quelques commentaires courts.

## 1. Interface distante

`CompteDistant` étend `Remote` et déclare les trois opérations du PDF :

```java
void debiter(double montant) throws RemoteException;
void crediter(double montant) throws RemoteException;
double lire_solde() throws RemoteException;
```

L'interface définit ce que le client peut appeler à distance.
Chaque méthode déclare `RemoteException`, car la communication peut échouer.

## 2. Implémentation du service

`Compte` étend `UnicastRemoteObject` et implémente `CompteDistant`.
Le constructeur initialise le solde. Le serveur crée le compte avec **15.50 DH**.

- `crediter()` ajoute le montant.
- `debiter()` retire le montant si le solde est suffisant.
- `lire_solde()` retourne le solde courant.

Les montants doivent être strictement positifs et finis.
Un découvert est refusé. Les méthodes sont synchronisées pour protéger
le compte si plusieurs clients utilisent le service en même temps.
Le type `double` est conservé pour respecter l'interface de l'énoncé.
Le compte reste en mémoire : redémarrer le serveur réinitialise son solde.

## 3. Enregistrement auprès de RMI Registry

Le serveur crée le registre avec :

```java
Registry registre = LocateRegistry.createRegistry(portRegistre);
Compte compte = new Compte(15.50, portService);
registre.rebind("Compte", compte);
```

Le registre permet au client de trouver le service sous le nom `Compte`.
Le port du registre est **1099** et celui du service **1100** par défaut.
Ces deux ports sont distincts.

## 4. Fichiers nécessaires

Les fichiers sources sont :

| Fichier | Rôle |
| --- | --- |
| CompteDistant.java | Interface connue du client et du serveur |
| Compte.java | Opérations sur le compte distant |
| Serveur.java | Création et enregistrement du compte |
| Client.java | Recherche du compte et appels distants |

Compiler depuis la racine :

```powershell
mvn test
```

Maven produit les fichiers `.class` dans `target/classes/tp/tp5`.
Avec Java 21, RMI génère automatiquement le stub utilisé par le client.
Il n'est pas nécessaire de lancer l'ancien outil `rmic`, ni de créer un fichier
de politique pour un SecurityManager.
Le registre est créé par le serveur : aucune commande `rmiregistry` séparée
n'est nécessaire.

## 5. Lancement du serveur

Dans un premier terminal, à la racine du projet :

```powershell
java -cp target/classes tp.tp5.Serveur
```

Sortie attendue :

```text
Serveur prêt : localhost:1099
Compte enregistré ; port du service : 1100
Solde initial : 15.50 DH
Attente des invocations des clients...
```

Le serveur reste actif. Utiliser **Ctrl+C** pour l'arrêter.

Pour choisir d'autres ports :

```powershell
java -cp target/classes tp.tp5.Serveur 2099 2100 localhost
```

## 6. Lancement du client

Dans un deuxième terminal, à la racine du projet, démarrer les commandes
suivantes dans cet ordre, avec un serveur qui vient de démarrer :

```powershell
java -cp target/classes tp.tp5.Client localhost 1099 solde
java -cp target/classes tp.tp5.Client localhost 1099 crediter 10
java -cp target/classes tp.tp5.Client localhost 1099 debiter 5
```

Résultats : **15.50 DH**, puis **25.50 DH**, puis **20.50 DH**.
Sans arguments, le client consulte le solde sur localhost:1099.
Utiliser un point pour les décimales, par exemple `4.50`.

Le client obtient le registre, puis le service :

```java
Registry registre = LocateRegistry.getRegistry(adresse, port);
CompteDistant compte = (CompteDistant) registre.lookup("Compte");
```

Les appels sur `compte` sont ensuite transmis au serveur par RMI.

### Depuis un autre répertoire

Utiliser un chemin absolu vers les classes compilées :

```powershell
cd $env:TEMP
java -cp E:\Td1\target\classes tp.tp5.Client localhost 1099 solde
```

Adapter le chemin si le projet est déplacé.

### Depuis une autre machine

1. Installer Java 21 et compiler le projet sur les deux machines.
2. Sur le serveur, relever l'IPv4 avec `ipconfig`, par exemple 192.168.1.20.
3. Lancer le serveur avec cette adresse :
   `java -cp target/classes tp.tp5.Serveur 1099 1100 192.168.1.20`.
4. Rendre les ports TCP **1099 et 1100** accessibles depuis la machine cliente
   sur le réseau utilisé.
5. Sur la machine cliente, lancer :
   `java -cp target/classes tp.tp5.Client 192.168.1.20 1099 solde`.

Le troisième argument du serveur fixe l'adresse annoncée dans le stub RMI.
Mettre `localhost` à cet endroit empêcherait une autre machine de joindre
correctement le service. Le client utilise le port du registre, pas celui
du service, dans sa commande.

Les essais sur deux machines restent à effectuer avec le réseau disponible.

## Vérification et erreurs courantes

`.\verifier.ps1` compile et vérifie les trois TP.
`mvn test` seul compile les programmes de vérification sans les exécuter.

Le test TP5 démarre un vrai serveur dans une JVM séparée, puis effectue
des appels RMI. Il vérifie le solde initial, les crédits, les débits,
les montants refusés et l'exécution du client depuis un autre répertoire.
Résultat obtenu avec Java 21 : **26 vérifications TP5 réussies**.
Les 27 vérifications sockets et les 77 vérifications multithreading passent aussi.

Sous Linux/macOS, après compilation :

```bash
java -cp target/classes:target/test-classes tp.tp5.VerificationRmi
```

- Connexion refusée : démarrer le serveur et vérifier son adresse et son port.
- Port occupé : arrêter l'ancien serveur ou choisir deux autres ports.
- Service introuvable : vérifier le nom `Compte` et le bon registre.
- Solde insuffisant : réduire le montant du débit.
- Classe introuvable : vérifier le chemin `-cp`.
