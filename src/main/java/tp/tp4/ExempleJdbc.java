package tp.tp4;

import java.sql.*;
import java.util.ArrayList;

public class ExempleJdbc {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ExempleJdbc() {
        this(configuration("TP4_DB_URL", "jdbc:mysql://localhost:3306/dbessai?connectTimeout=3000&socketTimeout=5000"),
                configuration("TP4_DB_USER", "root"), configuration("TP4_DB_PASSWORD", ""));
    }

    public ExempleJdbc(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    private static String configuration(String nom, String valeurParDefaut) {
        String valeur = System.getenv(nom);
        if (valeur == null) return valeurParDefaut;
        return valeur;
    }

    public void loadDriver() throws ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
    }

    public Connection newConnection() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    public ArrayList<Personne> recupererPersonnes() throws SQLException {
        ArrayList<Personne> personnes = new ArrayList<>();
        String sql = "SELECT num, nom, prenom, age FROM personne ORDER BY age, num";
        try (Connection connexion = newConnection();
             Statement instruction = connexion.createStatement();
             ResultSet resultat = instruction.executeQuery(sql)) {
            while (resultat.next()) {
                personnes.add(new Personne(resultat.getInt("num"), resultat.getString("nom"),
                        resultat.getString("prenom"), resultat.getInt("age")));
            }
        }
        return personnes;
    }

    public void listPersons() throws SQLException {
        for (Personne personne : recupererPersonnes()) {
            System.out.printf("%-20s | %-20s | %3d%n",
                    personne.getNom(), personne.getPrenom(), personne.getAge());
        }
    }

    public int ajouter(String nom, String prenom, int age) throws SQLException {
        verifierPersonne(nom, prenom, age);
        String sql = "INSERT INTO personne (nom, prenom, age) VALUES (?, ?, ?)";
        try (Connection connexion = newConnection();
             PreparedStatement instruction = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            instruction.setString(1, nom.trim());
            instruction.setString(2, prenom.trim());
            instruction.setInt(3, age);
            instruction.executeUpdate();
            try (ResultSet cles = instruction.getGeneratedKeys()) {
                if (cles.next()) return cles.getInt(1);
                throw new SQLException("Identifiant non retourné.");
            }
        }
    }

    public boolean modifier(int num, String nom, String prenom, int age) throws SQLException {
        verifierPersonne(nom, prenom, age);
        String sql = "UPDATE personne SET nom = ?, prenom = ?, age = ? WHERE num = ?";
        try (Connection connexion = newConnection();
             PreparedStatement instruction = connexion.prepareStatement(sql)) {
            instruction.setString(1, nom.trim());
            instruction.setString(2, prenom.trim());
            instruction.setInt(3, age);
            instruction.setInt(4, num);
            return instruction.executeUpdate() == 1;
        }
    }

    public boolean supprimer(int num) throws SQLException {
        try (Connection connexion = newConnection();
             PreparedStatement instruction = connexion.prepareStatement("DELETE FROM personne WHERE num = ?")) {
            instruction.setInt(1, num);
            return instruction.executeUpdate() == 1;
        }
    }

    private void verifierPersonne(String nom, String prenom, int age) {
        if (nom == null || prenom == null || nom.isBlank() || prenom.isBlank()
                || nom.trim().length() > 100 || prenom.trim().length() > 100 || age < 0) {
            throw new IllegalArgumentException("Nom et prénom requis (100 caractères maximum), âge positif ou nul.");
        }
    }
}
