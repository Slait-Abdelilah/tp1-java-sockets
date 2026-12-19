package tp.tp4;

public class Testdb {
    public static void main(String[] args) {
        ExempleJdbc base = new ExempleJdbc();
        try {
            base.loadDriver();
            base.listPersons();
        } catch (ClassNotFoundException e) {
            System.err.println("Pilote JDBC introuvable.");
            System.exit(1);
        } catch (java.sql.SQLException e) {
            System.err.println("Erreur SQL : " + e.getMessage());
            System.exit(1);
        }
    }
}
