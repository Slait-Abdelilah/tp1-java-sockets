# TP3 — Interfaces graphiques Swing

Énoncé : [TP3.pdf](../src/main/resources/TP3.pdf).
Le titre du PDF indique « TP5 - GUI » ; les packages suivent le nom du fichier TP3.
Les six exercices sont dans `src/main/java/tp/tp3`.

## Compiler et lancer

```powershell
mvn test
java -cp target/classes tp.tp3.exercice1.FenetreSimple
java -cp target/classes tp.tp3.exercice2.CompteurClics
java -cp target/classes tp.tp3.exercice3.Decouverte
java -cp target/classes tp.tp3.exercice4.Calculatrice
java -cp target/classes tp.tp3.exercice5.Dessin
java -cp target/classes tp.tp3.exercice6.ImagePanneau
```

Lancer chaque commande séparément. Une session graphique est nécessaire pour
ouvrir les fenêtres. Les créations de fenêtres et les événements passent par
le thread Swing, via `SwingUtilities.invokeLater()`.
`Fenetres` regroupe uniquement le réglage du titre, de la taille et de la fermeture.

## Exercice 1 — Fenêtre simple

Une fenêtre de 400 × 220 pixels, intitulée « Bonjour les Swing », avec un fond jaune.
La position initiale est centrée sur l'écran.

## Exercice 2 — Événements

Un JLabel compte les clics, un JButton déclenche l'action et un JTextArea affiche
« Bonjour » à chaque clic. Le JTextArea est placé dans un JScrollPane.
La classe implémente ActionListener et modifie les composants dans actionPerformed.

## Exercice 3 — Découverte

Le bouton possède une bulle d'aide, est désactivé et définit ses couleurs.
Le champ de texte contient un texte, n'est pas éditable et possède une bordure bleue.
La zone de texte contient un texte, une bordure rouge et un curseur en forme de flèche.
Les couleurs d'un bouton désactivé peuvent être adaptées par le thème Swing du système.

## Exercice 4 — Calculatrice

La disposition reprend les chiffres et les opérateurs de la figure.
La calculatrice effectue addition, soustraction, multiplication et division.
Les résultats intermédiaires apparaissent lorsqu'on choisit l'opérateur suivant.
Les calculs sont effectués **dans l'ordre des clics**, sans priorité mathématique :
2 + 3 * 4 = donne 20. C remet tout à zéro et le point permet les décimales.

`ModeleCalculatrice` garde le nombre en mémoire, l'opérateur et le texte de l'écran.
`Calculatrice` contient les boutons et transmet leurs événements au modèle.
La séparation permet de vérifier les calculs sans ouvrir une fenêtre.

Une division par zéro affiche « Erreur ». C ou un nouveau chiffre permet de repartir.
Avec des double, diviser par zéro ne déclenche pas automatiquement
ArithmeticException : le programme teste explicitement le diviseur.
Changer d'opérateur sans saisir un nouveau nombre remplace l'opérateur précédent.
Le bouton = sans nouvel opérande n'applique pas de calcul supplémentaire.

## Exercice 5 — Dessin

`paintComponent(Graphics)` appelle d'abord la méthode de JPanel, puis dessine
une ligne, un disque rempli et un rectangle sur un fond jaune,
suivant la figure du PDF. Le disque est dessiné après la ligne.

## Exercice 6 — Image

`ImageIO.read()` charge une image et `Graphics.drawImage()` l'affiche.
L'image fournie vient de la figure du phare contenue dans l'énoncé.
Le fichier source extrait est conservé dans `resources/tp3/phare-source.png` ;
le dessin sélectionne seulement la photo, sans le cadre de la capture.
Aucune image distante n'est nécessaire au lancement.

Pour afficher sa propre image, passer son chemin :

```powershell
java -cp target/classes tp.tp3.exercice6.ImagePanneau "C:\Images\photo.png"
```

L'image est redimensionnée aux dimensions du panneau.

## Vérification

`.\verifier.ps1` lance aussi le TP3. Les tests créent les panneaux sans fenêtre,
sur le thread Swing, simulent les clics et vérifient les composants.
Ils couvrent les quatre opérations, les calculs à la chaîne, les décimales,
les changements d'opérateur, la remise à zéro et la division par zéro.
Les dessins sont rendus en mémoire puis enregistrés dans `target/tp3-verification`
pour inspection. Les fenêtres natives du système restent à essayer sur le bureau.
Validation : compilation réussie, **28 vérifications réussies** et inspection
des aperçus de la calculatrice, du panneau Découverte et de la photo du phare.
