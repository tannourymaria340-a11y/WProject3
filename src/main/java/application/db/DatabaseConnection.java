package application.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class DatabaseConnection {

    private static final String DEFAULT_URL  = "jdbc:mysql://localhost:3306/workshop";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    private static final Properties settings = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("db.properties")) {
            settings.load(in);
        } catch (IOException e) {
            System.out.println("db.properties not found, using default settings.");
        }
    }

    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                settings.getProperty("db.url", DEFAULT_URL),
                settings.getProperty("db.user", DEFAULT_USER),
                settings.getProperty("db.password", DEFAULT_PASS));
    }
}