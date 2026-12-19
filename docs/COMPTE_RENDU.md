# Compte rendu — TP n°7 : sockets TCP

## Objectif et organisation

Le TP met en pratique une communication client/serveur TCP : échange de chaînes,
sérialisation d'un objet et transmission de données primitives.
Les solutions se trouvent dans `tp.exercice1`, `tp.exercice2` et `tp.exercice3`.
`tp.Commun` centralise l'hôte par défaut, la validation des ports et la connexion.

## Exercice 1 — Commentaires et fonctionnement

`ServerSocket(port)` réserve un port d'écoute. `accept()` attend une connexion,
puis retourne un `Socket` dédié à cette connexion. `Socket(hôte, port)`, ici
remplacé par une connexion avec délai, constitue le côté client.

`getOutputStream()` et `getInputStream()` fournissent les flux TCP.
`ObjectOutputStream` et `ObjectInputStream` encodent et décodent les objets.
Chaque programme construit d'abord sa sortie, transmet l'en-tête avec `flush()`,
puis construit son entrée. Construire l'entrée en premier des deux côtés
pourrait bloquer les deux programmes en attente d'en-tête.

`writeObject()` envoie la phrase ou la réponse, `readObject()` attend l'objet.
Le serveur vérifie qu'il s'agit d'une chaîne et affiche l'adresse ainsi que le
port distant. `try-with-resources` ferme les flux et les sockets.

Le port d'écoute est 10000 par défaut. Le port temporaire affiché par le serveur
est celui du client. Le socket accepté conserve le port local du serveur :
TCP distingue les connexions par les adresses et ports des deux extrémités.
L'acceptation ne nécessite donc pas un nouveau port local serveur.

```mermaid
sequenceDiagram
    participant C as SocketClient
    participant S as SocketServeur :10000
    Note over S: Création du ServerSocket, puis accept()
    C->>S: Connexion TCP
    S-->>C: Connexion acceptée
    Note over C,S: En-têtes ObjectOutputStream dans les deux sens
    C->>S: String « ma première socket »
    Note over S: Lecture et affichage de la phrase et de son origine
    S-->>C: String « bien reçu »
    Note over C,S: Fermeture des flux et de la connexion
```

Sur une seule machine, utiliser `localhost`. Sur deux machines, utiliser l'IPv4 du
serveur et rendre le port accessible sur le réseau. La procédure est dans le README.

## Exercice 2 — Transfert d'une voiture

`Voiture implements Serializable` permet de transférer ses champs d'instance.
Un `serialVersionUID` explicite identifie la version de sa forme sérialisée.
La capacité, constante statique de 300 litres, n'est pas un champ d'instance transmis.

Le client crée une voiture avec un type, un modèle et zéro litre. Le serveur reçoit
une copie, appelle `setCarburant(quantite)`, puis renvoie son état au client.
Le retour est nécessaire : modifier la copie distante ne modifie pas automatiquement
l'objet initial dans la JVM cliente.

La quantité de remplissage est un argument du serveur (50 par défaut).
Le carburant est plafonné à 300 et le surplus est affiché.
Une quantité négative est refusée ; atteindre exactement la capacité ne déborde pas.
Ces corrections précisent les cas limites du code fourni dans l'énoncé.
Le nom de classe `Voiture` suit la convention Java de majuscule initiale.

```mermaid
sequenceDiagram
    participant C as ClientVoiture
    participant S as ServeurVoiture
    C->>S: Connexion TCP et en-têtes des flux
    C->>S: Voiture(type, model, carburant=0)
    Note over S: setCarburant(50)
    S-->>C: Voiture(carburant=50)
    Note over C: Affichage de l'objet retourné
```

Les flux objets ont un filtre limitant les types attendus, la profondeur, les
références et le volume contrôlé par le filtre. Les objets lus sont également
vérifiés avant utilisation. Ces exemples sont destinés aux essais du TP sur un
réseau de confiance : ils n'ajoutent ni authentification ni chiffrement.

## Exercice 3 — Personnes

Le protocole de chaque échange est :

| Direction | Données, dans cet ordre | Méthodes |
| --- | --- | --- |
| Client → serveur | âge (int), nom (String) | writeInt, writeUTF |
| Serveur → client | identifiant du client (int) | writeInt |

Le destinataire utilise respectivement `readInt`, `readUTF` et `readInt`.
`writeUTF` utilise l'UTF modifié de Java, avec une longueur encodée sur deux octets :
le nom est limité à 65535 octets encodés. Le protocole exige le même ordre de lecture
et d'écriture des deux côtés.

L'énoncé demande l'identificateur **du client** : on choisit un numéro par connexion
TCP, à partir de 1. Plusieurs personnes d'un même client reçoivent le même numéro.
Une nouvelle connexion reçoit le numéro suivant. Le compteur repart à 1 lors du
redémarrage du serveur ; il ne s'agit pas d'un identifiant persistant de personne.

```mermaid
sequenceDiagram
    participant A as Client A
    participant S as ServeurPersonnes
    participant B as Client B
    A->>S: Connexion (identifiant attribué : 1)
    A->>S: int 20, UTF « Amine »
    S-->>A: int 1
    A->>S: int 22, UTF « Sara »
    S-->>A: int 1
    Note over A,S: A ferme sa connexion
    B->>S: Connexion (identifiant attribué : 2)
    B->>S: int 25, UTF « Élodie »
    S-->>B: int 2
```

Le serveur traite les clients successivement. Un client doit terminer sa session
avant que le serveur traite le suivant. Le multithreading n'est pas exigé dans
l'énoncé. Une session invalide est signalée, puis le serveur accepte la suivante.
Les âges négatifs et les noms vides sont refusés.

## Validation

Le programme `src/test/java/tp/VerificationIntegration.java` lance les véritables
serveurs et clients dans des JVM distinctes et vérifie leurs sorties et leur
terminaison. Chaque scénario choisit un port local disponible et attend le signal
`PRET` du serveur avant de démarrer le client.

Scénarios couverts :

- Phrase du TP et phrase avec accents et caractères arabes.
- Remplissage à 50 litres, exactement 300 litres et débordement à 350 litres.
- Deux personnes sur une connexion : identifiant stable.
- Deux connexions successives : identifiants distincts, noms et âges conservés.
- Remplissages successifs et refus d'une quantité négative.

Commande complète : `.\verifier.ps1`.
Résultat obtenu avec Java 21 : compilation Maven réussie et **27 vérifications réussies**.
Le test Unicode envoie directement la chaîne depuis la JVM de vérification pour
éviter la conversion des arguments de processus par la page de codes Windows.
Le script échoue si la compilation ou une vérification échoue.
La vérification est explicite : `mvn test` seul compile ce programme sans l'exécuter.
Les essais sur deux machines ne sont pas automatisés ; conserver leurs sorties
client et serveur après les avoir réalisés suivant le README.
