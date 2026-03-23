package sk.tuke.gamestudio.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String URL  = "jdbc:postgresql://localhost/gamestudio";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    public static void init(String sqlFilePath) {
        try {
            String sql = new String(Files.readAllBytes(Paths.get(sqlFilePath)));
            try (Connection c = DriverManager.getConnection(URL, USER, PASS);
                 Statement st = c.createStatement()) {
                st.execute(sql);
                System.out.println("Database initialized from " + sqlFilePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("SQL file not found: " + sqlFilePath, e);
        } catch (SQLException e) {
            throw new RuntimeException("Error initializing database", e);
        }
    }
}