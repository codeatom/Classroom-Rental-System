package app.rental.classroom.database;

import app.rental.classroom.util.PasswordUtil;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Executes schema.sql and ensures the default super administrator exists.
 */
public class DatabaseInitializer {

    public void initialize() {
        try {
            executeSchema();
            createDefaultSuperAdmin();
        } catch (Exception e) {
            throw new RuntimeException("Database initialization failed: "
                    + e.getMessage(), e);
        }
    }

    private void executeSchema() throws Exception {
        try (var stream = getClass().getClassLoader()
                .getResourceAsStream("schema.sql")) {

            if (stream == null) {
                throw new IllegalStateException("schema.sql not found");
            }

            List<String> statements = new ArrayList<>();
            StringBuilder current = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();

                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }

                    current.append(line).append('\n');

                    if (trimmed.endsWith(";")) {
                        statements.add(current.toString());
                        current.setLength(0);
                    }
                }
            }

            try (Connection connection = DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement()) {

                for (String sql : statements) {
                    statement.execute(sql);
                }
            }
        }
    }

    private void createDefaultSuperAdmin() throws Exception {
        String sql = """
                INSERT INTO users(username, password_hash, role)
                SELECT ?, ?, 'SUPER_ADMIN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM users
                    WHERE username = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, "admin");
            statement.setString(2, PasswordUtil.hash("admin1234"));
            statement.setString(3, "admin");

            statement.executeUpdate();
        }
    }
}
