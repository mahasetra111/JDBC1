import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // À toi de modifier ces 3 lignes
    private static final String URL = "jdbc:postgresql://localhost:5432/mini_dish_db";
    private static final String USER = "dish_manager";
    private static final String PASSWORD = "dish2025";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Optionnel : pour fermer la connexion proprement
    public void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // on ignore silencieusement ou on log si tu veux
            }
        }
    }
}