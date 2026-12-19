# TP1 — Livres, généricité et collections

Énoncé : [TP1-POO.pdf](../src/main/resources/TP1-POO.pdf).
Solutions dans `src/main/java/tp/tp1`, de niveau intermédiaire.

## Lancer les exercices

Compiler avec `mvn test`, puis lancer séparément :

```powershell
java -cp target/classes tp.tp1.exercice1.TestLivre
java -cp target/classes tp.tp1.exercice2.Main
java -cp target/classes tp.tp1.exercice3.Main
java -cp target/classes tp.tp1.exercice4.Main
```

## Exercice 1

`Livre` possède quatre attributs privés : titre, auteur, prix, nbPages.
Les trois constructeurs permettent de créer un livre vide, un livre sans prix
ou un livre avec tous ses attributs. Un prix absent vaut zéro.
Les accesseurs et modificateurs permettent de lire et modifier ces valeurs.

`afficheToi()` affiche le livre et `toString()` produit sa description.
Le PDF mentionne `void toString()` : la signature Java correcte est
`public String toString()`, car cette méthode redéfinit celle de `Object`.

Pour cette classe, deux livres sont égaux quand leurs quatre attributs sont égaux.
`equals()` compare le contenu au lieu de l'identité des objets.
`hashCode()` garantit que deux livres égaux ont le même code de hachage.
Cela permet aux collections comme HashSet et HashMap de fonctionner correctement.
Ne pas modifier les attributs utilisés par ces méthodes pendant que le livre
sert de clé ou d'élément d'un ensemble basé sur le hachage.

## Exercice 2

Le programme crée un tableau de **150 livres**, puis deux copies de ce tableau.
Les tris utilisent :

- `Arrays.sort(tableau)` avec `Livre implements Comparable<Livre>` ;
- `Arrays.sort(tableau, new ComparateurLivres())` avec `Comparator<Livre>`.

Les deux versions trient les auteurs en ordre décroissant, puis les titres
en ordre décroissant en cas d'auteur identique. La comparaison utilise l'ordre
des chaînes Java, sensible à la casse. Prix et pages n'interviennent pas dans ce tri.

## Exercice 3

`Etagere` utilise un tableau de taille fixe et un compteur de livres.
Les positions publiques commencent à **1**, afin de réserver **0** au résultat
« livre absent » demandé dans l'énoncé. La recherche retourne la première occurrence.

`ajouter()` place le livre après les précédents. `getLivre()` consulte une position.
`enlever()` retire le dernier livre. `retirer(position)` retire un livre et décale
les suivants. `toString()` décrit tout le contenu.

Les exceptions sont `EtagerePleineException`, `EtagereVideException`,
`IndexOutOfBoundsException` pour une position invalide et
`IllegalArgumentException` pour une capacité ou un livre invalide.

## Exercice 4

Une classe séparée `Ouvrage` applique la règle spécifique de cet exercice :
**même titre et même prix = même ouvrage**, indépendamment du nombre de pages.

### HashSet

Sans redéfinition de `equals()` et `hashCode()`, deux objets créés séparément
sont distincts même si leur contenu est identique. L'ensemble semble accepter
des doublons. La redéfinition des deux méthodes résout ce problème.
L'ordre d'affichage d'un HashSet n'est pas garanti.

### TreeSet

Un TreeSet sans comparateur exige que les objets implémentent `Comparable`.
Sinon, il peut lever `ClassCastException` à l'ajout.

`Ouvrage.compareTo()` trie par prix croissant. À prix égal, le titre départage
les ouvrages : deux titres différents de même prix sont conservés.
Comparer uniquement les prix ferait considérer ces deux ouvrages comme des
doublons dans le TreeSet. L'ordre choisi est cohérent avec `equals()`.
Les champs sont immuables pour conserver cette cohérence une fois l'objet inséré.

### TreeMap

Les ouvrages sont les clés et leur nombre de pages les valeurs.
L'ordre est le même que dans le TreeSet. Les couples sont parcourus avec
`entrySet()` et une boucle `for`.
Ajouter une clé de même titre et même prix remplace sa valeur précédente.

## Vérifier

`.\verifier.ps1` lance aussi les vérifications TP1.
Après compilation, lancement individuel sous Windows :

```powershell
java -cp "target/classes;target/test-classes" tp.tp1.VerificationCollections
```

Sous Linux/macOS, remplacer le point-virgule du classpath par deux-points.
Les tests couvrent les constructeurs, les modifications, l'égalité,
les deux tris, les exceptions et les trois collections.
Validation avec Java 21 : compilation réussie et **167 vérifications réussies**.
