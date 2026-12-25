package ma.etude.bibliotrack;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    public static Connection connecter() throws SQLException {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "5432");
        String db = System.getenv().getOrDefault("POSTGRES_DB", "bibliotrack");
        String user = System.getenv().getOrDefault("POSTGRES_USER", "etudiant");
        String pass = System.getenv().getOrDefault("POSTGRES_PASSWORD", "ChangeMoi2026");
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + db;
        return DriverManager.getConnection(url, user, pass);
    }
}